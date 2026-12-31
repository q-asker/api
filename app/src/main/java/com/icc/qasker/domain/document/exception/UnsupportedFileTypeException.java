package com.icc.qasker.domain.document.exception;

/** 변환할 수 없는 파일 형식이다. */
public class UnsupportedFileTypeException extends RuntimeException {

  public UnsupportedFileTypeException() {
    super("지원하지 않는 파일 형식입니다.");
  }
}
