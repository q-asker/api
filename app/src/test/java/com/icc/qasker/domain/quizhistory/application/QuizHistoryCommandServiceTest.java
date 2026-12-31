package com.icc.qasker.domain.quizhistory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshot;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.model.QuizHistory.QuizHistoryStatus;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import com.icc.qasker.domain.quizset.dto.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.ProblemSetSummary;
import com.icc.qasker.domain.quizset.dto.SelectionDetail;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class QuizHistoryCommandServiceTest {

  @Mock private QuizHistoryRepository quizHistoryRepository;
  @Mock private QuizFolderRepository quizFolderRepository;
  @Mock private ProblemSetReadService problemSetReadService;
  @Mock private QuizHistoryQueryService quizHistoryQueryService;

  @InjectMocks private QuizHistoryCommandService service;

  @Test
  @DisplayName("assignFolder: 소유 기록을 소유 폴더에 배정 (단일 소속 덮어쓰기)")
  void assignFolder_assigns() {
    QuizHistory history =
        QuizHistory.builder().id(1L).userId("u1").problemSetId(10L).folderId(2L).build();
    when(quizHistoryRepository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(history));
    when(quizFolderRepository.findByIdAndUserId(5L, "u1"))
        .thenReturn(Optional.of(QuizFolder.builder().id(5L).userId("u1").name("수학").build()));

    service.assignFolder("u1", 1L, 5L);

    assertThat(history.getFolderId()).isEqualTo(5L);
  }

  @Test
  @DisplayName("assignFolder: folderId=null이면 미분류로 해제")
  void assignFolder_null_clears() {
    QuizHistory history =
        QuizHistory.builder().id(1L).userId("u1").problemSetId(10L).folderId(2L).build();
    when(quizHistoryRepository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(history));

    service.assignFolder("u1", 1L, null);

    assertThat(history.getFolderId()).isNull();
  }

  @Test
  @DisplayName("assignFolder: 타인/미존재 기록은 QUIZ_HISTORY_NOT_FOUND")
  void assignFolder_historyNotFound() {
    when(quizHistoryRepository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.assignFolder("u1", 1L, 5L))
        .isInstanceOf(CustomException.class)
        .extracting(e -> ((CustomException) e).getMessage())
        .isEqualTo(ExceptionMessage.QUIZ_HISTORY_NOT_FOUND.getMessage());
  }

  @Test
  @DisplayName("assignFolder: 타인/미존재 폴더는 FOLDER_NOT_FOUND")
  void assignFolder_folderNotFound() {
    QuizHistory history = QuizHistory.builder().id(1L).userId("u1").problemSetId(10L).build();
    when(quizHistoryRepository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(history));
    when(quizFolderRepository.findByIdAndUserId(5L, "u1")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.assignFolder("u1", 1L, 5L))
        .isInstanceOf(CustomException.class)
        .extracting(e -> ((CustomException) e).getMessage())
        .isEqualTo(ExceptionMessage.FOLDER_NOT_FOUND.getMessage());
  }

  @Test
  @DisplayName("saveHistory: 같은 (user,set) 동시 저장 INSERT 충돌을 재조회로 흡수한다 (500 없이 기존 행 완료)")
  void saveHistory_absorbs_concurrent_insert_race() {
    QuizHistory existing =
        QuizHistory.builder().id(7L).userId("u1").problemSetId(10L).title("t").build();
    when(problemSetReadService.findProblemSetById(10L)).thenReturn(Optional.empty());
    // 최초 조회는 없음 → save가 유니크 충돌(다른 트랜잭션이 먼저 INSERT) → 재조회는 기존 행 반환
    when(quizHistoryRepository.findByUserIdAndProblemSetId("u1", 10L))
        .thenReturn(Optional.empty())
        .thenReturn(Optional.of(existing));
    when(quizHistoryRepository.save(any()))
        .thenThrow(new DataIntegrityViolationException("dup (user_id, problem_set_id)"))
        .thenReturn(existing);

    SaveHistoryCommand request = new SaveHistoryCommand(10L, "t", List.of(), 3, "00:01:00");

    // 충돌을 던지지 않고(=500 없음) 기존 행으로 흡수해 완료 처리한다.
    QuizHistory result = service.saveHistory("u1", request);

    assertThat(result.getId()).isEqualTo(7L);
    assertThat(existing.getStatus()).isEqualTo(QuizHistoryStatus.COMPLETED);
    assertThat(existing.getScore()).isEqualTo(3);
  }

  @Test
  @DisplayName("saveHistory: 기존 이력이 있으면 새로 만들지 않고 완료 처리한다")
  void saveHistory_updates_existing() {
    QuizHistory existing =
        QuizHistory.builder().id(7L).userId("u1").problemSetId(10L).title("t").build();
    when(problemSetReadService.findProblemSetById(10L)).thenReturn(Optional.empty());
    when(quizHistoryRepository.findByUserIdAndProblemSetId("u1", 10L))
        .thenReturn(Optional.of(existing));
    when(quizHistoryRepository.save(existing)).thenReturn(existing);

    QuizHistory result =
        service.saveHistory("u1", new SaveHistoryCommand(10L, "t", List.of(), 5, "00:02:00"));

    assertThat(result.getId()).isEqualTo(7L);
    assertThat(existing.getStatus()).isEqualTo(QuizHistoryStatus.COMPLETED);
    assertThat(existing.getScore()).isEqualTo(5);
  }

  /** 이미 있는 기록에 저장하고, 저장된 점수를 돌려준다. */
  private int savedScore(QuizType quizType, List<AnswerSnapshot> answers, int requestedScore) {
    QuizHistory existing =
        QuizHistory.builder().id(7L).userId("u1").problemSetId(10L).title("t").build();
    when(problemSetReadService.findProblemSetById(10L))
        .thenReturn(Optional.of(new ProblemSetSummary(10L, quizType, 2, "t", Instant.now())));
    when(quizHistoryRepository.findByUserIdAndProblemSetId("u1", 10L))
        .thenReturn(Optional.of(existing));

    service.saveHistory(
        "u1", new SaveHistoryCommand(10L, "t", answers, requestedScore, "00:02:00"));

    return existing.getScore();
  }

  @Test
  @DisplayName("saveHistory: 선택형은 요청의 점수 대신 맞힌 문항 수를 저장한다")
  void saveHistory_countsCorrectAnswers() {
    List<SelectionDetail> selections =
        List.of(new SelectionDetail("가", false), new SelectionDetail("나", true));
    when(problemSetReadService.findProblemsByProblemSetId(10L))
        .thenReturn(
            List.of(
                new ProblemDetail(1, "문항", selections, "해설"),
                new ProblemDetail(2, "문항", selections, "해설")));

    int score =
        savedScore(
            QuizType.MULTIPLE,
            List.of(new AnswerSnapshot(1, 2, false, null), new AnswerSnapshot(2, 1, false, null)),
            99);

    assertThat(score).isEqualTo(1);
  }

  @Test
  @DisplayName("saveHistory: 서술형은 문항별 최신 채점 점수를 더하고, 채점하지 않은 문항은 0점이다")
  void saveHistory_sumsEssayGrades() {
    when(quizHistoryQueryService.findLatestGradeLogs("u1", 10L))
        .thenReturn(
            Map.of(
                1, EssayGradeLog.builder().problemNumber(1).totalScore(8).build(),
                2, EssayGradeLog.builder().problemNumber(2).totalScore(5).build()));

    int score =
        savedScore(
            QuizType.ESSAY,
            List.of(
                new AnswerSnapshot(1, 0, false, "답"),
                new AnswerSnapshot(2, 0, false, "답"),
                new AnswerSnapshot(3, 0, false, "채점 안 함")),
            99);

    assertThat(score).isEqualTo(13);
  }
}
