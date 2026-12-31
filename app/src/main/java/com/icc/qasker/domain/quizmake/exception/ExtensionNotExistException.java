package com.icc.qasker.domain.quizmake.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 확장자가 없다. */
public class ExtensionNotExistException extends CustomException {

  public ExtensionNotExistException() {
    super(HttpStatus.BAD_REQUEST, "EXTENSION_NOT_EXIST", "확장자가 존재하지 않습니다");
  }
}
