package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.auth.usecase.RefreshTokenUseCase;

public record RotateTokenResponse(String accessToken) {

  public static RotateTokenResponse from(RefreshTokenUseCase.Output output) {
    return new RotateTokenResponse(output.accessToken());
  }
}
