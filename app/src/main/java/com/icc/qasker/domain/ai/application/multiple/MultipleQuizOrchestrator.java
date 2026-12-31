package com.icc.qasker.domain.ai.application.multiple;

import com.icc.qasker.domain.ai.application.ChunkedQuizGenerator;
import com.icc.qasker.domain.ai.application.GenerationRequestToAI;
import com.icc.qasker.domain.ai.application.QuizTypeOrchestrator;
import com.icc.qasker.domain.ai.application.QuizTypeSpec;
import com.icc.qasker.domain.ai.application.i18n.GuideLines;
import com.icc.qasker.domain.ai.application.multiple.prompt.MultipleGuideLine;
import com.icc.qasker.domain.ai.application.multiple.prompt.MultipleRequestPrompt;
import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.common.model.QuizType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 객관식(MULTIPLE) 퀴즈 유형. 생성 엔진은 {@link ChunkedQuizGenerator} 하나를 공유하고, 이 클래스는 이 유형의 차이만 정의한다. */
@Component
@RequiredArgsConstructor
public class MultipleQuizOrchestrator implements QuizTypeOrchestrator, QuizTypeSpec {

  /** 이 유형에서 허용하는 최대 선지 수. 초과 문항은 채택하지 않는다. */
  private static final int MAX_SELECTION_COUNT = 4;

  private final ChunkedQuizGenerator generator;

  @Override
  public QuizType getSupportedType() {
    return QuizType.MULTIPLE;
  }

  @Override
  public void generateQuiz(GenerationRequestToAI request) {
    generator.generate(request, this);
  }

  @Override
  public String systemGuideLine(String language) {
    return GuideLines.withLanguage(MultipleGuideLine.content, language);
  }

  @Override
  public String requestPrompt(int quizCount, String customInstruction) {
    return MultipleRequestPrompt.generate(quizCount, customInstruction);
  }

  @Override
  public String dedupInstruction() {
    return MultipleRequestPrompt.DEDUP_INSTRUCTION;
  }

  @Override
  public boolean accept(AIProblem problem) {
    return problem.hasAtMostSelections(MAX_SELECTION_COUNT);
  }
}
