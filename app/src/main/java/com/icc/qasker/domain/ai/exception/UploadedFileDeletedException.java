package com.icc.qasker.domain.ai.exception;

import lombok.Getter;

/** 올린 파일이 이미 지워졌다. */
@Getter
public class UploadedFileDeletedException extends RuntimeException {

  public static final String MESSAGE = "업로드한 파일이 삭제되었습니다. 파일을 다시 업로드해주세요.";

  // 로그에만 남기는 부가 정보.
  private final String context;

  public UploadedFileDeletedException(String context) {
    super(MESSAGE);
    this.context = context;
  }
}
