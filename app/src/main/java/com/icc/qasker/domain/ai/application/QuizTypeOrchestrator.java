package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.common.model.QuizType;

public interface QuizTypeOrchestrator {

  QuizType getSupportedType();

  void generateQuiz(GenerationRequestToAI request);
}
