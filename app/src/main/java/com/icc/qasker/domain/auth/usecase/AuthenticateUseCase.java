package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.AccessTokenService;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 액세스 토큰의 주인이 누구인지 확인한다. */
@Component
@RequiredArgsConstructor
public class AuthenticateUseCase {

  private static final String DEFAULT_ROLE = "ROLE_USER";

  private final AccessTokenService accessTokenService;

  public Output invoke(Input input) {
    return new Output(
        accessTokenService
            .findUser(input.accessToken())
            .map(
                user ->
                    new AuthenticatedUser(
                        user.getUserId(), Objects.toString(user.getRole(), DEFAULT_ROLE))));
  }

  public record Input(String accessToken) {}

  /** 토큰이 유효하지 않거나 사용자가 없으면 user 는 비어 있다. */
  public record Output(Optional<AuthenticatedUser> user) {}

  public record AuthenticatedUser(String userId, String role) {}
}
