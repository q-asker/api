package com.icc.qasker.domain.quizmake.adapter;

import com.icc.qasker.domain.ai.application.QuizOrchestrationService;
import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.ai.exception.GeminiInfraException;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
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
    if (t instanceof CustomException ce) {
      throw ce;
    }
    if (t instanceof GeminiInfraException) {
      throw new CustomException(
          ExceptionMessage.AI_SERVER_COMMUNICATION_ERROR, t.getCause().getMessage(), t);
    }
    throw new CustomException(
        ExceptionMessage.AI_SERVER_COMMUNICATION_ERROR, "AI Server Unknown Error", t);
  }
}
