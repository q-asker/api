package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.JwtProvider;
import com.icc.qasker.domain.auth.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬/부하 전용 JWT 발급 유스케이스. {@code local} 프로파일에서만 빈으로 등록된다. */
@Component
@Profile("local")
@RequiredArgsConstructor
public class IssueLocalTokenUseCase {

  private final UserRepository userRepository;
  private final JwtProvider jwtProvider;

  /** 기존 User의 액세스 토큰을 발급한다. */
  public Output invoke(Input input) {
    return new Output(userRepository.findById(input.userId()).map(jwtProvider::sign));
  }

  public record Input(String userId) {}

  /** 사용자가 없으면 accessToken 은 비어 있다. */
  public record Output(Optional<String> accessToken) {}
}
