package com.icc.qasker.domain.quizmake.application.upload;

import com.icc.qasker.domain.ai.application.GeminiFileService;
import com.icc.qasker.domain.common.exception.ServerErrorException;
import com.icc.qasker.domain.document.application.ConvertService;
import com.icc.qasker.domain.document.exception.ConvertFailedException;
import com.icc.qasker.domain.document.exception.UnsupportedFileTypeException;
import com.icc.qasker.domain.oci.application.FileValidateService;
import com.icc.qasker.domain.oci.exception.FileUploadFailedException;
import com.icc.qasker.domain.quizmake.exception.ExtensionNotExistException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

  private final GeminiFileService geminiFileService;
  private final FileValidateService fileValidateService;
  private final ConvertService convertService;
  private final MeterRegistry registry;

  @PostConstruct
  void eagerRegisterMetrics() {
    for (String type : new String[] {"pdf", "pptx", "ppt", "docx", "doc"}) {
      Counter.builder("file.upload.request")
          .description("파일 업로드 요청 수 (확장자별)")
          .tag("file_type", type)
          .register(registry);
    }
  }

  /** 자료를 PDF 로 맞춰 저장하고 CDN URL 을 돌려준다. */
  public String upload(UploadFile file) {
    String originalFileName = file.fileName();

    fileValidateService.validateFileWithThrowing(originalFileName, file.size(), file.contentType());

    Path tempFile = null;
    Path pdfFile = null;
    try {
      // 요청 파일 타입 카운팅
      String extension = getExtensionOf(originalFileName);
      Counter.builder("file.upload.request")
          .description("파일 업로드 요청 수 (확장자별)")
          .tag("file_type", extension.substring(1).toLowerCase())
          .register(registry)
          .increment();

      // 1. 임시 파일로 저장
      tempFile = Files.createTempFile(UUID.randomUUID().toString(), extension);
      file.content().writeTo(tempFile);

      // 2. PDF 변환 (이미 PDF이면 그대로 반환)
      String fileName = tempFile.getFileName().toString();
      if (fileName.toLowerCase().endsWith(".pdf")) {
        pdfFile = tempFile;
      } else {
        pdfFile = convertService.convertToPdf(tempFile);
      }

      // 3. GCS 업로드 — PDF 의 단일 저장소. CDN 이 같은 객체를 사용자에게, 생성 시 Gemini 가 gs:// 로 직접 읽는다
      String cdnUrl = geminiFileService.storePdf(pdfFile, originalFileName);
      return cdnUrl;
    } catch (ExtensionNotExistException
        | UnsupportedFileTypeException
        | ConvertFailedException
        | FileUploadFailedException e) {
      throw e;
    } catch (Exception e) {
      throw new ServerErrorException("파일 업로드 실패: " + originalFileName, e);
    } finally {
      deleteQuietly(tempFile);
      deleteQuietly(pdfFile);
    }
  }

  private String getExtensionOf(String fileName) {
    if (fileName == null) {
      throw new ExtensionNotExistException();
    }
    int lastDotIndex = fileName.lastIndexOf(".");
    if (lastDotIndex == -1) {
      throw new ExtensionNotExistException();
    }
    return fileName.substring(lastDotIndex);
  }

  private void deleteQuietly(Path path) {
    if (path != null) {
      try {
        Files.deleteIfExists(path);
      } catch (Exception e) {
        log.warn("[파일 정리 실패] 임시 파일 삭제 실패 path={}", path, e);
      }
    }
  }
}
