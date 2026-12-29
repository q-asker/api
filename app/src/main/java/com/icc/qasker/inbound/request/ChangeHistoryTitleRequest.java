package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizhistory.usecase.UpdateHistoryTitleUseCase;
import com.icc.qasker.util.HashUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeHistoryTitleRequest(
    @NotBlank(message = "제목은 필수입니다.") @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
        String title) {

  public UpdateHistoryTitleUseCase.Input toInput(
      String userId, String historyId, HashUtil hashUtil) {
    return new UpdateHistoryTitleUseCase.Input(userId, hashUtil.decode(historyId), title);
  }
}
