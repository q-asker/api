package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.usecase.GetBenchModeUseCase;

public record BenchModeResponse(boolean enhanced) {

  public static BenchModeResponse from(GetBenchModeUseCase.Output output) {
    return new BenchModeResponse(output.enhanced());
  }
}
