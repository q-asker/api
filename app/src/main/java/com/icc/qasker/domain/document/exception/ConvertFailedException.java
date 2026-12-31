package com.icc.qasker.domain.document.exception;

import lombok.Getter;

/** PDF 로 변환하지 못했다. */
@Getter
public class ConvertFailedException extends RuntimeException {

  // 로그에만 남기는 부가 정보.
  private final String context;

  public ConvertFailedException(String context, Throwable cause) {
    super("파일 변환에 실패했습니다.", cause);
    this.context = context;
  }
}
