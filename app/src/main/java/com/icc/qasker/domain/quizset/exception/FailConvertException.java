package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 저장된 값을 읽거나 쓸 수 없다. */
public class FailConvertException extends CustomException {

  public FailConvertException() {
    super(ErrorType.SERVER_FAILURE, "FAIL_CONVERT", "컨버팅에 실패했습니다.");
  }
}
