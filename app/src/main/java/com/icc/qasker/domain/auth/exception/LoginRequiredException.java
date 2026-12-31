package com.icc.qasker.domain.auth.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 리프레시 토큰이 없거나 끝나 다시 로그인해야 한다. */
public class LoginRequiredException extends CustomException {

  public LoginRequiredException() {
    super(ErrorType.UNAUTHENTICATED, "LOGIN_REQUIRED", "재로그인이 필요합니다.");
  }
}
