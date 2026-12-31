package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.quality.QualityReviewService;
import com.icc.qasker.domain.quizset.model.QualityReviewResult;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트의 최근 품질 재검토 결과를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetQualityReviewResultUseCase {

  private final QualityReviewService qualityReviewService;

  public Output invoke(Input input) {
    return new Output(qualityReviewService.latestResult(input.setId()));
  }

  public record Input(Long setId) {}

  /** 재검토한 적이 없으면 result 는 비어 있다. */
  public record Output(Optional<QualityReviewResult> result) {}
}
