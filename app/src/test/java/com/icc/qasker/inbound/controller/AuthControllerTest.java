package com.icc.qasker.inbound.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.icc.qasker.config.properties.JwtProperties;
import com.icc.qasker.config.properties.QAskerProperties;
import com.icc.qasker.domain.auth.application.AccessTokenHandler;
import com.icc.qasker.domain.auth.application.LogoutService;
import com.icc.qasker.domain.auth.application.TokenRotationService;
import com.icc.qasker.domain.auth.usecase.IssueRefreshTokenUseCase;
import com.icc.qasker.domain.auth.usecase.LogoutUseCase;
import com.icc.qasker.domain.auth.usecase.RefreshTokenUseCase;
import com.icc.qasker.domain.common.exception.UnauthorizedException;
import com.icc.qasker.inbound.auth.UserPrincipal;
import com.icc.qasker.inbound.cookie.RefreshTokenCookie;
import com.icc.qasker.inbound.handler.OAuth2LoginSuccessHandler;
import com.icc.qasker.util.RefreshTokenUtil;
import com.icc.qasker.util.RefreshTokenUtil.RotateResult;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** 로그인·토큰 회전·로그아웃이 내보내는 쿠키와 응답 본문을 고정한다. */
class AuthControllerTest {

  private static final long REFRESH_EXPIRATION_SECOND = 1_209_600;

  private RefreshTokenUtil refreshTokenUtil;
  private AccessTokenHandler accessTokenHandler;
  private OAuth2LoginSuccessHandler loginSuccessHandler;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    refreshTokenUtil = mock(RefreshTokenUtil.class);
    accessTokenHandler = mock(AccessTokenHandler.class);
    JwtProperties jwtProperties = mock(JwtProperties.class);
    when(jwtProperties.getRefreshExpirationSecond()).thenReturn(REFRESH_EXPIRATION_SECOND);
    QAskerProperties qAskerProperties = mock(QAskerProperties.class);
    when(qAskerProperties.getFrontendDeployUrl()).thenReturn("https://front.test");

    TokenRotationService tokenRotationService =
        new TokenRotationService(refreshTokenUtil, accessTokenHandler);
    RefreshTokenCookie refreshTokenCookie = new RefreshTokenCookie(jwtProperties);
    loginSuccessHandler =
        new OAuth2LoginSuccessHandler(
            new IssueRefreshTokenUseCase(tokenRotationService),
            refreshTokenCookie,
            qAskerProperties);
    mockMvc =
        MockMvcBuilders.standaloneSetup(
                new AuthController(
                    new RefreshTokenUseCase(tokenRotationService),
                    new LogoutUseCase(new LogoutService(refreshTokenUtil)),
                    refreshTokenCookie))
            .build();
  }

  @Test
  @DisplayName("재발급은 새 리프레시 토큰을 쿠키로만 내보내고 본문에는 액세스 토큰만 담는다")
  void refreshRotatesTokens() throws Exception {
    when(refreshTokenUtil.validateAndRotate("old-rt"))
        .thenReturn(new RotateResult("user-1", "new-rt"));
    when(accessTokenHandler.validateAndGenerate("user-1")).thenReturn("new-at");

    var response =
        mockMvc
            .perform(post("/auth/refresh").cookie(new Cookie("refresh_token", "old-rt")))
            .andExpect(status().isOk())
            .andExpect(content().string("{\"accessToken\":\"new-at\"}"))
            .andReturn()
            .getResponse();

    assertRefreshCookie(response, "new-rt", REFRESH_EXPIRATION_SECOND);
  }

  @Test
  @DisplayName("쿠키 없이 재발급을 요청하면 인증 오류이고 토큰을 회전하지 않는다")
  void refreshWithoutCookie() {
    assertThat(catchThrowable(() -> mockMvc.perform(post("/auth/refresh"))))
        .hasRootCauseInstanceOf(UnauthorizedException.class);
    verify(refreshTokenUtil, never()).validateAndRotate(any());
  }

  @Test
  @DisplayName("로그아웃은 토큰을 폐기하고 쿠키를 지운다")
  void logoutRevokesToken() throws Exception {
    var response =
        mockMvc
            .perform(post("/auth/logout").cookie(new Cookie("refresh_token", "old-rt")))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse();

    verify(refreshTokenUtil).revoke("old-rt");
    assertRefreshCookie(response, "", 0);
  }

  @Test
  @DisplayName("쿠키 없이 로그아웃해도 성공하고 쿠키를 지운다")
  void logoutWithoutCookie() throws Exception {
    var response =
        mockMvc.perform(post("/auth/logout")).andExpect(status().isOk()).andReturn().getResponse();

    verify(refreshTokenUtil, never()).revoke(any());
    assertRefreshCookie(response, "", 0);
  }

  @Test
  @DisplayName("소셜 로그인에 성공하면 리프레시 토큰 쿠키를 심고 프론트로 돌려보낸다")
  void loginIssuesRefreshCookie() throws Exception {
    UserPrincipal principal = new UserPrincipal("user-1", "ROLE_USER", Map.of());
    Authentication authentication = mock(Authentication.class);
    when(authentication.getPrincipal()).thenReturn(principal);
    when(refreshTokenUtil.issue("user-1")).thenReturn("new-rt");
    MockHttpServletResponse response = new MockHttpServletResponse();

    loginSuccessHandler.onAuthenticationSuccess(
        new MockHttpServletRequest(), response, authentication);

    assertRefreshCookie(response, "new-rt", REFRESH_EXPIRATION_SECOND);
    assertThat(response.getRedirectedUrl()).isEqualTo("https://front.test/login/redirect");
  }

  private static void assertRefreshCookie(
      MockHttpServletResponse response, String value, long maxAge) {
    assertThat(response.getHeaders(HttpHeaders.SET_COOKIE))
        .singleElement()
        .satisfies(
            cookie ->
                assertThat(cookie.split("; "))
                    .contains(
                        "refresh_token=" + value,
                        "Max-Age=" + maxAge,
                        "Path=/",
                        "Secure",
                        "HttpOnly",
                        "SameSite=None"));
  }
}
