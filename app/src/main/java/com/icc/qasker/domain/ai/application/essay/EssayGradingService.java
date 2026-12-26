package com.icc.qasker.domain.ai.application.essay;

import com.icc.qasker.domain.ai.application.essay.prompt.EssayEvidenceExtractionGuideLine;
import com.icc.qasker.domain.ai.application.essay.prompt.EssayEvidenceExtractionPrompt;
import com.icc.qasker.domain.ai.application.essay.prompt.EssayGradingGuideLine;
import com.icc.qasker.domain.ai.application.essay.prompt.EssayGradingRequestPrompt;
import com.icc.qasker.domain.ai.exception.GeminiInfraException;
import com.icc.qasker.domain.ai.metric.GeminiMetricsRecorder;
import com.icc.qasker.domain.ai.model.EssayGradingResult;
import com.icc.qasker.domain.ai.structure.GeminiEvidenceExtractionResponse;
import com.icc.qasker.domain.ai.structure.GeminiGradingResponse;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.google.genai.metadata.GoogleGenAiUsage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * ESSAY 답안 채점 서비스. 2-pass 파이프라인으로 채점한다.
 *
 * <p>Pass 1 (증거 추출): 학생 답안에서 루브릭 요소별 증거를 원문 그대로 인용한다. Pass 2 (채점): 추출된 증거를 기반으로 충족/부분충족/미충족을 판정한다.
 */
@Slf4j
@Service
public class EssayGradingService {

  private final ChatModel chatModel;
  private final ObjectMapper objectMapper;
  private final GeminiMetricsRecorder metricsRecorder;
  private final String evidenceSchema;
  private final String gradingSchema;
  private final String gradingModel;
  private final double priceInputPer1M;
  private final double priceOutputPer1M;

  /** Pass 결과를 ChatResponse와 함께 전달하기 위한 내부 record. */
  private record PassResult<T>(T result, ChatResponse chatResponse) {}

  public EssayGradingService(
      ChatModel chatModel,
      ObjectMapper objectMapper,
      GeminiMetricsRecorder metricsRecorder,
      @Value("${q-asker.ai.essay.grading-model}") String gradingModel,
      @Value("${q-asker.ai.essay.price-input-per-1m}") double priceInputPer1M,
      @Value("${q-asker.ai.essay.price-output-per-1m}") double priceOutputPer1M) {
    this.chatModel = chatModel;
    this.objectMapper = objectMapper;
    this.metricsRecorder = metricsRecorder;
    this.gradingModel = gradingModel;
    this.priceInputPer1M = priceInputPer1M;
    this.priceOutputPer1M = priceOutputPer1M;
    this.evidenceSchema =
        new BeanOutputConverter<>(GeminiEvidenceExtractionResponse.class).getJsonSchema();
    this.gradingSchema = new BeanOutputConverter<>(GeminiGradingResponse.class).getJsonSchema();
  }

