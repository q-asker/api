package com.icc.qasker.domain.quizset.application.generation.support;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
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
public class QuizQueryService {

  private final ProblemSetRepository problemSetRepository;
  private final ProblemRepository problemRepository;

  public ProblemSet getProblemSetBySessionId(String sessionId) {
    return problemSetRepository
        .findFirstBySessionIdOrderByCreatedAtDesc(sessionId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
  }

  /** {@code lastNumber}보다 뒤에 저장된 문항을 번호 순으로 읽는다. */
  public List<Problem> findProblemsAfter(Long problemSetId, int lastNumber) {
    return problemRepository.findRemainingProblems(problemSetId, lastNumber);
  }
}
