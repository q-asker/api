package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 시작한다. */
@Component
@RequiredArgsConstructor
public class InitHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public String invoke(String userId, String problemSetId, String title) {
    return quizHistoryCommandService.initHistory(userId, problemSetId, title);
  }
}
