package com.icc.qasker.domain.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 업무 오류의 부모. 오류마다 이 클래스를 상속한 예외를 자기 도메인의 exception 패키지에 하나씩 둔다. */
@Getter
public abstract class CustomException extends RuntimeException {

  private final HttpStatus httpStatus;

  // 안정적 오류 식별 코드. 응답의 code 로 나가므로 바꾸지 않는다.
  private final String code;

  // 로그에만 남기는 부가 정보(ID, 파라미터 등). 없으면 null.
  private final String context;

  protected CustomException(HttpStatus httpStatus, String code, String message) {
    this(httpStatus, code, message, null, null);
  }

  protected CustomException(HttpStatus httpStatus, String code, String message, String context) {
    this(httpStatus, code, message, context, null);
  }

  protected CustomException(
      HttpStatus httpStatus, String code, String message, String context, Throwable cause) {
    super(message, cause);
    this.httpStatus = httpStatus;
    this.code = code;
    this.context = context;
  }
}
