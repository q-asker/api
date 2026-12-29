package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.quality.ExplanationReviewService;
import com.icc.qasker.domain.quizset.model.ExplanationReviewResult;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 여러 문제 세트의 해설 형식을 재검토한다. */
@Component
@RequiredArgsConstructor
public class RequestExplanationReviewUseCase {

  private final ExplanationReviewService explanationReviewService;

  public List<ExplanationReviewResult> invoke(List<Long> setIds) {
    return explanationReviewService.review(setIds);
  }
}
