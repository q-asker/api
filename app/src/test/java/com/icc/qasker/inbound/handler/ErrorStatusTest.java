package com.icc.qasker.inbound.handler;

import static org.assertj.core.api.Assertions.assertThat;

import com.icc.qasker.domain.common.exception.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ErrorStatusTest {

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
    assertThat(ErrorStatus.of(type).value()).isEqualTo(status);
  }
}
