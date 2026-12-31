package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.quizmake.usecase.UploadFileUseCase;

public record FileUploadResponse(String uploadedUrl) {

  public static FileUploadResponse from(UploadFileUseCase.Output output) {
    return new FileUploadResponse(output.uploadedUrl());
  }
}
