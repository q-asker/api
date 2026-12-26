package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 세트에 큰 질문 JSON + 정형 해설(형식 통과 → 마킹 없음, 읽기 격리)을 가진 품질 로그 N행을 시드한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class SeedBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public BenchSeedResponse invoke(long setId, int n, int questionChars, int explanationChars) {
    explanationReviewBench.seed(setId, n, questionChars, explanationChars);
    return new BenchSeedResponse(n, setId);
  }

  public record BenchSeedResponse(int seeded, long setId) {}
}
