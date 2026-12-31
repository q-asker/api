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

  public Output invoke(Input input) {
    UploadFile file =
        new UploadFile(input.fileName(), input.size(), input.contentType(), input.content());
    return new Output(fileUploadService.upload(file));
  }

  public record Input(String fileName, long size, String contentType, UploadFile.Content content) {}

  public record Output(String uploadedUrl) {}
}
