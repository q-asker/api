package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트에 대한 풀이 기록이 있는지 확인한다. */
@Component
@RequiredArgsConstructor
public class CheckHistoryUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;

  public Output invoke(Input input) {
    return Output.from(quizHistoryQueryService.findHistory(input.userId(), input.problemSetId()));
  }

  public record Input(String userId, long problemSetId) {}

  /** 기록이 없으면 historyId 와 title 은 null 이다. */
  public record Output(boolean exists, Long historyId, String title) {

    private static Output from(Optional<QuizHistory> history) {
      return history
          .map(h -> new Output(true, h.getId(), h.getTitle()))
          .orElse(new Output(false, null, null));
    }
  }
}
