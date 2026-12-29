package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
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
        .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
  }

  /** 소유자 확인 후 제목을 바꾸고 바뀐 제목을 돌려준다. */
  @Transactional
  public String changeProblemSetTitle(String userId, long problemSetId, String title) {
    ProblemSet ps = getProblemSet(problemSetId);
    if (ps.getUserId() == null || !ps.getUserId().equals(userId)) {
      throw new CustomException(ExceptionMessage.NOT_ENOUGH_ACCESS);
    }
    ps.updateTitle(title);
    return ps.getTitle();
  }
}
