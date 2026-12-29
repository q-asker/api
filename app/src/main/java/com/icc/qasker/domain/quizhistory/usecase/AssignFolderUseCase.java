package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 폴더에 배정하거나 해제한다. */
@Component
@RequiredArgsConstructor
public class AssignFolderUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public void invoke(Input input) {
    quizHistoryCommandService.assignFolder(input.userId(), input.historyId(), input.folderId());
  }

  public record Input(String userId, long historyId, Long folderId) {}
}
