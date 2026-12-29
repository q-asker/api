package com.icc.qasker.domain.quizset.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProblemSetTest {

  @Test
  @DisplayName("소유자는 제목을 바꿀 수 있다")
  void ownerChangesTitle() {
    ProblemSet problemSet = ProblemSet.builder().userId("u1").title("이전").build();

    problemSet.changeTitle("u1", "새 제목");

    assertThat(problemSet.getTitle()).isEqualTo("새 제목");
  }

  @Test
  @DisplayName("소유자가 아니거나 소유자가 없는 세트면 거부하고 제목을 그대로 둔다")
  void othersCannotChangeTitle() {
    for (String owner : new String[] {"u1", null}) {
      ProblemSet problemSet = ProblemSet.builder().userId(owner).title("이전").build();

      assertThatThrownBy(() -> problemSet.changeTitle("u2", "새 제목"))
          .isInstanceOf(CustomException.class)
          .hasMessage(ExceptionMessage.NOT_ENOUGH_ACCESS.getMessage());
      assertThat(problemSet.getTitle()).isEqualTo("이전");
    }
  }
}
