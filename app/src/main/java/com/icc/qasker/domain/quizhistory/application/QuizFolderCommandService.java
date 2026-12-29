package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizhistory.model.FolderName;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizFolderCommandService {

  private static final int MAX_FOLDERS = 100;

  private final QuizFolderRepository quizFolderRepository;
  private final QuizHistoryRepository quizHistoryRepository;

  @Transactional
  /** 이름을 검증·trim 해 폴더를 만들고 저장된 폴더를 돌려준다. */
  public QuizFolder createFolder(String userId, String name) {
    FolderName folderName = new FolderName(name);
    if (quizFolderRepository.countByUserId(userId) >= MAX_FOLDERS) {
      throw new CustomException(ExceptionMessage.FOLDER_LIMIT_EXCEEDED);
    }
    QuizFolder folder = QuizFolder.builder().userId(userId).name(folderName.value()).build();
    return quizFolderRepository.save(folder);
  }

  @Transactional
  public void renameFolder(String userId, long folderId, String name) {
    FolderName folderName = new FolderName(name);
    QuizFolder folder = loadOwnedFolder(userId, folderId);
    folder.rename(folderName);
  }

  @Transactional
  public void deleteFolder(String userId, long folderId) {
    QuizFolder folder = loadOwnedFolder(userId, folderId);
    quizHistoryRepository.clearFolderByFolderIdAndUserId(folder.getId(), userId);
    quizFolderRepository.delete(folder);
  }

  private QuizFolder loadOwnedFolder(String userId, long folderId) {
    return quizFolderRepository
        .findByIdAndUserId(folderId, userId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.FOLDER_NOT_FOUND));
  }
}
