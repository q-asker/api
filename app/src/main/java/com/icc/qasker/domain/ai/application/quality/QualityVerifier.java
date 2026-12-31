package com.icc.qasker.domain.ai.application.quality;

import com.icc.qasker.config.properties.QualityProperties;
import com.icc.qasker.domain.ai.application.QualityVerificationRequest;
import com.icc.qasker.domain.ai.application.QualityVerificationRequest.Mode;
import com.icc.qasker.domain.ai.application.quality.prompt.QualityGuideLine;
import com.icc.qasker.domain.ai.application.quality.prompt.QualityRequestPrompt;
import com.icc.qasker.domain.ai.model.QualityVerdict;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.outbound.gemini.GeminiChatClient;
import com.icc.qasker.outbound.gemini.GeminiContextCacheManager;
import com.icc.qasker.outbound.gemini.GeminiMetricsRecorder;
import com.icc.qasker.outbound.gemini.request.GeminiCacheRequest;
import com.icc.qasker.outbound.gemini.request.GeminiChatRequest;
import com.icc.qasker.outbound.gemini.response.CacheRef;
import com.icc.qasker.outbound.gemini.response.GeminiChatResponse;
import com.icc.qasker.outbound.gemini.response.GeminiTokenUsage;
import com.icc.qasker.outbound.gemini.response.GeminiVerificationResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.time.Duration;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * 경량 모델(flash-lite)로 문항 품질을 이진 판정하는 검증기. 필수 항목(실격 사유 부재·사용자 지시 반영)과 유형별 항목을 검사한다. 판정 항목·엄격도는
 * QualityProperties(criteria, FR-011)에서 읽는다.
 *
 * <p>검증관에게는 생성 지침(GuideLine)이 아니라 <b>관찰 가능한 실격 사유</b>만 준다({@link QualityGuideLine}). 생성 지침을 판정 기준으로
 * 주면 검증이 "생성 지시를 지켰는가" 검사로 수렴해 독립 판정이 되지 않는다.
 *
 * <p>aiServer 회로차단으로 장애를 격리하며, 검증 불가(회로 차단·AI 오류) 시 UNVERIFIABLE로 폴백한다.
 */
@Slf4j
@Service
public class QualityVerifier {

  /** Pass 1 검증 캐시 TTL — 한 세트 생성 세션을 커버(생성 캐시와 동일). */
  private static final Duration PASS1_CACHE_TTL = Duration.ofMinutes(15);

  private final GeminiChatClient chatClient;
  private final GeminiMetricsRecorder metricsRecorder;
  private final QualityProperties properties;
  private final ObjectMapper objectMapper;
  private final GeminiContextCacheManager cacheManager;

  public QualityVerifier(
      GeminiChatClient chatClient,
      GeminiContextCacheManager cacheManager,
      GeminiMetricsRecorder metricsRecorder,
      QualityProperties properties,
      ObjectMapper objectMapper) {
    this.chatClient = chatClient;
    this.cacheManager = cacheManager;
    this.metricsRecorder = metricsRecorder;
    this.properties = properties;
    this.objectMapper = objectMapper;
    QualityGuideLine.assertAllTypesCovered();
  }

  @CircuitBreaker(name = "aiServer", fallbackMethod = "verifyFallback")
  public QualityVerdict verify(QualityVerificationRequest request) {
    long startMs = System.currentTimeMillis();

    // 캐시를 쓰면 검증 루브릭과 PDF 원문이 캐시에 있어 원문과 직접 대조하고, 없으면 루브릭만 보내 PDF 대조 없이 검증한다.
    GeminiChatResponse response =
        chatClient.call(
            GeminiChatRequest.ofVerification(
                properties.getVerifyModel(),
                QualityGuideLine.build(
                    request.quizType(), request.mode(), false, properties.getCriteria()),
                QualityRequestPrompt.build(request, objectMapper),
                request.cacheRef()));
    GeminiVerificationResponse parsed = response.parse(GeminiVerificationResponse.class);

    recordMetrics(startMs, response.usage());

    if (parsed == null) {
      throw new IllegalStateException("검증 응답 파싱 실패");
    }
    return parsed.toVerdict();
  }

  /** 회로 차단·AI 오류 시 폴백 — 검증 불가로 처리한다(FR-010). 생성 흐름을 막지 않는다. */
  @SuppressWarnings("unused")
  private QualityVerdict verifyFallback(QualityVerificationRequest request, Throwable t) {
    log.warn("[품질 검증 폴백] 검증 불가 처리 quizType={}, 원인={}", request.quizType(), t.toString());
    metricsRecorder.recordVerifyFailure();
    return QualityVerdict.unverifiable("검증기 오류·회로 차단으로 검증 불가");
  }

  private void recordMetrics(long startMs, GeminiTokenUsage usage) {
    long elapsedMs = System.currentTimeMillis() - startMs;
    long nonCachedInput = usage.nonCachedInputTokens();
    long output = usage.completionTokens();
    double cost =
        nonCachedInput * properties.getPriceInputPer1m() / 1_000_000
            + usage.cachedTokens() * properties.getPriceCacheReadPer1m() / 1_000_000
            + output * properties.getPriceOutputPer1m() / 1_000_000;
    metricsRecorder.recordVerify(elapsedMs, nonCachedInput, output, cost);
  }

  /**
   * Pass 1 검증용 컨텍스트 캐시(검증 루브릭+PDF 원문 프리픽스)를 세션당 1개 생성한다. 반환된 캐시 참조를 {@link
   * QualityVerificationRequest#cacheRef()}로 넘기면 검증기가 PDF 원문과 직접 대조해 환각·출처 이탈을 잡는다. 비지원 ChatModel·최소
   * 토큰 미달 등으로 실패하면 빈 값을 반환한다(캐시 없이 원문 대조 없는 검증으로 폴백).
   */
  public Optional<CacheRef> createPass1Cache(String pdfUri, QuizType quizType) {
    // 검증 루브릭(PDF 대조 지시 포함)+PDF 원문을 캐시에 담는다. 세션 내 quizType·language·criteria가 고정이라
    // 루브릭도 고정 → 세트 전 문항 검증이 한 캐시를 재사용한다. 검증 모델(verifyModel)로 캐시를 생성한다.
    String systemPrompt =
        QualityGuideLine.build(quizType, Mode.PASS_1, true, properties.getCriteria());
    return cacheManager.create(
        GeminiCacheRequest.of(
            "Pass 1 검증", properties.getVerifyModel(), systemPrompt, pdfUri, PASS1_CACHE_TTL));
  }

  /** {@link #createPass1Cache}로 만든 캐시를 삭제한다(세션 종료 시). cacheRef가 null이면 무시한다. */
  public void deletePass1Cache(CacheRef cacheRef) {
    cacheManager.delete("Pass 1 검증", cacheRef);
  }
}
