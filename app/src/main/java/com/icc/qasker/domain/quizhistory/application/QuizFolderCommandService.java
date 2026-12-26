package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizFolderCommandService {

  private static final int MAX_FOLDERS = 100;
  private static final int MAX_NAME_LENGTH = 50;

  private final QuizFolderRepository quizFolderRepository;
  private final QuizHistoryRepository quizHistoryRepository;
  private final HashUtil hashUtil;

  @Transactional
  /** 이름을 검증·trim 해 폴더를 만들고 저장된 폴더를 돌려준다. */
  public QuizFolder createFolder(String userId, String name) {
    String trimmed = validateName(name);
    if (quizFolderRepository.countByUserId(userId) >= MAX_FOLDERS) {
      throw new CustomException(ExceptionMessage.FOLDER_LIMIT_EXCEEDED);
    }
    QuizFolder folder = QuizFolder.builder().userId(userId).name(trimmed).build();
    return quizFolderRepository.save(folder);
  }

  @Transactional
  public void renameFolder(String userId, String folderId, String name) {
    String trimmed = validateName(name);
    QuizFolder folder = loadOwnedFolder(userId, folderId);
    folder.rename(trimmed);
  }

  @Transactional
  public void deleteFolder(String userId, String folderId) {
    QuizFolder folder = loadOwnedFolder(userId, folderId);
    quizHistoryRepository.clearFolderByFolderIdAndUserId(folder.getId(), userId);
    quizFolderRepository.delete(folder);
  }

  private QuizFolder loadOwnedFolder(String userId, String folderId) {
    return quizFolderRepository
        .findByIdAndUserId(hashUtil.decode(folderId), userId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.FOLDER_NOT_FOUND));
  }

  private String validateName(String name) {
    if (name == null) {
      throw new CustomException(ExceptionMessage.FOLDER_NAME_INVALID);
    }
    String trimmed = name.trim();
    if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
      throw new CustomException(ExceptionMessage.FOLDER_NAME_INVALID);
    }
    return trimmed;
  }
}
