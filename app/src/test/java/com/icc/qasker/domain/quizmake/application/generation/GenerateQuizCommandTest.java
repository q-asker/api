package com.icc.qasker.domain.quizmake.application.generation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.model.Language;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class GenerateQuizCommandTest {

  @Nested
  @DisplayName("ESSAY quizCount 정책")
  class EssayPolicy {

    @ParameterizedTest
    @ValueSource(ints = {5, 10})
    @DisplayName("ESSAY는 5, 10만 허용한다")
    void essay_allows_5_and_10(int quizCount) {
      assertThat(buildCommand(QuizType.ESSAY, quizCount, Language.KO)).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 20, 25, 30})
    @DisplayName("ESSAY는 DEFAULT 집합의 다른 값(15/20/25/30)을 거부한다")
    void essay_rejects_default_only_values(int quizCount) {
      assertThatThrownBy(() -> buildCommand(QuizType.ESSAY, quizCount, Language.KO))
          .isInstanceOfSatisfying(CustomException.class, GenerateQuizCommandTest::assertNotAllowed);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 11, 100})
    @DisplayName("ESSAY는 허용 집합 밖의 임의 값을 거부한다")
    void essay_rejects_arbitrary_values(int quizCount) {
      assertThatThrownBy(() -> buildCommand(QuizType.ESSAY, quizCount, Language.KO))
          .isInstanceOfSatisfying(CustomException.class, GenerateQuizCommandTest::assertNotAllowed);
    }
  }

  @Nested
  @DisplayName("DEFAULT(비ESSAY) quizCount 정책 회귀")
  class DefaultPolicy {

    @ParameterizedTest
    @EnumSource(
        value = QuizType.class,
        names = {"MULTIPLE", "BLANK", "REAL_BLANK", "OX"})
    @DisplayName("비ESSAY 타입은 5, 10, 15, 20, 25, 30을 모두 허용한다")
    void non_essay_allows_all_default_counts(QuizType quizType) {
      for (int count : List.of(5, 10, 15, 20, 25, 30)) {
        assertThat(buildCommand(quizType, count, Language.KO)).isNotNull();
      }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 11, 100})
    @DisplayName("비ESSAY 타입도 허용 집합 밖의 값은 거부한다")
    void non_essay_rejects_invalid(int quizCount) {
      assertThatThrownBy(() -> buildCommand(QuizType.MULTIPLE, quizCount, Language.KO))
          .isInstanceOfSatisfying(CustomException.class, GenerateQuizCommandTest::assertNotAllowed);
    }
  }

  @Nested
  @DisplayName("language 기본값 보정")
  class LanguageDefault {

    @Test
    @DisplayName("language가 null이면 KO로 보정된다")
    void null_language_defaults_to_ko() {
      GenerateQuizCommand req = buildCommand(QuizType.MULTIPLE, 5, null);
      assertThat(req.language()).isEqualTo(Language.KO);
    }

    @Test
    @DisplayName("language가 명시되면 그 값을 유지한다")
    void explicit_language_preserved() {
      GenerateQuizCommand req = buildCommand(QuizType.MULTIPLE, 5, Language.EN);
      assertThat(req.language()).isEqualTo(Language.EN);
    }
  }

  private static void assertNotAllowed(CustomException e) {
    assertThat(e.getCode()).isEqualTo(ExceptionMessage.QUIZ_COUNT_NOT_ALLOWED.name());
  }

  private static GenerateQuizCommand buildCommand(QuizType quizType, int quizCount, Language lang) {
    return new GenerateQuizCommand(
        null,
        UUID.randomUUID().toString(),
        "https://example.com/file.pdf",
        "title",
        quizCount,
        quizType,
        List.of(1, 2),
        lang);
  }
}
