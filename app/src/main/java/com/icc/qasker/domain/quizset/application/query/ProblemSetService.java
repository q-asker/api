package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.quizset.exception.ProblemSetNotFoundException;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ProblemSetService {

  private final ProblemSetRepository problemSetRepository;
  private final ProblemRepository problemRepository;

  public ProblemSet getProblemSet(long problemSetId) {
    return problemSetRepository
        .findById(problemSetId)
        .orElseThrow(() -> new ProblemSetNotFoundException());
  }

  public ProblemSet getProblemSetBySessionId(String sessionId) {
    return problemSetRepository
        .findFirstBySessionIdOrderByCreatedAtDesc(sessionId)
        .orElseThrow(() -> new ProblemSetNotFoundException());
  }

  /** {@code lastNumber}보다 뒤에 저장된 문항을 번호 순으로 읽는다. */
  public List<Problem> findProblemsAfter(Long problemSetId, int lastNumber) {
    return problemRepository.findRemainingProblems(problemSetId, lastNumber);
  }

  /**
   * 세트의 문항을 해설까지 읽어 온다. 해설 경로는 explanation_content 를 전량 읽으므로 @EntityGraph 로 lazy 그룹을 한 쿼리에 eager
   * 조회(N+1 제거)한다.
   */
  public List<Problem> findProblemsWithExplanation(long problemSetId) {
    return problemRepository.findExplanationsBySetId(problemSetId);
  }

  /** 소유자 확인 후 제목을 바꾸고 바뀐 세트를 돌려준다. */
  @Transactional
  public ProblemSet changeProblemSetTitle(String userId, long problemSetId, String title) {
    ProblemSet ps = getProblemSet(problemSetId);
    ps.changeTitle(userId, title);
    return ps;
  }
}
