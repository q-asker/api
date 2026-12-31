package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트 제목을 바꾼다. */
@Component
@RequiredArgsConstructor
public class ChangeProblemSetTitleUseCase {

  private final ProblemSetService problemSetService;

  public Output invoke(Input input) {
    ProblemSet problemSet =
        problemSetService.changeProblemSetTitle(
            input.userId(), input.problemSetId(), input.title());
    return new Output(problemSet.getTitle());
  }

  public record Input(String userId, long problemSetId, String title) {}

  public record Output(String title) {}
}
