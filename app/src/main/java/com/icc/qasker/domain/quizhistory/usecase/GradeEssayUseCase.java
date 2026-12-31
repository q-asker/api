package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.ai.model.EssayGradingResult;
import com.icc.qasker.domain.ai.model.EssayGradingResult.ElementScore;
import com.icc.qasker.domain.quizhistory.application.EssayGradeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** ESSAY 문항을 채점한다. */
@Component
@RequiredArgsConstructor
public class GradeEssayUseCase {

  private final EssayGradeService essayGradeService;

  public Output invoke(Input input) {
    return Output.from(
        essayGradeService.grade(
            input.userId(),
            input.problemSetId(),
            input.problemNumber(),
            input.textAnswer(),
            input.attemptCount()));
  }

  public record Input(
      String userId, long problemSetId, int problemNumber, String textAnswer, int attemptCount) {}

  public record Output(
      List<ElementScore> elementScores, int totalScore, int maxScore, String overallFeedback) {

    private static Output from(EssayGradingResult result) {
      return new Output(
          result.elementScores(), result.totalScore(), result.maxScore(), result.overallFeedback());
    }
  }
}
