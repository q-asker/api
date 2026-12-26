package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshotView;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.EssayHistoryDetailResponse.ElementScoreDetail;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.EssayHistoryDetailResponse.EssayProblemWithGrade;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.EssayHistoryDetailResponse.EssaySelection;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.EssayHistoryDetailResponse.GradeResult;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.util.HashUtil;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** ESSAY 풀이 기록 상세를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetEssayHistoryDetailUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public EssayHistoryDetailResponse invoke(String userId, String historyId) {
    QuizHistory history = quizHistoryQueryService.getOwnedHistory(userId, historyId);
    Long problemSetId = history.getProblemSetId();
    ProblemSetSummary problemSet = quizHistoryQueryService.getProblemSet(problemSetId);
    List<ProblemDetail> problems = quizHistoryQueryService.findProblems(problemSetId);

    AnswerSnapshotView answers = AnswerSnapshotView.from(history.getAnswers());
    Map<Integer, EssayGradeLog> gradeLogMap =
        quizHistoryQueryService.findLatestGradeLogs(userId, problemSetId);

    List<EssayProblemWithGrade> essayProblems =
        problems.stream()
            .map(p -> toEssayProblemWithGrade(p, answers, gradeLogMap.get(p.number())))
            .toList();

    return new EssayHistoryDetailResponse(
        hashUtil.encode(history.getId()),
        hashUtil.encode(problemSetId),
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        history.getTotalTime(),
        history.getCreatedAt(),
        essayProblems);
  }

  private static EssayProblemWithGrade toEssayProblemWithGrade(
      ProblemDetail problem, AnswerSnapshotView answers, EssayGradeLog gradeLog) {
    List<EssaySelection> selections =
        IntStream.range(0, problem.selections().size())
            .mapToObj(i -> new EssaySelection(i + 1, problem.selections().get(i).content()))
            .toList();
    return new EssayProblemWithGrade(
        problem.number(),
        problem.title(),
        answers.textAnswer(problem.number()),
        answers.inReview(problem.number()),
        selections,
        toGradeResult(gradeLog));
  }

  private static GradeResult toGradeResult(EssayGradeLog gradeLog) {
    if (gradeLog == null) {
      return null;
    }
    List<ElementScoreDetail> elementScores =
        gradeLog.getElementScores().stream()
            .map(
                e ->
                    new ElementScoreDetail(
                        e.element(), e.maxPoints(), e.earnedPoints(), e.level(), e.feedback()))
            .toList();
    return new GradeResult(
        gradeLog.getTotalScore(),
        gradeLog.getMaxScore(),
        gradeLog.getOverallFeedback(),
        elementScores);
  }

  /** ESSAY 히스토리 상세 응답 DTO. 문제별 최신 채점 결과를 포함한다. */
  public record EssayHistoryDetailResponse(
      String historyId,
      String problemSetId,
      QuizType quizType,
      int totalCount,
      String totalTime,
      Instant takenAt,
      List<EssayProblemWithGrade> problems) {

    public record EssayProblemWithGrade(
        int number,
        String title,
        String textAnswer,
        boolean inReview,
        List<EssaySelection> selections,
        GradeResult gradeResult) {}

    public record EssaySelection(int id, String content) {}

    public record GradeResult(
        int totalScore,
        int maxScore,
        String overallFeedback,
        List<ElementScoreDetail> elementScores) {}

    public record ElementScoreDetail(
        String element, int maxPoints, int earnedPoints, String level, String feedback) {}
  }
}
