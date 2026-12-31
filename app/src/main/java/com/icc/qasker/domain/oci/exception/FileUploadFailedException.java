package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 파일을 올리지 못했다. */
public class FileUploadFailedException extends CustomException {

  public FileUploadFailedException() {
    super(ErrorType.SERVER_FAILURE, "FILE_UPLOAD_FAILED", "파일 업로드에 실패했습니다.");
  }

  public FileUploadFailedException(String context, Throwable cause) {
    super(ErrorType.SERVER_FAILURE, "FILE_UPLOAD_FAILED", "파일 업로드에 실패했습니다.", context, cause);
  }
}