  /**
   * 서술형 답안을 분석적 루브릭 기반으로 채점한다.
   *
   * @param question 질문문
   * @param modelAnswer 모범답안
   * @param rubric 분석적 루브릭 (explanation 필드)
   * @param studentAnswer 학생 답안
   * @param attemptCount 시도 횟수 (1~4, 피드백 구체성 수준 결정)
   * @return 채점 결과 (요소별 점수 + 종합 피드백)
   */
  public EssayGradingResult grade(
      String question, String modelAnswer, String rubric, String studentAnswer, int attemptCount) {
    log.info(
        "ESSAY 채점 시작 (2-pass): 질문 길이={}, 답안 길이={}, 시도={}",
        question.length(),
        studentAnswer.length(),
        attemptCount);
    long startMs = System.currentTimeMillis();

    try {
      // Pass 1: 증거 추출
      PassResult<GeminiEvidenceExtractionResponse> pass1;
      try {
        pass1 = extractEvidence(question, rubric, studentAnswer);
      } catch (Exception e) {
        log.warn("[채점 Pass1 실패] 증거 추출 실패, 1-pass fallback 시도", e);
        return fallbackSinglePass(
            question, modelAnswer, rubric, studentAnswer, attemptCount, startMs);
      }

      // Pass 2: 증거 기반 채점
      PassResult<EssayGradingResult> pass2 =
          gradeWithEvidence(question, modelAnswer, rubric, pass1.result(), attemptCount);

      // 메트릭 합산
      long elapsedMs = System.currentTimeMillis() - startMs;
      long nonCachedInput1 = extractNonCachedInput(pass1.chatResponse());
      long output1 = pass1.chatResponse().getMetadata().getUsage().getCompletionTokens();
      long nonCachedInput2 = extractNonCachedInput(pass2.chatResponse());
      long output2 = pass2.chatResponse().getMetadata().getUsage().getCompletionTokens();

      long totalNonCachedInput = nonCachedInput1 + nonCachedInput2;
      long totalOutput = output1 + output2;
      double totalCost =
          totalNonCachedInput * priceInputPer1M / 1_000_000
              + totalOutput * priceOutputPer1M / 1_000_000;
      metricsRecorder.recordGrading(elapsedMs, totalNonCachedInput, totalOutput, totalCost);

      EssayGradingResult gradingOnly = pass2.result();
      String evJson = serializeEvidence(pass1.result());
      EssayGradingResult result =
          new EssayGradingResult(
              gradingOnly.elementScores(),
              gradingOnly.totalScore(),
              gradingOnly.maxScore(),
              composeOverallFeedback(attemptCount, modelAnswer, gradingOnly.overallFeedback()),
              evJson);
      log.info(
          "ESSAY 채점 완료 (2-pass): 총점={}/{}, 소요={}ms, 토큰: 입력={}, 출력={}, 비용=${}",
          result.totalScore(),
          result.maxScore(),
          elapsedMs,
          totalNonCachedInput,
          totalOutput,
          String.format("%.6f", totalCost));

      return result;

    } catch (Exception e) {
      metricsRecorder.recordGradingFailure();
      throw new GeminiInfraException("ESSAY 채점 AI 호출 실패", e);
    }
  }

  /** Pass 1: 학생 답안에서 루브릭 요소별 증거를 추출한다. */
  private PassResult<GeminiEvidenceExtractionResponse> extractEvidence(
      String question, String rubric, String studentAnswer) {
    SystemMessage systemMessage = new SystemMessage(EssayEvidenceExtractionGuideLine.get());
    UserMessage userMessage =
        new UserMessage(EssayEvidenceExtractionPrompt.generate(question, rubric, studentAnswer));

    var options =
        GoogleGenAiChatOptions.builder()
            .model(gradingModel)
            .responseMimeType("application/json")
            .responseSchema(evidenceSchema)
            .build();

    Prompt prompt = new Prompt(List.of(systemMessage, userMessage), options);
    ChatResponse chatResponse = chatModel.call(prompt);
    String responseText = chatResponse.getResult().getOutput().getText();

    var converter = new BeanOutputConverter<>(GeminiEvidenceExtractionResponse.class);
    GeminiEvidenceExtractionResponse evidence = converter.convert(responseText);

    return new PassResult<>(evidence, chatResponse);
  }

  /** Pass 2: 추출된 증거를 기반으로 채점한다. */
  private PassResult<EssayGradingResult> gradeWithEvidence(
      String question,
      String modelAnswer,
      String rubric,
      GeminiEvidenceExtractionResponse evidence,
      int attemptCount) {
    SystemMessage systemMessage = new SystemMessage(EssayGradingGuideLine.of(attemptCount));
    UserMessage userMessage =
        new UserMessage(
            EssayGradingRequestPrompt.generateWithEvidence(
                question, modelAnswer, rubric, evidence));

    var options =
        GoogleGenAiChatOptions.builder()
            .model(gradingModel)
            .responseMimeType("application/json")
            .responseSchema(gradingSchema)
            .build();

    Prompt prompt = new Prompt(List.of(systemMessage, userMessage), options);
    ChatResponse chatResponse = chatModel.call(prompt);
    String responseText = chatResponse.getResult().getOutput().getText();

    EssayGradingResult result = parseGradingResponse(responseText);

    return new PassResult<>(result, chatResponse);
  }

