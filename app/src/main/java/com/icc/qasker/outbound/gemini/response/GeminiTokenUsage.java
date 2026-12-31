package com.icc.qasker.outbound.gemini.response;

import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.google.genai.metadata.GoogleGenAiUsage;

/** Gemini 호출 한 건이 쓴 토큰 수. */
public record GeminiTokenUsage(
    long promptTokens, long cachedTokens, long thoughtsTokens, long completionTokens) {

  public static GeminiTokenUsage from(Usage usage) {
    long cached = 0;
    long thoughts = 0;
    if (usage instanceof GoogleGenAiUsage g) {
      cached = g.getCachedContentTokenCount() != null ? g.getCachedContentTokenCount() : 0;
      thoughts = g.getThoughtsTokenCount() != null ? g.getThoughtsTokenCount() : 0;
    }
    return new GeminiTokenUsage(
        usage.getPromptTokens(), cached, thoughts, usage.getCompletionTokens());
  }

  /** 캐시 단가가 아닌 일반 입력 단가로 계산할 토큰 수. */
  public long nonCachedInputTokens() {
    return Math.max(0, promptTokens - cachedTokens);
  }
}
