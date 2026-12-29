package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트 제목을 바꾼다. */
@Component
@RequiredArgsConstructor
public class ChangeProblemSetTitleUseCase {

  private final ProblemSetService problemSetService;

  public String invoke(String userId, long problemSetId, String title) {
    return problemSetService.changeProblemSetTitle(userId, problemSetId, title);
  }
}
