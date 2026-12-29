package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 업데이트 로그 게시글을 수정한다. */
@Component
@RequiredArgsConstructor
public class UpdateUpdateLogUseCase {

  private final BoardAdminService boardAdminService;

  public void invoke(Input input) {
    boardAdminService.updateUpdateLog(
        input.boardId(), input.title(), input.content(), input.userId());
  }

  public record Input(Long boardId, String title, String content, String userId) {}
}
