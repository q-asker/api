package com.icc.qasker.domain.auth.application;

import com.icc.qasker.util.RefreshTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService {

  private final RefreshTokenUtil refreshTokenUtil;

  public void logout(String refreshToken) {
    refreshTokenUtil.revoke(refreshToken);
  }
}
