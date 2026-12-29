package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizhistory.usecase.InitHistoryUseCase;
import com.icc.qasker.util.HashUtil;
import jakarta.validation.constraints.NotBlank;

public record InitHistoryRequest(
    @NotBlank(message = "problemSetId가 비어있습니다.") String problemSetId,
    @NotBlank(message = "title이 비어있습니다.") String title) {

  public InitHistoryUseCase.Input toInput(String userId, HashUtil hashUtil) {
    return new InitHistoryUseCase.Input(userId, hashUtil.decode(problemSetId), title);
  }
}
