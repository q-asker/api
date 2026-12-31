package com.icc.qasker.domain.oci.application;

import com.icc.qasker.outbound.oci.request.ImageUploadRequest;

public interface ObjectStorageService {

  /** 이미지 파일을 Object Storage에 업로드하고 CDN URL을 반환한다. */
  String uploadImage(ImageUploadRequest request);
}
