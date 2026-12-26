package com.icc.qasker.domain.admin.usecase;

import com.icc.qasker.domain.board.application.BoardAdminService;
import com.icc.qasker.domain.board.dto.request.PostRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 업데이트 로그 게시글을 작성한다. */
@Component
@RequiredArgsConstructor
public class CreateUpdateLogUseCase {

  private final BoardAdminService boardAdminService;

  public void invoke(PostRequest request, String userId) {
    boardAdminService.createUpdateLog(request, userId);
  }
}
