package com.icc.qasker.domain.quizhistory.application.mock;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.application.SaveHistoryCommand;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 부하 트레이스용 quiz-history 커맨드 mock(@Profile("mock & !mockai")). 모든 write를 자기정리(save→delete)
 * throwaway로 순증 0으로 태운다. problemSetId는 FK가 없는 일반 컬럼이라 실 데이터와 겹치지 않는 sentinel({@code 0})을 써 unique
 * 충돌을 피한다.
 */
@Service
@Primary
@Profile("mock & !mockai")
public class MockQuizHistoryCommandService extends QuizHistoryCommandService {

  /** 실 (user_id, problem_set_id) 행과 겹치지 않는 throwaway 전용 problemSetId(실 값은 모두 양수). */
  private static final Long SENTINEL_PROBLEM_SET_ID = 0L;

  private final QuizHistoryRepository quizHistoryRepository;

  public MockQuizHistoryCommandService(
      QuizHistoryRepository quizHistoryRepository,
      QuizFolderRepository quizFolderRepository,
      ProblemSetReadService problemSetReadService,
      QuizHistoryQueryService quizHistoryQueryService) {
    super(
        quizHistoryRepository,
        quizFolderRepository,
        problemSetReadService,
        quizHistoryQueryService);
    this.quizHistoryRepository = quizHistoryRepository;
  }

  @Override
  public QuizHistory initHistory(String userId, long problemSetId, String title) {
    return selfCleanWrite(userId, title);
  }

  @Override
  public QuizHistory saveHistory(String userId, SaveHistoryCommand command) {
    return selfCleanWrite(userId, command.title());
  }

  @Override
  // 상위 클래스 메서드의 @Transactional 이 상속되지 않도록 비트랜잭션을 명시한다 — save·delete가 각자 리포지토리 트랜잭션으로 돈다.
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void updateHistoryTitle(String userId, long historyId, String title) {
    selfCleanWrite(userId, title);
  }

  @Override
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void assignFolder(String userId, long historyId, Long folderId) {
    selfCleanWrite(userId, "mock");
  }

  @Override
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void deleteAllHistory(String userId) {
    selfCleanWrite(userId, "mock");
  }

  @Override
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void deleteHistory(String userId, long historyId) {
    selfCleanWrite(userId, "mock");
  }

  /** throwaway QuizHistory를 save→delete하고 돌려준다(순증 0). */
  @Transactional
  public QuizHistory selfCleanWrite(String userId, String title) {
    QuizHistory history =
        QuizHistory.builder()
            .userId(userId)
            .problemSetId(SENTINEL_PROBLEM_SET_ID)
            .title(title)
            .build();
    quizHistoryRepository.save(history);
    quizHistoryRepository.delete(history);
    return history;
  }
}
