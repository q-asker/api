package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench.Measurement;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 현재 방식: 엔티티 로드(계측 ON이면 질문 JSON 지연) → 검증 → 미달분 더티 마킹(per-row UPDATE)을 K회 반복 측정한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class RunBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public Measurement invoke(long setId, int iterations) {
    return explanationReviewBench.run(setId, iterations);
  }
}
