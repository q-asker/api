package com.icc.qasker.domain.ai.exception;

import lombok.Getter;

/** AI 서버와 통신하지 못했다. */
@Getter
public class AiServerCommunicationException extends RuntimeException {

  public static final String MESSAGE = "AI 서버와 통신할 수 없습니다. 잠시 후 다시 시도해주세요.";

  // 로그에만 남기는 부가 정보.
  private final String context;

  public AiServerCommunicationException(String context, Throwable cause) {
    super(MESSAGE, cause);
    this.context = context;
  }
}
