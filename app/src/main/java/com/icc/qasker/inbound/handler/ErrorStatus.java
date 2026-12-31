package com.icc.qasker.inbound.handler;

import com.icc.qasker.domain.common.exception.ErrorType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/** 업무 오류의 종류를 HTTP 상태 코드로 바꾼다. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorStatus {

  public static HttpStatus of(ErrorType type) {
    return switch (type) {
      case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
      case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
      case NO_PERMISSION -> HttpStatus.FORBIDDEN;
      case NOT_FOUND -> HttpStatus.NOT_FOUND;
      case CONFLICT -> HttpStatus.CONFLICT;
      case DELETED -> HttpStatus.GONE;
      case UNACCEPTABLE_VALUE -> HttpStatus.UNPROCESSABLE_CONTENT;
      case SERVER_FAILURE -> HttpStatus.INTERNAL_SERVER_ERROR;
    };
  }
}
