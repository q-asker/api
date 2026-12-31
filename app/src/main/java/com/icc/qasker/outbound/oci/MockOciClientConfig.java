package com.icc.qasker.outbound.oci;

import com.icc.qasker.config.properties.CdnProperties;
import com.icc.qasker.domain.oci.application.ObjectStorageService;
import com.icc.qasker.outbound.oci.request.ImageUploadRequest;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/** stress-test·test·mock 프로파일에서 실제 OCI 연결 없이 업로드를 시뮬레이션한다. */
@Slf4j
@Configuration
@Profile({"stress-test", "test", "mock"})
public class MockOciClientConfig {

  @Bean
  @Primary
  public ObjectStorageService mockObjectStorageService(CdnProperties cdnProperties) {
    return new ObjectStorageService() {
      @Override
      public String uploadImage(ImageUploadRequest request) {
        log.info("Mock OCI Image Upload: {}", request.originalFileName());
        String ext =
            request.originalFileName().substring(request.originalFileName().lastIndexOf("."));
        return cdnProperties.imageBaseUrl() + "/images/" + UUID.randomUUID() + ext;
      }
    };
  }
}
