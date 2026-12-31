package com.icc.qasker.domain.ai.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** AI 서버와 통신하지 못했다. */
public class AiServerCommunicationException extends CustomException {

  public static final String MESSAGE = "AI 서버와 통신할 수 없습니다. 잠시 후 다시 시도해주세요.";

  public AiServerCommunicationException(String context, Throwable cause) {
    super(
        HttpStatus.INTERNAL_SERVER_ERROR, "AI_SERVER_COMMUNICATION_ERROR", MESSAGE, context, cause);
  }
}
