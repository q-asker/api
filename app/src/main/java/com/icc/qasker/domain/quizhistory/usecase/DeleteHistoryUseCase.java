package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 삭제한다. */
@Component
@RequiredArgsConstructor
public class DeleteHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public void invoke(String userId, String historyId) {
    quizHistoryCommandService.deleteHistory(userId, historyId);
  }
}
