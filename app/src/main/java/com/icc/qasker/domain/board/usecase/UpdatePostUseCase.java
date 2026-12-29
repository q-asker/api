package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글을 수정한다. */
@Component
@RequiredArgsConstructor
public class UpdatePostUseCase {

  private final BoardService boardService;

  public void invoke(Input input) {
    boardService.updatePost(input.boardId(), input.title(), input.content(), input.userId());
  }

  public record Input(Long boardId, String title, String content, String userId) {}
}
