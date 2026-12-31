package com.icc.qasker.domain.quizhistory.exception;

/** 폴더가 없다. */
public class FolderNotFoundException extends RuntimeException {

  public FolderNotFoundException() {
    super("폴더를 찾을 수 없습니다.");
  }
}
