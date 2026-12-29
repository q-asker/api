package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderCommandService;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 기록 폴더를 만든다. */
@Component
@RequiredArgsConstructor
public class CreateFolderUseCase {

  private final QuizFolderCommandService quizFolderCommandService;

  public Output invoke(Input input) {
    return Output.from(quizFolderCommandService.createFolder(input.userId(), input.name()));
  }

  public record Input(String userId, String name) {}

  public record Output(Long folderId, String name) {

    private static Output from(QuizFolder folder) {
      return new Output(folder.getId(), folder.getName());
    }
  }
}
