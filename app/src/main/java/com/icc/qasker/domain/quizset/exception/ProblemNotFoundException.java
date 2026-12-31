package com.icc.qasker.domain.quizset.exception;

/** 문제가 없다. */
public class ProblemNotFoundException extends RuntimeException {

  public ProblemNotFoundException() {
    super("해당 문제를 찾을 수 없습니다.");
  }
}
