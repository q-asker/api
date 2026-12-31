package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 폴더를 더 만들 수 없다. */
public class FolderLimitExceededException extends CustomException {

  public FolderLimitExceededException() {
    super(ErrorType.CONFLICT, "FOLDER_LIMIT_EXCEEDED", "폴더는 최대 100개까지 만들 수 있습니다.");
  }
}
