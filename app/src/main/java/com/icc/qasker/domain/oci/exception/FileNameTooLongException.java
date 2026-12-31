package com.icc.qasker.domain.oci.exception;

/** 파일 이름이 너무 길다. */
public class FileNameTooLongException extends RuntimeException {

  public FileNameTooLongException() {
    super("파일 이름이 깁니다");
  }
}
