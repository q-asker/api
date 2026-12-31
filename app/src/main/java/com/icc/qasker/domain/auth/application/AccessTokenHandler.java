package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.exception.UserNotFoundException;
import com.icc.qasker.domain.auth.repository.UserRepository;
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
        .orElseThrow(() -> new UserNotFoundException());
  }
}
