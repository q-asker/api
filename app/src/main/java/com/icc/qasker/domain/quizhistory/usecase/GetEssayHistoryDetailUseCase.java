package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.ai.model.EssayGradingResult.ElementScore;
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
  public Output invoke(Input input) {
    QuizHistory history =
        quizHistoryQueryService.getOwnedHistory(input.userId(), input.historyId());
    Long problemSetId = history.getProblemSetId();
    ProblemSetSummary problemSet = quizHistoryQueryService.getProblemSet(problemSetId);
    List<ProblemDetail> problems = quizHistoryQueryService.findProblems(problemSetId);

    AnswerSnapshotView answers = AnswerSnapshotView.from(history.getAnswers());
    Map<Integer, EssayGradeLog> gradeLogMap =
        quizHistoryQueryService.findLatestGradeLogs(input.userId(), problemSetId);

    List<GradedEssay> essayProblems =
        problems.stream().map(p -> toGradedEssay(p, answers, gradeLogMap.get(p.number()))).toList();

    return new Output(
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
        EssayGrade.from(gradeLog));
  }

  public record Input(String userId, long historyId) {}

  /** ESSAY 히스토리 상세. 문제별 최신 채점 결과를 포함한다. */
  public record Output(
      Long historyId,
      Long problemSetId,
      QuizType quizType,
      int totalCount,
      String totalTime,
      Instant takenAt,
      List<GradedEssay> problems) {}

  /**
   * @param grade 최신 채점 결과. 채점한 적이 없으면 null.
   */
  public record GradedEssay(
      int number,
      String title,
      String textAnswer,
      boolean inReview,
      List<SelectionDetail> selections,
      EssayGrade grade) {}

  public record EssayGrade(
      int totalScore, int maxScore, String overallFeedback, List<ElementScore> elementScores) {

    private static EssayGrade from(EssayGradeLog gradeLog) {
      if (gradeLog == null) {
        return null;
      }
      return new EssayGrade(
          gradeLog.getTotalScore(),
          gradeLog.getMaxScore(),
          gradeLog.getOverallFeedback(),
          gradeLog.getElementScores());
    }
  }
}
