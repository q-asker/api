package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.model.ExplanationReviewResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ExplanationReviewResult")
public record ExplanationReviewResponse(Long problemSetId, int reviewedCount, int violationCount) {

  public static ExplanationReviewResponse from(ExplanationReviewResult result) {
    return new ExplanationReviewResponse(
        result.problemSetId(), result.reviewedCount(), result.violationCount());
  }
}
