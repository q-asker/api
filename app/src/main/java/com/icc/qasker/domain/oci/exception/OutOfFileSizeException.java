package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 파일 크기가 허용 범위를 벗어났다. */
public class OutOfFileSizeException extends CustomException {

  public OutOfFileSizeException() {
    super(ErrorType.INVALID_REQUEST, "OUT_OF_FILE_SIZE", "허용되지 않은 파일 크기입니다.");
  }
}
