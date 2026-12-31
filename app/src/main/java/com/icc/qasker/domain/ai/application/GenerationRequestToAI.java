package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.common.model.QuizType;
import java.util.List;
import lombok.Builder;

@Builder
public record GenerationRequestToAI(
    String fileUrl,
    QuizType quizType,
    String language,
    int quizCount,
    List<Integer> referencePages,
    QuizConsumer consumer,
    String customInstruction) {}
