package com.icc.qasker.domain.board.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 답변이 달려 고치거나 지울 수 없다. */
public class AlreadyAnsweredException extends CustomException {

  public AlreadyAnsweredException() {
    super(ErrorType.NO_PERMISSION, "ALREADY_ANSWERED", "답변이 달린 글은 수정 및 삭제가 불가능합니다.");
  }
}
