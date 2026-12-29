package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.ProblemSetDetail;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.Question;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.stream.IntStream;

public record ProblemSetResponse(
    String sessionId,
    String problemSetId,
    String title,
    GenerationStatus generationStatus,
    QuizType quizType,
    Integer totalCount,
    ProblemSetOrigin origin,
    List<QuizForFe> quiz) {

  public static ProblemSetResponse from(ProblemSetDetail problemSet, HashUtil hashUtil) {
    return new ProblemSetResponse(
        problemSet.sessionId(),
        hashUtil.encode(problemSet.problemSetId()),
        problemSet.title(),
        problemSet.generationStatus(),
        problemSet.quizType(),
        problemSet.totalCount(),
        problemSet.origin(),
        problemSet.questions().stream().map(QuizForFe::from).toList());
  }

  public record QuizForFe(
      int number,
      String title,
      int userAnswer,
      boolean check,
      List<SelectionForFE> selections,
      String explanation,
      String appliedInstruction) {

    // 풀이 응답 경량화: 문항 해설·선지별 해설은 FE 미사용(실증)이므로 값을 비운다.
    private static QuizForFe from(Question question) {
      List<SelectionForFE> selections =
          IntStream.range(0, question.selections().size())
              .mapToObj(
                  i ->
                      new SelectionForFE(
                          i + 1,
                          question.selections().get(i).content(),
                          null,
                          question.selections().get(i).correct()))
              .toList();
      return new QuizForFe(
          question.number(),
          question.title(),
          0,
          false,
          selections,
          null,
          question.appliedInstruction());
    }
  }

  public record SelectionForFE(int id, String content, String explanation, boolean correct) {}
}
