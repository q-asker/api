package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.auth.usecase.ChangeNickNameUseCase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NicknameChangeRequest(@NotBlank @Size(max = 20) String nickname) {

  public ChangeNickNameUseCase.Input toInput(String userId) {
    return new ChangeNickNameUseCase.Input(userId, nickname);
  }
}
