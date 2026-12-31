package com.icc.qasker.outbound.gemini;

import com.icc.qasker.domain.ai.model.AIProblem;
import com.icc.qasker.outbound.gemini.request.GeminiChatRequest;
import com.icc.qasker.outbound.gemini.request.GeminiQuizRequest;
import com.icc.qasker.outbound.gemini.response.GeminiChatResponse;
import com.icc.qasker.outbound.gemini.response.GeminiQuizFormat;
import com.icc.qasker.outbound.gemini.response.GeminiTokenUsage;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Gemini 대화 API 클라이언트. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GeminiChatClient {

  private final ChatModel chatModel;
  private final ObjectMapper objectMapper;

  public GeminiChatResponse call(GeminiChatRequest request) {
    return GeminiChatResponse.from(chatModel.call(request.toPrompt()));
  }

  /** 문항을 스트림으로 받아 완성되는 대로 넘긴다. 응답이 끝날 때까지 기다린다. */
  public void streamProblems(
      GeminiQuizRequest request,
      Consumer<AIProblem> onProblem,
      Consumer<GeminiTokenUsage> onUsage) {
    stream(GeminiQuizFormat.of(request.quizType()), request, onProblem, onUsage);
  }

  private <T> void stream(
      GeminiQuizFormat<T> format,
      GeminiQuizRequest request,
      Consumer<AIProblem> onProblem,
      Consumer<GeminiTokenUsage> onUsage) {
    // 추출기는 버퍼·중괄호 깊이를 들고 있어 스트림 하나당 하나여야 한다 — 조각마다 새로 만들면 문항이 끝내 완성되지 않는다
    StreamingJsonArrayExtractor<T> extractor =
        new StreamingJsonArrayExtractor<>(
            objectMapper, format.elementType(), request.quizType().name());
    chatModel.stream(request.chat().toPrompt())
        .map(GeminiChatResponse::from)
        .doOnNext(
            response -> {
              for (T question : extractor.feed(response.text())) {
                try {
                  onProblem.accept(format.toProblem().apply(question, request.sourcePages()));
                } catch (Exception e) {
                  // 여기서 새면 Flux 에러가 되어 청크 전체가 죽는다
                  log.warn("{} 문항 처리 실패 — 문항 제외", request.quizType().name(), e);
                }
              }
              onUsage.accept(response.usage());
            })
        .blockLast();
  }
}