  /** Pass 1 실패 시 기존 1-pass 방식으로 fallback한다. */
  private EssayGradingResult fallbackSinglePass(
      String question,
      String modelAnswer,
      String rubric,
      String studentAnswer,
      int attemptCount,
      long startMs) {
    SystemMessage systemMessage = new SystemMessage(EssayGradingGuideLine.of(attemptCount));
    UserMessage userMessage =
        new UserMessage(
            EssayGradingRequestPrompt.generate(question, modelAnswer, rubric, studentAnswer));

    var options =
        GoogleGenAiChatOptions.builder()
            .model(gradingModel)
            .responseMimeType("application/json")
            .responseSchema(gradingSchema)
            .build();

    Prompt prompt = new Prompt(List.of(systemMessage, userMessage), options);
    ChatResponse chatResponse = chatModel.call(prompt);
    String responseText = chatResponse.getResult().getOutput().getText();

    long elapsedMs = System.currentTimeMillis() - startMs;
    long nonCachedInput = extractNonCachedInput(chatResponse);
    long outputTokens = chatResponse.getMetadata().getUsage().getCompletionTokens();
    double cost =
        nonCachedInput * priceInputPer1M / 1_000_000 + outputTokens * priceOutputPer1M / 1_000_000;
    metricsRecorder.recordGrading(elapsedMs, nonCachedInput, outputTokens, cost);

    EssayGradingResult parsed = parseGradingResponse(responseText);
    EssayGradingResult result =
        new EssayGradingResult(
            parsed.elementScores(),
            parsed.totalScore(),
            parsed.maxScore(),
            composeOverallFeedback(attemptCount, modelAnswer, parsed.overallFeedback()),
            parsed.evidenceJson());

    log.info(
        "ESSAY 채점 완료 (fallback 1-pass): 총점={}/{}, 소요={}ms",
        result.totalScore(),
        result.maxScore(),
        elapsedMs);

    return result;
  }

  private static long extractNonCachedInput(ChatResponse chatResponse) {
    Usage usage = chatResponse.getMetadata().getUsage();
    long inputTokens = usage.getPromptTokens();
    long cachedTokens = 0;
    if (usage instanceof GoogleGenAiUsage g && g.getCachedContentTokenCount() != null) {
      cachedTokens = g.getCachedContentTokenCount();
    }
    return Math.max(0, inputTokens - cachedTokens);
  }

  /** 채점 응답 파싱. 요소별 feedback과 종합 feedback을 포함한다. */
  private static EssayGradingResult parseGradingResponse(String responseText) {
    var converter = new BeanOutputConverter<>(GeminiGradingResponse.class);
    GeminiGradingResponse response = converter.convert(responseText);

    List<EssayGradingResult.ElementScore> scores =
        response.elementScores().stream()
            .map(
                e ->
                    new EssayGradingResult.ElementScore(
                        e.element(), e.maxPoints(), e.earnedPoints(), e.level(), e.feedback()))
            .toList();

    return new EssayGradingResult(
        scores, response.totalScore(), response.maxScore(), response.overallFeedback(), null);
  }

  /** Pass 1 증거를 JSON 문자열로 직렬화한다. 실패 시 null 반환. */
  private String serializeEvidence(GeminiEvidenceExtractionResponse evidence) {
    try {
      return objectMapper.writeValueAsString(evidence);
    } catch (JacksonException e) {
      log.warn("[채점 직렬화 실패] 증거 JSON 직렬화 실패", e);
      return null;
    }
  }

  /** LLM이 작성한 종합 평가 앞에 항상 `## 힌트` 헤더를 붙이고, 시도 3차 이상에서는 그 뒤에 `## 모범답안` 헤더와 모범답안 본문을 첨부한다. */
  private static String composeOverallFeedback(
      int attemptCount, String modelAnswer, String llmOverallFeedback) {
    String hintSection = "## 힌트\n\n" + llmOverallFeedback;
    if (attemptCount < 3) {
      return hintSection;
    }
    return hintSection + "\n\n## 모범답안\n\n" + modelAnswer;
  }
}
