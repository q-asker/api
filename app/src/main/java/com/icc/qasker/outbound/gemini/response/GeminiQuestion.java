package com.icc.qasker.outbound.gemini.response;

import static com.icc.qasker.outbound.gemini.response.SourcePageNumbers.remapPages;
import static com.icc.qasker.outbound.gemini.response.SourcePageNumbers.remapText;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.ai.model.AISelection;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiQuestion(
    @JsonPropertyDescription("질문문") String content,
    @JsonPropertyDescription("선택지 목록") List<GeminiSelection> selections,
    @JsonPropertyDescription("이 문항에 적용된 Bloom's 수준") String bloomsLevel,
    @JsonPropertyDescription("참조한 강의노트 페이지 번호") List<Integer> referencedPages,
    @JsonPropertyDescription("사용자 지시 반영 결과") String appliedInstruction) {

  /**
   * @param sourcePages 잘라 보낸 PDF 의 각 쪽이 원본 문서의 몇 쪽인지. null 이면 쪽 번호를 바꾸지 않는다.
   */
  public AIProblem toProblem(List<Integer> sourcePages) {
    return new AIProblem(
        content,
        bloomsLevel,
        selections == null
            ? List.of()
            : selections.stream()
                .map(
                    s ->
                        new AISelection(
                            s.content(), remapText(s.explanation(), sourcePages), s.correct()))
                .toList(),
        remapPages(referencedPages, sourcePages),
        remapText(appliedInstruction, sourcePages));
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record GeminiSelection(
      @JsonPropertyDescription("선택지 텍스트") String content,
      @JsonPropertyDescription("정답 여부") boolean correct,
      @JsonPropertyDescription("선택지별 해설") String explanation) {}
}
