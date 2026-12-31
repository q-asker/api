package com.icc.qasker.domain.auth.exception;

/** 사용자가 없다. */
public class UserNotFoundException extends RuntimeException {

  public UserNotFoundException() {
    super("사용자를 찾을 수 없습니다.");
  }
}
