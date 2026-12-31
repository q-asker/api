package com.icc.qasker.domain.ai.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** AI 로 만들 수 없는 유형이다. */
public class AiServerResponseException extends CustomException {

  public AiServerResponseException() {
    super(ErrorType.INVALID_REQUEST, "AI_SERVER_RESPONSE_ERROR", "퀴즈 생성에 실패했습니다");
  }
}
