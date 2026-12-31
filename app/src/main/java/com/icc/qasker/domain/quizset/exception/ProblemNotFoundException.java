package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 문제가 없다. */
public class ProblemNotFoundException extends CustomException {

  public ProblemNotFoundException() {
    super(ErrorType.NOT_FOUND, "PROBLEM_NOT_FOUND", "해당 문제를 찾을 수 없습니다.");
  }
}
