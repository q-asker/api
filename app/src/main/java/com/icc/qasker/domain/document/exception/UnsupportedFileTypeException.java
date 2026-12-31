package com.icc.qasker.domain.document.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 변환할 수 없는 파일 형식이다. */
public class UnsupportedFileTypeException extends CustomException {

  public UnsupportedFileTypeException() {
    super(ErrorType.INVALID_REQUEST, "UNSUPPORTED_FILE_TYPE", "지원하지 않는 파일 형식입니다.");
  }
}
