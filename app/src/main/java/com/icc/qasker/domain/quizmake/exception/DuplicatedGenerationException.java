package com.icc.qasker.domain.quizmake.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 같은 요청의 문제를 이미 만들고 있다. */
public class DuplicatedGenerationException extends CustomException {

  public DuplicatedGenerationException() {
    super(HttpStatus.BAD_REQUEST, "AI_DUPLICATED_GENERATION", "이미 생성중인 퀴즈입니다.");
  }
}
