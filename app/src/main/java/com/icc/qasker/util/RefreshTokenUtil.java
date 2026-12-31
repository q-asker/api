package com.icc.qasker.util;

import com.icc.qasker.config.properties.JwtProperties;
import com.icc.qasker.domain.auth.exception.LoginRequiredException;
import com.icc.qasker.domain.auth.exception.TokenGenerationFailedException;
import com.icc.qasker.domain.auth.model.RefreshToken;
import com.icc.qasker.domain.auth.repository.RefreshTokenRepository;
import com.icc.qasker.domain.common.exception.UnauthorizedException;
import jakarta.transaction.Transactional;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RefreshTokenUtil {

  private final RefreshTokenRepository refreshTokenRepository;
  private final JwtProperties jwtProperties;

  public String issue(String userId) {
    try {
      String rtPlain = TokenCrypto.randomUrlSafe(64);
      String rtHash = TokenCrypto.sha256Hex(rtPlain);
      refreshTokenRepository.save(new RefreshToken(userId, rtHash, nextExpiry()));
      return rtPlain;
    } catch (Exception e) {
      throw new TokenGenerationFailedException(e);
    }
  }

  @Transactional
  public RotateResult validateAndRotate(String oldRtPlain) {
    String oldRtHash = TokenCrypto.sha256Hex(oldRtPlain);

    RefreshToken refreshToken =
        refreshTokenRepository
            .findByRtHash(oldRtHash)
            .orElseThrow(() -> new LoginRequiredException());

    if (refreshToken.isExpired(Instant.now())) {
      throw new UnauthorizedException();
    }

    String newRtPlain = TokenCrypto.randomUrlSafe(64);
    String newRtHash = TokenCrypto.sha256Hex(newRtPlain);
    refreshToken.rotate(newRtHash, nextExpiry());
    refreshTokenRepository.save(refreshToken);

    return new RotateResult(refreshToken.getUserId(), newRtPlain);
  }

  @Transactional
  public void revoke(String presentedRtPlain) {
    String rtHash = TokenCrypto.sha256Hex(presentedRtPlain);
    refreshTokenRepository.findByRtHash(rtHash).ifPresent(refreshTokenRepository::delete);
  }

  private Instant nextExpiry() {
    return Instant.now().plusSeconds(jwtProperties.getRefreshExpirationSecond());
  }

  public record RotateResult(String userId, String newRtPlain) {}
}
