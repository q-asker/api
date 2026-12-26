package com.icc.qasker.domain.quizmake.application.generation;

import com.icc.qasker.domain.ai.QuizConsumer;
import com.icc.qasker.domain.ai.dto.AIProblem;
import com.icc.qasker.domain.quizmake.dto.ferequest.GenerationRequest;
import com.icc.qasker.domain.quizmake.mapper.AIProblemSetMapper;
import com.icc.qasker.domain.quizmake.mapper.ExplanationMarkdownBuilder;
import com.icc.qasker.domain.quizmake.model.SelectionArrangement;
import com.icc.qasker.domain.quizset.application.QualityLogService;
import com.icc.qasker.domain.quizset.application.generation.support.QuizCommandService;
import com.icc.qasker.domain.quizset.dto.QualityLogEntry;
import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import tools.jackson.databind.ObjectMapper;

/**
 * 배치 인터리빙 생성의 저장 콜백 구현. 오케스트레이터가 문제·선지·해설을 한 호출로 생성해 문항 단위로 저장 콜백한다.
 *
 * <ul>
 *   <li>{@link #saveProblem}: 문항 1건을 저장한다. 선지는 오케스트레이터가 이미 최종 순서로 정렬했으므로 재정렬하지 않는다. 선지에 인라인으로 포함된
 *       해설을 이 시점에 마크다운으로 조립·저장한다.
 * </ul>
 *
 * <p>여러 검증 워커가 동시에 저장 콜백해도 순번과 상태가 어긋나지 않도록 {@link ReentrantLock}으로 직렬화한다.
 */
@Slf4j
class GenerationBatchConsumer implements QuizConsumer {

  private final Long problemSetId;
  private final GenerationRequest request;
  private final QuizCommandService quizCommandService;
  private final QualityLogService qualityLogService;
  private final GenerationProgressStore progressStore;
  private final ObjectMapper objectMapper = new ObjectMapper();

  private final AtomicInteger generatedCount = new AtomicInteger(0);
  private final AtomicInteger numberCounter = new AtomicInteger(1);
  private final AtomicLong firstConsumerNanos = new AtomicLong(0);
  private final AtomicLong lastConsumerNanos = new AtomicLong(0);
  private final ReentrantLock consumerLock = new ReentrantLock();

  GenerationBatchConsumer(
      Long problemSetId,
      GenerationRequest request,
      QuizCommandService quizCommandService,
      QualityLogService qualityLogService,
      GenerationProgressStore progressStore) {
    this.problemSetId = problemSetId;
    this.request = request;
    this.quizCommandService = quizCommandService;
    this.qualityLogService = qualityLogService;
    this.progressStore = progressStore;
  }

  @Override
  public int saveProblem(AIProblem problem) {
    consumerLock.lock();
    try {
      QuizGeneratedFromAI quiz = AIProblemSetMapper.toQuiz(problem);

      // 해설 조립보다 먼저 — 해설이 선지 순서를 기준으로 정렬되므로 순서를 여기서 확정한다.
      SelectionArrangement.arrange(quiz, request.quizType());

      // 선지에 인라인 해설이 있으면 즉시 마크다운으로 조립한다(현행 전 타입). 없으면 비워 둔다(방어).
      if (hasInlineExplanation(quiz)) {
        quiz.setExplanation(ExplanationMarkdownBuilder.build(quiz, request.language()));
      } else {
        quiz.setExplanation(null);
      }

      int number = numberCounter.getAndIncrement();
      quiz.setNumber(number);

      quizCommandService.saveBatch(List.of(quiz), problemSetId);
      progressStore.addProblem(request.sessionId(), request.quizType(), quiz);

      generatedCount.incrementAndGet();
      firstConsumerNanos.compareAndSet(0, System.nanoTime());
      lastConsumerNanos.set(System.nanoTime());
      return number;
    } finally {
      consumerLock.unlock();
    }
  }

  @Override
  public void recordV1(int number, AIProblem v1, String v1Feedback) {
    // 첫 생성본(v1)을 품질 로그에 write-once 기록. 서빙(problem)과 분리된 별도 트랜잭션 best-effort — 실패해도 전파하지 않는다.
    try {
      QuizGeneratedFromAI quiz = AIProblemSetMapper.toQuiz(v1);
      String explanation = ExplanationMarkdownBuilder.build(quiz, request.language());
      String questionJson = serializeQuestion(v1);
      qualityLogService.upsertV1(
          new QualityLogEntry(problemSetId, number, questionJson, explanation, v1Feedback));
    } catch (Exception e) {
      log.warn("[품질 로그] v1 기록 실패 problemSetId={} number={}", problemSetId, number, e);
    }
  }

  @Override
  public void recordV2(int number, AIProblem v2) {
    // 재생성 개선본(v2)을 품질 로그 행에 부착. best-effort — 실패해도 전파하지 않는다.
    try {
      QuizGeneratedFromAI quiz = AIProblemSetMapper.toQuiz(v2);
      String explanation = ExplanationMarkdownBuilder.build(quiz, request.language());
      String questionJson = serializeQuestion(v2);
      qualityLogService.attachV2(problemSetId, number, questionJson, explanation);
    } catch (Exception e) {
      log.warn("[품질 로그] v2 부착 실패 problemSetId={} number={}", problemSetId, number, e);
    }
  }

  /** 문항 질문(stem+선지+적용 지시)을 JSON으로 직렬화한다. Pass-2가 로그만으로 검증 요청을 재구성할 수 있게 한다. */
  private String serializeQuestion(AIProblem problem) {
    return objectMapper.writeValueAsString(
        Map.of(
            "stem",
            problem.content() == null ? "" : problem.content(),
            "selections",
            problem.selections() == null ? List.of() : problem.selections(),
            "appliedInstruction",
            problem.appliedInstruction() == null ? "" : problem.appliedInstruction()));
  }

  private static boolean hasInlineExplanation(QuizGeneratedFromAI quiz) {
    if (CollectionUtils.isEmpty(quiz.getSelections())) return false;
    return quiz.getSelections().stream()
        .anyMatch(s -> s.getExplanation() != null && !s.getExplanation().isBlank());
  }

  int generatedCount() {
    return generatedCount.get();
  }

  long firstConsumerNanos() {
    return firstConsumerNanos.get();
  }

  long lastConsumerNanos() {
    return lastConsumerNanos.get();
  }
}
