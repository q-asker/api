package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 기록 폴더 이름을 바꾼다. */
@Component
@RequiredArgsConstructor
public class RenameFolderUseCase {

  private final QuizFolderCommandService quizFolderCommandService;

  public void invoke(Input input) {
    quizFolderCommandService.renameFolder(input.userId(), input.folderId(), input.name());
  }

  public record Input(String userId, long folderId, String name) {}
}
