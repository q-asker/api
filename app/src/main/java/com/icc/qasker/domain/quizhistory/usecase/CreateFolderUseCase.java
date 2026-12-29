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

  public QuizFolder invoke(String userId, String name) {
    return quizFolderCommandService.createFolder(userId, name);
  }
}
