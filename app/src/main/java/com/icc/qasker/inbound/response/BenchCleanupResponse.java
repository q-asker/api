package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.usecase.CleanupBenchUseCase;

public record BenchCleanupResponse(int deleted) {

  public static BenchCleanupResponse from(CleanupBenchUseCase.Output output) {
    return new BenchCleanupResponse(output.deleted());
  }
}
