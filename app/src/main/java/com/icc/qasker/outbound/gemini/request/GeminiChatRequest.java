package com.icc.qasker.outbound.gemini.request;

import com.icc.qasker.outbound.gemini.response.CacheRef;
import com.icc.qasker.outbound.gemini.response.GeminiEvidenceExtractionResponse;
import com.icc.qasker.outbound.gemini.response.GeminiGradingResponse;
import com.icc.qasker.outbound.gemini.response.GeminiVerificationResponse;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.util.MimeTypeUtils;

/**
 * Gemini 에 보내는 대화 요청.
 *
 * @param model null 이면 캐시를 만든 모델, 캐시도 없으면 기본 모델을 쓴다
 * @param cache null 이 아니면 시스템 지침과 PDF 가 캐시에 있으므로 요청에는 대화만 싣는다
 */
public record GeminiChatRequest(
    String model,
    String systemInstruction,
    List<Turn> turns,
    String responseSchema,
    CacheRef cache) {

  private static final String EVIDENCE_SCHEMA =
      new BeanOutputConverter<>(GeminiEvidenceExtractionResponse.class).getJsonSchema();
  private static final String GRADING_SCHEMA =
      new BeanOutputConverter<>(GeminiGradingResponse.class).getJsonSchema();
  private static final String VERIFICATION_SCHEMA =
      new BeanOutputConverter<>(GeminiVerificationResponse.class).getJsonSchema();

  /** 문항 품질 검증 요청. */
  public static GeminiChatRequest ofVerification(
      String model, String systemInstruction, String userPrompt, CacheRef cache) {
    return new GeminiChatRequest(
        model, systemInstruction, List.of(Turn.user(userPrompt)), VERIFICATION_SCHEMA, cache);
  }

  /** 서술형 답안에서 증거를 뽑는 요청. */
  public static GeminiChatRequest ofEvidence(
      String model, String systemInstruction, String userPrompt) {
    return new GeminiChatRequest(
        model, systemInstruction, List.of(Turn.user(userPrompt)), EVIDENCE_SCHEMA, null);
  }

  /** 서술형 답안 채점 요청. */
  public static GeminiChatRequest ofGrading(
      String model, String systemInstruction, String userPrompt) {
    return new GeminiChatRequest(
        model, systemInstruction, List.of(Turn.user(userPrompt)), GRADING_SCHEMA, null);
  }

  public Prompt toPrompt() {
    List<Message> messages = new ArrayList<>();
    // Vertex 는 캐시를 쓰는 요청에 시스템 지침을 함께 싣지 못하게 한다
    if (cache == null) {
      messages.add(new SystemMessage(systemInstruction));
    }
    turns.forEach(turn -> messages.add(turn.toMessage()));
    return new Prompt(messages, toOptions());
  }

  private GoogleGenAiChatOptions toOptions() {
    GoogleGenAiChatOptions.Builder builder =
        GoogleGenAiChatOptions.builder()
            .responseMimeType("application/json")
            .responseSchema(responseSchema);
    if (cache != null) {
      // 추론 요청 모델은 반드시 캐시 생성 모델과 일치해야 한다(불일치 시 Vertex 400).
      builder.model(cache.model()).useCachedContent(true).cachedContentName(cache.name());
    }
    if (model != null) {
      builder.model(model);
    }
    return builder.build();
  }

  /**
   * 대화 한 차례.
   *
   * @param pdfUri 함께 보낼 PDF 의 gs:// 주소. 없으면 null
   */
  public record Turn(Role role, String text, String pdfUri) {

    public enum Role {
      USER,
      ASSISTANT
    }

    public static Turn user(String text) {
      return new Turn(Role.USER, text, null);
    }

    public static Turn userWithPdf(String text, String pdfUri) {
      return new Turn(Role.USER, text, pdfUri);
    }

    public static Turn assistant(String text) {
      return new Turn(Role.ASSISTANT, text, null);
    }

    private Message toMessage() {
      if (role == Role.ASSISTANT) {
        return new AssistantMessage(text);
      }
      if (pdfUri == null) {
        return new UserMessage(text);
      }
      Media pdf = new Media(MimeTypeUtils.parseMimeType("application/pdf"), URI.create(pdfUri));
      return UserMessage.builder().text(text).media(pdf).build();
    }
  }
}
