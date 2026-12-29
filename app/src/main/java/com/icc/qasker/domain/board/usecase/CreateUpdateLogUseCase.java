package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.board.application.BoardAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 업데이트 로그 게시글을 작성한다. */
@Component
@RequiredArgsConstructor
public class CreateUpdateLogUseCase {

  private final BoardAdminService boardAdminService;

  public void invoke(String title, String content, String userId) {
    boardAdminService.createUpdateLog(title, content, userId);
  }
}
