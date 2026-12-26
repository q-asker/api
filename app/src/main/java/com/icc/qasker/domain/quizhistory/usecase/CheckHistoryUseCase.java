package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트에 대한 풀이 기록이 있는지 확인한다. */
@Component
@RequiredArgsConstructor
public class CheckHistoryUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;
  private final HashUtil hashUtil;

  public HistoryCheckResponse invoke(String userId, String problemSetId) {
    return quizHistoryQueryService
        .findHistory(userId, problemSetId)
        .map(h -> new HistoryCheckResponse(true, hashUtil.encode(h.getId()), h.getTitle()))
        .orElse(new HistoryCheckResponse(false, null, null));
  }

  public record HistoryCheckResponse(boolean exists, String historyId, String title) {}
}
