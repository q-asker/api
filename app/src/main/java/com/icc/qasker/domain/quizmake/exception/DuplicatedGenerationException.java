package com.icc.qasker.domain.quizmake.exception;

/** 같은 요청의 문제를 이미 만들고 있다. */
public class DuplicatedGenerationException extends RuntimeException {

  public DuplicatedGenerationException() {
    super("이미 생성중인 퀴즈입니다.");
  }
}
