package com.icc.qasker.domain.common.exception;

/** 오류의 종류. 어떤 HTTP 상태 코드로 답할지는 GlobalExceptionHandler 가 정한다. */
public enum ErrorType {
  /** 요청이 잘못됐다. */
  INVALID_REQUEST,
  /** 누구인지 확인하지 못했다. */
  UNAUTHENTICATED,
  /** 권한이 없다. */
  NO_PERMISSION,
  /** 대상이 없다. */
  NOT_FOUND,
  /** 지금 상태와 충돌한다. */
  CONFLICT,
  /** 있었지만 지워졌다. */
  DELETED,
  /** 형식은 맞지만 받을 수 없는 값이다. */
  UNACCEPTABLE_VALUE,
  /** 서버 안에서 실패했다. */
  SERVER_FAILURE
}
