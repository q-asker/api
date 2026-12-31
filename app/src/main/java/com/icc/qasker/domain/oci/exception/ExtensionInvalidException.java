package com.icc.qasker.domain.oci.exception;

/** 허용하지 않는 확장자다. */
public class ExtensionInvalidException extends RuntimeException {

  public ExtensionInvalidException() {
    super("허용하지 않는 확장자입니다.");
  }
}
