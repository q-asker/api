package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.ai.model.EssayGradingResult;
import com.icc.qasker.domain.quizhistory.application.EssayGradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** ESSAY 문항을 채점한다. */
@Component
@RequiredArgsConstructor
public class GradeEssayUseCase {

  private final EssayGradeService essayGradeService;

  public EssayGradingResult invoke(
      String userId, String problemSetId, int problemNumber, String textAnswer, int attemptCount) {
    return essayGradeService.grade(userId, problemSetId, problemNumber, textAnswer, attemptCount);
  }
}
