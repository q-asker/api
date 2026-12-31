package com.icc.qasker.domain.quizmake.model;

import com.icc.qasker.domain.quizset.model.GenerationFailure;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import java.util.List;
import java.util.stream.Stream;

/**
 * 한 생성 세션의 진행 상황. 불변이라 상태와 문항이 항상 같은 시점의 값이다.
 *
 * @param errorCode FAILED 로 끝난 사유. 그 외 상태는 null.
 */
public record GenerationProgress(
    Long problemSetId,
    GenerationStatus status,
    GenerationFailure errorCode,
    List<GeneratedProblem> problems) {

  public static GenerationProgress started(Long problemSetId) {
    return new GenerationProgress(problemSetId, GenerationStatus.GENERATING, null, List.of());
  }

  public GenerationProgress withProblem(GeneratedProblem problem) {
    return new GenerationProgress(
        problemSetId,
        status,
        errorCode,
        Stream.concat(problems.stream(), Stream.of(problem)).toList());
  }

  public GenerationProgress completed() {
    return new GenerationProgress(problemSetId, GenerationStatus.COMPLETED, null, problems);
  }

  public GenerationProgress failed(GenerationFailure reason) {
    return new GenerationProgress(problemSetId, GenerationStatus.FAILED, reason, problems);
  }

  public List<GeneratedProblem> problemsAfter(int number) {
    return problems.stream().filter(problem -> problem.number() > number).toList();
  }

  /** 생성이 실패했을 때 사용자에게 보여줄 사유. 실패가 아니면 null. */
  public String errorMessage() {
    if (status != GenerationStatus.FAILED) {
      return null;
    }
    return (errorCode == null ? GenerationFailure.AI_GENERATION_FAILED : errorCode).getMessage();
  }

  public record GeneratedProblem(
      int number, String title, List<GeneratedSelection> selections, String appliedInstruction) {}

  public record GeneratedSelection(String content, boolean correct) {}
}
