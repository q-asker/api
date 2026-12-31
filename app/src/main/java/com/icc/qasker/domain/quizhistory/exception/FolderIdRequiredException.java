package com.icc.qasker.domain.quizhistory.exception;

/** 폴더별로 볼 때 폴더를 고르지 않았다. */
public class FolderIdRequiredException extends RuntimeException {

  public FolderIdRequiredException() {
    super("folderId가 필요합니다.");
  }
}
