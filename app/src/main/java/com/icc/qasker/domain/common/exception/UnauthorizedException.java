package com.icc.qasker.domain.common.exception;

import org.springframework.http.HttpStatus;

/** 로그인하지 않았다. */
public class UnauthorizedException extends CustomException {

  public static final String MESSAGE = "로그인이 필요합니다.";

  public UnauthorizedException() {
    super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", MESSAGE);
  }
}
