package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.EssayHistoryDetail;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase.GradedEssay;
import com.icc.qasker.util.HashUtil;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

/** ESSAY 히스토리 상세 응답 DTO. 문제별 최신 채점 결과를 포함한다. */
public record EssayHistoryDetailResponse(
    String historyId,
    String problemSetId,
    QuizType quizType,
    int totalCount,
    String totalTime,
    Instant takenAt,
    List<EssayProblemWithGrade> problems) {

  public static EssayHistoryDetailResponse from(EssayHistoryDetail history, HashUtil hashUtil) {
    return new EssayHistoryDetailResponse(
        hashUtil.encode(history.historyId()),
        hashUtil.encode(history.problemSetId()),
        history.quizType(),
        history.totalCount(),
        history.totalTime(),
        history.takenAt(),
        history.problems().stream().map(EssayProblemWithGrade::from).toList());
  }

  public record EssayProblemWithGrade(
      int number,
      String title,
      String textAnswer,
      boolean inReview,
      List<EssaySelection> selections,
      GradeResult gradeResult) {

    private static EssayProblemWithGrade from(GradedEssay essay) {
      List<EssaySelection> selections =
          IntStream.range(0, essay.selections().size())
              .mapToObj(i -> new EssaySelection(i + 1, essay.selections().get(i).content()))
              .toList();
      return new EssayProblemWithGrade(
          essay.number(),
          essay.title(),
          essay.textAnswer(),
          essay.inReview(),
          selections,
          GradeResult.from(essay.gradeLog()));
    }
  }

  public record EssaySelection(int id, String content) {}

  public record GradeResult(
      int totalScore,
      int maxScore,
      String overallFeedback,
      List<ElementScoreDetail> elementScores) {

    private static GradeResult from(EssayGradeLog gradeLog) {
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
  }

  public record ElementScoreDetail(
      String element, int maxPoints, int earnedPoints, String level, String feedback) {}
}
