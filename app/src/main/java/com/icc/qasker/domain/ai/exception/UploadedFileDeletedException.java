package com.icc.qasker.domain.ai.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 올린 파일이 이미 지워졌다. */
public class UploadedFileDeletedException extends CustomException {

  public static final String MESSAGE = "업로드한 파일이 삭제되었습니다. 파일을 다시 업로드해주세요.";

  public UploadedFileDeletedException(String context) {
    super(ErrorType.DELETED, "UPLOADED_FILE_DELETED", MESSAGE, context);
  }
}
