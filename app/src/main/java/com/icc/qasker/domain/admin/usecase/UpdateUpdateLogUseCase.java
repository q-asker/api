package com.icc.qasker.domain.admin.usecase;

import com.icc.qasker.domain.board.application.BoardAdminService;
import com.icc.qasker.domain.board.dto.request.PostRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 업데이트 로그 게시글을 수정한다. */
@Component
@RequiredArgsConstructor
public class UpdateUpdateLogUseCase {

  private final BoardAdminService boardAdminService;

  public void invoke(Long boardId, PostRequest request, String userId) {
    boardAdminService.updateUpdateLog(boardId, request, userId);
  }
}
