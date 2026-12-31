package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 파일 이름이 없다. */
public class FileNameNotExistException extends CustomException {

  public FileNameNotExistException() {
    super(ErrorType.INVALID_REQUEST, "FILE_NAME_NOT_EXIST", "파일 이름이 존재하지 않습니다");
  }
}
