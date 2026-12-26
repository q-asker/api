package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록 제목을 바꾼다. */
@Component
@RequiredArgsConstructor
public class UpdateHistoryTitleUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public void invoke(String userId, String historyId, String title) {
    quizHistoryCommandService.updateHistoryTitle(userId, historyId, title);
  }
}
