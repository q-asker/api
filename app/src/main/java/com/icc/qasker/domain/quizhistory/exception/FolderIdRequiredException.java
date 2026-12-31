package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 폴더별로 볼 때 폴더를 고르지 않았다. */
public class FolderIdRequiredException extends CustomException {

  public FolderIdRequiredException() {
    super(HttpStatus.BAD_REQUEST, "FOLDER_ID_REQUIRED", "folderId가 필요합니다.");
  }
}
