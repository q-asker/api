package com.icc.qasker.domain.quizset.model;

import static jakarta.persistence.FetchType.LAZY;

import com.icc.qasker.domain.common.model.CreatedAt;
import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.LazyGroup;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Getter
// 순수 서빙 엔티티(질문·선지·해설·페이지·지시). 품질/생성 근거는 problem_quality_log로 분리.
// 바이트코드 인핸스먼트 dirty tracking과 결합해 변경 컬럼만 UPDATE(예: 해설 저장 시 explanation_content만).
@DynamicUpdate
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Problem extends CreatedAt {

  @EmbeddedId private ProblemId id;

  @Column(columnDefinition = "TEXT")
  private String title;

  @ManyToOne(fetch = LAZY)
  @MapsId("problemSetId")
  @JoinColumn(name = "problem_set_id")
  @OnDelete(action = OnDeleteAction.CASCADE)
  private ProblemSet problemSet;

  @Convert(converter = SelectionListConverter.class)
  @Column(columnDefinition = "TEXT", nullable = false)
  @Builder.Default
  private List<Selection> selections = new ArrayList<>();

  @Basic(fetch = LAZY)
  @LazyGroup("explanation")
  @Column(columnDefinition = "TEXT")
  private String explanationContent;

  @Convert(converter = IntegerListConverter.class)
  @Column(columnDefinition = "TEXT", nullable = false)
  @Builder.Default
  private List<Integer> referencedPages = new ArrayList<>();

  @Column(columnDefinition = "TEXT")
  private String appliedInstruction;

  // 재출제 혈통 — 이 문항이 복제된 최초 조상(세트 id + 문항 번호). 복제 시 조상 값을 물려받으므로 세대가 반복돼도 최초 문항을 가리킨다.
  // 자료로 생성된 원본 문항은 둘 다 null.
  @Column private Long originProblemSetId;

  @Column private Integer originNumber;

  /** 생성된 문항을 세트에 담을 엔티티로 만든다. 품질/생성 근거는 problem_quality_log로 분리되어 여기서 다루지 않는다. */
  public static Problem of(QuizGeneratedFromAI quiz, ProblemSet problemSet) {
    Problem problem =
        Problem.builder()
            .id(ProblemId.builder().number(quiz.getNumber()).build())
            .title(quiz.getTitle())
            .problemSet(problemSet)
            .build();
    List<Selection> selections =
        quiz.getSelections() == null
            ? List.of()
            : quiz.getSelections().stream()
                .map(
                    s ->
                        new Selection(
                            s.getContent(),
                            s.getExplanation(),
                            s.isCorrect(),
                            s.getAcceptedAnswers()))
                .toList();
    problem.bindQuizData(selections, quiz.getReferencedPages());
    problem.updateExplanation(quiz.getExplanation());
    problem.updateAppliedInstruction(quiz.getAppliedInstruction());
    return problem;
  }

  // Phase 1: 문제 생성 시 선택지와 참조 페이지를 바인딩
  public void bindQuizData(List<Selection> selections, List<Integer> referencedPages) {
    this.selections = selections == null ? List.of() : List.copyOf(selections);
    this.referencedPages = referencedPages == null ? List.of() : List.copyOf(referencedPages);
  }

  public void updateAppliedInstruction(String appliedInstruction) {
    this.appliedInstruction = appliedInstruction;
  }

  // 해설 저장·갱신 시 호출 (문항 매핑·해설 재검토)
  public void updateExplanation(String explanationContent) {
    this.explanationContent = explanationContent;
  }
}
