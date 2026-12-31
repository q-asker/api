package com.icc.qasker.outbound.gemini.request;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.outbound.gemini.response.CacheRef;
import com.icc.qasker.outbound.gemini.response.GeminiQuizFormat;
import java.util.List;

/** Gemini 에 문항을 만들어 달라고 하는 요청. 응답 형식은 퀴즈 유형이 정한다. */
public record GeminiQuizRequest(QuizType quizType, GeminiChatRequest chat) {

  public static GeminiQuizRequest of(
      QuizType quizType,
      String customInstruction,
      String systemInstruction,
      List<GeminiChatRequest.Turn> turns,
      CacheRef cache) {
    String schema = GeminiQuizFormat.of(quizType).responseSchema(customInstruction);
    return new GeminiQuizRequest(
        quizType, new GeminiChatRequest(null, systemInstruction, turns, schema, cache));
  }
}
