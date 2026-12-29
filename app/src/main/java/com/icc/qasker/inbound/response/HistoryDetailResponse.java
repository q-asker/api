package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryDetailUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryDetailUseCase.AnsweredProblem;
import com.icc.qasker.util.HashUtil;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

public record HistoryDetailResponse(
    String historyId,
    String problemSetId,
    QuizType quizType,
    int totalCount,
    int score,
    String totalTime,
    Instant takenAt,
    List<ProblemWithAnswer> problems) {

  public static HistoryDetailResponse from(
      GetHistoryDetailUseCase.Output history, HashUtil hashUtil) {
    return new HistoryDetailResponse(
        hashUtil.encode(history.historyId()),
        hashUtil.encode(history.problemSetId()),
        history.quizType(),
        history.totalCount(),
        history.score(),
        history.totalTime(),
        history.takenAt(),
        history.problems().stream().map(ProblemWithAnswer::from).toList());
  }

  public record ProblemWithAnswer(
      int number,
      String title,
      int userAnswer,
      boolean correct,
      boolean inReview,
      List<Selection> selections,
      String textAnswer,
      String answer) {

    private static ProblemWithAnswer from(AnsweredProblem problem) {
      List<Selection> selections =
          IntStream.range(0, problem.selections().size())
              .mapToObj(
                  i ->
                      new Selection(
                          i + 1,
                          problem.selections().get(i).content(),
                          problem.selections().get(i).correct()))
              .toList();
      return new ProblemWithAnswer(
          problem.number(),
          problem.title(),
          problem.userAnswer(),
          problem.correct(),
          problem.inReview(),
          selections,
          problem.textAnswer(),
          problem.answer());
    }
  }

  public record Selection(int id, String content, boolean correct) {}
}
