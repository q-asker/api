package com.icc.qasker.domain.auth.application;

import com.icc.qasker.config.properties.JwtProperties;
import com.icc.qasker.domain.auth.component.AccessTokenHandler;
import com.icc.qasker.util.CookieUtil;
import com.icc.qasker.util.RefreshTokenUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenRotationService {

  private final JwtProperties jwtProperties;
  private final RefreshTokenUtil refreshTokenUtil;
  private final AccessTokenHandler accessTokenHandler;

  public void issueRefreshToken(String userId, HttpServletResponse response) {
    String newRtPlain = refreshTokenUtil.issue(userId);
    setRefreshToken(response, newRtPlain);
  }

  /** 리프레시 토큰을 회전해 새 쿠키를 심고 새 액세스 토큰을 돌려준다. */
  public String rotateTokens(String refreshToken, HttpServletResponse response) {
    var newRtCookie = refreshTokenUtil.validateAndRotate(refreshToken);
    String newAt = accessTokenHandler.validateAndGenerate(newRtCookie.userId());

    setRefreshToken(response, newRtCookie.newRtPlain());
    return newAt;
  }

  private void setRefreshToken(HttpServletResponse response, String newRtPlain) {
    response.setHeader(
        HttpHeaders.SET_COOKIE,
        CookieUtil.buildCookies(newRtPlain, jwtProperties.getRefreshExpirationSecond()).toString());
  }
}
