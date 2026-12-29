package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.board.usecase.ReplyUseCase;
import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(@NotBlank(message = "댓글이 없습니다.") String content) {

  public ReplyUseCase.Input toInput(Long boardId, String userId) {
    return new ReplyUseCase.Input(boardId, userId, content);
  }
}
