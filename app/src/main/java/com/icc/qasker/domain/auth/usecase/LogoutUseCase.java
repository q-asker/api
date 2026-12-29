package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.LogoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 로그아웃한다. */
@Component
@RequiredArgsConstructor
public class LogoutUseCase {

  private final LogoutService logoutService;

  public void invoke(Input input) {
    logoutService.logout(input.refreshToken());
  }

  public record Input(String refreshToken) {}
}
