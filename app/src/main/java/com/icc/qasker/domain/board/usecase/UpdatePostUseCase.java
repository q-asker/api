package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardService;
import com.icc.qasker.domain.board.dto.request.PostRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글을 수정한다. */
@Component
@RequiredArgsConstructor
public class UpdatePostUseCase {

  private final BoardService boardService;

  public void invoke(Long boardId, PostRequest request, String userId) {
    boardService.updatePost(boardId, request, userId);
  }
}
