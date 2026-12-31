package com.icc.qasker.inbound.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.icc.qasker.config.GlobalExceptionHandler;
import com.icc.qasker.domain.board.usecase.CreateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.ReplyUseCase;
import com.icc.qasker.domain.board.usecase.UpdateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.UploadImageUseCase;
import com.icc.qasker.domain.common.model.Language;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.wronganswer.WrongAnswerSetService;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshot;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult;
import com.icc.qasker.domain.quizhistory.usecase.CreateWrongAnswerSetsUseCase;
import com.icc.qasker.domain.quizmake.application.generation.GenerateQuizCommand;
import com.icc.qasker.domain.quizmake.application.generation.GenerationCommandService;
import com.icc.qasker.domain.quizmake.usecase.GenerateQuizUseCase;
import com.icc.qasker.domain.quizmake.usecase.GetGenerationProgressUseCase;
import com.icc.qasker.domain.quizset.usecase.GetQualityReviewResultUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestExplanationReviewUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestQualityReviewBulkUseCase;
import com.icc.qasker.inbound.request.SaveHistoryRequest;
import com.icc.qasker.inbound.request.UserAnswer;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** 요청 본문과 헤더가 도메인에 넘기는 값으로 바뀌는 과정을 고정한다. */
class RequestMappingTest {

  private static final String SESSION_ID = "3f2b8c1e-5d4a-4c6b-9e7f-1a2b3c4d5e6f";

  private final GenerationCommandService generationCommandService =
      mock(GenerationCommandService.class);

  @Test
  @DisplayName("생성 요청은 명령으로 바뀌어 전달되고 언어를 생략하면 KO 다")
  void generationRequestBecomesCommand() throws Exception {
    generationMvc()
        .perform(json("/generation", generationBody(5)))
        .andExpect(status().isAccepted());

    verify(generationCommandService)
        .triggerGeneration(
            isNull(),
            eq(
                new GenerateQuizCommand(
                    "지시",
                    SESSION_ID,
                    "https://files.test/a.pdf",
                    "제목",
                    5,
                    QuizType.OX,
                    List.of(1, 2),
                    Language.KO)));
  }

  @Test
  @DisplayName("고를 수 없는 문제 수는 422 와 사유로 답하고 생성하지 않는다")
  void disallowedQuizCountIsUnprocessable() throws Exception {
    generationMvc()
        .perform(json("/generation", generationBody(7)))
        .andExpect(status().is(422))
        .andExpect(jsonPath("$.code").value("QUIZ_COUNT_NOT_ALLOWED"))
        .andExpect(jsonPath("$.message").value("선택할 수 없는 문제 수입니다."));

    verify(generationCommandService, never()).triggerGeneration(any(), any());
  }

  @Test
  @DisplayName("풀이 기록 요청의 답안은 값이 바뀌지 않고 전달된다")
  void saveHistoryRequestBecomesCommand() {
    HashUtil hashUtil = mock(HashUtil.class);
    when(hashUtil.decode("enc")).thenReturn(10L);
    var command =
        new SaveHistoryRequest("enc", "제목", List.of(new UserAnswer(1, 2, true, "답")), 3, "00:01:00")
            .toInput(null, hashUtil);

    assertThat(command.problemSetId()).isEqualTo(10L);
    assertThat(command.title()).isEqualTo("제목");
    assertThat(command.answers()).containsExactly(new AnswerSnapshot(1, 2, true, "답"));
    assertThat(command.score()).isEqualTo(3);
    assertThat(command.totalTime()).isEqualTo("00:01:00");
  }

  @Test
  @DisplayName("멱등 키가 있으면 그대로 쓰고, 없거나 비어 있으면 매번 새로 만든다")
  void idempotencyKeyFallsBackToRandom() throws Exception {
    WrongAnswerSetService service = mock(WrongAnswerSetService.class);
    when(service.createFromFolder(any(), anyLong(), any()))
        .thenReturn(new WrongAnswerSetResult(List.of(), 0, 0, List.of(), null));
    HashUtil hashUtil = mock(HashUtil.class);
    when(hashUtil.decode("folder")).thenReturn(42L);
    MockMvc mvc =
        MockMvcBuilders.standaloneSetup(
                new WrongAnswerSetController(new CreateWrongAnswerSetsUseCase(service), hashUtil))
            .build();
    String body = "{\"folderId\":\"folder\"}";

    mvc.perform(json("/problem-set/wrong-answers", body).header("Idempotency-Key", "key-1"))
        .andExpect(status().isOk());
    mvc.perform(json("/problem-set/wrong-answers", body)).andExpect(status().isOk());
    mvc.perform(json("/problem-set/wrong-answers", body).header("Idempotency-Key", " "))
        .andExpect(status().isOk());

    ArgumentCaptor<String> keys = ArgumentCaptor.forClass(String.class);
    verify(service, times(3)).createFromFolder(isNull(), eq(42L), keys.capture());
    assertThat(keys.getAllValues().get(0)).isEqualTo("key-1");
    assertThat(keys.getAllValues().subList(1, 3))
        .doesNotHaveDuplicates()
        .allSatisfy(key -> assertThat(UUID.fromString(key)).isNotNull());
  }

  @Test
  @DisplayName("재검토 요청은 세트 목록을 넘기고, 목록이 없으면 빈 목록을 넘긴다")
  void reviewRequestPassesSetIds() throws Exception {
    RequestQualityReviewBulkUseCase useCase = mock(RequestQualityReviewBulkUseCase.class);
    MockMvc mvc =
        MockMvcBuilders.standaloneSetup(
                new AdminController(
                    useCase,
                    mock(GetQualityReviewResultUseCase.class),
                    mock(RequestExplanationReviewUseCase.class),
                    mock(CreateUpdateLogUseCase.class),
                    mock(UpdateUpdateLogUseCase.class),
                    mock(ReplyUseCase.class),
                    mock(UploadImageUseCase.class)))
            .build();

    mvc.perform(json("/admin/problem-sets/quality-review", "{\"setIds\":[1,2]}"))
        .andExpect(status().isAccepted());
    mvc.perform(json("/admin/problem-sets/quality-review", "{}")).andExpect(status().isAccepted());

    verify(useCase).invoke(new RequestQualityReviewBulkUseCase.Input(List.of(1L, 2L)));
    verify(useCase).invoke(new RequestQualityReviewBulkUseCase.Input(List.of()));
  }

  private MockMvc generationMvc() {
    return MockMvcBuilders.standaloneSetup(
            new GenerationController(
                new GenerateQuizUseCase(generationCommandService),
                mock(GetGenerationProgressUseCase.class),
                mock(HashUtil.class)))
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  private static MockHttpServletRequestBuilder json(String path, String body) {
    return post(path).contentType(MediaType.APPLICATION_JSON).content(body);
  }

  private static String generationBody(int quizCount) {
    return """
        {"customInstruction":"지시","sessionId":"%s","uploadedUrl":"https://files.test/a.pdf",
         "title":"제목","quizCount":%d,"quizType":"OX","pageNumbers":[1,2]}
        """
        .formatted(SESSION_ID, quizCount);
  }
}
