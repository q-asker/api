package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.SocialLoginService;
import com.icc.qasker.domain.auth.model.User;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 소셜 계정으로 로그인한다. 처음 온 사용자는 가입시킨다. */
@Component
@RequiredArgsConstructor
public class SocialLoginUseCase {

  private final SocialLoginService socialLoginService;

  public Output invoke(Input input) {
    User user = socialLoginService.login(input.registrationId(), input.attributes());
    return new Output(user.getUserId(), user.getRole());
  }

  /**
   * @param registrationId 소셜 로그인 제공자 이름(google, kakao)
   * @param attributes 제공자가 준 사용자 정보
   */
  public record Input(String registrationId, Map<String, Object> attributes) {}

  public record Output(String userId, String role) {}
}
