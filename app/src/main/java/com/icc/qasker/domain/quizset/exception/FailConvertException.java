package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 저장된 값을 읽거나 쓸 수 없다. */
public class FailConvertException extends CustomException {

  public FailConvertException() {
    super(HttpStatus.INTERNAL_SERVER_ERROR, "FAIL_CONVERT", "컨버팅에 실패했습니다.");
  }
}
