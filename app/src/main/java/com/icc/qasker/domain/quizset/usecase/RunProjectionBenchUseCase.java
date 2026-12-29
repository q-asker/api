package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench.Measurement;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 대안: 프로젝션(해설 컬럼만 SELECT — 인핸스먼트 불필요) → 검증 → 미달분 단일 CASE UPDATE(벌크·한 쿼리)를 K회 반복 측정한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class RunProjectionBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public Output invoke(Input input) {
    return new Output(explanationReviewBench.runProjection(input.setId(), input.iterations()));
  }

  public record Input(long setId, int iterations) {}

  public record Output(Measurement measurement) {}
}
