package com.icc.qasker.domain.ai.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.icc.qasker.config.properties.QAskerAiProperties;
import com.icc.qasker.domain.ai.GeminiFileService;
import com.icc.qasker.domain.ai.QuizConsumer;
import com.icc.qasker.domain.ai.application.blank.BlankQuizOrchestrator;
import com.icc.qasker.domain.ai.application.multiple.MultipleQuizOrchestrator;
import com.icc.qasker.domain.ai.application.ox.OXQuizOrchestrator;
import com.icc.qasker.domain.ai.application.quality.QualityVerifier;
import com.icc.qasker.domain.ai.dto.AIProblem;
import com.icc.qasker.domain.ai.dto.GenerationRequestToAI;
import com.icc.qasker.domain.ai.dto.QualityVerdict;
import com.icc.qasker.domain.ai.dto.QualityVerificationRequest;
import com.icc.qasker.domain.ai.exception.GeminiInfraException;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.outbound.gemini.GeminiChatClient;
import com.icc.qasker.outbound.gemini.GeminiContextCacheManager;
import com.icc.qasker.outbound.gemini.GeminiMetricsRecorder;
import com.icc.qasker.outbound.gemini.response.GeminiFileUploadResponse.FileMetadata;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

/**
 * 청크형 오케스트레이터(MULTIPLE/BLANK/OX) 공통 동작 회귀 테스트 — 배치 인터리빙 1-패스 생성.
 *
 * <p>문제+해설을 한 호출({@code chatModel.stream})로 스트리밍 생성한다. 검증은 비동기로 수행되고 통과 순서대로 저장되므로 저장 순서는 생성 순서와
 * 무관하다. 본 테스트는 전달 계약(개수·초과 drop·부분 보존·전량 실패 전파)과 중복 회피 지침의 배치별 주입을 검증한다.
 */
class ChunkedQuizOrchestratorContractTest {

  private GeminiFileService fileService;
  private ChatModel chatModel;
  private GeminiMetricsRecorder metricsRecorder;
  private QAskerAiProperties aiProperties;
  private QualityVerifier verifier;

  @BeforeEach
  void setUp() {
    fileService = mock(GeminiFileService.class);
    chatModel = mock(ChatModel.class);
    metricsRecorder = mock(GeminiMetricsRecorder.class);
    aiProperties = new QAskerAiProperties();
    // @ConfigurationProperties 기본값이 제거돼 yml이 단일 출처이므로, Spring 없이 직접 생성한 이 인스턴스엔 필요한 값을 명시한다.
    aiProperties.getChunk().setChunkSize(15);
    // 게이트는 이 계약 테스트 범위 밖 — 전량 통과로 스텁해 Phase 1 전달 계약만 검증한다.
    verifier = mock(QualityVerifier.class);
    when(verifier.verify(any(QualityVerificationRequest.class))).thenReturn(QualityVerdict.pass());

    FileMetadata meta =
        new FileMetadata(null, null, null, null, null, null, null, "gs://b/x.pdf", null);
    when(fileService.resolvePdf("http://f/x.pdf")).thenReturn(meta);
    when(metricsRecorder.recordChunkResult(anyLong(), any())).thenReturn(0.0);
  }

  /** 저장을 기록하는 테스트용 consumer. 비동기 검증 워커들이 동시에 호출하므로 스레드 안전하게 직렬화한다. */
  private static class FakeConsumer implements QuizConsumer {
    final List<AIProblem> saved = new ArrayList<>();
    final AtomicInteger counter = new AtomicInteger(1);

    @Override
    public synchronized int saveProblem(AIProblem problem) {
      saved.add(problem);
      return counter.getAndIncrement();
    }

    List<String> contents() {
      return saved.stream().map(AIProblem::content).toList();
    }
  }

  private QuizTypeOrchestrator orchestrator(String type) {
    ChunkedQuizGenerator generator =
        new ChunkedQuizGenerator(
            fileService,
            new GeminiChatClient(chatModel, new ObjectMapper()),
            new GeminiContextCacheManager(chatModel, metricsRecorder),
            new ObjectMapper(),
            metricsRecorder,
            aiProperties,
            verifier);
    return switch (type) {
      case "MULTIPLE" -> new MultipleQuizOrchestrator(generator);
      case "BLANK" -> new BlankQuizOrchestrator(generator);
      case "OX" -> new OXQuizOrchestrator(generator);
      default -> throw new IllegalArgumentException(type);
    };
  }

