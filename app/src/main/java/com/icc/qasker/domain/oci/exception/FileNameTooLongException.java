package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 파일 이름이 너무 길다. */
public class FileNameTooLongException extends CustomException {

  public FileNameTooLongException() {
    super(ErrorType.INVALID_REQUEST, "FILE_NAME_TOO_LONG", "파일 이름이 깁니다");
  }
}
