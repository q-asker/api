package com.icc.qasker.domain.quizmake.dto.airequest;

import com.icc.qasker.domain.common.model.QuizType;
import java.util.List;
import lombok.Builder;

@Builder
public record GenerationRequestToAI(
    String uploadedUrl, int quizCount, QuizType quizType, List<Integer> pageNumbers) {}
;
