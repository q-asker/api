package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshotView;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.domain.quizset.dto.readonly.SelectionDetail;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** ESSAY 풀이 기록 상세를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetEssayHistoryDetailUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;

  @Transactional(readOnly = true)
  public EssayHistoryDetail invoke(String userId, long historyId) {
    QuizHistory history = quizHistoryQueryService.getOwnedHistory(userId, historyId);
    Long problemSetId = history.getProblemSetId();
    ProblemSetSummary problemSet = quizHistoryQueryService.getProblemSet(problemSetId);
    List<ProblemDetail> problems = quizHistoryQueryService.findProblems(problemSetId);

    AnswerSnapshotView answers = AnswerSnapshotView.from(history.getAnswers());
    Map<Integer, EssayGradeLog> gradeLogMap =
        quizHistoryQueryService.findLatestGradeLogs(userId, problemSetId);

    List<GradedEssay> essayProblems =
        problems.stream().map(p -> toGradedEssay(p, answers, gradeLogMap.get(p.number()))).toList();

    return new EssayHistoryDetail(
        history.getId(),
        problemSetId,
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        history.getTotalTime(),
        history.getCreatedAt(),
        essayProblems);
  }

  private static GradedEssay toGradedEssay(
      ProblemDetail problem, AnswerSnapshotView answers, EssayGradeLog gradeLog) {
    return new GradedEssay(
        problem.number(),
        problem.title(),
        answers.textAnswer(problem.number()),
        answers.inReview(problem.number()),
        problem.selections(),
        gradeLog);
  }

  /** ESSAY 히스토리 상세. 문제별 최신 채점 결과를 포함한다. */
  public record EssayHistoryDetail(
      Long historyId,
      Long problemSetId,
      QuizType quizType,
      int totalCount,
      String totalTime,
      Instant takenAt,
      List<GradedEssay> problems) {}

  /**
   * @param gradeLog 최신 채점 기록. 채점한 적이 없으면 null.
   */
  public record GradedEssay(
      int number,
      String title,
      String textAnswer,
      boolean inReview,
      List<SelectionDetail> selections,
      EssayGradeLog gradeLog) {}
}
