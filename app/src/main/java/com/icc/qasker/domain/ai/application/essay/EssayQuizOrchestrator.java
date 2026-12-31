package com.icc.qasker.domain.ai.application.essay;

import com.icc.qasker.domain.ai.application.ChunkedQuizGenerator;
import com.icc.qasker.domain.ai.application.GenerationRequestToAI;
import com.icc.qasker.domain.ai.application.QuizTypeOrchestrator;
import com.icc.qasker.domain.ai.application.QuizTypeSpec;
import com.icc.qasker.domain.ai.application.essay.prompt.EssayGuideLine;
import com.icc.qasker.domain.ai.application.essay.prompt.EssayRequestPrompt;
import com.icc.qasker.domain.ai.application.i18n.GuideLines;
import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.common.model.QuizType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 서술형(ESSAY) 퀴즈 유형. 선지형과 같은 실행 모델(청크 분할·비동기 품질검증·컨텍스트 캐시·멀티턴 대화)을 공유한다.
 *
 * <p>생성 엔진은 {@link ChunkedQuizGenerator} 하나를 공유하고, 이 클래스는 이 유형의 차이만 정의한다.
 */
@Component
@RequiredArgsConstructor
public class EssayQuizOrchestrator implements QuizTypeOrchestrator, QuizTypeSpec {

  private final ChunkedQuizGenerator generator;

  @Override
  public QuizType getSupportedType() {
    return QuizType.ESSAY;
  }

  @Override
  public void generateQuiz(GenerationRequestToAI request) {
    generator.generate(request, this);
  }

  @Override
  public String systemGuideLine(String language) {
    return GuideLines.withLanguage(EssayGuideLine.content, language);
  }

  @Override
  public String requestPrompt(int quizCount, String customInstruction) {
    return EssayRequestPrompt.generate(quizCount, customInstruction);
  }

  @Override
  public String dedupInstruction() {
    return EssayRequestPrompt.DEDUP_INSTRUCTION;
  }

  @Override
  public boolean accept(AIProblem problem) {
    // 서술형은 선지 개념이 없으므로 drop 규칙 없음.
    return true;
  }
}
