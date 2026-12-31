package com.icc.qasker.domain.board.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import org.springframework.http.HttpStatus;

/** 게시글이 없다. */
public class PostNotFoundException extends CustomException {

  public PostNotFoundException() {
    super(HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "게시글을 찾을 수 없습니다.");
  }
}
