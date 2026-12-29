package com.icc.qasker.domain.quizset.dto.airesponse;

import com.icc.qasker.domain.ai.dto.AIProblem;
import com.icc.qasker.domain.ai.dto.AISelection;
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
    }
  }
}
