package com.icc.qasker.domain.quizhistory.model;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;

/** 폴더 이름. 앞뒤 공백을 뺀 1~50자만 만들 수 있다. */
public record FolderName(String value) {

  private static final int MAX_LENGTH = 50;

  public FolderName {
    value = value == null ? "" : value.trim();
    if (value.isEmpty() || value.length() > MAX_LENGTH) {
      throw new CustomException(ExceptionMessage.FOLDER_NAME_INVALID);
    }
  }
}
