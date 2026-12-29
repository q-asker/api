package com.icc.qasker.domain.board.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.icc.qasker.domain.board.dto.BoardCategory;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardTest {

  private static Board board(BoardCategory category) {
    return Board.builder().userId("u1").title("제목").content("내용").category(category).build();
  }

  @Test
  @DisplayName("답변을 달면 답변 완료가 되고, 그 글의 답변을 돌려준다")
  void answeringCompletesBoard() {
    Board board = board(BoardCategory.INQUIRY);

    Reply reply = board.answerBy("admin1", "답변");

    assertThat(board.getStatus()).isEqualTo(BoardStatus.ANSWERED);
    assertThat(reply.getBoard()).isSameAs(board);
    assertThat(reply.getAdminId()).isEqualTo("admin1");
    assertThat(reply.getContent()).isEqualTo("답변");
  }

  @Test
  @DisplayName("업데이트 로그가 아니면 거부한다")
  void onlyUpdateLog() {
    assertThatCode(() -> board(BoardCategory.UPDATE_LOG).ensureUpdateLog())
        .doesNotThrowAnyException();
    assertThatThrownBy(() -> board(BoardCategory.INQUIRY).ensureUpdateLog())
        .isInstanceOf(CustomException.class)
        .hasMessage(ExceptionMessage.NOT_ENOUGH_ACCESS.getMessage());
  }
}
