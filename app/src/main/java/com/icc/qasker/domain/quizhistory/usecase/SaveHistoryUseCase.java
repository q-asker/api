package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import com.icc.qasker.domain.quizhistory.dto.ferequest.SaveHistoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 저장한다. */
@Component
@RequiredArgsConstructor
public class SaveHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public String invoke(String userId, SaveHistoryRequest request) {
    return quizHistoryCommandService.saveHistory(userId, request);
  }
}
