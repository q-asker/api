package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.model.AnswerSheet;
import com.icc.qasker.domain.quizhistory.model.EssayGradeLog;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizHistoryCommandService {

  private final QuizHistoryRepository quizHistoryRepository;
  private final QuizFolderRepository quizFolderRepository;
  private final ProblemSetReadService problemSetReadService;
  private final QuizHistoryQueryService quizHistoryQueryService;

  public Long initHistory(String userId, long problemSetId, String title) {
    QuizHistory quizHistory =
        QuizHistory.builder().userId(userId).problemSetId(problemSetId).title(title).build();

    try {
      quizHistoryRepository.save(quizHistory);
    } catch (DataIntegrityViolationException e) {
      quizHistory =
          quizHistoryRepository
              .findByUserIdAndProblemSetId(userId, problemSetId)
              .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
    }
    return quizHistory.getId();
  }

  public Long saveHistory(String userId, SaveHistoryCommand command) {
    Long problemSetId = command.problemSetId();
    int score = resolveScore(userId, problemSetId, command);

    QuizHistory history = findOrCreateHistory(userId, problemSetId, command.title());
    history.completeQuiz(command.answers(), score, command.totalTime());
    quizHistoryRepository.save(history);
    return history.getId();
  }

  /**
   * (user, problemSet) 이력 행을 찾거나 없으면 생성한다. 같은 세트의 결과 화면이 병렬로 열려 이력 저장이 동시에 일어나면 둘 다 INSERT를 시도해 유니크
   * 제약 {@code (user_id, problem_set_id)}에 걸릴 수 있는데, 충돌을 재조회로 흡수해 500 대신 먼저 만들어진 행을 재사용한다({@link
   * #initHistory}와 동일 패턴).
   *
   * <p>메서드-레벨 {@code @Transactional}을 두지 않는 것이 핵심이다 — 각 리포지토리 호출이 독립 트랜잭션이라 한 요청의 INSERT 충돌이 이 흐름을
   * 오염시키지 않아 이어지는 재조회가 정상 동작한다(같은 트랜잭션 안에서 잡으면 rollback-only로 오염돼 재조회가 실패한다). 이후 {@code
   * completeQuiz} 변경은 호출부의 명시적 {@code save}(merge)로 영속한다.
   */
  private QuizHistory findOrCreateHistory(String userId, Long problemSetId, String title) {
    return quizHistoryRepository
        .findByUserIdAndProblemSetId(userId, problemSetId)
        .orElseGet(
            () -> {
              try {
                return quizHistoryRepository.save(
                    QuizHistory.builder()
                        .userId(userId)
                        .problemSetId(problemSetId)
                        .title(title)
                        .build());
              } catch (DataIntegrityViolationException e) {
                return quizHistoryRepository
                    .findByUserIdAndProblemSetId(userId, problemSetId)
                    .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
              }
            });
  }

  /**
   * 저장할 점수를 정한다. 서술형은 문항별 최신 채점 점수의 합(채점한 적 없는 문항은 0점), 그 외 유형은 맞힌 문항 수다. 세트가 지워져 정답이 없으면 요청의 점수를
   * 쓴다.
   */
  private int resolveScore(String userId, Long problemSetId, SaveHistoryCommand command) {
    ProblemSetSummary problemSet =
        problemSetReadService.findProblemSetById(problemSetId).orElse(null);
    if (problemSet == null) {
      return command.score();
    }
    if (problemSet.quizType() == QuizType.ESSAY) {
      return quizHistoryQueryService.findLatestGradeLogs(userId, problemSetId).values().stream()
          .mapToInt(EssayGradeLog::getTotalScore)
          .sum();
    }
    return AnswerSheet.from(command.answers())
        .countCorrect(
            problemSet.quizType(), problemSetReadService.findProblemsByProblemSetId(problemSetId));
  }

  @Transactional
  public void updateHistoryTitle(String userId, long historyId, String title) {
    QuizHistory history =
        quizHistoryRepository
            .findByIdAndUserId(historyId, userId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.QUIZ_HISTORY_NOT_FOUND));
    history.updateTitle(title);
  }

  @Transactional
  public void assignFolder(String userId, long historyId, Long folderId) {
    QuizHistory history =
        quizHistoryRepository
            .findByIdAndUserId(historyId, userId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.QUIZ_HISTORY_NOT_FOUND));

    Long targetFolderId = null;
    if (folderId != null) {
      targetFolderId =
          quizFolderRepository
              .findByIdAndUserId(folderId, userId)
              .orElseThrow(() -> new CustomException(ExceptionMessage.FOLDER_NOT_FOUND))
              .getId();
    }
    history.assignFolder(targetFolderId);
  }

  @Transactional
  public void deleteAllHistory(String userId) {
    quizHistoryRepository.deleteAllByUserId(userId);
  }

  @Transactional
  public void deleteHistory(String userId, long historyId) {
    quizHistoryRepository.deleteByIdAndUserId(historyId, userId);
  }
}
