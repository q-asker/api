package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizset.usecase.RequestExplanationReviewUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestQualityReviewBulkUseCase;
import java.util.List;

/** 재검토할 문제 세트 목록. */
public record ReviewProblemSetsRequest(List<Long> setIds) {

  public ReviewProblemSetsRequest {
    if (setIds == null) {
      setIds = List.of();
    }
  }

  public RequestQualityReviewBulkUseCase.Input toQualityReviewInput() {
    return new RequestQualityReviewBulkUseCase.Input(setIds);
  }

  public RequestExplanationReviewUseCase.Input toExplanationReviewInput() {
    return new RequestExplanationReviewUseCase.Input(setIds);
  }
}
