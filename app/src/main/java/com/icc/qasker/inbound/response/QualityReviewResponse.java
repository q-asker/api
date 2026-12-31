package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.model.QualityReviewResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "QualityReviewResult")
public record QualityReviewResponse(
    Long problemSetId, int reviewedCount, int belowThresholdCount, String status) {

  public static QualityReviewResponse from(QualityReviewResult result) {
    return new QualityReviewResponse(
        result.problemSetId(),
        result.reviewedCount(),
        result.belowThresholdCount(),
        result.status());
  }
}
