package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizhistory.usecase.CreateFolderUseCase;
import com.icc.qasker.util.HashUtil;

/** 폴더 생성 응답. folderId는 Hashids 인코딩 문자열. */
public record FolderResponse(String folderId, String name) {

  public static FolderResponse from(CreateFolderUseCase.Output folder, HashUtil hashUtil) {
    return new FolderResponse(hashUtil.encode(folder.folderId()), folder.name());
  }
}
