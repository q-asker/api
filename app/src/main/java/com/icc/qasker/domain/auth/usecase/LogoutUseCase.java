package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.LogoutService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 로그아웃한다. */
@Component
@RequiredArgsConstructor
public class LogoutUseCase {

  private final LogoutService logoutService;

  public void invoke(HttpServletRequest request, HttpServletResponse response) {
    logoutService.logout(request, response);
  }
}
