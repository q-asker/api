package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 시작한다. */
@Component
@RequiredArgsConstructor
public class InitHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public Output invoke(Input input) {
    return new Output(
        quizHistoryCommandService.initHistory(input.userId(), input.problemSetId(), input.title()));
  }

  public record Input(String userId, long problemSetId, String title) {}

  public record Output(Long historyId) {}
}
