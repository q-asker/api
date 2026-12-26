package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.repository.FolderCount;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizFolderQueryService {

  private final QuizFolderRepository quizFolderRepository;
  private final QuizHistoryRepository quizHistoryRepository;

  public List<QuizFolder> findFolders(String userId) {
    return quizFolderRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
  }

  /** 폴더 id → 그 폴더에 속한 기록 수. 기록이 없는 폴더는 키가 없다. */
  public Map<Long, Long> countHistoriesByFolder(String userId) {
    return quizHistoryRepository.countGroupedByFolder(userId).stream()
        .collect(Collectors.toMap(FolderCount::getFolderId, FolderCount::getCount));
  }

  /** 어느 폴더에도 속하지 않은 기록 수(미분류). */
  public long countUnclassifiedHistories(String userId) {
    return quizHistoryRepository.countByUserIdAndFolderIdIsNull(userId);
  }
}
