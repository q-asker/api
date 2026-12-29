package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.component.AccessTokenHandler;
import com.icc.qasker.util.RefreshTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenRotationService {

  private final RefreshTokenUtil refreshTokenUtil;
  private final AccessTokenHandler accessTokenHandler;

  public String issueRefreshToken(String userId) {
    return refreshTokenUtil.issue(userId);
  }

  /** 리프레시 토큰을 회전하고 새 액세스 토큰을 발급한다. */
  public RotatedTokens rotateTokens(String refreshToken) {
    var rotated = refreshTokenUtil.validateAndRotate(refreshToken);
    String accessToken = accessTokenHandler.validateAndGenerate(rotated.userId());
    return new RotatedTokens(accessToken, rotated.newRtPlain());
  }

  public record RotatedTokens(String accessToken, String refreshToken) {}
}
