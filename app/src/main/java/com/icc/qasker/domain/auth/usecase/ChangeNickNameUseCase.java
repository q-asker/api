package com.icc.qasker.domain.auth.usecase;

import com.icc.qasker.domain.auth.application.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 닉네임을 변경한다. */
@Component
@RequiredArgsConstructor
public class ChangeNickNameUseCase {

  private final UserService userService;

  public void invoke(String userId, String nickname) {
    userService.changeNickName(userId, nickname);
  }
}
