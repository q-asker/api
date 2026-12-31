package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedProblem;
import com.icc.qasker.domain.quizmake.usecase.GetGenerationProgressUseCase;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @param errorMessage 생성이 FAILED 로 끝났을 때 사용자에게 보여줄 사유. 그 외 상태는 null.
 * @param quiz 요청한 번호 뒤에 새로 생성된 문항. 없으면 빈 목록.
 */
public record GenerationProgressResponse(
    String problemSetId,
    GenerationStatus generationStatus,
    String errorMessage,
    List<GeneratedQuiz> quiz) {

  public static GenerationProgressResponse from(
      GetGenerationProgressUseCase.Output progress, HashUtil hashUtil) {
    return new GenerationProgressResponse(
        hashUtil.encode(progress.problemSetId()),
        progress.status(),
        progress.errorMessage(),
        progress.problems().stream().map(GeneratedQuiz::from).toList());
  }

  public record GeneratedQuiz(
      int number,
      String title,
      int userAnswer,
      boolean check,
      List<GeneratedSelection> selections,
      String appliedInstruction) {

    private static GeneratedQuiz from(GeneratedProblem problem) {
      List<GeneratedSelection> selections =
          IntStream.range(0, problem.selections().size())
              .mapToObj(
                  i ->
                      new GeneratedSelection(
                          i + 1,
                          problem.selections().get(i).content(),
                          problem.selections().get(i).correct()))
              .toList();
      return new GeneratedQuiz(
          problem.number(), problem.title(), 0, false, selections, problem.appliedInstruction());
    }
  }

  public record GeneratedSelection(int id, String content, boolean correct) {}
}
