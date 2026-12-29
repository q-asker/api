package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizhistory.usecase.CheckHistoryUseCase;
import com.icc.qasker.util.HashUtil;

public record HistoryCheckResponse(boolean exists, String historyId, String title) {

  public static HistoryCheckResponse from(CheckHistoryUseCase.Output output, HashUtil hashUtil) {
    return new HistoryCheckResponse(
        output.exists(),
        output.historyId() == null ? null : hashUtil.encode(output.historyId()),
        output.title());
  }
}
