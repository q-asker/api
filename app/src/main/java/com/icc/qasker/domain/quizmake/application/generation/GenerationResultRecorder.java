package com.icc.qasker.domain.quizmake.application.generation;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.outbound.slack.GenerationSlackNotifier;
import com.icc.qasker.outbound.slack.request.SlackGenerationRequest;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/** 퀴즈 생성 결과에 대한 Slack 알림 + Prometheus 메트릭을 통합 기록한다. */
@Component
public class GenerationResultRecorder {

  private final GenerationSlackNotifier slackNotifier;
  private final MeterRegistry registry;

  public GenerationResultRecorder(GenerationSlackNotifier slackNotifier, MeterRegistry registry) {
    this.slackNotifier = slackNotifier;
    this.registry = registry;

    // 모든 QuizType × outcome/metric 조합을 미리 등록
    for (QuizType qt : QuizType.values()) {
      String type = qt.name();
      for (String outcome : new String[] {"success", "partial", "fail"}) {
        Counter.builder("quiz.generation.outcome")
            .tag("outcome", outcome)
            .tag("quiz_type", type)
            .register(registry);
      }
      for (int quizCount : new int[] {5, 10, 15, 20, 25}) {
        Counter.builder("quiz.generation.requests")
            .description("퀴즈 생성 요청 횟수 (타입+문제수별)")
            .tag("quiz_type", type)
            .tag("quiz_count", String.valueOf(quizCount))
            .register(registry);
      }
    }
  }

  public void recordSuccess(
      Long problemSetId, QuizType quizType, long generatedCount, long ttfqMs, long ttlqMs) {
    slackNotifier.notify(
        SlackGenerationRequest.ofSuccess(problemSetId, quizType, generatedCount, ttfqMs, ttlqMs));
    incrementOutcome("success", quizType);
  }

  public void recordPartialSuccess(
      Long problemSetId,
      QuizType quizType,
      long generatedCount,
      long quizCount,
      long ttfqMs,
      long ttlqMs) {
    slackNotifier.notify(
        SlackGenerationRequest.ofPartialSuccess(
            problemSetId, quizType, generatedCount, quizCount, ttfqMs, ttlqMs));
    incrementOutcome("partial", quizType);
  }

  public void recordError(Long problemSetId, QuizType quizType, String errorMessage) {
    slackNotifier.notify(SlackGenerationRequest.ofError(problemSetId, errorMessage));
    incrementOutcome("fail", quizType);
  }

  /** 퀴즈 타입 + 문제 수별 요청 횟수를 기록한다. finalize 결과와 무관하게 호출된다. */
  public void recordQuizCounts(QuizType quizType, long quizCount) {
    String type = quizType.name();
    String count = String.valueOf(quizCount);

    // 퀴즈 타입 + 문제 수별 요청 횟수 (예: MULTIPLE/10문제 → 20회)
    Counter.builder("quiz.generation.requests")
        .description("퀴즈 생성 요청 횟수 (타입+문제수별)")
        .tag("quiz_type", type)
        .tag("quiz_count", count)
        .register(registry)
        .increment();
  }

  private void incrementOutcome(String outcome, QuizType quizType) {
    Counter.builder("quiz.generation.outcome")
        .tag("outcome", outcome)
        .tag("quiz_type", quizType.name())
        .register(registry)
        .increment();
  }
}
