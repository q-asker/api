package com.icc.qasker.outbound.gemini;

import com.icc.qasker.domain.ai.application.GenerationRequestToAI;
import com.icc.qasker.domain.ai.application.QuizOrchestrationService;
import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.ai.exception.AiServerResponseException;
import com.icc.qasker.domain.ai.exception.GeminiInfraException;
import com.icc.qasker.domain.ai.exception.UploadedFileDeletedException;
import com.icc.qasker.domain.common.exception.InvalidUrlException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class AIServerAdapter {

  private final QuizOrchestrationService quizOrchestrationService;

  /**
   * Gemini API를 통해 퀴즈를 생성한다. 인프라 장애(파일 업로드, 캐시 생성/삭제 실패)만 GeminiInfraException으로 전파되어 서킷브레이커 카운트
   * 대상이 된다. 개별 청크 처리 실패는 오케스트레이터 내부에서 흡수된다.
   */
  @CircuitBreaker(name = "aiServer", fallbackMethod = "fallback")
  public void streamRequest(GenerationRequestToAI request) {
    quizOrchestrationService.generateQuiz(request);
  }

  @SuppressWarnings("unused")
  private void fallback(GenerationRequestToAI request, Throwable t) {
    // 비즈니스 오류(예: 업로드 원본 삭제)는 사용자에게 사유를 전해야 하므로 그대로 올린다
    switch (t) {
      case UploadedFileDeletedException e -> throw e;
      case InvalidUrlException e -> throw e;
      case AiServerResponseException e -> throw e;
      case GeminiInfraException e ->
          throw new AiServerCommunicationException(e.getCause().getMessage(), e);
      default -> throw new AiServerCommunicationException("AI Server Unknown Error", t);
    }
  }
}
