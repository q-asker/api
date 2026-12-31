package com.icc.qasker.domain.quizset.exception;

/** 문제집이 없다. */
public class ProblemSetNotFoundException extends RuntimeException {

  public ProblemSetNotFoundException() {
    super("문제 세트를 찾을 수 없습니다.");
  }
}
