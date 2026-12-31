package com.icc.qasker.config;

import static java.util.Map.entry;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.GONE;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_CONTENT;

import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.ai.exception.AiServerResponseException;
import com.icc.qasker.domain.ai.exception.UploadedFileDeletedException;
import com.icc.qasker.domain.auth.exception.LoginRequiredException;
import com.icc.qasker.domain.auth.exception.TokenGenerationFailedException;
import com.icc.qasker.domain.auth.exception.UserNotFoundException;
import com.icc.qasker.domain.board.exception.AlreadyAnsweredException;
import com.icc.qasker.domain.board.exception.PostNotFoundException;
import com.icc.qasker.domain.common.exception.CustomErrorResponse;
import com.icc.qasker.domain.common.exception.InvalidUrlException;
import com.icc.qasker.domain.common.exception.NotEnoughAccessException;
import com.icc.qasker.domain.common.exception.ServerErrorException;
import com.icc.qasker.domain.common.exception.UnauthorizedException;
import com.icc.qasker.domain.document.exception.ConvertFailedException;
import com.icc.qasker.domain.document.exception.UnsupportedFileTypeException;
import com.icc.qasker.domain.oci.exception.ExtensionInvalidException;
import com.icc.qasker.domain.oci.exception.FileNameNotExistException;
import com.icc.qasker.domain.oci.exception.FileNameTooLongException;
import com.icc.qasker.domain.oci.exception.FileUploadFailedException;
import com.icc.qasker.domain.oci.exception.OutOfFileSizeException;
import com.icc.qasker.domain.quizhistory.exception.FolderIdRequiredException;
import com.icc.qasker.domain.quizhistory.exception.FolderLimitExceededException;
import com.icc.qasker.domain.quizhistory.exception.FolderNameInvalidException;
import com.icc.qasker.domain.quizhistory.exception.FolderNotFoundException;
import com.icc.qasker.domain.quizhistory.exception.QuizHistoryNotFoundException;
import com.icc.qasker.domain.quizmake.exception.DuplicatedGenerationException;
import com.icc.qasker.domain.quizmake.exception.ExtensionNotExistException;
import com.icc.qasker.domain.quizmake.exception.QuizCountNotAllowedException;
import com.icc.qasker.domain.quizset.exception.FailConvertException;
import com.icc.qasker.domain.quizset.exception.GradeUnsupportedQuizTypeException;
import com.icc.qasker.domain.quizset.exception.ProblemNotFoundException;
import com.icc.qasker.domain.quizset.exception.ProblemSetNotFoundException;
import com.icc.qasker.domain.quizset.exception.QualityReviewNoTargetException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

  /** 업무 예외마다 답할 상태 코드와 code. code 는 화면이 읽으므로 바꾸지 않는다. */
  private static final Map<Class<? extends RuntimeException>, ErrorSpec> ERRORS =
      Map.ofEntries(
          entry(
              AiServerResponseException.class,
              new ErrorSpec(BAD_REQUEST, "AI_SERVER_RESPONSE_ERROR")),
          entry(
              DuplicatedGenerationException.class,
              new ErrorSpec(BAD_REQUEST, "AI_DUPLICATED_GENERATION")),
          entry(ExtensionInvalidException.class, new ErrorSpec(BAD_REQUEST, "EXTENSION_INVALID")),
          entry(
              ExtensionNotExistException.class, new ErrorSpec(BAD_REQUEST, "EXTENSION_NOT_EXIST")),
          entry(FileNameNotExistException.class, new ErrorSpec(BAD_REQUEST, "FILE_NAME_NOT_EXIST")),
          entry(FileNameTooLongException.class, new ErrorSpec(BAD_REQUEST, "FILE_NAME_TOO_LONG")),
          entry(FolderIdRequiredException.class, new ErrorSpec(BAD_REQUEST, "FOLDER_ID_REQUIRED")),
          entry(
              FolderNameInvalidException.class, new ErrorSpec(BAD_REQUEST, "FOLDER_NAME_INVALID")),
          entry(
              GradeUnsupportedQuizTypeException.class,
              new ErrorSpec(BAD_REQUEST, "GRADE_UNSUPPORTED_QUIZ_TYPE")),
          entry(OutOfFileSizeException.class, new ErrorSpec(BAD_REQUEST, "OUT_OF_FILE_SIZE")),
          entry(
              QualityReviewNoTargetException.class,
              new ErrorSpec(BAD_REQUEST, "QUALITY_REVIEW_NO_TARGET")),
          entry(
              UnsupportedFileTypeException.class,
              new ErrorSpec(BAD_REQUEST, "UNSUPPORTED_FILE_TYPE")),
          entry(LoginRequiredException.class, new ErrorSpec(UNAUTHORIZED, "LOGIN_REQUIRED")),
          entry(UnauthorizedException.class, new ErrorSpec(UNAUTHORIZED, "UNAUTHORIZED")),
          entry(UserNotFoundException.class, new ErrorSpec(UNAUTHORIZED, "USER_NOT_FOUND")),
          entry(AlreadyAnsweredException.class, new ErrorSpec(FORBIDDEN, "ALREADY_ANSWERED")),
          entry(NotEnoughAccessException.class, new ErrorSpec(FORBIDDEN, "NOT_ENOUGH_ACCESS")),
          entry(FolderNotFoundException.class, new ErrorSpec(NOT_FOUND, "FOLDER_NOT_FOUND")),
          entry(PostNotFoundException.class, new ErrorSpec(NOT_FOUND, "POST_NOT_FOUND")),
          entry(ProblemNotFoundException.class, new ErrorSpec(NOT_FOUND, "PROBLEM_NOT_FOUND")),
          entry(
              ProblemSetNotFoundException.class, new ErrorSpec(NOT_FOUND, "PROBLEM_SET_NOT_FOUND")),
          entry(
              QuizHistoryNotFoundException.class,
              new ErrorSpec(NOT_FOUND, "QUIZ_HISTORY_NOT_FOUND")),
          entry(
              FolderLimitExceededException.class, new ErrorSpec(CONFLICT, "FOLDER_LIMIT_EXCEEDED")),
          entry(UploadedFileDeletedException.class, new ErrorSpec(GONE, "UPLOADED_FILE_DELETED")),
          entry(
              InvalidUrlException.class,
              new ErrorSpec(UNPROCESSABLE_CONTENT, "INVALID_URL_REQUEST")),
          entry(
              QuizCountNotAllowedException.class,
              new ErrorSpec(UNPROCESSABLE_CONTENT, "QUIZ_COUNT_NOT_ALLOWED")),
          entry(
              AiServerCommunicationException.class,
              new ErrorSpec(INTERNAL_SERVER_ERROR, "AI_SERVER_COMMUNICATION_ERROR")),
          entry(
              ConvertFailedException.class, new ErrorSpec(INTERNAL_SERVER_ERROR, "CONVERT_FAILED")),
          entry(FailConvertException.class, new ErrorSpec(INTERNAL_SERVER_ERROR, "FAIL_CONVERT")),
          entry(
              FileUploadFailedException.class,
              new ErrorSpec(INTERNAL_SERVER_ERROR, "FILE_UPLOAD_FAILED")),
          entry(ServerErrorException.class, new ErrorSpec(INTERNAL_SERVER_ERROR, "DEFAULT_ERROR")),
          entry(
              TokenGenerationFailedException.class,
              new ErrorSpec(INTERNAL_SERVER_ERROR, "TOKEN_GENERATION_FAILED")));

  private record ErrorSpec(HttpStatus status, String code) {}

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<Void> handleNoResourceFoundException(NoResourceFoundException e) {
    return ResponseEntity.notFound().build();
  }

  /** 업무 예외는 표대로 답한다. 표에 없는 예외는 문구를 내보내지 않고 서버 오류로 답한다. */
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<CustomErrorResponse> handleRuntimeException(RuntimeException exception) {
    ErrorSpec spec = ERRORS.get(exception.getClass());
    if (spec == null) {
      return handleUnexpectedException(exception);
    }
    logBusinessException(spec.status(), exception);

    return ResponseEntity.status(spec.status())
        .body(new CustomErrorResponse(spec.code(), exception.getMessage()));
  }

  private void logBusinessException(HttpStatus status, RuntimeException exception) {
    String context = contextOf(exception);
    if (status.is4xxClientError()) {
      if (context != null) {
        log.warn("[{}] {}", context, exception.getMessage(), exception);
      } else {
        log.warn("[클라이언트 오류] 요청 처리 중 예외 발생", exception);
      }
    } else {
      if (context != null) {
        log.error("[{}] {}", context, exception.getMessage(), exception);
      } else {
        log.error("[서버 오류] 처리 중 예외 발생", exception);
      }
    }
  }

  private static String contextOf(RuntimeException exception) {
    return switch (exception) {
      case AiServerCommunicationException e -> e.getContext();
      case UploadedFileDeletedException e -> e.getContext();
      case InvalidUrlException e -> e.getContext();
      case ServerErrorException e -> e.getContext();
      case ConvertFailedException e -> e.getContext();
      case FileUploadFailedException e -> e.getContext();
      case QuizCountNotAllowedException e -> e.getContext();
      default -> null;
    };
  }

  @ExceptionHandler(CallNotPermittedException.class)
  public ResponseEntity<CustomErrorResponse> handleCircuitOpen(
      CallNotPermittedException exception) {
    log.error("[서킷 브레이커] AI 서버 차단 상태", exception);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new CustomErrorResponse(AiServerCommunicationException.MESSAGE));
  }

  /**
   * 요청 바디 Bean Validation 실패(`@Valid @RequestBody`). 잘못된 요청이므로 400으로 응답한다(미처리 시 catch-all의 500으로
   * 샘). 첫 필드 오류 메시지를 그대로 노출하고, 없으면 기본 메시지로 대체한다.
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<CustomErrorResponse> handleMethodArgumentNotValid(
      MethodArgumentNotValidException e) {
    String message =
        e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse("잘못된 요청입니다.");
    log.warn("[요청 검증 실패] {}", message);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CustomErrorResponse(message));
  }

  /**
   * 경로 매핑은 있으나 HTTP 메서드가 다른 요청(예: POST 전용 /generation 에 GET). 클라이언트 오류이므로 405로 응답한다(미처리 시
   * catch-all의 500으로 샘 — @ControllerAdvice가 Spring 내장 405 변환보다 먼저 돈다). RFC 9110상 405 응답은 Allow 헤더로
   * 허용 메서드를 알려야 한다.
   */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<CustomErrorResponse> handleMethodNotSupported(
      HttpRequestMethodNotSupportedException e) {
    log.warn("[허용되지 않은 메서드] {} 요청 거부", e.getMethod());

    ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED);
    Set<HttpMethod> supported = e.getSupportedHttpMethods();
    if (supported != null && !supported.isEmpty()) {
      builder.allow(supported.toArray(new HttpMethod[0]));
    }
    return builder.body(new CustomErrorResponse("허용되지 않은 요청 메서드입니다."));
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<CustomErrorResponse> handleMaxUploadSizeExceededException(
      MaxUploadSizeExceededException e) {
    log.warn("[파일 업로드 제한] 업로드 크기 초과", e);
    return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
        .body(new CustomErrorResponse("파일 크기가 제한을 초과했습니다."));
  }

  @ExceptionHandler({AsyncRequestNotUsableException.class, ClientAbortException.class})
  public void handleClientDisconnect() {}

  @ExceptionHandler(Exception.class)
  public ResponseEntity<CustomErrorResponse> handleUnexpectedException(Exception exception) {
    log.error("[예상치 못한 오류] 처리되지 않은 예외 발생", exception);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new CustomErrorResponse(ServerErrorException.MESSAGE));
  }
}
