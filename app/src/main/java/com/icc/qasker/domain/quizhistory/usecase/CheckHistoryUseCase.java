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

  public Optional<QuizHistory> invoke(String userId, long problemSetId) {
    return quizHistoryQueryService.findHistory(userId, problemSetId);
  }
}
