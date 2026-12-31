package com.icc.qasker.inbound.handler;

import com.icc.qasker.config.properties.QAskerProperties;
import com.icc.qasker.domain.auth.usecase.IssueRefreshTokenUseCase;
import com.icc.qasker.inbound.auth.UserPrincipal;
import com.icc.qasker.inbound.cookie.RefreshTokenCookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

  private final IssueRefreshTokenUseCase issueRefreshTokenUseCase;
  private final RefreshTokenCookie refreshTokenCookie;
  private final QAskerProperties qAskerProperties;

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication)
      throws IOException {

    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    String refreshToken =
        issueRefreshTokenUseCase
            .invoke(new IssueRefreshTokenUseCase.Input(principal.getUserId()))
            .refreshToken();
    refreshTokenCookie.write(response, refreshToken);
    response.sendRedirect(qAskerProperties.getFrontendDeployUrl() + "/login/redirect");
  }
}
