package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 시드 데이터를 삭제해 원복한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class CleanupBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public Output invoke(Input input) {
    return new Output(explanationReviewBench.cleanup(input.setId()));
  }

  public record Input(long setId) {}

  public record Output(int deleted) {}
}
