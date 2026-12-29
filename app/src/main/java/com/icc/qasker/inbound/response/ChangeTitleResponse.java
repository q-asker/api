package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizset.usecase.ChangeProblemSetTitleUseCase;

public record ChangeTitleResponse(String title) {

  public static ChangeTitleResponse from(ChangeProblemSetTitleUseCase.Output output) {
    return new ChangeTitleResponse(output.title());
  }
}
