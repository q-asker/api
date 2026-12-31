package com.icc.qasker.domain.ai.application;

import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.common.model.QuizType;

public interface QuizTypeSpec {

  QuizType getSupportedType();

  /** 이 유형의 생성 지침(시스템 프롬프트). 출력 언어 지시가 덧붙는다. */
  String systemGuideLine(String language);

  /** 청크 하나를 요청하는 유저 프롬프트. 유형에 따라 난이도·정답 배분 등이 달라진다. */
  String requestPrompt(int quizCount, String customInstruction);

  /** 두 번째 청크부터 요청 프롬프트 끝에 붙는 중복 방지 지시. */
  String dedupInstruction();

  /** 채택 여부. 유형 규칙에 어긋나는 문항(예: 선지 수 초과)을 여기서 걸러낸다. */
  boolean accept(AIProblem problem);
}
