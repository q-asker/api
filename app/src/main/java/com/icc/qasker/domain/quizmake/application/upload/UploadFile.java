package com.icc.qasker.domain.quizmake.application.upload;

import java.io.IOException;
import java.nio.file.Path;

/** 업로드할 학습 자료. */
public record UploadFile(String fileName, long size, String contentType, Content content) {

  /** 파일 내용을 지정한 경로에 쓴다. */
  @FunctionalInterface
  public interface Content {
    void writeTo(Path target) throws IOException;
  }
}
