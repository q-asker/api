package com.icc.qasker.domain.auth.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 사용자가 없다. */
public class UserNotFoundException extends CustomException {

  public UserNotFoundException() {
    super(ErrorType.UNAUTHENTICATED, "USER_NOT_FOUND", "사용자를 찾을 수 없습니다.");
  }
}
