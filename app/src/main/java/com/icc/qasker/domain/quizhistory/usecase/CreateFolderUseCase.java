package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderCommandService;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 기록 폴더를 만든다. */
@Component
@RequiredArgsConstructor
public class CreateFolderUseCase {

  private final QuizFolderCommandService quizFolderCommandService;
  private final HashUtil hashUtil;

  public FolderResponse invoke(String userId, String name) {
    QuizFolder folder = quizFolderCommandService.createFolder(userId, name);
    return new FolderResponse(hashUtil.encode(folder.getId()), folder.getName());
  }

  /** 폴더 생성 응답. folderId는 Hashids 인코딩 문자열. */
  public record FolderResponse(String folderId, String name) {}
}