  private int maxSelection(String type) {
    return "OX".equals(type) ? 2 : 4;
  }

  private GenerationRequestToAI request(String type, int quizCount, QuizConsumer consumer) {
    return GenerationRequestToAI.builder()
        .fileUrl("http://f/x.pdf")
        .quizType(QuizType.valueOf(type))
        .language("KO")
        .quizCount(quizCount)
        .referencePages(List.of(1, 2))
        .consumer(consumer)
        .build();
  }

  /** selCount개 선택지를 가진 문항 JSON. 첫 선택지가 정답. */
  private String question(int idx, int selCount) {
    String selections =
        IntStream.range(0, selCount)
            .mapToObj(s -> "{\"content\":\"s" + s + "\",\"correct\":" + (s == 0) + "}")
            .collect(Collectors.joining(","));
    return "{\"content\":\"Q"
        + idx
        + "\",\"bloomsLevel\":\"Remember\",\"referencedPages\":[1],\"selections\":["
        + selections
        + "]}";
  }

  private String questionsJson(List<Integer> selCounts) {
    String body =
        IntStream.range(0, selCounts.size())
            .mapToObj(i -> question(i, selCounts.get(i)))
            .collect(Collectors.joining(","));
    return "{\"questions\":[" + body + "]}";
  }

  private ChatResponse resp(String text) {
    return new ChatResponse(
        List.of(new Generation(new AssistantMessage(text))),
        ChatResponseMetadata.builder().build());
  }

