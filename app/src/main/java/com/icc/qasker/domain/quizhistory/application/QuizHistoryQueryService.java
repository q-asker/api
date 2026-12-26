package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizhistory.dto.ferequest.HistoryScope;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.repository.EssayGradeLogRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizHistoryQueryService {

  private final QuizHistoryRepository quizHistoryRepository;
  private final QuizFolderRepository quizFolderRepository;
  private final EssayGradeLogRepository essayGradeLogRepository;
  private final ProblemSetReadService problemSetReadService;
  private final HashUtil hashUtil;

  /** 사용자가 이 문제 세트를 푼 기록. */
  public Optional<QuizHistory> findHistory(String userId, String problemSetId) {
    return quizHistoryRepository.findByUserIdAndProblemSetId(userId, hashUtil.decode(problemSetId));
  }

  /** 페이지 단위로 히스토리 조회 (탐색 범위 3종: 전체/미분류/특정 폴더). */
  public Page<QuizHistory> findHistoryPage(
      String userId, HistoryScope scope, String folderId, int page, int size) {
    Pageable pageable = Pageable.ofSize(size).withPage(page);
    return switch (scope) {
      case ALL -> quizHistoryRepository.findAllByUserIdOrderByCreatedAtDesc(userId, pageable);
      case UNCLASSIFIED ->
          quizHistoryRepository.findAllByUserIdAndFolderIdIsNullOrderByCreatedAtDesc(
              userId, pageable);
      case FOLDER -> {
        if (folderId == null || folderId.isBlank()) {
          throw new CustomException(HttpStatus.BAD_REQUEST, "folderId가 필요합니다.");
        }
        yield quizHistoryRepository.findAllByUserIdAndFolderIdOrderByCreatedAtDesc(
            userId, hashUtil.decode(folderId), pageable);
      }
    };
  }

  /** ProblemSet IN 쿼리 1번으로 일괄 조회해 id 로 찾게 한다. */
  public Map<Long, ProblemSetSummary> findProblemSets(List<Long> problemSetIds) {
    return problemSetReadService.findProblemSetsByIds(problemSetIds).stream()
        .collect(Collectors.toMap(ProblemSetSummary::id, Function.identity()));
  }

  /** 폴더명 IN 쿼리 1번으로 일괄 조회해 id 로 찾게 한다. 조회할 폴더가 없으면 쿼리하지 않는다. */
  public Map<Long, String> findFolderNames(List<Long> folderIds) {
    return folderIds.isEmpty()
        ? Map.of()
        : quizFolderRepository.findAllById(folderIds).stream()
            .collect(Collectors.toMap(QuizFolder::getId, QuizFolder::getName));
  }

  /** 본인 기록만 돌려준다. 남의 기록이거나 없으면 QUIZ_HISTORY_NOT_FOUND. */
  public QuizHistory getOwnedHistory(String userId, String historyId) {
    long id = hashUtil.decode(historyId);
    return quizHistoryRepository
        .findById(id)
        .filter(h -> h.getUserId().equals(userId))
        .orElseThrow(() -> new CustomException(ExceptionMessage.QUIZ_HISTORY_NOT_FOUND));
  }

  public ProblemSetSummary getProblemSet(Long problemSetId) {
    return problemSetReadService
        .findProblemSetById(problemSetId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
  }

  public List<ProblemDetail> findProblems(Long problemSetId) {
    return problemSetReadService.findProblemsByProblemSetId(problemSetId);
  }

  /** 문제 번호 → 그 문제의 최신 채점 결과. */
  public Map<Integer, EssayGradeLog> findLatestGradeLogs(String userId, Long problemSetId) {
    return essayGradeLogRepository.findLatestByUserIdAndProblemSetId(userId, problemSetId).stream()
        .collect(Collectors.toMap(EssayGradeLog::getProblemNumber, Function.identity()));
  }
}
