package com.icc.qasker.domain.quizhistory.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class FolderNameTest {

  @Test
  @DisplayName("앞뒤 공백을 빼고 50자까지 받는다")
  void trimsAndAcceptsUpTo50() {
    assertThat(new FolderName("  수학  ").value()).isEqualTo("수학");
    assertThat(new FolderName(" " + "가".repeat(50) + " ").value()).hasSize(50);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", "   ", "123456789012345678901234567890123456789012345678901"})
  @DisplayName("비어 있거나 50자를 넘으면 만들 수 없다")
  void rejectsInvalid(String name) {
    assertThatThrownBy(() -> new FolderName(name))
        .isInstanceOf(CustomException.class)
        .hasMessage(ExceptionMessage.FOLDER_NAME_INVALID.getMessage());
  }
}
