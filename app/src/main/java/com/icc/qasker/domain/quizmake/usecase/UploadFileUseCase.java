package com.icc.qasker.domain.quizmake.usecase;

import com.icc.qasker.domain.quizmake.application.upload.FileUploadService;
import com.icc.qasker.domain.quizmake.application.upload.UploadFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 학습 자료를 업로드한다. */
@Component
@RequiredArgsConstructor
public class UploadFileUseCase {

  private final FileUploadService fileUploadService;

  public FileUploadResponse invoke(UploadFile file) {
    return new FileUploadResponse(fileUploadService.upload(file));
  }

  public record FileUploadResponse(String uploadedUrl) {}
}
