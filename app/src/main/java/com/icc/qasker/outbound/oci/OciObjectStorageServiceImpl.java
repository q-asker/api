package com.icc.qasker.outbound.oci;

import com.icc.qasker.config.properties.CdnProperties;
import com.icc.qasker.config.properties.OciObjectStorageProperties;
import com.icc.qasker.domain.oci.application.ObjectStorageService;
import com.icc.qasker.outbound.oci.request.ImageUploadRequest;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;
import com.oracle.bmc.objectstorage.transfer.UploadManager;
import com.oracle.bmc.objectstorage.transfer.UploadManager.UploadRequest;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

@Slf4j
@Service
@ConditionalOnBean(UploadManager.class)
public class OciObjectStorageServiceImpl implements ObjectStorageService {

  private final CdnProperties cdnProperties;
  private final OciObjectStorageProperties ociProperties;
  private final UploadManager uploadManager;
  private final Timer imageUploadTimer;

  public OciObjectStorageServiceImpl(
      CdnProperties cdnProperties,
      OciObjectStorageProperties ociProperties,
      UploadManager uploadManager,
      MeterRegistry registry) {
    this.cdnProperties = cdnProperties;
    this.ociProperties = ociProperties;
    this.uploadManager = uploadManager;
    this.imageUploadTimer =
        Timer.builder("file.upload.oci.duration")
            .description("OCI Object Storage 이미지 업로드 소요 시간")
            .tag("type", "image")
            .register(registry);
  }

  @Override
  public String uploadImage(ImageUploadRequest image) {
    return imageUploadTimer.record(
        () -> {
          String extension =
              image.originalFileName().substring(image.originalFileName().lastIndexOf("."));
          String objectName = "images/" + UUID.randomUUID() + extension;

          // stream does not support mark/reset 워닝 방지를 위해 BufferedInputStream으로 래핑
          InputStream bufferedInputStream =
              image.inputStream().markSupported()
                  ? image.inputStream()
                  : new BufferedInputStream(image.inputStream());

          return upload(
              ociProperties.imageBucketName(),
              objectName,
              image.contentType(),
              image.originalFileName(),
              cdnProperties.imageBaseUrl(),
              request ->
                  UploadRequest.builder(bufferedInputStream, image.contentLength())
                      .allowOverwrite(true)
                      .build(request));
        });
  }

  /**
   * PutObjectRequest 조립 → 업로드 → CDN URL 생성의 공통 골격. 소스 타입(스트림/파일)별 UploadRequest 조립만 {@code
   * uploadRequestFactory}로 위임한다.
   */
  private String upload(
      String bucketName,
      String objectName,
      String contentType,
      String originalFileName,
      String cdnBaseUrl,
      Function<PutObjectRequest, UploadRequest> uploadRequestFactory) {
    String encodedFileName = UriUtils.encode(originalFileName, StandardCharsets.UTF_8);

    PutObjectRequest putObjectRequest =
        PutObjectRequest.builder()
            .namespaceName(ociProperties.namespace())
            .bucketName(bucketName)
            .objectName(objectName)
            .contentType(contentType)
            .opcMeta(Map.of("original-filename", encodedFileName))
            .build();

    uploadManager.upload(uploadRequestFactory.apply(putObjectRequest));

    String finalUrl = cdnBaseUrl + "/" + objectName;
    log.info("OCI 업로드 완료: {} -> {}", originalFileName, finalUrl);
    return finalUrl;
  }
}
