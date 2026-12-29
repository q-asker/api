package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizset.usecase.ChangeProblemSetTitleUseCase;
import com.icc.qasker.util.HashUtil;
import jakarta.validation.constraints.Size;

public record ChangeTitleRequest(@Size(max = 100, message = "title은 100자 이하여야합니다.") String title) {

  public ChangeProblemSetTitleUseCase.Input toInput(
      String userId, String problemSetId, HashUtil hashUtil) {
    return new ChangeProblemSetTitleUseCase.Input(userId, hashUtil.decode(problemSetId), title);
  }
}
