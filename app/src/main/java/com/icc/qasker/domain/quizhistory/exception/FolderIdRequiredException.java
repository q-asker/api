package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 폴더별로 볼 때 폴더를 고르지 않았다. */
public class FolderIdRequiredException extends CustomException {

  public FolderIdRequiredException() {
    super(ErrorType.INVALID_REQUEST, "FOLDER_ID_REQUIRED", "folderId가 필요합니다.");
  }
}
