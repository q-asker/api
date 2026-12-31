package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 파일 이름이 너무 길다. */
public class FileNameTooLongException extends CustomException {

  public FileNameTooLongException() {
    super(HttpStatus.BAD_REQUEST, "FILE_NAME_TOO_LONG", "파일 이름이 깁니다");
  }
}
