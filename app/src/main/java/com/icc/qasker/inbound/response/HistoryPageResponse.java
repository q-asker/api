package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryListUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryListUseCase.HistorySummary;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.util.HashUtil;
import java.time.Instant;
import java.util.List;

/** 히스토리 목록 페이지네이션 응답 */
public record HistoryPageResponse(
    List<HistorySummaryResponse> content,
    long totalCount,
    int totalPages,
    int currentPage,
    int size) {

  public static HistoryPageResponse from(GetHistoryListUseCase.Output page, HashUtil hashUtil) {
    return new HistoryPageResponse(
        page.content().stream().map(h -> HistorySummaryResponse.from(h, hashUtil)).toList(),
        page.totalCount(),
        page.totalPages(),
        page.currentPage(),
        page.size());
  }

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
      ProblemSetOrigin origin) {

    private static HistorySummaryResponse from(HistorySummary history, HashUtil hashUtil) {
      return new HistorySummaryResponse(
          hashUtil.encode(history.problemSetId()),
          history.title(),
          history.createdAt(),
          hashUtil.encode(history.historyId()),
          history.quizType(),
          history.totalCount(),
          history.completed(),
          history.score(),
          history.takenAt(),
          history.folderId() == null ? null : hashUtil.encode(history.folderId()),
          history.folderName(),
          history.origin());
    }
  }
}
