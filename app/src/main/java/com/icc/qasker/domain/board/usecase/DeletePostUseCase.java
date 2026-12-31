package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글을 삭제한다. */
@Component
@RequiredArgsConstructor
public class DeletePostUseCase {

  private final BoardService boardService;

  public void invoke(Input input) {
    boardService.deletePost(input.boardId(), input.userId());
  }

  public record Input(Long boardId, String userId) {}
}
