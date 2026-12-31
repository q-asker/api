package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 기록 폴더를 삭제한다. */
@Component
@RequiredArgsConstructor
public class DeleteFolderUseCase {

  private final QuizFolderCommandService quizFolderCommandService;

  public void invoke(Input input) {
    quizFolderCommandService.deleteFolder(input.userId(), input.folderId());
  }

  public record Input(String userId, long folderId) {}
}
