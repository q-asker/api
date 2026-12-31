package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 문제가 없다. */
public class ProblemNotFoundException extends CustomException {

  public ProblemNotFoundException() {
    super(HttpStatus.NOT_FOUND, "PROBLEM_NOT_FOUND", "해당 문제를 찾을 수 없습니다.");
  }
}
