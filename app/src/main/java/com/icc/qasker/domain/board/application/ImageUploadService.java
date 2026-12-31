package com.icc.qasker.domain.board.application;

import com.icc.qasker.domain.oci.application.ObjectStorageService;
import com.icc.qasker.outbound.oci.request.ImageUploadRequest;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImageUploadService {

  private final ObjectStorageService objectStorageService;

  /** 이미지를 올리고 URL 을 돌려준다. */
  public String upload(
      InputStream inputStream, long contentLength, String contentType, String originalFileName) {
    return objectStorageService.uploadImage(
        ImageUploadRequest.of(inputStream, contentLength, contentType, originalFileName));
  }
}
