package com.icc.qasker.domain.quizmake.usecase;

import com.icc.qasker.domain.quizmake.application.generation.GenerationCommandService;
import com.icc.qasker.domain.quizmake.dto.ferequest.GenerationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 퀴즈 생성을 요청한다. */
@Component
@RequiredArgsConstructor
public class GenerateQuizUseCase {

  private final GenerationCommandService generationCommandService;

  public void invoke(String userId, GenerationRequest generationRequest) {
    generationCommandService.triggerGeneration(userId, generationRequest);
  }
}
