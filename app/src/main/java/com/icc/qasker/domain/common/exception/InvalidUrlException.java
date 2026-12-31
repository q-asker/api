package com.icc.qasker.domain.common.exception;

import lombok.Getter;

/** 주소나 공개 ID 가 올바르지 않다. */
@Getter
public class InvalidUrlException extends RuntimeException {

  // 로그에만 남기는 부가 정보. 없으면 null.
  private final String context;

  public InvalidUrlException() {
    super("유효하지 않은 url입니다");
    this.context = null;
  }

  public InvalidUrlException(String context) {
    super("유효하지 않은 url입니다");
    this.context = context;
  }
}
