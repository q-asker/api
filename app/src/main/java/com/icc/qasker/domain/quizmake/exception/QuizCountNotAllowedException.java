package com.icc.qasker.domain.quizmake.exception;

import lombok.Getter;

/** 고를 수 없는 문제 수다. */
@Getter
public class QuizCountNotAllowedException extends RuntimeException {

  // 로그에만 남기는 부가 정보.
  private final String context;

  public QuizCountNotAllowedException(String context) {
    super("선택할 수 없는 문제 수입니다.");
    this.context = context;
  }
}
