package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.model.HistoryScope;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.domain.quizset.model.ProblemSetSummary;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 풀이 기록 목록을 조회한다. */
@Component
@RequiredArgsConstructor
public class GetHistoryListUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;

  @Transactional(readOnly = true)
  public Output invoke(Input input) {
    Page<QuizHistory> historyPage =
        quizHistoryQueryService.findHistoryPage(
            input.userId(), input.scope(), input.folderId(), input.page(), input.size());

    List<QuizHistory> histories = historyPage.getContent();
    if (histories.isEmpty()) {
      return new Output(
          List.of(),
          historyPage.getTotalElements(),
          historyPage.getTotalPages(),
          historyPage.getNumber(),
          historyPage.getSize());
    }

    List<Long> problemSetIds =
        histories.stream().map(QuizHistory::getProblemSetId).distinct().toList();
    Map<Long, ProblemSetSummary> problemSetMap =
        quizHistoryQueryService.findProblemSets(problemSetIds);

    // 미분류 기록은 폴더 조회 대상 아님
    List<Long> folderIds =
        histories.stream()
            .map(QuizHistory::getFolderId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    Map<Long, QuizFolder> folderMap = quizHistoryQueryService.findFolders(folderIds);

    List<HistorySummary> content =
        histories.stream()
            .map(
                history -> {
                  ProblemSetSummary problemSet = problemSetMap.get(history.getProblemSetId());
                  if (problemSet == null) {
                    return null;
                  }
                  QuizFolder folder =
                      history.getFolderId() == null ? null : folderMap.get(history.getFolderId());
                  return toSummary(history, problemSet, folder == null ? null : folder.getName());
                })
            .filter(Objects::nonNull)
            .toList();

    return new Output(
        content,
        historyPage.getTotalElements(),
        historyPage.getTotalPages(),
        historyPage.getNumber(),
        historyPage.getSize());
  }

  /**
   * folderName은 미분류면 null.
   *
   * <p>{@code takenAt}은 완료 시각이다. 오답 모아풀기가 미완료 기록을 폴더에 만들기 때문에, 기록 생성 시각을 쓰면 아직 풀지도 않은 문제집에 완료일이
   * 찍힌다. 완료하지 않은 기록은 완료 시각이 없으므로 null이다.
   */
  private HistorySummary toSummary(
      QuizHistory history, ProblemSetSummary problemSet, String folderName) {
    boolean completed =
        switch (history.getStatus()) {
          case COMPLETED -> true;
          case INCOMPLETE -> false;
        };
    return new HistorySummary(
        problemSet.id(),
        history.getTitle(),
        problemSet.createdAt(),
        history.getId(),
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        completed,
        history.getScore(),
        history.getCompletedAt(),
        history.getFolderId(),
        folderName,
        problemSet.origin());
  }

  public record Input(String userId, HistoryScope scope, Long folderId, int page, int size) {}

  public record Output(
      List<HistorySummary> content, long totalCount, int totalPages, int currentPage, int size) {}

  public record HistorySummary(
      Long problemSetId,
      String title,
      Instant createdAt,
      Long historyId,
      QuizType quizType,
      int totalCount,
      boolean completed,
      Integer score,
      Instant takenAt,
      Long folderId,
      String folderName,
      ProblemSetOrigin origin) {}
}
