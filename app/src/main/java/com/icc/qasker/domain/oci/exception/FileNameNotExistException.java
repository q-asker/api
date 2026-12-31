package com.icc.qasker.domain.oci.exception;

/** 파일 이름이 없다. */
public class FileNameNotExistException extends RuntimeException {

  public FileNameNotExistException() {
    super("파일 이름이 존재하지 않습니다");
  }
}
