package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 폴더가 없다. */
public class FolderNotFoundException extends CustomException {

  public FolderNotFoundException() {
    super(HttpStatus.NOT_FOUND, "FOLDER_NOT_FOUND", "폴더를 찾을 수 없습니다.");
  }
}
