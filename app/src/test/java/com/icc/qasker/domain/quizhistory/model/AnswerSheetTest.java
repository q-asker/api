package com.icc.qasker.domain.quizhistory.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.SelectionDetail;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** 점수 저장·기록 상세·오답 수집이 함께 쓰는 정오답 기준을 고정한다. */
class AnswerSheetTest {

  /** 2번 선택지가 정답이다. */
  private static ProblemDetail choice(int number) {
    return new ProblemDetail(
        number,
        "문항",
        List.of(new SelectionDetail("가", false), new SelectionDetail("나", true)),
        "해설");
  }

  private static ProblemDetail realBlank(int number) {
    return new ProblemDetail(
        number,
        "문항",
        List.of(new SelectionDetail("미토콘드리아", true, List.of(List.of("미토콘드리아", "mitochondria")))),
        "해설");
  }

  @Test
  @DisplayName("선택형은 정답을 고른 문항만 세고, 답하지 않은 문항은 틀린 것으로 본다")
  void countsCorrectChoices() {
    AnswerSheet answers =
        AnswerSheet.from(
            List.of(
                new AnswerSnapshot(1, 2, false, null),
                new AnswerSnapshot(2, 1, false, null),
                new AnswerSnapshot(3, 0, false, null)));

    int correct =
        answers.countCorrect(
            QuizType.MULTIPLE, List.of(choice(1), choice(2), choice(3), choice(4)));

    assertThat(correct).isEqualTo(1);
  }

  @Test
  @DisplayName("빈칸 직접입력은 인정하는 답이면 맞힌 것으로 센다")
  void countsAcceptedText() {
    AnswerSheet answers =
        AnswerSheet.from(
            List.of(
                new AnswerSnapshot(1, 0, false, " Mitochondria "),
                new AnswerSnapshot(2, 0, false, "리보솜")));

    assertThat(answers.countCorrect(QuizType.REAL_BLANK, List.of(realBlank(1), realBlank(2))))
        .isEqualTo(1);
  }

  @Test
  @DisplayName("정답 선택지가 없는 문항은 어떤 답도 맞지 않는다")
  void noCorrectSelection() {
    ProblemDetail broken =
        new ProblemDetail(1, "문항", List.of(new SelectionDetail("가", false)), "해설");
    AnswerSheet answers = AnswerSheet.from(List.of(new AnswerSnapshot(1, 0, false, null)));

    assertThat(answers.isCorrect(QuizType.MULTIPLE, broken)).isFalse();
  }

  @Test
  @DisplayName("같은 번호의 답안이 여러 번 오면 먼저 온 답을 쓴다")
  void firstAnswerWins() {
    AnswerSheet answers =
        AnswerSheet.from(
            List.of(new AnswerSnapshot(1, 2, true, null), new AnswerSnapshot(1, 1, false, null)));

    assertThat(answers.userAnswer(1)).isEqualTo(2);
    assertThat(answers.inReview(1)).isTrue();
  }
}
