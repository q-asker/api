package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 게시글에 관리자 답변을 단다. */
@Component
@RequiredArgsConstructor
public class ReplyUseCase {

  private final BoardAdminService boardAdminService;

  public void invoke(Input input) {
    boardAdminService.reply(input.boardId(), input.userId(), input.content());
  }

  public record Input(Long boardId, String userId, String content) {}
}
