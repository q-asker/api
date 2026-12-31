package com.icc.qasker.domain.ai.exception;

/** AI 로 만들 수 없는 유형이다. */
public class AiServerResponseException extends RuntimeException {

  public AiServerResponseException() {
    super("퀴즈 생성에 실패했습니다");
  }
}
