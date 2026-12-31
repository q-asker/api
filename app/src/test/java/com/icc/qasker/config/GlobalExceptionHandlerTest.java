package com.icc.qasker.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.auth.exception.UserNotFoundException;
import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;
import com.icc.qasker.domain.common.exception.ServerErrorException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@DisplayName("GlobalExceptionHandler 예외→HTTP 응답/로깅 변환 검증")
class GlobalExceptionHandlerTest {

  private MockMvc mockMvc;
  private ListAppender<ILoggingEvent> logAppender;
  private Logger handlerLogger;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    handlerLogger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
    logAppender = new ListAppender<>();
    logAppender.start();
    handlerLogger.addAppender(logAppender);
  }

  @AfterEach
  void tearDown() {
    handlerLogger.detachAppender(logAppender);
  }

  @ParameterizedTest
  @CsvSource({
    "INVALID_REQUEST, 400",
    "UNAUTHENTICATED, 401",
    "NO_PERMISSION, 403",
    "NOT_FOUND, 404",
    "CONFLICT, 409",
    "DELETED, 410",
    "UNACCEPTABLE_VALUE, 422",
    "SERVER_FAILURE, 500"
  })
  @DisplayName("오류 종류마다 답하는 상태 코드를 고정한다")
  void statusOfEveryType(ErrorType type, int status) {
    CustomException exception = new CustomException(type, "CODE", "문구") {};

    assertThat(
            new GlobalExceptionHandler().handleCustomException(exception).getStatusCode().value())
        .isEqualTo(status);
  }

  @Test
  @DisplayName("CustomException(4xx) → 해당 status + body message + WARN 로그")
  void customException4xx() throws Exception {
    mockMvc
        .perform(get("/custom-4xx"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").value("사용자를 찾을 수 없습니다."));

    assertThat(logAppender.list).anyMatch(e -> e.getLevel() == Level.WARN);
  }

  @Test
  @DisplayName("CustomException(5xx, context 포함) → status + [context] ERROR 로그")
  void customException5xxWithContext() throws Exception {
    mockMvc
        .perform(get("/custom-5xx"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.message").value("서버 오류가 발생했습니다."));

    assertThat(logAppender.list)
        .anyMatch(e -> e.getLevel() == Level.ERROR && e.getFormattedMessage().contains("userId=5"));
  }

  @Test
  @DisplayName("CallNotPermittedException → 500 + AI 통신 오류 메시지")
  void circuitBreakerOpen() throws Exception {
    mockMvc
        .perform(get("/circuit"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.message").value(AiServerCommunicationException.MESSAGE));
  }

  @Test
  @DisplayName("MaxUploadSizeExceededException → FILE_SIZE_EXCEEDED status/message")
  void maxUploadSize() throws Exception {
    mockMvc
        .perform(get("/upload-too-large"))
        .andExpect(status().isPayloadTooLarge())
        .andExpect(jsonPath("$.message").value("파일 크기가 제한을 초과했습니다."));
  }

  @Test
  @DisplayName("ClientAbortException → 무응답(200, 빈 본문) 정상 종료")
  void clientAbort() throws Exception {
    mockMvc
        .perform(get("/client-abort"))
        .andExpect(status().isOk())
        .andExpect(content().string(""));
  }

  @Test
  @DisplayName("AsyncRequestNotUsableException → 무응답(200, 빈 본문) 정상 종료")
  void responseNotUsable() throws Exception {
    mockMvc
        .perform(get("/response-not-usable"))
        .andExpect(status().isOk())
        .andExpect(content().string(""));
  }

  @Test
  @DisplayName("미처리 Exception → 500 + DEFAULT_ERROR 메시지")
  void unhandledException() throws Exception {
    mockMvc
        .perform(get("/boom"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.message").value(ServerErrorException.MESSAGE));
  }

  @Test
  @DisplayName("POST 전용 경로에 GET → 405 + Allow 헤더 + WARN 로그 (500 아님)")
  void methodNotSupported() throws Exception {
    mockMvc
        .perform(get("/validate"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(header().string("Allow", "POST"))
        .andExpect(jsonPath("$.message").value("허용되지 않은 요청 메서드입니다."));

    assertThat(logAppender.list)
        .anyMatch(e -> e.getLevel() == Level.WARN && e.getFormattedMessage().contains("GET"));
  }

  @Test
  @DisplayName("요청 바디 검증 실패(@NotBlank) → 400 + 필드 오류 메시지 (500 아님)")
  void bodyValidationFails() throws Exception {
    mockMvc
        .perform(post("/validate").contentType("application/json").content("{\"url\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("url이 존재하지 않습니다."));
  }

  @RestController
  static class TestController {

    @GetMapping("/custom-4xx")
    public void custom4xx() {
      throw new UserNotFoundException();
    }

    @GetMapping("/custom-5xx")
    public void custom5xx() {
      throw new ServerErrorException("userId=5");
    }

    @GetMapping("/circuit")
    public void circuit() {
      throw CallNotPermittedException.createCallNotPermittedException(
          CircuitBreaker.ofDefaults("test"));
    }

    @GetMapping("/upload-too-large")
    public void uploadTooLarge() {
      throw new MaxUploadSizeExceededException(10L);
    }

    @GetMapping("/client-abort")
    public void sseAbort() throws ClientAbortException {
      throw new ClientAbortException("client gone");
    }

    @GetMapping("/response-not-usable")
    public void sseAsync() throws AsyncRequestNotUsableException {
      throw new AsyncRequestNotUsableException("async not usable");
    }

    @GetMapping("/boom")
    public void boom() {
      throw new RuntimeException("unexpected");
    }

    @PostMapping("/validate")
    public void validate(@Valid @RequestBody ValidateRequest request) {}
  }

  record ValidateRequest(@NotBlank(message = "url이 존재하지 않습니다.") String url) {}
}
