package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.dto.ferequest.HistoryScope;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.util.HashUtil;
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
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public HistoryPageResponse invoke(
      String userId, HistoryScope scope, String folderId, int page, int size) {
    Page<QuizHistory> historyPage =
        quizHistoryQueryService.findHistoryPage(userId, scope, folderId, page, size);

    List<QuizHistory> histories = historyPage.getContent();
    if (histories.isEmpty()) {
      return new HistoryPageResponse(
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

    // 미분류 기록은 폴더명 조회 대상 아님
    List<Long> folderIds =
        histories.stream()
            .map(QuizHistory::getFolderId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    Map<Long, String> folderNameMap = quizHistoryQueryService.findFolderNames(folderIds);

    List<HistorySummaryResponse> content =
        histories.stream()
            .map(
                history -> {
                  ProblemSetSummary problemSet = problemSetMap.get(history.getProblemSetId());
                  if (problemSet == null) {
                    return null;
                  }
                  String folderName =
                      history.getFolderId() == null
                          ? null
                          : folderNameMap.get(history.getFolderId());
                  return toSummary(history, problemSet, folderName);
                })
            .filter(Objects::nonNull)
            .toList();

    return new HistoryPageResponse(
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
  private HistorySummaryResponse toSummary(
      QuizHistory history, ProblemSetSummary problemSet, String folderName) {
    boolean completed =
        switch (history.getStatus()) {
          case COMPLETED -> true;
          case INCOMPLETE -> false;
        };
    String folderId = history.getFolderId() == null ? null : hashUtil.encode(history.getFolderId());
    return new HistorySummaryResponse(
        hashUtil.encode(problemSet.id()),
        history.getTitle(),
        problemSet.createdAt(),
        hashUtil.encode(history.getId()),
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        completed,
        history.getScore(),
        history.getCompletedAt(),
        folderId,
        folderName,
        problemSet.origin());
  }

  /** 히스토리 목록 페이지네이션 응답 */
  public record HistoryPageResponse(
      List<HistorySummaryResponse> content,
      long totalCount,
      int totalPages,
      int currentPage,
      int size) {}

  public record HistorySummaryResponse(
      String problemSetId,
      String title,
      Instant createdAt,
      String historyId,
      QuizType quizType,
      int totalCount,
      boolean completed,
      Integer score,
      Instant takenAt,
      String folderId,
      String folderName,
      ProblemSetOrigin origin) {}
}
