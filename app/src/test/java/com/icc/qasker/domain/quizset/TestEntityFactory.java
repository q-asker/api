package com.icc.qasker.domain.quizset;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemId;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.Selection;
import java.util.List;

/** 테스트 전용 엔티티 생성 헬퍼. */
public final class TestEntityFactory {

  private TestEntityFactory() {}

  public static Problem problem(
      long problemSetId,
      int number,
      String title,
      List<Selection> selections,
      String explanation,
      String appliedInstruction,
      List<Integer> referencedPages) {
    Problem problem =
        Problem.builder()
            .id(ProblemId.builder().problemSetId(problemSetId).number(number).build())
            .title(title)
            .build();
    problem.bindQuizData(selections, referencedPages);
    problem.updateExplanation(explanation);
    problem.updateAppliedInstruction(appliedInstruction);
    return problem;
  }

  public static ProblemSet problemSet(
      long id,
      String sessionId,
      String title,
      GenerationStatus status,
      QuizType quizType,
      int totalQuizCount,
      String userId,
      List<Problem> problems) {
    return ProblemSet.builder()
        .id(id)
        .sessionId(sessionId)
        .title(title)
        .generationStatus(status)
        .quizType(quizType)
        .totalQuizCount(totalQuizCount)
        .userId(userId)
        .fileUrl("file-url")
        .problems(problems)
        .build();
  }
}
