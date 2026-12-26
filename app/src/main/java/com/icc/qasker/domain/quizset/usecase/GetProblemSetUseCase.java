package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 문제 세트를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetProblemSetUseCase {

  private final ProblemSetService problemSetService;
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public ProblemSetResponse invoke(String problemSetId) {
    ProblemSet problemSet = problemSetService.getProblemSetByEncodedId(problemSetId);
    List<QuizForFe> quizzes =
        problemSet.getProblems().stream()
            .map(problem -> toQuiz(problem, problemSet.hidesSelections()))
            .toList();

    return new ProblemSetResponse(
        problemSet.getSessionId(),
        hashUtil.encode(problemSet.getId()),
        problemSet.getTitle(),
        problemSet.getGenerationStatus(),
        problemSet.getQuizType(),
        problemSet.getTotalQuizCount(),
        problemSet.getOrigin(),
        quizzes);
  }

  // 풀이 응답 경량화: 문항 해설·선지별 해설은 FE 미사용(실증)이므로 값을 비운다.
  // getExplanationContent()를 호출하지 않아 lazy 컬럼 초기화(N+1)를 유발하지 않는다 — Q6 lazy의 성립 조건.
  private static QuizForFe toQuiz(Problem problem, boolean hideSelections) {
    List<SelectionForFE> selections =
        hideSelections
            ? List.of()
            : IntStream.range(0, problem.getSelections().size())
                .mapToObj(
                    i ->
                        new SelectionForFE(
                            i + 1,
                            problem.getSelections().get(i).content(),
                            null,
                            problem.getSelections().get(i).correct()))
                .toList();

    return new QuizForFe(
        problem.getId().getNumber(),
        problem.getTitle(),
        0,
        false,
        selections,
        null,
        problem.getAppliedInstruction());
  }

  public record ProblemSetResponse(
      String sessionId,
      String problemSetId,
      String title,
      GenerationStatus generationStatus,
      QuizType quizType,
      Integer totalCount,
      ProblemSetOrigin origin,
      List<QuizForFe> quiz) {}

  public record QuizForFe(
      int number,
      String title,
      int userAnswer,
      boolean check,
      List<SelectionForFE> selections,
      String explanation,
      String appliedInstruction) {}

  public record SelectionForFE(int id, String content, String explanation, boolean correct) {}
}
