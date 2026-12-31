package com.icc.qasker.inbound.cookie;

import com.icc.qasker.config.properties.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** 리프레시 토큰을 주고받는 쿠키. 이름과 속성은 여기서만 정한다. */
@Component
@RequiredArgsConstructor
public class RefreshTokenCookie {

  private static final String NAME = "refresh_token";

  private final JwtProperties jwtProperties;

  public Optional<String> read(HttpServletRequest request) {
    if (request.getCookies() == null) {
      return Optional.empty();
    }
    return Arrays.stream(request.getCookies())
        .filter(cookie -> NAME.equals(cookie.getName()))
        .findFirst()
        .map(Cookie::getValue);
  }

  public void write(HttpServletResponse response, String refreshToken) {
    response.setHeader(
        HttpHeaders.SET_COOKIE,
        build(refreshToken, jwtProperties.getRefreshExpirationSecond()).toString());
  }

  public void clear(HttpServletResponse response) {
    response.addHeader(HttpHeaders.SET_COOKIE, build("", 0).toString());
  }

  private static ResponseCookie build(String value, long maxAgeSecond) {
    return ResponseCookie.from(NAME, value)
        .httpOnly(true)
        .secure(true)
        .sameSite("None")
        .path("/")
        .maxAge(maxAgeSecond)
        .build();
  }
}
