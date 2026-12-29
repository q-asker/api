package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.recovery.StaleGenerationRecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 부하 테스트용 스테일 생성 정리 1회 실행 유스케이스. {@code local} 프로파일에서만 빈으로 등록된다. */
@Component
@Profile("local")
@RequiredArgsConstructor
public class PurgeStaleProblemSetsUseCase {

  private final StaleGenerationRecoveryService staleGenerationRecoveryService;

  public Output invoke() {
    return new Output(staleGenerationRecoveryService.purgeStaleProblemSets());
  }

  public record Output(int purged) {}
}
