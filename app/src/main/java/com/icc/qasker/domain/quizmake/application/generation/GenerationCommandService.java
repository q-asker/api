package com.icc.qasker.domain.quizmake.application.generation;

import static com.icc.qasker.domain.quizset.model.GenerationStatus.COMPLETED;

import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.QualityLogService;
import com.icc.qasker.domain.quizset.application.generation.support.QuizCommandService;
import com.icc.qasker.outbound.gemini.AIServerAdapter;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GenerationCommandService {

  private final AIServerAdapter aiServerAdapter;
  private final QuizCommandService quizCommandService;
  private final GenerationResultRecorder resultRecorder;
  private final QualityLogService qualityLogService;
  private final GenerationProgressStore progressStore;

  /** 이 executor로 비동기 스레드를 호출하면 graceful-shutdown 생명주기에 참여한다 */
  private final SimpleAsyncTaskExecutor generationExecutor;

  public GenerationCommandService(
      AIServerAdapter aiServerAdapter,
      QuizCommandService quizCommandService,
      GenerationResultRecorder resultRecorder,
      QualityLogService qualityLogService,
      GenerationProgressStore progressStore,
      @Qualifier("generationTaskExecutor") SimpleAsyncTaskExecutor generationExecutor) {
    this.aiServerAdapter = aiServerAdapter;
    this.quizCommandService = quizCommandService;
    this.resultRecorder = resultRecorder;
    this.qualityLogService = qualityLogService;
    this.progressStore = progressStore;
    this.generationExecutor = generationExecutor;
  }

  public void triggerGeneration(String userId, GenerateQuizCommand command) {
    Long problemSetId;
    try {
      problemSetId =
          quizCommandService
              .initProblemSet(
                  userId,
                  command.sessionId(),
                  command.title(),
                  command.quizCount(),
                  command.quizType(),
                  command.uploadedUrl(),
                  command.customInstruction(),
                  command.pageNumbers(),
                  command.language().name())
              .getId();
    } catch (DataIntegrityViolationException e) {
      log.info("[생성 멱등] 같은 sessionId 재요청 무시 — 진행 중 생성 유지 sessionId={}", command.sessionId());
      return;
    }

    progressStore.start(command.sessionId(), problemSetId);

    Map<String, String> contextMap = MDC.getCopyOfContextMap();
    generationExecutor.execute(
        () -> {
          if (contextMap != null) {
            MDC.setContextMap(contextMap);
          }
          try {
            processGenerationAsync(command.sessionId(), problemSetId, command);
          } finally {
            progressStore.discardUnfinished(command.sessionId());
            MDC.clear();
          }
        });
  }

  private void processGenerationAsync(
      String sessionId, Long problemSetId, GenerateQuizCommand command) {

    long startNanos = System.nanoTime();
    GenerationBatchConsumer batchConsumer =
        new GenerationBatchConsumer(
            problemSetId, command, quizCommandService, qualityLogService, progressStore);

    GenerationRequestToAI requestToAI =
        GenerationRequestToAI.builder()
            .fileUrl(command.uploadedUrl())
            .quizType(command.quizType())
            .language(command.language().name())
            .quizCount(command.quizCount())
            .referencePages(command.pageNumbers())
            .customInstruction(command.customInstruction())
            .consumer(batchConsumer)
            .build();

    try {
      aiServerAdapter.streamRequest(requestToAI);
    } catch (Exception e) {
      if (e instanceof CustomException ce
          && ExceptionMessage.UPLOADED_FILE_DELETED.name().equals(ce.getCode())) {
        // 보관 기한이 지나 원본이 삭제된 것 — 장애가 아니라 사용자에게 재업로드를 안내할 일이다
        log.warn("[AI 생성 실패] 업로드 원본 삭제 sessionId={}, {}", sessionId, ce.getContext());
        finalizeError(
            sessionId, problemSetId, command.quizType(), ExceptionMessage.UPLOADED_FILE_DELETED);
        return;
      }
      log.error("[AI 생성 실패] 퀴즈 생성 중 오류 발생 sessionId={}", sessionId, e);
      // 서킷이 열려 호출조차 못 한 것은 생성 실패가 아니라 AI 서버 장애로 안내한다
      ExceptionMessage reason =
          e.getCause() instanceof CallNotPermittedException
              ? ExceptionMessage.AI_SERVER_COMMUNICATION_ERROR
              : ExceptionMessage.AI_GENERATION_FAILED;
      finalizeError(sessionId, problemSetId, command.quizType(), reason);
      return;
    }

    int generatedCount = batchConsumer.generatedCount();
    int quizCount = command.quizCount();
    long ttfqMs =
        batchConsumer.firstConsumerNanos() > 0
            ? (batchConsumer.firstConsumerNanos() - startNanos) / 1_000_000
            : -1;
    long ttlqMs =
        batchConsumer.lastConsumerNanos() > 0
            ? (batchConsumer.lastConsumerNanos() - startNanos) / 1_000_000
            : -1;

    // 요청 수 메트릭 기록 (finalize 결과와 무관하게 항상 실행). 생성 문제 수·max_chunks는 오케스트레이터 내부에서 기록한다.
    resultRecorder.recordQuizCounts(command.quizType(), quizCount);

    if (generatedCount == 0) {
      finalizeError(
          sessionId, problemSetId, command.quizType(), ExceptionMessage.AI_GENERATION_FAILED);
    } else if (generatedCount == quizCount) {
      finalizeSuccess(sessionId, problemSetId, command.quizType(), generatedCount, ttfqMs, ttlqMs);
    } else {
      finalizePartialSuccess(
          sessionId, problemSetId, command.quizType(), generatedCount, quizCount, ttfqMs, ttlqMs);
    }
  }

  private void finalizeSuccess(
      String sessionId,
      Long problemSetId,
      QuizType quizType,
      long generatedCount,
      long ttfqMs,
      long ttlqMs) {
    quizCommandService.updateStatus(problemSetId, COMPLETED);
    progressStore.complete(sessionId);
    resultRecorder.recordSuccess(problemSetId, quizType, generatedCount, ttfqMs, ttlqMs);
  }

  private void finalizePartialSuccess(
      String sessionId,
      Long problemSetId,
      QuizType quizType,
      long generatedCount,
      long quizCount,
      long ttfqMs,
      long ttlqMs) {
    quizCommandService.updateStatus(problemSetId, COMPLETED);
    progressStore.complete(sessionId);
    resultRecorder.recordPartialSuccess(
        problemSetId, quizType, generatedCount, quizCount, ttfqMs, ttlqMs);
  }

  private void finalizeError(
      String sessionId, Long problemSetId, QuizType quizType, ExceptionMessage reason) {
    quizCommandService.markFailed(problemSetId, reason);
    progressStore.fail(sessionId, reason);
    resultRecorder.recordError(problemSetId, quizType, reason.getMessage());
  }
}
