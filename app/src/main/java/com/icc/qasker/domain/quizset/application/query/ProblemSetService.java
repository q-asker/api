package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizset.dto.ferequest.ChangeTitleRequest;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import com.icc.qasker.util.HashUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ProblemSetService {

  private final ProblemSetRepository problemSetRepository;
  private final HashUtil hashUtil;

  public ProblemSet getProblemSetByEncodedId(String problemSetId) {
    Assert.hasText(problemSetId, "problemSetId must not be blank");
    return getProblemSetEntityByEncoded(problemSetId);
  }

  /** 소유자 확인 후 제목을 바꾸고 바뀐 제목을 돌려준다. */
  @Transactional
  public String changeProblemSetTitle(
      String userId, String problemSetId, ChangeTitleRequest request) {
    ProblemSet ps = getProblemSetEntityByEncoded(problemSetId);
    if (ps.getUserId() == null || !ps.getUserId().equals(userId)) {
      throw new CustomException(ExceptionMessage.NOT_ENOUGH_ACCESS);
    }
    ps.updateTitle(request.title());
    return ps.getTitle();
  }

  private ProblemSet getProblemSetEntityByEncoded(String encodedId) {
    long id = hashUtil.decode(encodedId);
    return problemSetRepository
        .findById(id)
        .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
  }
}
