package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench.Measurement;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 대안: 프로젝션(해설 컬럼만 SELECT — 인핸스먼트 불필요) → 검증 → 미달분 단일 CASE UPDATE(벌크·한 쿼리)를 K회 반복 측정한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class RunProjectionBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public BenchProjectionRunResponse invoke(long setId, int iterations) {
    Measurement m = explanationReviewBench.runProjection(setId, iterations);
    return new BenchProjectionRunResponse(
        m.iterations(),
        m.reviewedPerCall(),
        m.totalReviews(),
        m.wallMicros(),
        m.appCpuMicros(),
        m.heapBeforeBytes(),
        m.heapAfterBytes(),
        m.heapAfterBytes() - m.heapBeforeBytes(),
        m.dbDelta());
  }

  /**
   * @param dbDelta DB(글로벌 상태) 카운터별 배치 전후 차이. 글로벌 카운터라 타 커넥션 활동이 섞일 수 있다(측정 시 앱만 부하).
   */
  public record BenchProjectionRunResponse(
      int iterations,
      int reviewedPerCall,
      long totalReviews,
      long wallMicros,
      long appCpuMicros,
      long heapBeforeBytes,
      long heapAfterBytes,
      long heapDeltaBytes,
      Map<String, Long> dbDelta) {}
}
