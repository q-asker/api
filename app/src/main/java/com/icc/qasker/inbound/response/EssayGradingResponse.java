package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizhistory.usecase.GradeEssayUseCase;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "EssayGradingResult")
public record EssayGradingResponse(
    List<ElementScore> elementScores, int totalScore, int maxScore, String overallFeedback) {

  public static EssayGradingResponse from(GradeEssayUseCase.Output result) {
    return new EssayGradingResponse(
        result.elementScores().stream()
            .map(
                e ->
                    new ElementScore(
                        e.element(), e.maxPoints(), e.earnedPoints(), e.level(), e.feedback()))
            .toList(),
        result.totalScore(),
        result.maxScore(),
        result.overallFeedback());
  }

  public record ElementScore(
      String element, int maxPoints, int earnedPoints, String level, String feedback) {}
}
