package com.icc.qasker.domain.quizset.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.TestEntityFactory;
import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.Selection;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.ProblemSetResponse;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.QuizForFe;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GetProblemSetUseCaseTest {

  private ProblemSetService problemSetService;
  private GetProblemSetUseCase useCase;

  @BeforeEach
  void setUp() {
    problemSetService = mock(ProblemSetService.class);
    HashUtil hashUtil = mock(HashUtil.class);
    when(hashUtil.encode(10L)).thenReturn("ENC-10");
    useCase = new GetProblemSetUseCase(problemSetService, hashUtil);
  }

  @Test
  @DisplayName("세트 필드를 매핑하고 id는 인코딩한다")
  void maps_set_fields() {
    givenSet(QuizType.MULTIPLE);

    ProblemSetResponse response = useCase.invoke("ENC-10");

    assertThat(response.sessionId()).isEqualTo("sess-1");
    assertThat(response.problemSetId()).isEqualTo("ENC-10");
    assertThat(response.title()).isEqualTo("세트 제목");
    assertThat(response.generationStatus()).isEqualTo(GenerationStatus.COMPLETED);
    assertThat(response.quizType()).isEqualTo(QuizType.MULTIPLE);
    assertThat(response.totalCount()).isEqualTo(5);
  }

  @Test
  @DisplayName("풀이 응답 경량화 — 해설은 값 null(필드 유지), content·correct·appliedInstruction은 유지")
  void omits_explanations() {
    givenSet(QuizType.MULTIPLE);

    QuizForFe quiz = useCase.invoke("ENC-10").quiz().get(0);

    assertThat(quiz.number()).isEqualTo(3);
    assertThat(quiz.title()).isEqualTo("문항 제목");
    assertThat(quiz.userAnswer()).isZero();
    assertThat(quiz.check()).isFalse();
    assertThat(quiz.explanation()).isNull();
    assertThat(quiz.appliedInstruction()).isEqualTo("적용지침");
    assertThat(quiz.selections())
        .extracting("id", "content", "explanation", "correct")
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(1, "보기A", null, false),
            org.assertj.core.groups.Tuple.tuple(2, "보기B", null, true));
  }

  @Test
  @DisplayName("REAL_BLANK는 정답이 드러나는 선택지를 내보내지 않는다")
  void hides_selections_for_real_blank() {
    givenSet(QuizType.REAL_BLANK);

    assertThat(useCase.invoke("ENC-10").quiz().get(0).selections()).isEmpty();
  }

  private void givenSet(QuizType type) {
    Problem problem =
        TestEntityFactory.problem(
            10L,
            3,
            "문항 제목",
            List.of(new Selection("보기A", "설명A", false), new Selection("보기B", "설명B", true)),
            "해설내용",
            "적용지침",
            List.of(1, 2));
    ProblemSet set =
        TestEntityFactory.problemSet(
            10L,
            "sess-1",
            "세트 제목",
            GenerationStatus.COMPLETED,
            type,
            5,
            "user-1",
            List.of(problem));
    when(problemSetService.getProblemSetByEncodedId("ENC-10")).thenReturn(set);
  }
}
