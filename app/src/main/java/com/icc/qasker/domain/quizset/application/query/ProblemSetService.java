package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.quizset.exception.ProblemSetNotFoundException;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ProblemSetService {

  private final ProblemSetRepository problemSetRepository;

  public ProblemSet getProblemSet(long problemSetId) {
    return problemSetRepository
        .findById(problemSetId)
        .orElseThrow(() -> new ProblemSetNotFoundException());
  }

  /** 소유자 확인 후 제목을 바꾸고 바뀐 세트를 돌려준다. */
  @Transactional
  public ProblemSet changeProblemSetTitle(String userId, long problemSetId, String title) {
    ProblemSet ps = getProblemSet(problemSetId);
    ps.changeTitle(userId, title);
    return ps;
  }
}
