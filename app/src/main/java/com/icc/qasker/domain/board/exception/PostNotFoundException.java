package com.icc.qasker.domain.board.exception;

/** 게시글이 없다. */
public class PostNotFoundException extends RuntimeException {

  public PostNotFoundException() {
    super("게시글을 찾을 수 없습니다.");
  }
}
