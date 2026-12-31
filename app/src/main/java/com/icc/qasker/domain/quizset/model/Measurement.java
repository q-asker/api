package com.icc.qasker.domain.quizset.model;

import java.util.Map;

/**
 * 반복 측정 결과. CPU·힙·DB 카운터는 배치 전후 차이다.
 *
 * @param dbDelta performance_schema.global_status 카운터별 델타
 */
public record Measurement(
    int iterations,
    int reviewedPerCall,
    long totalReviews,
    long wallMicros,
    long appCpuMicros,
    long heapBeforeBytes,
    long heapAfterBytes,
    Map<String, Long> dbDelta) {}
