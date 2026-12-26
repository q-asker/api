package com.icc.qasker.domain.quizmake.application.generation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.ai.dto.AIProblem;
import com.icc.qasker.domain.ai.dto.AISelection;
import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.adapter.AIServerAdapter;
import com.icc.qasker.domain.quizmake.dto.ferequest.GenerationRequest;
import com.icc.qasker.domain.quizmake.dto.ferequest.enums.Language;
import com.icc.qasker.domain.quizmake.model.GenerationProgress;
import com.icc.qasker.domain.quizset.application.generation.support.QuizCommandService;
import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class GenerationCommandServiceTest {

  private AIServerAdapter aiServerAdapter;
  private QuizCommandService quizCommandService;
  private GenerationResultRecorder resultRecorder;
  private final GenerationProgressStore progressStore = new GenerationProgressStore();
  private GenerationCommandService service;

  @BeforeEach
  void setUp() {
    aiServerAdapter = mock(AIServerAdapter.class);
    quizCommandService = mock(QuizCommandService.class);
    resultRecorder = mock(GenerationResultRecorder.class);

    when(quizCommandService.initProblemSet(
            any(), any(), any(), anyInt(), any(), any(), any(), any(), any()))
        .thenReturn(1L);

    service =
        new GenerationCommandService(
            aiServerAdapter,
            quizCommandService,
            resultRecorder,
            mock(com.icc.qasker.domain.quizset.application.QualityLogService.class),
            progressStore,
            new org.springframework.core.task.SimpleAsyncTaskExecutor());
  }

  @Test
  @DisplayName("REAL_BLANK 요청은 DB에는 REAL_BLANK 그대로 저장한다")
  void real_blank_request_persists_real_blank_to_db() {
    GenerationRequest request = request(QuizType.REAL_BLANK);

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000))
        .initProblemSet(
            eq("user-1"),
            any(),
            any(),
            anyInt(),
            eq(QuizType.REAL_BLANK),
            any(),
            any(),
            any(),
            any());
  }

  @Test
  @DisplayName("문제 저장: saveProblem 호출마다 1..n 순차 번호를 부여한다")
  void save_problem_assigns_sequential_numbers() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    stubSink(2);

    service.triggerGeneration("user-1", request);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<QuizGeneratedFromAI>> captor = ArgumentCaptor.forClass(List.class);
    verify(quizCommandService, timeout(2000).times(2)).saveBatch(captor.capture(), eq(1L));
    assertThat(captor.getAllValues())
        .allSatisfy(saved -> assertThat(saved).hasSize(1))
        .flatExtracting(saved -> saved)
        .extracting(QuizGeneratedFromAI::getNumber)
        .containsExactly(1, 2);
  }

  @Test
  @DisplayName("문제 저장: 선택지 집합은 보존된다 (셔플은 오케스트레이터 책임으로 이관)")
  void save_problem_preserves_selection_set() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    stubSink(1);

    service.triggerGeneration("user-1", request);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<QuizGeneratedFromAI>> captor = ArgumentCaptor.forClass(List.class);
    verify(quizCommandService, timeout(2000)).saveBatch(captor.capture(), eq(1L));
    List<String> contents =
        captor.getValue().get(0).getSelections().stream()
            .map(QuizGeneratedFromAI.SelectionsOfAI::getContent)
            .toList();
    assertThat(contents).containsExactlyInAnyOrder("A", "B", "C", "D");
  }

  @Test
  @DisplayName("finalize: 생성 수가 0이면 FAILED 상태로 마감하고 에러를 기록한다")
  void finalize_marks_failed_when_nothing_generated() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    // streamRequest는 아무 문항도 전달하지 않는다(mock 기본 no-op) → generatedCount 0 → FAILED

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000)).markFailed(1L, ExceptionMessage.AI_GENERATION_FAILED);
    verify(resultRecorder, timeout(2000)).recordError(eq(1L), eq(QuizType.MULTIPLE), any());
  }

  @Test
  @DisplayName("finalize: 생성 수가 요청 수와 같으면 COMPLETED + 성공 기록")
  void finalize_marks_completed_on_full_success() {
    GenerationRequest request = request(QuizType.MULTIPLE); // quizCount=5
    stubSink(5);

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000)).updateStatus(eq(1L), eq(GenerationStatus.COMPLETED));
    verify(resultRecorder, timeout(2000))
        .recordSuccess(eq(1L), eq(QuizType.MULTIPLE), eq(5L), anyLong(), anyLong());
  }

  @Test
  @DisplayName("finalize: 일부만 생성되면 COMPLETED + 부분 성공 기록")
  void finalize_marks_partial_success() {
    GenerationRequest request = request(QuizType.MULTIPLE); // quizCount=5
    stubSink(3);

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000)).updateStatus(eq(1L), eq(GenerationStatus.COMPLETED));
    verify(resultRecorder, timeout(2000))
        .recordPartialSuccess(eq(1L), eq(QuizType.MULTIPLE), eq(3L), eq(5L), anyLong(), anyLong());
  }

  @Test
  @DisplayName("finalize: 스트림 예외 발생 시 FAILED 상태로 마감한다")
  void finalize_marks_failed_when_stream_throws() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    doThrow(new RuntimeException("boom")).when(aiServerAdapter).streamRequest(any());

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000)).markFailed(1L, ExceptionMessage.AI_GENERATION_FAILED);
    verify(resultRecorder, timeout(2000)).recordError(eq(1L), eq(QuizType.MULTIPLE), any());
  }

  @Test
  @DisplayName("finalize: 업로드 원본이 삭제됐으면 그 사유를 세트에 남긴다")
  void finalize_records_deleted_source_file() {
    doThrow(new CustomException(ExceptionMessage.UPLOADED_FILE_DELETED, "pdfUrl=x"))
        .when(aiServerAdapter)
        .streamRequest(any());

    service.triggerGeneration("user-1", request(QuizType.MULTIPLE));

    verify(quizCommandService, timeout(2000))
        .markFailed(1L, ExceptionMessage.UPLOADED_FILE_DELETED);
  }

  @Test
  @DisplayName("finalize: 서킷이 열려 호출하지 못했으면 AI 서버 장애를 사유로 남긴다")
  void finalize_records_ai_server_outage_when_circuit_open() {
    CircuitBreaker breaker = CircuitBreaker.ofDefaults("aiServer");
    breaker.transitionToOpenState();
    CallNotPermittedException open =
        CallNotPermittedException.createCallNotPermittedException(breaker);
    doThrow(new CustomException(ExceptionMessage.AI_SERVER_COMMUNICATION_ERROR, "open", open))
        .when(aiServerAdapter)
        .streamRequest(any());

    service.triggerGeneration("user-1", request(QuizType.MULTIPLE));

    verify(quizCommandService, timeout(2000))
        .markFailed(1L, ExceptionMessage.AI_SERVER_COMMUNICATION_ERROR);
  }

  @Test
  @DisplayName("멱등: 같은 sessionId 재-POST(중복 제약 위반)는 예외 없이 무시하고 새 생성을 시작하지 않는다")
  void duplicate_session_repost_is_idempotent_noop() {
    GenerationRequest request = request(QuizType.REAL_BLANK);
    when(quizCommandService.initProblemSet(
            any(), any(), any(), anyInt(), any(), any(), any(), any(), any()))
        .thenThrow(new org.springframework.dao.DataIntegrityViolationException("dup sessionId"));

    // 예외를 밖으로 던지지 않는다(컨트롤러는 기존과 동일 202 유지).
    assertThatCode(() -> service.triggerGeneration("user-1", request)).doesNotThrowAnyException();

    // 진행 중 생성을 재기동하지 않는다: AI 스트림·상태 변경이 일어나지 않는다.
    verify(aiServerAdapter, after(500).never()).streamRequest(any());
    verify(quizCommandService, never()).updateStatus(anyLong(), any());
  }

  @Test
  @DisplayName("진행 상황: 저장한 문항과 완료 상태를 폴링이 메모리에서 읽을 수 있다")
  void exposes_progress_without_db() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    stubSink(5);

    service.triggerGeneration("user-1", request);

    verify(resultRecorder, timeout(2000))
        .recordSuccess(eq(1L), eq(QuizType.MULTIPLE), eq(5L), anyLong(), anyLong());
    GenerationProgress progress = progressStore.find(request.sessionId()).orElseThrow();
    assertThat(progress.status()).isEqualTo(GenerationStatus.COMPLETED);
    assertThat(progress.problemsAfter(3)).extracting("number").containsExactly(4, 5);
    assertThat(progress.problems().get(0).selections())
        .extracting("content")
        .containsExactlyInAnyOrder("A", "B", "C", "D");
  }

  @Test
  @DisplayName("진행 상황: REAL_BLANK는 정답이 드러나는 선택지를 메모리에도 담지 않는다")
  void hides_real_blank_selections_in_progress() {
    GenerationRequest request = request(QuizType.REAL_BLANK);
    stubSink(5);

    service.triggerGeneration("user-1", request);

    verify(resultRecorder, timeout(2000))
        .recordSuccess(eq(1L), eq(QuizType.REAL_BLANK), eq(5L), anyLong(), anyLong());
    assertThat(progressStore.find(request.sessionId()).orElseThrow().problems())
        .hasSize(5)
        .allSatisfy(problem -> assertThat(problem.selections()).isEmpty());
  }

  @Test
  @DisplayName("진행 상황: 실패하면 사유가 메모리에도 반영된다")
  void exposes_failure_reason_without_db() {
    GenerationRequest request = request(QuizType.MULTIPLE);

    service.triggerGeneration("user-1", request);

    verify(resultRecorder, timeout(2000)).recordError(eq(1L), eq(QuizType.MULTIPLE), any());
    assertThat(progressStore.find(request.sessionId()).orElseThrow().errorMessage())
        .isEqualTo(ExceptionMessage.AI_GENERATION_FAILED.getMessage());
  }

  @Test
  @DisplayName("진행 상황: 마감 저장에 실패하면 메모리에서 비워 생성 중으로 남지 않는다")
  void discards_progress_when_finalize_fails() {
    GenerationRequest request = request(QuizType.MULTIPLE);
    doThrow(new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND))
        .when(quizCommandService)
        .markFailed(anyLong(), any());

    service.triggerGeneration("user-1", request);

    verify(quizCommandService, timeout(2000)).markFailed(anyLong(), any());
    org.awaitility.Awaitility.await()
        .untilAsserted(() -> assertThat(progressStore.find(request.sessionId())).isEmpty());
  }

  // ── helpers ────────────────────────────────────────────────

  /** streamRequest 호출 시 consumer에 deliverCount건의 문제를 순차 저장하도록 스텁한다(배치 인터리빙 Phase 1). */
  private void stubSink(int deliverCount) {
    when(quizCommandService.saveBatch(anyList(), eq(1L)))
        .thenAnswer(
            invocation -> {
              List<QuizGeneratedFromAI> quizzes = invocation.getArgument(0);
              return quizzes.stream().map(QuizGeneratedFromAI::getNumber).toList();
            });
    doAnswer(
            invocation -> {
              GenerationRequestToAI req = invocation.getArgument(0);
              for (int i = 0; i < deliverCount; i++) {
                req.consumer().saveProblem(multipleProblem());
              }
              return null;
            })
        .when(aiServerAdapter)
        .streamRequest(any());
  }

  private AIProblem multipleProblem() {
    return new AIProblem(
        "질문",
        "이해",
        List.of(
            new AISelection("A", null, true),
            new AISelection("B", null, false),
            new AISelection("C", null, false),
            new AISelection("D", null, false)),
        List.of(1),
        null);
  }

  private GenerationRequest request(QuizType quizType) {
    return new GenerationRequest(
        null,
        UUID.randomUUID().toString(),
        "https://example.com/file.pdf",
        "title",
        5,
        quizType,
        List.of(1, 2),
        Language.KO);
  }
}
