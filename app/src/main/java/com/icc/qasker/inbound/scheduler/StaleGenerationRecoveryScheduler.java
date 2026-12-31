package com.icc.qasker.inbound.scheduler;

import com.icc.qasker.domain.quizset.usecase.PurgeStaleProblemSetsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 방치된 ProblemSet을 주기적으로 정리한다. 실제 정리 로직은 {@link PurgeStaleProblemSetsUseCase}에 있고 여기서는 주기 발화만 담당한다.
 * local 프로파일에서는 타이머를 비활성화해 로컬 데이터를 백그라운드에서 지우지 않는다.
 */
@Slf4j
@Component
@Profile("!local")
@RequiredArgsConstructor
public class StaleGenerationRecoveryScheduler {

  private final PurgeStaleProblemSetsUseCase purgeStaleProblemSetsUseCase;

  @Scheduled(fixedRate = 60_000)
  public void deleteStaleProblemSets() {
    int purged = purgeStaleProblemSetsUseCase.invoke().purged();
    if (purged > 0) {
      log.warn("[방치 ProblemSet 정리] FAILED/GENERATING 15분 초과 삭제 count={}", purged);
    }
  }
}
