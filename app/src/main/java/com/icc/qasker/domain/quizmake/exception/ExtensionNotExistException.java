package com.icc.qasker.domain.quizmake.exception;

/** 확장자가 없다. */
public class ExtensionNotExistException extends RuntimeException {

  public ExtensionNotExistException() {
    super("확장자가 존재하지 않습니다");
  }
}
