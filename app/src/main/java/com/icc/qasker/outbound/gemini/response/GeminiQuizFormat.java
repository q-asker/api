package com.icc.qasker.outbound.gemini.response;

import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.common.model.QuizType;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.ai.converter.BeanOutputConverter;

/**
 * 퀴즈 유형별 Gemini 응답 형식.
 *
 * @param elementType 문항 하나를 읽을 타입
 * @param schema 응답 JSON 스키마
 * @param questions 응답 전체에서 문항 목록을 읽는 방법
 * @param toProblem 문항을 업무 모델로 바꾸는 방법
 */
public record GeminiQuizFormat<T>(
    Class<T> elementType,
    GeminiResponseSchema schema,
    Function<String, List<T>> questions,
    Function<T, AIProblem> toProblem) {

  private static final GeminiQuizFormat<GeminiQuestion> SELECTION =
      new GeminiQuizFormat<>(
          GeminiQuestion.class,
          GeminiResponseSchema.of(GeminiResponse.class),
          text -> parse(text, GeminiResponse.class).questions(),
          GeminiQuestion::toProblem);

  private static final GeminiQuizFormat<GeminiEssayQuestion> ESSAY =
      new GeminiQuizFormat<>(
          GeminiEssayQuestion.class,
          GeminiResponseSchema.of(GeminiEssayResponse.class),
          text -> parse(text, GeminiEssayResponse.class).questions(),
          GeminiEssayQuestion::toProblem);

  private static final GeminiQuizFormat<GeminiRealBlankQuestion> REAL_BLANK =
      new GeminiQuizFormat<>(
          GeminiRealBlankQuestion.class,
          GeminiResponseSchema.of(GeminiRealBlankResponse.class),
          text -> parse(text, GeminiRealBlankResponse.class).questions(),
          GeminiRealBlankQuestion::toProblem);

  public static GeminiQuizFormat<?> of(QuizType quizType) {
    return switch (quizType) {
      case MULTIPLE, BLANK, OX -> SELECTION;
      case ESSAY -> ESSAY;
      case REAL_BLANK -> REAL_BLANK;
    };
  }

  public String responseSchema(String customInstruction) {
    return schema.forInstruction(customInstruction);
  }

  /** 응답의 첫 문항. 문항이 없으면 빈 값이다. */
  public Optional<AIProblem> firstProblem(String text) {
    List<T> parsed = questions.apply(text);
    if (parsed == null || parsed.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(toProblem.apply(parsed.getFirst()));
  }

  private static <R> R parse(String text, Class<R> type) {
    return new BeanOutputConverter<>(type).convert(text);
  }
}
