package com.icc.qasker.outbound.gemini.request;

import com.google.genai.types.Content;
import com.google.genai.types.Part;
import java.time.Duration;
import org.springframework.ai.google.genai.cache.CachedContentRequest;

/**
 * 시스템 지침과 PDF 를 담는 컨텍스트 캐시 생성 요청.
 *
 * @param label 로그에 남길 이름
 * @param model null 이면 기본 모델로 만든다
 */
public record GeminiCacheRequest(
    String label, String model, String systemInstruction, String pdfUri, Duration ttl) {

  public static GeminiCacheRequest of(
      String label, String systemInstruction, String pdfUri, Duration ttl) {
    return new GeminiCacheRequest(label, null, systemInstruction, pdfUri, ttl);
  }

  public static GeminiCacheRequest of(
      String label, String model, String systemInstruction, String pdfUri, Duration ttl) {
    return new GeminiCacheRequest(label, model, systemInstruction, pdfUri, ttl);
  }

  public GeminiCacheRequest withModel(String model) {
    return new GeminiCacheRequest(label, model, systemInstruction, pdfUri, ttl);
  }

  public CachedContentRequest toCachedContentRequest() {
    return CachedContentRequest.builder()
        .model(model)
        .systemInstruction(systemInstruction)
        .addContent(Content.fromParts(Part.fromUri(pdfUri, "application/pdf")))
        .ttl(ttl)
        .build();
  }
}
