package com.icc.qasker.domain.auth.component;

import com.icc.qasker.domain.auth.repository.UserRepository;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccessTokenHandler {

  private final JwtProvider jwtProvider;
  private final UserRepository userRepository;

  public String validateAndGenerate(String userId) {
    return userRepository
        .findById(userId)
        .map(jwtProvider::sign)
        .orElseThrow(() -> new CustomException(ExceptionMessage.USER_NOT_FOUND));
  }
}
