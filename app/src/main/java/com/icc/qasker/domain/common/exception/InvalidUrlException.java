package com.icc.qasker.domain.common.exception;

import org.springframework.http.HttpStatus;

/** 주소나 공개 ID 가 올바르지 않다. */
public class InvalidUrlException extends CustomException {

  public InvalidUrlException() {
    super(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_URL_REQUEST", "유효하지 않은 url입니다");
  }

  public InvalidUrlException(String context) {
    super(HttpStatus.UNPROCESSABLE_CONTENT, "INVALID_URL_REQUEST", "유효하지 않은 url입니다", context);
  }
}
