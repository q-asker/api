package com.icc.qasker.domain.quizset.exception;

/** 저장된 값을 읽거나 쓸 수 없다. */
public class FailConvertException extends RuntimeException {

  public FailConvertException() {
    super("컨버팅에 실패했습니다.");
  }
}
