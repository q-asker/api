package com.icc.qasker.outbound.oci.request;

import java.io.InputStream;

/** 이미지 저장소 업로드 요청. */
public record ImageUploadRequest(
    InputStream inputStream, long contentLength, String contentType, String originalFileName) {

  public static ImageUploadRequest of(
      InputStream inputStream, long contentLength, String contentType, String originalFileName) {
    return new ImageUploadRequest(inputStream, contentLength, contentType, originalFileName);
  }
}
