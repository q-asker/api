package com.icc.qasker.domain.document.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 변환할 수 없는 파일 형식이다. */
public class UnsupportedFileTypeException extends CustomException {

  public UnsupportedFileTypeException() {
    super(HttpStatus.BAD_REQUEST, "UNSUPPORTED_FILE_TYPE", "지원하지 않는 파일 형식입니다.");
  }
}
