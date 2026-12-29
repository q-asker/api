package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글을 작성한다. */
@Component
@RequiredArgsConstructor
public class CreatePostUseCase {

  private final BoardService boardService;

  public void invoke(Input input) {
    boardService.createPost(input.title(), input.content(), input.userId());
  }

  public record Input(String title, String content, String userId) {}
}
