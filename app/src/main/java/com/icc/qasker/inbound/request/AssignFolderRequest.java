package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizhistory.usecase.AssignFolderUseCase;
import com.icc.qasker.util.HashUtil;

/** 기록을 폴더에 배정/해제. folderId가 null이면 미분류로 해제한다. */
public record AssignFolderRequest(String folderId) {

  public AssignFolderUseCase.Input toInput(String userId, String historyId, HashUtil hashUtil) {
    Long decodedFolderId = folderId == null ? null : hashUtil.decode(folderId);
    return new AssignFolderUseCase.Input(userId, hashUtil.decode(historyId), decodedFolderId);
  }
}
