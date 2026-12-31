package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizset.usecase.CleanupBenchUseCase;
import com.icc.qasker.domain.quizset.usecase.GetBenchModeUseCase;
import com.icc.qasker.domain.quizset.usecase.RunBenchUseCase;
import com.icc.qasker.domain.quizset.usecase.RunProjectionBenchUseCase;
import com.icc.qasker.domain.quizset.usecase.SeedBenchUseCase;
import com.icc.qasker.inbound.response.BenchCleanupResponse;
import com.icc.qasker.inbound.response.BenchModeResponse;
import com.icc.qasker.inbound.response.BenchProjectionRunResponse;
import com.icc.qasker.inbound.response.BenchRunResponse;
import com.icc.qasker.inbound.response.BenchSeedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로컬 전용 explanation-review 리소스 벤치 훅(인증 불필요, {@code @Profile("local")}). 시드·측정·원복은 엔드포인트별 유스케이스가
 * 수행한다. HTTP 호출은 seed/run/cleanup 3회뿐이라 레이트리밋을 피한다.
 */
@Profile("local")
@RestController
@RequiredArgsConstructor
@RequestMapping("/dev/bench/explanation-review")
public class ExplanationReviewBenchController {

  private final GetBenchModeUseCase getBenchModeUseCase;
  private final SeedBenchUseCase seedBenchUseCase;
  private final RunBenchUseCase runBenchUseCase;
  private final RunProjectionBenchUseCase runProjectionBenchUseCase;
  private final CleanupBenchUseCase cleanupBenchUseCase;

  /** 현재 실행 바이너리가 인핸스먼트 계측 빌드인지(질문 JSON 지연 로딩 활성) 반환한다. */
  @GetMapping("/mode")
  public BenchModeResponse mode() {
    return BenchModeResponse.from(getBenchModeUseCase.invoke());
  }

  /** 세트에 큰 질문 JSON + 정형 해설(형식 통과 → 마킹 없음, 읽기 격리)을 가진 품질 로그 N행을 시드한다. */
  @PostMapping("/seed")
  public BenchSeedResponse seed(
      @RequestParam long setId,
      @RequestParam(defaultValue = "1000") int n,
      @RequestParam(defaultValue = "4000") int questionChars,
      @RequestParam(defaultValue = "600") int explanationChars) {
    seedBenchUseCase.invoke(new SeedBenchUseCase.Input(setId, n, questionChars, explanationChars));
    return new BenchSeedResponse(n, setId);
  }

  /** 현재 방식: 엔티티 로드(계측 ON이면 질문 JSON 지연) → 검증 → 미달분 더티 마킹(per-row UPDATE). */
  @PostMapping("/run")
  public BenchRunResponse run(
      @RequestParam long setId, @RequestParam(defaultValue = "1") int iterations) {
    return BenchRunResponse.from(
        runBenchUseCase.invoke(new RunBenchUseCase.Input(setId, iterations)));
  }

  /** 대안: 프로젝션(해설 컬럼만 SELECT — 인핸스먼트 불필요) → 검증 → 미달분 단일 CASE UPDATE(벌크·한 쿼리). */
  @PostMapping("/run-projection")
  public BenchProjectionRunResponse runProjection(
      @RequestParam long setId, @RequestParam(defaultValue = "1") int iterations) {
    return BenchProjectionRunResponse.from(
        runProjectionBenchUseCase.invoke(new RunProjectionBenchUseCase.Input(setId, iterations)));
  }

  /** 시드 데이터를 삭제해 원복한다. */
  @PostMapping("/cleanup")
  public BenchCleanupResponse cleanup(@RequestParam long setId) {
    return BenchCleanupResponse.from(
        cleanupBenchUseCase.invoke(new CleanupBenchUseCase.Input(setId)));
  }
}
