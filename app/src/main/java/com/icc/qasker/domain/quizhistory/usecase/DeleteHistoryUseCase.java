package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 삭제한다. */
@Component
@RequiredArgsConstructor
public class DeleteHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public void invoke(Input input) {
    quizHistoryCommandService.deleteHistory(input.userId(), input.historyId());
  }

  public record Input(String userId, long historyId) {}
}
