package com.icc.qasker.domain.auth.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.auth.application.SocialLoginService;
import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import com.icc.qasker.domain.common.exception.ServerErrorException;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

class SocialLoginUseCaseTest {

  private static final Map<String, Object> ATTRIBUTES = Map.of("sub", "123", "id", 123L);

  private UserRepository userRepository;
  private SocialLoginUseCase useCase;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    useCase = new SocialLoginUseCase(new SocialLoginService(userRepository));
  }

  @ParameterizedTest
  @CsvSource({"google, google_123", "kakao, kakao_123"})
  @DisplayName("처음 온 사용자는 일반 권한으로 가입시킨다")
  void signsUpNewUser(String registrationId, String userId) {
    when(userRepository.findById(userId)).thenReturn(Optional.empty());
    when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    var output = useCase.invoke(new SocialLoginUseCase.Input(registrationId, ATTRIBUTES));

    ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(saved.capture());
    assertThat(saved.getValue().getUserId()).isEqualTo(userId);
    assertThat(saved.getValue().getProvider()).isEqualTo(registrationId);
    assertThat(saved.getValue().getNickname()).isNotBlank();
    assertThat(output).isEqualTo(new SocialLoginUseCase.Output(userId, "ROLE_USER"));
  }

  @ParameterizedTest
  @CsvSource({"google, google_123", "kakao, kakao_123"})
  @DisplayName("이미 있는 사용자는 저장하지 않고 가진 권한을 그대로 돌려준다")
  void keepsExistingUser(String registrationId, String userId) {
    when(userRepository.findById(userId))
        .thenReturn(Optional.of(User.builder().userId(userId).role("ROLE_ADMIN").build()));

    var output = useCase.invoke(new SocialLoginUseCase.Input(registrationId, ATTRIBUTES));

    verify(userRepository, never()).save(any());
    assertThat(output).isEqualTo(new SocialLoginUseCase.Output(userId, "ROLE_ADMIN"));
  }

  @Test
  @DisplayName("지원하지 않는 제공자는 거부한다")
  void rejectsUnknownProvider() {
    assertThatThrownBy(() -> useCase.invoke(new SocialLoginUseCase.Input("naver", ATTRIBUTES)))
        .isInstanceOf(ServerErrorException.class);
  }
}
