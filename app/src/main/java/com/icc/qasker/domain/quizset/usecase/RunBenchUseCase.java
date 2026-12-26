package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench.Measurement;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 현재 방식: 엔티티 로드(계측 ON이면 질문 JSON 지연) → 검증 → 미달분 더티 마킹(per-row UPDATE)을 K회 반복 측정한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class RunBenchUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public BenchRunResponse invoke(long setId, int iterations) {
    Measurement m = explanationReviewBench.run(setId, iterations);
    return new BenchRunResponse(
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
  public record BenchRunResponse(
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
