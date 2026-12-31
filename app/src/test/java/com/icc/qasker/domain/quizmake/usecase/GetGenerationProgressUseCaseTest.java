package com.icc.qasker.domain.quizmake.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.application.generation.GenerationProgressReader;
import com.icc.qasker.domain.quizmake.application.generation.GenerationProgressStore;
import com.icc.qasker.domain.quizset.TestEntityFactory;
import com.icc.qasker.domain.quizset.application.generation.support.QuizQueryService;
import com.icc.qasker.domain.quizset.exception.ProblemSetNotFoundException;
import com.icc.qasker.domain.quizset.model.GenerationFailure;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.Selection;
import com.icc.qasker.domain.quizset.repository.ProblemRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GetGenerationProgressUseCaseTest {

  private ProblemSetRepository problemSetRepository;
  private ProblemRepository problemRepository;
  private GetGenerationProgressUseCase useCase;

  @BeforeEach
  void setUp() {
    problemSetRepository = mock(ProblemSetRepository.class);
    problemRepository = mock(ProblemRepository.class);

    useCase =
        new GetGenerationProgressUseCase(
            new GenerationProgressStore(),
            new GenerationProgressReader(
                new QuizQueryService(problemSetRepository, problemRepository)));
  }

  @Test
  @DisplayName("생성 중이면 요청한 번호 뒤의 문항만 돌려준다")
  void returns_problems_after_given_number() {
    givenSet(GenerationStatus.GENERATING, QuizType.OX);
    when(problemRepository.findRemainingProblems(7L, 3)).thenReturn(List.of(problem(4)));

    GetGenerationProgressUseCase.Output response =
        useCase.invoke(new GetGenerationProgressUseCase.Input("sess", 3));

    assertThat(response.problemSetId()).isEqualTo(7L);
    assertThat(response.status()).isEqualTo(GenerationStatus.GENERATING);
    assertThat(response.errorMessage()).isNull();
    assertThat(response.problems())
        .singleElement()
        .satisfies(
            q -> {
              assertThat(q.number()).isEqualTo(4);
              assertThat(q.appliedInstruction()).isEqualTo("지침");
              assertThat(q.selections())
                  .extracting("content", "correct")
                  .containsExactly(
                      org.assertj.core.groups.Tuple.tuple("O", true),
                      org.assertj.core.groups.Tuple.tuple("X", false));
            });
  }

  @Test
  @DisplayName("REAL_BLANK는 정답이 드러나는 선택지를 내보내지 않는다")
  void hides_selections_for_real_blank() {
    givenSet(GenerationStatus.GENERATING, QuizType.REAL_BLANK);
    when(problemRepository.findRemainingProblems(7L, 0)).thenReturn(List.of(problem(1)));

    assertThat(
            useCase
                .invoke(new GetGenerationProgressUseCase.Input("sess", 0))
                .problems()
                .get(0)
                .selections())
        .isEmpty();
  }

  @Test
  @DisplayName("실패한 세트는 저장된 사유를, 사유가 없으면 기본 실패 문구를 돌려준다")
  void returns_failure_reason() {
    ProblemSet set = givenSet(GenerationStatus.FAILED, QuizType.OX);
    assertThat(useCase.invoke(new GetGenerationProgressUseCase.Input("sess", 0)).errorMessage())
        .isEqualTo(GenerationFailure.AI_GENERATION_FAILED.getMessage());

    set.failGeneration(GenerationFailure.UPLOADED_FILE_DELETED);
    assertThat(useCase.invoke(new GetGenerationProgressUseCase.Input("sess", 0)).errorMessage())
        .isEqualTo(GenerationFailure.UPLOADED_FILE_DELETED.getMessage());
  }

  @Test
  @DisplayName("세트가 없으면 PROBLEM_SET_NOT_FOUND")
  void throws_when_set_absent() {
    when(problemSetRepository.findFirstBySessionIdOrderByCreatedAtDesc("nope"))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> useCase.invoke(new GetGenerationProgressUseCase.Input("nope", 0)))
        .isInstanceOf(ProblemSetNotFoundException.class);
  }

  private ProblemSet givenSet(GenerationStatus status, QuizType type) {
    ProblemSet set =
        TestEntityFactory.problemSet(7L, "sess", "세트", status, type, 10, "user-1", List.of());
    when(problemSetRepository.findFirstBySessionIdOrderByCreatedAtDesc("sess"))
        .thenReturn(Optional.of(set));
    return set;
  }

  private Problem problem(int number) {
    return TestEntityFactory.problem(
        7L,
        number,
        "문항",
        List.of(new Selection("O", "설명O", true), new Selection("X", "설명X", false)),
        "해설",
        "지침",
        List.of());
  }
}
