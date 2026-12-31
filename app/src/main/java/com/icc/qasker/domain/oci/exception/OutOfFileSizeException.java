package com.icc.qasker.domain.oci.exception;

/** 파일 크기가 허용 범위를 벗어났다. */
public class OutOfFileSizeException extends RuntimeException {

  public OutOfFileSizeException() {
    super("허용되지 않은 파일 크기입니다.");
  }
}
