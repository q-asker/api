package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.TokenRotationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 로그아웃한다. */
@Component
@RequiredArgsConstructor
public class LogoutUseCase {

  private final TokenRotationService tokenRotationService;

  public void invoke(Input input) {
    tokenRotationService.logout(input.refreshToken());
  }

  public record Input(String refreshToken) {}
}
