package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardService;
import com.icc.qasker.domain.board.dto.request.PostRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글을 작성한다. */
@Component
@RequiredArgsConstructor
public class CreatePostUseCase {

  private final BoardService boardService;

  public void invoke(PostRequest request, String userId) {
    boardService.createPost(request, userId);
  }
}
