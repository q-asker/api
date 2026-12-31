package com.icc.qasker.domain.oci.exception;

import lombok.Getter;

/** 파일을 올리지 못했다. */
@Getter
public class FileUploadFailedException extends RuntimeException {

  // 로그에만 남기는 부가 정보. 없으면 null.
  private final String context;

  public FileUploadFailedException() {
    super("파일 업로드에 실패했습니다.");
    this.context = null;
  }

  public FileUploadFailedException(String context, Throwable cause) {
    super("파일 업로드에 실패했습니다.", cause);
    this.context = context;
  }
}
