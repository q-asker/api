package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizFolderQueryService;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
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

  @Transactional(readOnly = true)
  public Output invoke(Input input) {
    List<QuizFolder> folders = quizFolderQueryService.findFolders(input.userId());
    Map<Long, Long> countMap = quizFolderQueryService.countHistoriesByFolder(input.userId());

    List<FolderSummary> summaries =
        folders.stream()
            .map(
                f ->
                    new FolderSummary(f.getId(), f.getName(), countMap.getOrDefault(f.getId(), 0L)))
            .toList();

    long unclassifiedCount = quizFolderQueryService.countUnclassifiedHistories(input.userId());
    return new Output(summaries, unclassifiedCount);
  }

  public record Input(String userId) {}

  /** 폴더 목록. unclassifiedCount는 어느 폴더에도 속하지 않은 기록 수(미분류). */
  public record Output(List<FolderSummary> folders, long unclassifiedCount) {}

  /** 폴더 목록 항목. count는 해당 폴더에 속한 기록 수. */
  public record FolderSummary(Long folderId, String name, long count) {}
}
