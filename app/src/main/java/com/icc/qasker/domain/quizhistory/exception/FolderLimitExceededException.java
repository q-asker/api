package com.icc.qasker.domain.quizhistory.exception;

/** 폴더를 더 만들 수 없다. */
public class FolderLimitExceededException extends RuntimeException {

  public FolderLimitExceededException() {
    super("폴더는 최대 100개까지 만들 수 있습니다.");
  }
}
