package com.icc.qasker.outbound.slack.request;

import com.icc.qasker.domain.common.model.QuizType;

/**
 * 퀴즈 생성 결과 알림.
 *
 * @param title 첫 줄
 * @param problemSetId 링크를 걸 문제집
 * @param details 문제집 링크 아래에 붙는 내용
 */
public record SlackGenerationRequest(String title, Long problemSetId, String details) {

  public static SlackGenerationRequest ofSuccess(
      Long problemSetId, QuizType quizType, long generatedCount, long ttfqMs, long ttlqMs) {
    return new SlackGenerationRequest(
        "✅ [퀴즈 생성 완료 알림]",
        problemSetId,
        """
        퀴즈 타입: %s
        문제 수: %d
        TTFQ: %s
        TTLQ: %s
        """
            .formatted(quizType, generatedCount, formatTime(ttfqMs), formatTime(ttlqMs)));
  }

  public static SlackGenerationRequest ofPartialSuccess(
      Long problemSetId,
      QuizType quizType,
      long generatedCount,
      long quizCount,
      long ttfqMs,
      long ttlqMs) {
    return new SlackGenerationRequest(
        "⚠️ [퀴즈 생성 부분 완료]",
        problemSetId,
        """
        퀴즈 타입: %s
        생성된 문제 수: %d개 / 총 문제 수: %d개
        TTFQ: %s
        TTLQ: %s
        """
            .formatted(
                quizType, generatedCount, quizCount, formatTime(ttfqMs), formatTime(ttlqMs)));
  }

  public static SlackGenerationRequest ofError(Long problemSetId, String errorMessage) {
    return new SlackGenerationRequest(
        "❌ [퀴즈 생성 실패]", problemSetId, "원인: %s\n".formatted(errorMessage));
  }

  public String toText(String encodedId, String quizUrl) {
    return "%s\nProblemSetId: <%s|%s>\n%s".formatted(title, quizUrl, encodedId, details);
  }

  private static String formatTime(long millis) {
    if (millis < 0) {
      return "N/A";
    }
    return millis >= 1000 ? String.format("%.1f초", millis / 1000.0) : millis + "ms";
  }
}
