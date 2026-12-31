package com.icc.qasker.outbound.gemini.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.ai.model.AISelection;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiEssayQuestion(
    @JsonPropertyDescription("질문문") String content,
    @JsonPropertyDescription("이 문항에 적용된 Bloom's 수준") String bloomsLevel,
    @JsonPropertyDescription("참조한 강의노트 페이지 번호") List<Integer> referencedPages,
    @JsonPropertyDescription("모범답안 (핵심 요소 포함)") String modelAnswer,
    @JsonPropertyDescription("해설 (분석적 루브릭 포함)") String explanation,
    @JsonPropertyDescription("사용자 지시 반영 결과") String appliedInstruction) {

  /** 모범답안은 정답 선택지 하나로 담는다. */
  public AIProblem toProblem() {
    List<AISelection> selections =
        modelAnswer != null ? List.of(new AISelection(modelAnswer, explanation, true)) : List.of();
    return new AIProblem(
        content,
        bloomsLevel,
        selections,
        referencedPages == null ? List.of() : referencedPages,
        appliedInstruction);
  }
}
