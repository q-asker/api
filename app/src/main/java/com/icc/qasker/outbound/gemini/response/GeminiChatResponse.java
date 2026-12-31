package com.icc.qasker.outbound.gemini.response;

import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.domain.common.model.QuizType;
import java.util.List;
import java.util.Optional;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;

/**
 * Gemini 의 대화 응답.
 *
 * @param text 응답 본문. 본문 없이 사용량만 온 조각이면 null
 */
public record GeminiChatResponse(String text, GeminiTokenUsage usage) {

  public static GeminiChatResponse from(ChatResponse response) {
    return new GeminiChatResponse(
        response.getResult() == null ? null : response.getResult().getOutput().getText(),
        GeminiTokenUsage.from(response.getMetadata().getUsage()));
  }

  /** 응답의 첫 문항. 본문이나 문항이 없으면 빈 값이다. */
  public Optional<AIProblem> firstProblem(QuizType quizType, List<Integer> sourcePages) {
    if (text == null) {
      return Optional.empty();
    }
    return GeminiQuizFormat.of(quizType).firstProblem(text, sourcePages);
  }

  public <T> T parse(Class<T> type) {
    if (text == null) {
      throw new IllegalStateException("Gemini 응답 본문이 비어 있습니다");
    }
    return new BeanOutputConverter<>(type).convert(text);
  }
}
