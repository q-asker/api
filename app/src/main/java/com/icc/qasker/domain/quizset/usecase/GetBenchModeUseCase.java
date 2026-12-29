package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.bench.ExplanationReviewBench;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 로컬 벤치: 현재 실행 바이너리가 인핸스먼트 계측 빌드인지(질문 JSON 지연 로딩 활성) 반환한다. */
@Profile("local")
@Component
@RequiredArgsConstructor
public class GetBenchModeUseCase {

  private final ExplanationReviewBench explanationReviewBench;

  public Output invoke() {
    return new Output(explanationReviewBench.isEnhanced());
  }

  public record Output(boolean enhanced) {}
}