  private Flux<ChatResponse> fluxOf(String json) {
    return Flux.just(resp(json));
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void deliversExactlyQuizCount(String type) {
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(fluxOf(questionsJson(List.of(1, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    // 검증이 비동기·병렬이라 저장 순서는 통과 순서(비결정적) → 집합으로만 검증한다.
    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1", "Q2");
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void truncatesWhenChunkOverProduces(String type) {
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(fluxOf(questionsJson(List.of(1, 1, 1, 1))));

    // quizCount=2 이지만 4문항 방출 → 앞 2개(Q0,Q1)만 제출되고 Q2,Q3은 파싱 단계에서 잘림
    orchestrator(type).generateQuiz(request(type, 2, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1");
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void dropsQuestionsExceedingMaxSelectionCount(String type) {
    FakeConsumer consumer = new FakeConsumer();
    int oversize = maxSelection(type) + 1;
    // idx0은 초과 선택지 → drop. idx1, idx2만 전달.
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(fluxOf(questionsJson(List.of(oversize, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q1", "Q2");
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void preservesEarlierChunk_whenLaterChunkFails(String type) {
    aiProperties.getChunk().setChunkSize(1); // quizCount=2 → 청크 2개
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(fluxOf(questionsJson(List.of(1))), Flux.error(new RuntimeException("boom")));

    orchestrator(type).generateQuiz(request(type, 2, consumer));

    assertThat(consumer.contents()).containsExactly("Q0");
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void rethrows_whenNothingDelivered(String type) {
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(Flux.error(new RuntimeException("boom")));

    assertThatThrownBy(() -> orchestrator(type).generateQuiz(request(type, 1, consumer)))
        .isInstanceOf(GeminiInfraException.class);
    assertThat(consumer.saved).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void injectsDedupInstructionOnSecondChunkUserPromptOnly(String type) {
    aiProperties.getChunk().setChunkSize(1); // quizCount=2 → 청크 2개
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(fluxOf(questionsJson(List.of(1))), fluxOf(questionsJson(List.of(1))));

    orchestrator(type).generateQuiz(request(type, 2, consumer));

    // Phase 1(문제)·Phase 2(해설) 모두 stream을 사용하므로 청크당 2회씩 호출된다. 각 요청의 마지막 메시지 = 사용자 프롬프트.
    ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
    verify(chatModel, atLeast(2)).stream(captor.capture());
    List<String> userTexts =
        captor.getAllValues().stream().map(p -> p.getInstructions().getLast().getText()).toList();

    // 첫 호출(청크0 Phase 1)엔 dedup 지침 없음, 이후 청크1 Phase 1엔 있음
    assertThat(userTexts.get(0)).doesNotContain(typeSpecificDedupMarker(type));
    assertThat(userTexts).anyMatch(t -> t.contains(typeSpecificDedupMarker(type)));
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void fastServesFirstNWithoutGate(String type) {
    aiProperties.setFastServeCount(2);
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(fluxOf(questionsJson(List.of(1, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1", "Q2");
    // 처음 2문항은 게이트를 우회하므로 검증 콜은 3번째 문항 1건뿐이다.
    verify(verifier, times(1)).verify(any(QualityVerificationRequest.class));
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void fastServedProblemsAreStoredEvenIfGateWouldReject(String type) {
    // 게이트가 전량 미달 판정을 내려도 즉석 서빙분은 게이트를 타지 않으므로 그대로 저장된다.
    aiProperties.setFastServeCount(3);
    when(verifier.verify(any(QualityVerificationRequest.class)))
        .thenReturn(QualityVerdict.below("bad"));
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(fluxOf(questionsJson(List.of(1, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1", "Q2");
    verify(verifier, never()).verify(any(QualityVerificationRequest.class));
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void skipsGateEntirelyWhenDisabled(String type) {
    // 게이트가 꺼지면 즉석 서빙 수와 무관하게 전 문항이 검증 없이 저장되고, 검증 캐시도 만들지 않는다.
    aiProperties.setQualityGateEnabled(false);
    when(verifier.verify(any(QualityVerificationRequest.class)))
        .thenReturn(QualityVerdict.below("bad"));
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(fluxOf(questionsJson(List.of(1, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1", "Q2");
    verify(verifier, never()).verify(any(QualityVerificationRequest.class));
    verify(verifier, never()).createPass1Cache(any(), any());
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void skipsContextCacheWhenDisabled(String type) {
    // 캐시가 꺼지면 생성 시도 자체가 없고(성패 카운터 미기록), 첫 요청에 PDF·시스템 지시문을 직접 싣는다.
    aiProperties.setContextCacheEnabled(false);
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class))).thenReturn(fluxOf(questionsJson(List.of(1, 1, 1))));

    orchestrator(type).generateQuiz(request(type, 3, consumer));

    assertThat(consumer.contents()).containsExactlyInAnyOrder("Q0", "Q1", "Q2");
    verify(metricsRecorder, never()).recordCacheCreate(anyBoolean());
    ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
    verify(chatModel, atLeast(1)).stream(captor.capture());
    Prompt first = captor.getAllValues().getFirst();
    assertThat(first.getInstructions().getFirst()).isInstanceOf(SystemMessage.class);
    assertThat(((UserMessage) first.getInstructions().getLast()).getMedia()).isNotEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"MULTIPLE", "BLANK", "OX"})
  void prependsPageScopeToEveryChunkPrompt(String type) {
    // PDF 를 자르지 않으므로 고른 페이지(1,2)는 청크마다 사용자 프롬프트의 출제 범위 지시로만 전달된다.
    aiProperties.getChunk().setChunkSize(1); // quizCount=2 → 청크 2개
    FakeConsumer consumer = new FakeConsumer();
    when(chatModel.stream(any(Prompt.class)))
        .thenReturn(fluxOf(questionsJson(List.of(1))), fluxOf(questionsJson(List.of(1))));

    orchestrator(type).generateQuiz(request(type, 2, consumer));

    ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
    verify(chatModel, times(2)).stream(captor.capture());
    assertThat(captor.getAllValues())
        .allSatisfy(
            p ->
                assertThat(p.getInstructions().getLast().getText())
                    .startsWith("[출제 범위]")
                    .contains("1-2"));
    // 업로드 때 GCS 에 저장된 원본을 세션마다 한 번 gs:// 로 되돌릴 뿐 다시 올리지 않는다
    verify(fileService, times(1)).resolvePdf("http://f/x.pdf");
  }

  private String typeSpecificDedupMarker(String type) {
    return switch (type) {
      case "MULTIPLE" -> "다른 패턴 라벨";
      case "BLANK" -> "빈칸 핵심 어휘";
      case "OX" -> "O/X 분포";
      default -> throw new IllegalArgumentException(type);
    };
  }
}
