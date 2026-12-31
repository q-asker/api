package com.icc.qasker.inbound.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.icc.qasker.domain.ai.application.GeminiFileService;
import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.document.application.ConvertService;
import com.icc.qasker.domain.oci.application.FileValidateService;
import com.icc.qasker.domain.quizmake.application.upload.FileUploadService;
import com.icc.qasker.domain.quizmake.exception.ExtensionNotExistException;
import com.icc.qasker.domain.quizmake.usecase.UploadFileUseCase;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** 업로드한 파일의 이름·크기·형식·내용이 저장까지 그대로 전달되는지 고정한다. */
class FileUploadControllerTest {

  private static final byte[] CONTENT = "%PDF-1.7 test".getBytes();

  private GeminiFileService geminiFileService;
  private FileValidateService fileValidateService;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    geminiFileService = mock(GeminiFileService.class);
    fileValidateService = mock(FileValidateService.class);
    mockMvc =
        MockMvcBuilders.standaloneSetup(
                new FileUploadController(
                    new UploadFileUseCase(
                        new FileUploadService(
                            geminiFileService,
                            fileValidateService,
                            mock(ConvertService.class),
                            new SimpleMeterRegistry()))))
            .build();
  }

  @Test
  @DisplayName("PDF 를 저장하고 주소를 돌려준 뒤 임시 파일을 지운다")
  void uploadsPdf() throws Exception {
    AtomicReference<Path> stored = new AtomicReference<>();
    when(geminiFileService.storePdf(any(), eq("lecture.pdf")))
        .thenAnswer(
            invocation -> {
              stored.set(invocation.getArgument(0));
              assertThat(Files.readAllBytes(stored.get())).isEqualTo(CONTENT);
              return "https://files.test/a.pdf";
            });

    mockMvc
        .perform(
            multipart("/upload-doc")
                .file(new MockMultipartFile("file", "lecture.pdf", "application/pdf", CONTENT)))
        .andExpect(status().isOk())
        .andExpect(content().string("{\"uploadedUrl\":\"https://files.test/a.pdf\"}"));

    verify(fileValidateService)
        .validateFileWithThrowing("lecture.pdf", CONTENT.length, "application/pdf");
    assertThat(stored.get()).doesNotExist();
  }

  @Test
  @DisplayName("검증에 걸린 파일은 저장하지 않는다")
  void rejectsInvalidFile() {
    doThrow(new ExtensionNotExistException())
        .when(fileValidateService)
        .validateFileWithThrowing(any(), any(Long.class), any());

    assertThat(
            catchThrowable(
                () ->
                    mockMvc.perform(
                        multipart("/upload-doc")
                            .file(new MockMultipartFile("file", "lecture", null, CONTENT)))))
        .hasRootCauseInstanceOf(CustomException.class);
    verify(geminiFileService, never()).storePdf(any(), any());
  }
}
