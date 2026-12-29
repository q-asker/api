package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.util.HashUtil;
import java.util.Optional;

public record HistoryCheckResponse(boolean exists, String historyId, String title) {

  public static HistoryCheckResponse from(Optional<QuizHistory> history, HashUtil hashUtil) {
    return history
        .map(h -> new HistoryCheckResponse(true, hashUtil.encode(h.getId()), h.getTitle()))
        .orElse(new HistoryCheckResponse(false, null, null));
  }
}
