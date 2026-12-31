package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 폴더 이름의 길이가 맞지 않는다. */
public class FolderNameInvalidException extends CustomException {

  public FolderNameInvalidException() {
    super(ErrorType.INVALID_REQUEST, "FOLDER_NAME_INVALID", "폴더 이름은 1자 이상 50자 이하여야 합니다.");
  }
}
