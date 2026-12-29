package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.board.usecase.PostFeedbackUseCase;
import jakarta.validation.constraints.NotBlank;

public record PostFeedbackRequest(@NotBlank(message = "피드백이 존재하지 않습니다.") String content) {

  public PostFeedbackUseCase.Input toInput(String userId) {
    return new PostFeedbackUseCase.Input(userId, content);
  }
}
