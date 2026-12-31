package com.icc.qasker.inbound.auth;

import com.icc.qasker.domain.auth.usecase.SocialLoginUseCase;
import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class PrincipalOAuth2UserService extends DefaultOAuth2UserService {

  private final SocialLoginUseCase socialLoginUseCase;

  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User oAuth2User = super.loadUser(userRequest);
    String registrationId = userRequest.getClientRegistration().getRegistrationId();
    SocialLoginUseCase.Output user =
        socialLoginUseCase.invoke(
            new SocialLoginUseCase.Input(registrationId, oAuth2User.getAttributes()));
    return new UserPrincipal(user.userId(), user.role(), oAuth2User.getAttributes());
  }
}
