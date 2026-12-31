package com.icc.qasker.domain.auth.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 토큰을 만들지 못했다. */
public class TokenGenerationFailedException extends CustomException {

  public TokenGenerationFailedException(Throwable cause) {
    super(ErrorType.SERVER_FAILURE, "TOKEN_GENERATION_FAILED", "로그인에 실패했습니다.", null, cause);
  }
}
