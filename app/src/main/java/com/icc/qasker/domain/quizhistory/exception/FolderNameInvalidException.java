package com.icc.qasker.domain.quizhistory.exception;

/** 폴더 이름의 길이가 맞지 않는다. */
public class FolderNameInvalidException extends RuntimeException {

  public FolderNameInvalidException() {
    super("폴더 이름은 1자 이상 50자 이하여야 합니다.");
  }
}
