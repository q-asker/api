package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.quality.QualityReviewService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 여러 문제 세트의 품질 재검토를 비동기로 요청한다. */
@Component
@RequiredArgsConstructor
public class RequestQualityReviewBulkUseCase {

  private final QualityReviewService qualityReviewService;

  public void invoke(Input input) {
    qualityReviewService.submitReviewBulk(input.setIds());
  }

  public record Input(List<Long> setIds) {}
}
