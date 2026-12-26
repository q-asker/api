package com.icc.qasker.domain.quizmake.application.generation;

import static com.icc.qasker.domain.quizset.model.GenerationStatus.COMPLETED;

import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizmake.adapter.AIServerAdapter;
import com.icc.qasker.domain.quizmake.dto.ferequest.GenerationRequest;
import com.icc.qasker.domain.quizset.application.QualityLogService;
import com.icc.qasker.domain.quizset.application.generation.support.QuizCommandService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/**
 * mock 프로파일 생성 커맨드(@Primary). 실제 구현과 달리 가상 스레드로 넘기지 않고 요청 스레드에서 동기로 픽스처 파이프라인(MockAIServerAdapter)을
 * 끝까지 태운다 — 부하 계측(request.thread.* 힙·CPU, X-Query-Count)이 생성 작업을 온전히 요청에 귀속하고, E2E는 응답 시점에 저장
 * 완료(COMPLETED)가 보장된다. GenerationBatchConsumer(패키지 전용)를 쓰기 위해 service.mock이 아니라 이 패키지에 둔다.
 */
@Service
@Primary
@Profile("mock")
public class MockGenerationCommandService extends GenerationCommandService {

  private final AIServerAdapter aiServerAdapter;
  private final QuizCommandService quizCommandService;
  private final QualityLogService qualityLogService;
  private final GenerationProgressStore progressStore;

  public MockGenerationCommandService(
      AIServerAdapter aiServerAdapter,
      QuizCommandService quizCommandService,
      GenerationResultRecorder resultRecorder,
      QualityLogService qualityLogService,
      GenerationProgressStore progressStore,
      @Qualifier("generationTaskExecutor") SimpleAsyncTaskExecutor generationExecutor) {
    super(
        aiServerAdapter,
        quizCommandService,
        resultRecorder,
        qualityLogService,
        progressStore,
        generationExecutor);
    this.aiServerAdapter = aiServerAdapter;
    this.quizCommandService = quizCommandService;
    this.qualityLogService = qualityLogService;
    this.progressStore = progressStore;
  }

  @Override
  public void triggerGeneration(String userId, GenerationRequest request) {
    Long problemSetId;
    try {
      problemSetId =
          quizCommandService.initProblemSet(
              userId,
              request.sessionId(),
              request.title(),
              request.quizCount(),
              request.quizType(),
              request.uploadedUrl(),
              request.customInstruction(),
              request.pageNumbers(),
              request.language().name());
    } catch (DataIntegrityViolationException e) {
      throw new CustomException(ExceptionMessage.AI_DUPLICATED_GENERATION);
    }

    progressStore.start(request.sessionId(), problemSetId);

    GenerationBatchConsumer batchConsumer =
        new GenerationBatchConsumer(
            problemSetId, request, quizCommandService, qualityLogService, progressStore);

    aiServerAdapter.streamRequest(
        GenerationRequestToAI.builder()
            .fileUrl(request.uploadedUrl())
            .quizType(request.quizType())
            .language(request.language().name())
            .quizCount(request.quizCount())
            .referencePages(request.pageNumbers())
            .customInstruction(request.customInstruction())
            .consumer(batchConsumer)
            .build());

    quizCommandService.updateStatus(problemSetId, COMPLETED);
    progressStore.complete(request.sessionId());
  }
}
