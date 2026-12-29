package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트 제목을 바꾼다. */
@Component
@RequiredArgsConstructor
public class ChangeProblemSetTitleUseCase {

  private final ProblemSetService problemSetService;

  public ChangeTitleResponse invoke(String userId, String problemSetId, String title) {
    return new ChangeTitleResponse(
        problemSetService.changeProblemSetTitle(userId, problemSetId, title));
  }

  public record ChangeTitleResponse(String title) {}
}
