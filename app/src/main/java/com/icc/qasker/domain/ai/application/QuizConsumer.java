package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.ai.model.AIProblem;

public interface QuizConsumer {

  int saveProblem(AIProblem problem);

  default void recordV1(int number, AIProblem v1, String v1Feedback) {}

  default void recordV2(int number, AIProblem v2) {}
}
