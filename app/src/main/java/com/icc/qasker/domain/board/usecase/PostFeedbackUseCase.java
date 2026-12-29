package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 피드백을 등록한다. */
@Component
@RequiredArgsConstructor
public class PostFeedbackUseCase {

  private final FeedbackService feedbackService;

  public void invoke(String userId, String content) {
    feedbackService.postFeedback(userId, content);
  }
}
