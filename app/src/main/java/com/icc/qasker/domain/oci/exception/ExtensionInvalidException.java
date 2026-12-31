package com.icc.qasker.domain.oci.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 허용하지 않는 확장자다. */
public class ExtensionInvalidException extends CustomException {

  public ExtensionInvalidException() {
    super(HttpStatus.BAD_REQUEST, "EXTENSION_INVALID", "허용하지 않는 확장자입니다.");
  }
}
