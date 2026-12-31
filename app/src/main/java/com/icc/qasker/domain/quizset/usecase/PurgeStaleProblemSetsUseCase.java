package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.recovery.StaleGenerationRecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 방치된 ProblemSet 을 한 번 정리한다. */
@Component
@RequiredArgsConstructor
public class PurgeStaleProblemSetsUseCase {

  private final StaleGenerationRecoveryService staleGenerationRecoveryService;

  public Output invoke() {
    return new Output(staleGenerationRecoveryService.purgeStaleProblemSets());
  }

  public record Output(int purged) {}
}
