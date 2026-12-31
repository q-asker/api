package com.icc.qasker.domain.common.exception;

import lombok.Getter;

/** 서버 안에서 처리하지 못했다. */
@Getter
public class ServerErrorException extends RuntimeException {

  public static final String MESSAGE = "서버 오류가 발생했습니다.";

  // 로그에만 남기는 부가 정보. 없으면 null.
  private final String context;

  public ServerErrorException() {
    super(MESSAGE);
    this.context = null;
  }

  public ServerErrorException(String context) {
    super(MESSAGE);
    this.context = context;
  }

  public ServerErrorException(String context, Throwable cause) {
    super(MESSAGE, cause);
    this.context = context;
  }
}
