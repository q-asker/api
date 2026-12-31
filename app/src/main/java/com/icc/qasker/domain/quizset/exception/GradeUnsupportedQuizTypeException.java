package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 채점할 수 없는 유형이다. */
public class GradeUnsupportedQuizTypeException extends CustomException {

  public GradeUnsupportedQuizTypeException() {
    super(HttpStatus.BAD_REQUEST, "GRADE_UNSUPPORTED_QUIZ_TYPE", "REAL_BLANK 유형만 채점할 수 있습니다.");
  }
}
