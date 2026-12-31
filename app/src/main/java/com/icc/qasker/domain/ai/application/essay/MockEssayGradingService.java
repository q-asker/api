package com.icc.qasker.domain.ai.application.essay;

import com.icc.qasker.domain.ai.model.EssayGradingResult;
import com.icc.qasker.domain.ai.model.EssayGradingResult.ElementScore;
import com.icc.qasker.outbound.gemini.GeminiChatClient;
import com.icc.qasker.outbound.gemini.GeminiMetricsRecorder;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/** ESSAY 채점 mock. Gemini 호출 없이 고정 결과를 반환한다(@Profile("mock")). */
@Service
@Primary
@Profile("mock")
public class MockEssayGradingService extends EssayGradingService {

  public MockEssayGradingService(
      GeminiChatClient chatClient,
      ObjectMapper objectMapper,
      GeminiMetricsRecorder metricsRecorder,
      @Value("${q-asker.ai.essay.grading-model}") String gradingModel,
      @Value("${q-asker.ai.essay.price-input-per-1m}") double priceInputPer1M,
      @Value("${q-asker.ai.essay.price-output-per-1m}") double priceOutputPer1M) {
    super(
        chatClient, objectMapper, metricsRecorder, gradingModel, priceInputPer1M, priceOutputPer1M);
  }

  @Override
  public EssayGradingResult grade(
      String question, String modelAnswer, String rubric, String studentAnswer, int attemptCount) {
    List<ElementScore> elementScores =
        List.of(
            new ElementScore("Mock element 1", 5, 4, "GOOD", "Mock feedback 1"),
            new ElementScore("Mock element 2", 5, 3, "FAIR", "Mock feedback 2"));
    return new EssayGradingResult(elementScores, 7, 10, "Mock overall feedback", "{}");
  }
}
