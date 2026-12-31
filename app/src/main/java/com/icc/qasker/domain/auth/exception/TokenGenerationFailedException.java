package com.icc.qasker.domain.auth.exception;

/** 토큰을 만들지 못했다. */
public class TokenGenerationFailedException extends RuntimeException {

  public TokenGenerationFailedException(Throwable cause) {
    super("로그인에 실패했습니다.", cause);
  }
}
