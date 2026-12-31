package com.icc.qasker.domain.oci.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FileUploadFailedExceptionTest {

  @Test
  @DisplayName("부가 정보와 원인을 보존한다")
  void keepsContextAndCause() {
    Throwable cause = new RuntimeException("upload fail");

    var e = new FileUploadFailedException("bucket=my-bucket", cause);

    assertThat(e.getContext()).isEqualTo("bucket=my-bucket");
    assertThat(e.getCause()).isSameAs(cause);
  }
}
