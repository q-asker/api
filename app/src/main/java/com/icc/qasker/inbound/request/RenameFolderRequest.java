package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizhistory.usecase.RenameFolderUseCase;
import com.icc.qasker.util.HashUtil;

/** 폴더 이름 변경 요청. 이름 검증(빈/공백/50자)은 서비스 계층에서 수행한다. */
public record RenameFolderRequest(String name) {

  public RenameFolderUseCase.Input toInput(String userId, String folderId, HashUtil hashUtil) {
    return new RenameFolderUseCase.Input(userId, hashUtil.decode(folderId), name);
  }
}
