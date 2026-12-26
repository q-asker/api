package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderQueryService;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 기록 폴더 목록을 조회한다. */
@Component
@RequiredArgsConstructor
public class GetFoldersUseCase {

  private final QuizFolderQueryService quizFolderQueryService;
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public FolderListResponse invoke(String userId) {
    List<QuizFolder> folders = quizFolderQueryService.findFolders(userId);
    Map<Long, Long> countMap = quizFolderQueryService.countHistoriesByFolder(userId);

    List<FolderSummaryResponse> summaries =
        folders.stream()
            .map(
                f ->
                    new FolderSummaryResponse(
                        hashUtil.encode(f.getId()),
                        f.getName(),
                        countMap.getOrDefault(f.getId(), 0L)))
            .toList();

    long unclassifiedCount = quizFolderQueryService.countUnclassifiedHistories(userId);
    return new FolderListResponse(summaries, unclassifiedCount);
  }

  /** 폴더 목록 응답. unclassifiedCount는 어느 폴더에도 속하지 않은 기록 수(미분류). */
  public record FolderListResponse(List<FolderSummaryResponse> folders, long unclassifiedCount) {}

  /** 폴더 목록 항목. count는 해당 폴더에 속한 기록 수. */
  public record FolderSummaryResponse(String folderId, String name, long count) {}
}
