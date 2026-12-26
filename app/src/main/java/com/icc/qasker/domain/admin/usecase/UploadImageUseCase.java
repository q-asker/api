package com.icc.qasker.domain.admin.usecase;

import com.icc.qasker.domain.oci.ObjectStorageService;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 관리자 게시글용 이미지를 업로드하고 URL 을 돌려준다. */
@Component
@RequiredArgsConstructor
public class UploadImageUseCase {

  private final ObjectStorageService objectStorageService;

  public String invoke(
      InputStream inputStream, long contentLength, String contentType, String originalFileName) {
    return objectStorageService.uploadImage(
        inputStream, contentLength, contentType, originalFileName);
  }
}
