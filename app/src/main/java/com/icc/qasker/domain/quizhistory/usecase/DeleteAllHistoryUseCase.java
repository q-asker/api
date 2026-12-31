package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 사용자의 풀이 기록을 모두 삭제한다. */
@Component
@RequiredArgsConstructor
public class DeleteAllHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public void invoke(Input input) {
    quizHistoryCommandService.deleteAllHistory(input.userId());
  }

  public record Input(String userId) {}
}
