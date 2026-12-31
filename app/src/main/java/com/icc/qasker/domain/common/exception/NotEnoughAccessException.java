package com.icc.qasker.domain.common.exception;

import org.springframework.http.HttpStatus;

/** 권한이 없다. */
public class NotEnoughAccessException extends CustomException {

  public static final String MESSAGE = "접근 권한이 없습니다.";

  public NotEnoughAccessException() {
    super(HttpStatus.FORBIDDEN, "NOT_ENOUGH_ACCESS", MESSAGE);
  }
}
