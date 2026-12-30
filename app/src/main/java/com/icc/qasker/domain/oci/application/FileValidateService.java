package com.icc.qasker.domain.oci.application;

import com.icc.qasker.config.properties.FileValidationProperties;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.outbound.cdn.CdnUrlMatcher;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FileValidateService {

  private final CdnUrlMatcher cdnUrlMatcher;
  private final FileValidationProperties fileValidationProperties;

  public void checkCdnUrlWithThrowing(String url) {
    if (!cdnUrlMatcher.matches(url)) {
      throw new CustomException(ExceptionMessage.INVALID_URL_REQUEST);
    }
  }

  public void validateFileWithThrowing(String fileName, long fileSize, String contentType) {
    int maxFileNameLength = fileValidationProperties.maxFileNameLength();
    String allowedExtensions = fileValidationProperties.allowedExtensions();

    if (fileSize > fileValidationProperties.maxFileSize()) {
      throw new CustomException(ExceptionMessage.OUT_OF_FILE_SIZE);
    }
    if (fileName == null) {
      throw new CustomException(ExceptionMessage.FILE_NAME_NOT_EXIST);
    }
    if (fileName.length() > maxFileNameLength) {
      throw new CustomException(ExceptionMessage.FILE_NAME_TOO_LONG);
    }
    if (contentType == null || !allowedExtensions.contains(contentType)) {
      throw new CustomException(ExceptionMessage.EXTENSION_INVALID);
    }
  }
}
