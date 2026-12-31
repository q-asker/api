package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessTokenService {

  private final JwtProvider jwtProvider;
  private final UserRepository userRepository;

  /** 액세스 토큰의 주인을 찾는다. 토큰이 유효하지 않거나 사용자가 없으면 비어 있다. */
  public Optional<User> findUser(String accessToken) {
    String userId = jwtProvider.verifyAndExtractUserId(accessToken);
    if (userId == null || userId.isBlank()) {
      return Optional.empty();
    }
    return userRepository.findById(userId);
  }

  /** 사용자의 액세스 토큰을 발급한다. 사용자가 없으면 비어 있다. */
  public Optional<String> issue(String userId) {
    return userRepository.findById(userId).map(jwtProvider::sign);
  }
}
