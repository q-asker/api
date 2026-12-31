package com.icc.qasker.domain.quizmake.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 고를 수 없는 문제 수다. */
public class QuizCountNotAllowedException extends CustomException {

  public QuizCountNotAllowedException(String context) {
    super(ErrorType.UNACCEPTABLE_VALUE, "QUIZ_COUNT_NOT_ALLOWED", "선택할 수 없는 문제 수입니다.", context);
  }
}
