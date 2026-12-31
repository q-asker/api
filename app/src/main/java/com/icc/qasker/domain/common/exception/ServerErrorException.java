package com.icc.qasker.domain.common.exception;

/** 서버 안에서 처리하지 못했다. */
public class ServerErrorException extends CustomException {

  public static final String MESSAGE = "서버 오류가 발생했습니다.";

  public ServerErrorException() {
    super(ErrorType.SERVER_FAILURE, "DEFAULT_ERROR", MESSAGE);
  }

  public ServerErrorException(String context) {
    super(ErrorType.SERVER_FAILURE, "DEFAULT_ERROR", MESSAGE, context);
  }

  public ServerErrorException(String context, Throwable cause) {
    super(ErrorType.SERVER_FAILURE, "DEFAULT_ERROR", MESSAGE, context, cause);
  }
}
