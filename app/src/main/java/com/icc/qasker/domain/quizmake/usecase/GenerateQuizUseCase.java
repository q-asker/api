package com.icc.qasker.domain.quizmake.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.application.generation.GenerateQuizCommand;
import com.icc.qasker.domain.quizmake.application.generation.GenerationCommandService;
import com.icc.qasker.domain.quizmake.model.Language;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 퀴즈 생성을 요청한다. */
@Component
@RequiredArgsConstructor
public class GenerateQuizUseCase {

  private final GenerationCommandService generationCommandService;

  public void invoke(Input input) {
    GenerateQuizCommand command =
        new GenerateQuizCommand(
            input.customInstruction(),
            input.sessionId(),
            input.uploadedUrl(),
            input.title(),
            input.quizCount(),
            input.quizType(),
            input.pageNumbers(),
            input.language());
    generationCommandService.triggerGeneration(input.userId(), command);
  }

  public record Input(
      String userId,
      String customInstruction,
      String sessionId,
      String uploadedUrl,
      String title,
      int quizCount,
      QuizType quizType,
      List<Integer> pageNumbers,
      Language language) {}
}
