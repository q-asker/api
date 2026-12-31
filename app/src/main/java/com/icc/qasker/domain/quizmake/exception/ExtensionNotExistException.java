package com.icc.qasker.domain.quizmake.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 확장자가 없다. */
public class ExtensionNotExistException extends CustomException {

  public ExtensionNotExistException() {
    super(ErrorType.INVALID_REQUEST, "EXTENSION_NOT_EXIST", "확장자가 존재하지 않습니다");
  }
}
