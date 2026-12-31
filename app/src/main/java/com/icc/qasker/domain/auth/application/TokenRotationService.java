package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.exception.UserNotFoundException;
import com.icc.qasker.util.RefreshTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenRotationService {

  private final RefreshTokenUtil refreshTokenUtil;
  private final AccessTokenService accessTokenService;

  public String issueRefreshToken(String userId) {
    return refreshTokenUtil.issue(userId);
  }

  /** 리프레시 토큰을 회전하고 새 액세스 토큰을 발급한다. */
  public RotatedTokens rotateTokens(String refreshToken) {
    var rotated = refreshTokenUtil.validateAndRotate(refreshToken);
    String accessToken =
        accessTokenService.issue(rotated.userId()).orElseThrow(() -> new UserNotFoundException());
    return new RotatedTokens(accessToken, rotated.newRtPlain());
  }

  public void logout(String refreshToken) {
    refreshTokenUtil.revoke(refreshToken);
  }

  public record RotatedTokens(String accessToken, String refreshToken) {}
}
