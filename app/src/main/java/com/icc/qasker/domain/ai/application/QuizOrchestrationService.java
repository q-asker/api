package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.common.model.QuizType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class QuizOrchestrationService {

  private final Map<QuizType, QuizTypeSpec> specs = new EnumMap<>(QuizType.class);
  private final ChunkedQuizGenerator generator;

  public QuizOrchestrationService(List<QuizTypeSpec> specList, ChunkedQuizGenerator generator) {
    this.generator = generator;
    specList.forEach(spec -> specs.put(spec.getSupportedType(), spec));
    for (QuizType type : QuizType.values()) {
      if (!specs.containsKey(type))
        throw new IllegalStateException("QuizTypeSpec 구현이 필요합니다: " + type.toString());
    }
  }

  public void generateQuiz(GenerationRequestToAI request) {
    generator.generate(request, specs.get(request.quizType()));
  }
}
