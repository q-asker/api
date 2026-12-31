package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.TokenRotationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 로그인한 사용자의 리프레시 토큰을 발급한다. */
@Component
@RequiredArgsConstructor
public class IssueRefreshTokenUseCase {

  private final TokenRotationService tokenRotationService;

  public Output invoke(Input input) {
    return new Output(tokenRotationService.issueRefreshToken(input.userId()));
  }

  public record Input(String userId) {}

  public record Output(String refreshToken) {}
}
