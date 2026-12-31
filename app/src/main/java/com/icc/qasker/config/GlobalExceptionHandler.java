package com.icc.qasker.config;

import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.common.exception.CustomErrorResponse;
import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;
import com.icc.qasker.domain.common.exception.ServerErrorException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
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

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<Void> handleNoResourceFoundException(NoResourceFoundException e) {
    return ResponseEntity.notFound().build();
  }

  @ExceptionHandler(CustomException.class)
  public ResponseEntity<CustomErrorResponse> handleCustomException(
      CustomException customException) {
    logCustomException(customException);

    return ResponseEntity.status(statusOf(customException.getType()))
        .body(new CustomErrorResponse(customException.getCode(), customException.getMessage()));
  }

  private static HttpStatus statusOf(ErrorType type) {
    return switch (type) {
      case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
      case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
      case NO_PERMISSION -> HttpStatus.FORBIDDEN;
      case NOT_FOUND -> HttpStatus.NOT_FOUND;
      case CONFLICT -> HttpStatus.CONFLICT;
      case DELETED -> HttpStatus.GONE;
      case UNACCEPTABLE_VALUE -> HttpStatus.UNPROCESSABLE_CONTENT;
      case SERVER_FAILURE -> HttpStatus.INTERNAL_SERVER_ERROR;
    };
  }

  private void logCustomException(CustomException customException) {
    if (statusOf(customException.getType()).is4xxClientError()) {
      if (customException.getContext() != null) {
        log.warn(
            "[{}] {}", customException.getContext(), customException.getMessage(), customException);
      } else {
        log.warn("[클라이언트 오류] 요청 처리 중 예외 발생", customException);
      }
    } else {
      if (customException.getContext() != null) {
        log.error(
            "[{}] {}", customException.getContext(), customException.getMessage(), customException);
      } else {
        log.error("[서버 오류] 처리 중 예외 발생", customException);
      }
    }
  }

  @ExceptionHandler(CallNotPermittedException.class)
  public ResponseEntity<CustomErrorResponse> handleCustomException(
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
  public ResponseEntity<CustomErrorResponse> handleCustomException(Exception exception) {
    log.error("[예상치 못한 오류] 처리되지 않은 예외 발생", exception);

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new CustomErrorResponse(ServerErrorException.MESSAGE));
  }
}
