package com.icc.qasker.domain.quizset.exception;

/** 채점할 수 없는 유형이다. */
public class GradeUnsupportedQuizTypeException extends RuntimeException {

  public GradeUnsupportedQuizTypeException() {
    super("REAL_BLANK 유형만 채점할 수 있습니다.");
  }
}
