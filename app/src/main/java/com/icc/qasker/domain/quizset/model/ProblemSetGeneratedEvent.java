package com.icc.qasker.domain.quizset.model;

import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.ai.model.AISelection;
import com.icc.qasker.domain.common.model.Language;
import com.icc.qasker.util.MarkdownNormalizer;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

public class ProblemSetGeneratedEvent {

  @Getter
  @Setter
  public static class QuizGeneratedFromAI {

    private Integer number;
    private String title;
    private List<SelectionsOfAI> selections;
    private String explanation;
    private String bloomsLevel;
    private List<Integer> referencedPages;
    private String appliedInstruction;

    public static QuizGeneratedFromAI from(AIProblem problem) {
      QuizGeneratedFromAI quiz = new QuizGeneratedFromAI();
      // 저장 보편 초크포인트: 실제 생성·mock·fast-serve·전 타입이 모두 여기로 수렴한다. 글루된 표 개행을 결정론적으로 복원한다(계약 §7.3-2).
      quiz.setTitle(MarkdownNormalizer.normalize(problem.content()));
      quiz.setBloomsLevel(problem.bloomsLevel());
      quiz.setReferencedPages(problem.referencedPages());
      quiz.setAppliedInstruction(problem.appliedInstruction());
      quiz.setSelections(
          problem.selections() == null
              ? List.of()
              : problem.selections().stream().map(SelectionsOfAI::from).toList());
      return quiz;
    }

    /**
     * 해설 마크다운. 평가 수준 다음에 정답 선택지, 오답 선택지 순서로 놓고, 같은 종류끼리는 지금 선지 순서를 따른다. 그래서 선지 순서를 확정한 뒤에 불러야 한다.
     */
    public String explanationMarkdown(Language language) {
      String correctHeader = language == Language.EN ? "## Correct Answer" : "## 정답 선택지";
      String wrongHeader = language == Language.EN ? "## Wrong Answer" : "## 오답 선택지";

      StringBuilder sb = new StringBuilder();

      // 1. Bloom's 수준 태그 + 설명
      if (hasText(bloomsLevel)) {
        String raw = bloomsLevel.strip();
        sb.append("- **평가 수준**: ").append(raw);
        sb.append("\n\n---\n\n");
      }

      // 2. 선택지별 해설
      if (selections != null) {
        // 정답 먼저
        for (SelectionsOfAI sel : selections) {
          if (!sel.correct) {
            continue;
          }
          sb.append(correctHeader).append("\n\n");
          sel.appendExplanationTo(sb);
        }
        // 그 뒤 오답
        for (SelectionsOfAI sel : selections) {
          if (sel.correct) {
            continue;
          }
          sb.append(wrongHeader).append("\n\n");
          sel.appendExplanationTo(sb);
        }
      }

      // 마지막 구분선 제거
      String result = sb.toString();
      if (result.endsWith("---\n\n")) {
        result = result.substring(0, result.length() - "---\n\n".length());
      }
      return result.stripTrailing();
    }

    private static boolean hasText(String s) {
      return s != null && !s.isBlank();
    }

    @Getter
    @Setter
    public static class SelectionsOfAI {

      private String content;
      private String explanation;
      private boolean correct;
      // REAL_BLANK 정답 선택지의 빈칸별 인정 표현 집합(서버 채점용). 타 유형·정보 없으면 null.
      private List<List<String>> acceptedAnswers;

      private static SelectionsOfAI from(AISelection selection) {
        SelectionsOfAI sel = new SelectionsOfAI();
        sel.setContent(MarkdownNormalizer.normalize(selection.content()));
        sel.setExplanation(MarkdownNormalizer.normalize(selection.explanation()));
        sel.setCorrect(selection.correct());
        sel.setAcceptedAnswers(selection.acceptedAnswers());
        return sel;
      }

      private void appendExplanationTo(StringBuilder sb) {
        sb.append("> ").append(content).append("\n\n");
        if (hasText(explanation)) {
          sb.append(explanation.strip());
          sb.append("\n\n---\n\n");
        }
      }
    }
  }
}
