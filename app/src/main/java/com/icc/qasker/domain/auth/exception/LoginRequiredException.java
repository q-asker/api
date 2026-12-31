package com.icc.qasker.domain.auth.exception;

/** 리프레시 토큰이 없거나 끝나 다시 로그인해야 한다. */
public class LoginRequiredException extends RuntimeException {

  public LoginRequiredException() {
    super("재로그인이 필요합니다.");
  }
}
