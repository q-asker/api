package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import com.icc.qasker.outbound.oauth.OAuth2UserInfo;
import com.icc.qasker.util.NicknameGenerateUtil;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SocialLoginService {

  private static final String DEFAULT_ROLE = "ROLE_USER";

  private final UserRepository userRepository;

  /** 소셜 계정의 사용자를 찾고, 처음 온 사용자면 가입시킨다. */
  public User login(String registrationId, Map<String, Object> attributes) {
    OAuth2UserInfo userInfo = OAuth2UserInfo.of(registrationId, attributes);
    String provider = userInfo.getProvider();
    String userId = provider + "_" + userInfo.getProviderId();
    return userRepository.findById(userId).orElseGet(() -> signUp(userId, provider));
  }

  private User signUp(String userId, String provider) {
    return userRepository.save(
        User.builder()
            .userId(userId)
            .role(DEFAULT_ROLE)
            .nickname(NicknameGenerateUtil.generate())
            .provider(provider)
            .build());
  }
}
