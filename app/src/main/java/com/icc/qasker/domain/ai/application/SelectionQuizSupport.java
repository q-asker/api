package com.icc.qasker.domain.ai.application;

import com.icc.qasker.outbound.gemini.response.GeminiQuestion;
import com.icc.qasker.outbound.gemini.response.GeminiResponse;
import com.icc.qasker.outbound.gemini.response.GeminiResponseSchema;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.ai.converter.BeanOutputConverter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SelectionQuizSupport {

  public static Class<GeminiQuestion> elementType() {
    return GeminiQuestion.class;
  }

  public static String responseSchema(String customInstruction) {
    return GeminiResponseSchema.forInstruction(customInstruction);
  }

  public static boolean accept(GeminiQuestion question, int maxSelectionCount) {
    return question.selections() == null || question.selections().size() <= maxSelectionCount;
  }

  public static Optional<GeminiQuestion> parseFirst(String text) {
    GeminiResponse parsed = new BeanOutputConverter<>(GeminiResponse.class).convert(text);
    if (parsed.questions() == null || parsed.questions().isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(parsed.questions().getFirst());
  }
}
