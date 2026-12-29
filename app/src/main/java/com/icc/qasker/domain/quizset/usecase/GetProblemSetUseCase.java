package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.domain.quizset.model.Selection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 문제 세트를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetProblemSetUseCase {

  private final ProblemSetService problemSetService;

  @Transactional(readOnly = true)
  public Output invoke(Input input) {
    ProblemSet problemSet = problemSetService.getProblemSet(input.problemSetId());
    List<Question> questions =
        problemSet.getProblems().stream()
            .map(problem -> toQuestion(problem, problemSet.hidesSelections()))
            .toList();

    return new Output(
        problemSet.getSessionId(),
        problemSet.getId(),
        problemSet.getTitle(),
        problemSet.getGenerationStatus(),
        problemSet.getQuizType(),
        problemSet.getTotalQuizCount(),
        problemSet.getOrigin(),
        questions);
  }

  // getExplanationContent()를 호출하지 않아 lazy 컬럼 초기화(N+1)를 유발하지 않는다 — Q6 lazy의 성립 조건.
  private static Question toQuestion(Problem problem, boolean hideSelections) {
    return new Question(
        problem.getId().getNumber(),
        problem.getTitle(),
        hideSelections ? List.of() : problem.getSelections(),
        problem.getAppliedInstruction());
  }

  public record Input(long problemSetId) {}

  public record Output(
      String sessionId,
      Long problemSetId,
      String title,
      GenerationStatus generationStatus,
      QuizType quizType,
      Integer totalCount,
      ProblemSetOrigin origin,
      List<Question> questions) {}

  public record Question(
      int number, String title, List<Selection> selections, String appliedInstruction) {}
}
