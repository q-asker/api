package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExplanationService {

  private final ProblemRepository problemRepository;
  private final ProblemSetRepository problemSetRepository;

  /**
   * 세트의 문항을 해설까지 읽어 온다. 해설 경로는 explanation_content 를 전량 읽으므로 @EntityGraph 로 lazy 그룹을 한 쿼리에 eager
   * 조회(N+1 제거)한다.
   */
  public List<Problem> findProblemsWithExplanation(long problemSetId) {
    return problemRepository.findExplanationsBySetId(problemSetId);
  }

  public ProblemSet getProblemSet(long problemSetId) {
    return problemSetRepository
        .findById(problemSetId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
  }
}
