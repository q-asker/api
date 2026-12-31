package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.oci.application.ObjectStorageService;
import com.icc.qasker.outbound.oci.request.ImageUploadRequest;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 관리자 게시글용 이미지를 업로드하고 URL 을 돌려준다. */
@Component
@RequiredArgsConstructor
public class UploadImageUseCase {

  private final ObjectStorageService objectStorageService;

  public Output invoke(Input input) {
    return new Output(
        objectStorageService.uploadImage(
            ImageUploadRequest.of(
                input.inputStream(),
                input.contentLength(),
                input.contentType(),
                input.originalFileName())));
  }

  public record Input(
      InputStream inputStream, long contentLength, String contentType, String originalFileName) {}

  public record Output(String imageUrl) {}
}
