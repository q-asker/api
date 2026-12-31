package com.icc.qasker.domain.common.exception;

/** 권한이 없다. */
public class NotEnoughAccessException extends RuntimeException {

  public static final String MESSAGE = "접근 권한이 없습니다.";

  public NotEnoughAccessException() {
    super(MESSAGE);
  }
}
