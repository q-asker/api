package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.common.model.QuizType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class QuizOrchestrationService {

  private final Map<QuizType, QuizTypeOrchestrator> orchestrators = new EnumMap<>(QuizType.class);

  public QuizOrchestrationService(List<QuizTypeOrchestrator> orchestratorList) {
    orchestratorList.forEach(o -> orchestrators.put(o.getSupportedType(), o));
    for (QuizType type : QuizType.values()) {
      if (!orchestrators.containsKey(type))
        throw new IllegalStateException("오케스트레이터 구현이 필요합니다: " + type.toString());
    }
  }

  public void generateQuiz(GenerationRequestToAI request) {
    orchestrators.get(request.quizType()).generateQuiz(request);
  }
}
