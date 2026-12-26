package com.icc.qasker.config.oci;

import com.icc.qasker.config.properties.CdnProperties;
import com.icc.qasker.domain.oci.ObjectStorageService;
import java.io.InputStream;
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
      public String uploadImage(
          InputStream inputStream,
          long contentLength,
          String contentType,
          String originalFileName) {
        log.info("Mock OCI Image Upload: {}", originalFileName);
        String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
        return cdnProperties.imageBaseUrl() + "/images/" + UUID.randomUUID() + ext;
      }
    };
  }
}
