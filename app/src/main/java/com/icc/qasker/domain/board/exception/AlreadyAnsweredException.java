package com.icc.qasker.domain.board.exception;

/** 답변이 달려 고치거나 지울 수 없다. */
public class AlreadyAnsweredException extends RuntimeException {

  public AlreadyAnsweredException() {
    super("답변이 달린 글은 수정 및 삭제가 불가능합니다.");
  }
}
