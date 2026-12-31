package com.icc.qasker.domain.oci.application;

import com.icc.qasker.config.properties.FileValidationProperties;
import com.icc.qasker.domain.common.exception.InvalidUrlException;
import com.icc.qasker.domain.oci.exception.ExtensionInvalidException;
import com.icc.qasker.domain.oci.exception.FileNameNotExistException;
import com.icc.qasker.domain.oci.exception.FileNameTooLongException;
import com.icc.qasker.domain.oci.exception.OutOfFileSizeException;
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
      throw new InvalidUrlException();
    }
  }

  public void validateFileWithThrowing(String fileName, long fileSize, String contentType) {
    int maxFileNameLength = fileValidationProperties.maxFileNameLength();
    String allowedExtensions = fileValidationProperties.allowedExtensions();

    if (fileSize > fileValidationProperties.maxFileSize()) {
      throw new OutOfFileSizeException();
    }
    if (fileName == null) {
      throw new FileNameNotExistException();
    }
    if (fileName.length() > maxFileNameLength) {
      throw new FileNameTooLongException();
    }
    if (contentType == null || !allowedExtensions.contains(contentType)) {
      throw new ExtensionInvalidException();
    }
  }
}
