package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench.Measurement;
import com.icc.qasker.domain.quizset.usecase.RunBenchUseCase;
import java.util.Map;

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
    Map<String, Long> dbDelta) {

  public static BenchRunResponse from(RunBenchUseCase.Output output) {
    Measurement m = output.measurement();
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
}
