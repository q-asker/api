package com.icc.qasker.domain.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.ai.exception.AiServerResponseException;
import com.icc.qasker.domain.ai.exception.UploadedFileDeletedException;
import com.icc.qasker.domain.auth.exception.LoginRequiredException;
import com.icc.qasker.domain.auth.exception.TokenGenerationFailedException;
import com.icc.qasker.domain.auth.exception.UserNotFoundException;
import com.icc.qasker.domain.board.exception.AlreadyAnsweredException;
import com.icc.qasker.domain.board.exception.PostNotFoundException;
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
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class CustomExceptionTest {

  @ParameterizedTest
  @MethodSource("exceptions")
  @DisplayName("오류마다 밖으로 나가는 상태 코드, code, 문구를 고정한다")
  void contract(CustomException e, HttpStatus httpStatus, String code, String message) {
    assertThat(e.getHttpStatus()).isEqualTo(httpStatus);
    assertThat(e.getCode()).isEqualTo(code);
    assertThat(e.getMessage()).isEqualTo(message);
  }

  static Stream<Arguments> exceptions() {
    return Stream.of(
        arguments(
            new ServerErrorException(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "DEFAULT_ERROR",
            "서버 오류가 발생했습니다."),
        arguments(
            new InvalidUrlException(),
            HttpStatus.UNPROCESSABLE_CONTENT,
            "INVALID_URL_REQUEST",
            "유효하지 않은 url입니다"),
        arguments(
            new UnauthorizedException(), HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "로그인이 필요합니다."),
        arguments(
            new NotEnoughAccessException(),
            HttpStatus.FORBIDDEN,
            "NOT_ENOUGH_ACCESS",
            "접근 권한이 없습니다."),
        arguments(
            new UserNotFoundException(),
            HttpStatus.UNAUTHORIZED,
            "USER_NOT_FOUND",
            "사용자를 찾을 수 없습니다."),
        arguments(
            new TokenGenerationFailedException(new RuntimeException()),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "TOKEN_GENERATION_FAILED",
            "로그인에 실패했습니다."),
        arguments(
            new LoginRequiredException(),
            HttpStatus.UNAUTHORIZED,
            "LOGIN_REQUIRED",
            "재로그인이 필요합니다."),
        arguments(
            new PostNotFoundException(), HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "게시글을 찾을 수 없습니다."),
        arguments(
            new AlreadyAnsweredException(),
            HttpStatus.FORBIDDEN,
            "ALREADY_ANSWERED",
            "답변이 달린 글은 수정 및 삭제가 불가능합니다."),
        arguments(
            new OutOfFileSizeException(),
            HttpStatus.BAD_REQUEST,
            "OUT_OF_FILE_SIZE",
            "허용되지 않은 파일 크기입니다."),
        arguments(
            new FileNameNotExistException(),
            HttpStatus.BAD_REQUEST,
            "FILE_NAME_NOT_EXIST",
            "파일 이름이 존재하지 않습니다"),
        arguments(
            new FileNameTooLongException(),
            HttpStatus.BAD_REQUEST,
            "FILE_NAME_TOO_LONG",
            "파일 이름이 깁니다"),
        arguments(
            new ExtensionInvalidException(),
            HttpStatus.BAD_REQUEST,
            "EXTENSION_INVALID",
            "허용하지 않는 확장자입니다."),
        arguments(
            new FileUploadFailedException(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "FILE_UPLOAD_FAILED",
            "파일 업로드에 실패했습니다."),
        arguments(
            new UnsupportedFileTypeException(),
            HttpStatus.BAD_REQUEST,
            "UNSUPPORTED_FILE_TYPE",
            "지원하지 않는 파일 형식입니다."),
        arguments(
            new ConvertFailedException("id=5", new RuntimeException()),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "CONVERT_FAILED",
            "파일 변환에 실패했습니다."),
        arguments(
            new AiServerCommunicationException("id=5", new RuntimeException()),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "AI_SERVER_COMMUNICATION_ERROR",
            "AI 서버와 통신할 수 없습니다. 잠시 후 다시 시도해주세요."),
        arguments(
            new AiServerResponseException(),
            HttpStatus.BAD_REQUEST,
            "AI_SERVER_RESPONSE_ERROR",
            "퀴즈 생성에 실패했습니다"),
        arguments(
            new UploadedFileDeletedException("id=5"),
            HttpStatus.GONE,
            "UPLOADED_FILE_DELETED",
            "업로드한 파일이 삭제되었습니다. 파일을 다시 업로드해주세요."),
        arguments(
            new ExtensionNotExistException(),
            HttpStatus.BAD_REQUEST,
            "EXTENSION_NOT_EXIST",
            "확장자가 존재하지 않습니다"),
        arguments(
            new QuizCountNotAllowedException("id=5"),
            HttpStatus.UNPROCESSABLE_CONTENT,
            "QUIZ_COUNT_NOT_ALLOWED",
            "선택할 수 없는 문제 수입니다."),
        arguments(
            new DuplicatedGenerationException(),
            HttpStatus.BAD_REQUEST,
            "AI_DUPLICATED_GENERATION",
            "이미 생성중인 퀴즈입니다."),
        arguments(
            new ProblemNotFoundException(),
            HttpStatus.NOT_FOUND,
            "PROBLEM_NOT_FOUND",
            "해당 문제를 찾을 수 없습니다."),
        arguments(
            new ProblemSetNotFoundException(),
            HttpStatus.NOT_FOUND,
            "PROBLEM_SET_NOT_FOUND",
            "문제 세트를 찾을 수 없습니다."),
        arguments(
            new QualityReviewNoTargetException(),
            HttpStatus.BAD_REQUEST,
            "QUALITY_REVIEW_NO_TARGET",
            "품질 재검토할 문항이 없는 세트입니다."),
        arguments(
            new GradeUnsupportedQuizTypeException(),
            HttpStatus.BAD_REQUEST,
            "GRADE_UNSUPPORTED_QUIZ_TYPE",
            "REAL_BLANK 유형만 채점할 수 있습니다."),
        arguments(
            new FailConvertException(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            "FAIL_CONVERT",
            "컨버팅에 실패했습니다."),
        arguments(
            new QuizHistoryNotFoundException(),
            HttpStatus.NOT_FOUND,
            "QUIZ_HISTORY_NOT_FOUND",
            "퀴즈 히스토리를 찾을 수 없습니다."),
        arguments(
            new FolderNotFoundException(),
            HttpStatus.NOT_FOUND,
            "FOLDER_NOT_FOUND",
            "폴더를 찾을 수 없습니다."),
        arguments(
            new FolderLimitExceededException(),
            HttpStatus.CONFLICT,
            "FOLDER_LIMIT_EXCEEDED",
            "폴더는 최대 100개까지 만들 수 있습니다."),
        arguments(
            new FolderNameInvalidException(),
            HttpStatus.BAD_REQUEST,
            "FOLDER_NAME_INVALID",
            "폴더 이름은 1자 이상 50자 이하여야 합니다."),
        arguments(
            new FolderIdRequiredException(),
            HttpStatus.BAD_REQUEST,
            "FOLDER_ID_REQUIRED",
            "folderId가 필요합니다."));
  }

  @Test
  @DisplayName("부가 정보와 원인을 보존한다")
  void keepsContextAndCause() {
    Throwable cause = new RuntimeException("upload fail");

    CustomException e = new FileUploadFailedException("bucket=my-bucket", cause);

    assertThat(e.getContext()).isEqualTo("bucket=my-bucket");
    assertThat(e.getCause()).isSameAs(cause);
  }
}
