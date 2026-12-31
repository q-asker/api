package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 문제집이 없다. */
public class ProblemSetNotFoundException extends CustomException {

  public ProblemSetNotFoundException() {
    super(ErrorType.NOT_FOUND, "PROBLEM_SET_NOT_FOUND", "문제 세트를 찾을 수 없습니다.");
  }
}
