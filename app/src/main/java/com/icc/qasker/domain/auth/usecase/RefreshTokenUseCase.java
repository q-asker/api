package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.TokenRotationService;
import com.icc.qasker.domain.auth.application.TokenRotationService.RotatedTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 리프레시 토큰을 회전하고 새 액세스 토큰을 발급한다. */
@Component
@RequiredArgsConstructor
public class RefreshTokenUseCase {

  private final TokenRotationService tokenRotationService;

  public Output invoke(Input input) {
    return Output.from(tokenRotationService.rotateTokens(input.refreshToken()));
  }

  public record Input(String refreshToken) {}

  public record Output(String accessToken, String refreshToken) {

    private static Output from(RotatedTokens tokens) {
      return new Output(tokens.accessToken(), tokens.refreshToken());
    }
  }
}
