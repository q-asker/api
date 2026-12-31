package com.icc.qasker.outbound.oauth;

import com.icc.qasker.domain.common.exception.ServerErrorException;
import java.util.Map;

public interface OAuth2UserInfo {

  static OAuth2UserInfo of(String registrationId, Map<String, Object> attributes) {
    return switch (registrationId) {
      case "google" -> new GoogleUserInfo(attributes);
      case "kakao" -> new KakaoUserInfo(attributes);
      default -> throw new ServerErrorException("Unsupported OAuth2 provider: " + registrationId);
    };
  }

  String getProviderId();

  String getProvider();
}
