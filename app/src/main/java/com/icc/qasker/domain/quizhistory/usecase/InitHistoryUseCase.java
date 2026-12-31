package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 시작한다. */
@Component
@RequiredArgsConstructor
public class InitHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public Output invoke(Input input) {
    QuizHistory history =
        quizHistoryCommandService.initHistory(input.userId(), input.problemSetId(), input.title());
    return new Output(history.getId());
  }

  public record Input(String userId, long problemSetId, String title) {}

  public record Output(Long historyId) {}
}
