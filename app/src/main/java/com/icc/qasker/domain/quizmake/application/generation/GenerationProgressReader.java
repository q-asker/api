package com.icc.qasker.domain.quizmake.application.generation;

import com.icc.qasker.domain.quizmake.model.GenerationProgress;
import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedProblem;
import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedSelection;
import com.icc.qasker.domain.quizset.application.generation.support.QuizQueryService;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** DB 에 저장된 생성 진행 상황을 읽는다. */
@Component
@RequiredArgsConstructor
public class GenerationProgressReader {

  private final QuizQueryService quizQueryService;

  /** 상태와 문항을 한 트랜잭션(같은 스냅샷)에서 읽는다. 따로 읽으면 COMPLETED 를 받은 클라이언트가 폴링을 멈춘 뒤 마지막 문항이 빠질 수 있다. */
  @Transactional(readOnly = true)
  public GenerationProgress read(String sessionId, int after) {
    ProblemSet problemSet = quizQueryService.getProblemSetBySessionId(sessionId);
    List<GeneratedProblem> problems =
        quizQueryService.findProblemsAfter(problemSet.getId(), after).stream()
            .map(problem -> toGenerated(problem, problemSet.hidesSelections()))
            .toList();
    return new GenerationProgress(
        problemSet.getId(),
        problemSet.getGenerationStatus(),
        problemSet.getGenerationErrorCode(),
        problems);
  }

  private static GeneratedProblem toGenerated(Problem problem, boolean hideSelections) {
    List<GeneratedSelection> selections =
        hideSelections
            ? List.of()
            : problem.getSelections().stream()
                .map(s -> new GeneratedSelection(s.content(), s.correct()))
                .toList();
    return new GeneratedProblem(
        problem.getId().getNumber(),
        problem.getTitle(),
        selections,
        problem.getAppliedInstruction());
  }
}
