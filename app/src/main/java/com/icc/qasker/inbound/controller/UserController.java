package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.auth.usecase.ChangeNickNameUseCase;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.request.NicknameChangeRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

  private final ChangeNickNameUseCase changeNickNameUseCase;

  @PatchMapping("/nickname")
  public ResponseEntity<Void> changeNickName(
      @UserId String userId, @RequestBody @Valid NicknameChangeRequest request) {
    changeNickNameUseCase.invoke(request.toInput(userId));
    return ResponseEntity.ok().build();
  }
}
