package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.board.usecase.CreatePostUseCase;
import com.icc.qasker.domain.board.usecase.CreateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.UpdatePostUseCase;
import com.icc.qasker.domain.board.usecase.UpdateUpdateLogUseCase;
import jakarta.validation.constraints.NotBlank;

public record PostRequest(
    @NotBlank(message = "제목이 존재하지 않습니다.") String title,
    @NotBlank(message = "내용이 존재하지 않습니다.") String content) {

  public CreatePostUseCase.Input toCreatePostInput(String userId) {
    return new CreatePostUseCase.Input(title, content, userId);
  }

  public UpdatePostUseCase.Input toUpdatePostInput(Long boardId, String userId) {
    return new UpdatePostUseCase.Input(boardId, title, content, userId);
  }

  public CreateUpdateLogUseCase.Input toCreateUpdateLogInput(String userId) {
    return new CreateUpdateLogUseCase.Input(title, content, userId);
  }

  public UpdateUpdateLogUseCase.Input toUpdateUpdateLogInput(Long boardId, String userId) {
    return new UpdateUpdateLogUseCase.Input(boardId, title, content, userId);
  }
}
