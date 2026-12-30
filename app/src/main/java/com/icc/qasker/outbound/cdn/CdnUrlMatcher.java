package com.icc.qasker.outbound.cdn;

import com.icc.qasker.config.properties.CdnProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 주소가 우리 CDN 에 올린 파일인지 확인한다. */
@Component
@RequiredArgsConstructor
public class CdnUrlMatcher {

  private final CdnProperties cdnProperties;

  public boolean matches(String url) {
    return url.startsWith(cdnProperties.imageBaseUrl())
        || url.startsWith(cdnProperties.fileBaseUrl());
  }
}
