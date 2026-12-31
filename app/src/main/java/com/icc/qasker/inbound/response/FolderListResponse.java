package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizhistory.usecase.GetFoldersUseCase;
import com.icc.qasker.util.HashUtil;
import java.util.List;

/** 폴더 목록 응답. unclassifiedCount는 어느 폴더에도 속하지 않은 기록 수(미분류). */
public record FolderListResponse(List<FolderSummaryResponse> folders, long unclassifiedCount) {

  public static FolderListResponse from(GetFoldersUseCase.Output list, HashUtil hashUtil) {
    return new FolderListResponse(
        list.folders().stream()
            .map(f -> new FolderSummaryResponse(hashUtil.encode(f.folderId()), f.name(), f.count()))
            .toList(),
        list.unclassifiedCount());
  }

  /** 폴더 목록 항목. count는 해당 폴더에 속한 기록 수. */
  public record FolderSummaryResponse(String folderId, String name, long count) {}
}
