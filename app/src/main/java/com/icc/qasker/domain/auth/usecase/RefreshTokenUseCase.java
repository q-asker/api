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

  public RotatedTokens invoke(String refreshToken) {
    return tokenRotationService.rotateTokens(refreshToken);
  }
}
