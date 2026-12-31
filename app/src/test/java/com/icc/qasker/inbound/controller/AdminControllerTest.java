package com.icc.qasker.inbound.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.board.application.BoardAdminService;
import com.icc.qasker.domain.board.application.ImageUploadService;
import com.icc.qasker.domain.board.usecase.CreateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.ReplyUseCase;
import com.icc.qasker.domain.board.usecase.UpdateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.UploadImageUseCase;
import com.icc.qasker.domain.oci.application.ObjectStorageService;
import com.icc.qasker.domain.oci.exception.FileUploadFailedException;
import com.icc.qasker.domain.quizset.application.quality.ExplanationReviewService;
import com.icc.qasker.domain.quizset.application.quality.QualityReviewService;
import com.icc.qasker.domain.quizset.usecase.GetQualityReviewResultUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestExplanationReviewUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestQualityReviewBulkUseCase;
import com.icc.qasker.inbound.request.PostRequest;
import com.icc.qasker.inbound.request.ReplyRequest;
import com.icc.qasker.outbound.oci.request.ImageUploadRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * AdminController 회귀 테스트.
 *
 * <p>이미지 업로드 성공/실패 경로와 게시판 관리 위임 호출을 검증한다.
 */
class AdminControllerTest {

  private BoardAdminService boardAdminService;
  private ObjectStorageService objectStorageService;
  private AdminController adminController;

  @BeforeEach
  void setUp() {
    boardAdminService = mock(BoardAdminService.class);
    objectStorageService = mock(ObjectStorageService.class);
    adminController =
        new AdminController(
            new RequestQualityReviewBulkUseCase(mock(QualityReviewService.class)),
            new GetQualityReviewResultUseCase(mock(QualityReviewService.class)),
            new RequestExplanationReviewUseCase(mock(ExplanationReviewService.class)),
            new CreateUpdateLogUseCase(boardAdminService),
            new UpdateUpdateLogUseCase(boardAdminService),
            new ReplyUseCase(boardAdminService),
            new UploadImageUseCase(new ImageUploadService(objectStorageService)));
  }

  private MultipartFile validImageFile() throws IOException {
    MultipartFile file = mock(MultipartFile.class);
    when(file.isEmpty()).thenReturn(false);
    when(file.getSize()).thenReturn(1024L);
    when(file.getContentType()).thenReturn("image/png");
    when(file.getOriginalFilename()).thenReturn("shot.png");
    when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] {1, 2, 3}));
    return file;
  }

  @Test
  @DisplayName("유효한 이미지면 스토리지에 업로드하고 URL을 반환한다")
  void uploadImageSuccess() throws IOException {
    MultipartFile file = validImageFile();
    when(objectStorageService.uploadImage(any(ImageUploadRequest.class)))
        .thenReturn("https://cdn.example.com/shot.png");

    ResponseEntity<Map<String, String>> response = adminController.uploadImage(file);

    assertThat(response.getStatusCode().value()).isEqualTo(200);
    assertThat(response.getBody()).containsEntry("url", "https://cdn.example.com/shot.png");
    ArgumentCaptor<ImageUploadRequest> request = ArgumentCaptor.forClass(ImageUploadRequest.class);
    verify(objectStorageService).uploadImage(request.capture());
    assertThat(request.getValue().contentLength()).isEqualTo(1024L);
    assertThat(request.getValue().contentType()).isEqualTo("image/png");
    assertThat(request.getValue().originalFileName()).isEqualTo("shot.png");
  }

  @Test
  @DisplayName("스토리지 업로드 중 IOException이면 FILE_UPLOAD_FAILED")
  void uploadImageIoException() throws IOException {
    MultipartFile file = mock(MultipartFile.class);
    when(file.isEmpty()).thenReturn(false);
    when(file.getSize()).thenReturn(1024L);
    when(file.getContentType()).thenReturn("image/jpeg");
    when(file.getOriginalFilename()).thenReturn("a.jpg");
    when(file.getInputStream()).thenThrow(new IOException("stream closed"));

    assertThatThrownBy(() -> adminController.uploadImage(file))
        .isInstanceOf(FileUploadFailedException.class);
  }

  @Nested
  @DisplayName("게시판 관리 위임")
  class BoardDelegation {

    @Test
    @DisplayName("createUpdateLog는 BoardAdminService에 위임한다")
    void createUpdateLog() {
      PostRequest request = new PostRequest("제목", "내용");

      adminController.createUpdateLog(request, "admin-1");

      verify(boardAdminService).createUpdateLog("제목", "내용", "admin-1");
    }

    @Test
    @DisplayName("updateUpdateLog는 BoardAdminService에 위임한다")
    void updateUpdateLog() {
      PostRequest request = new PostRequest("제목", "내용");

      adminController.updateUpdateLog(7L, request, "admin-1");

      verify(boardAdminService).updateUpdateLog(7L, "제목", "내용", "admin-1");
    }

    @Test
    @DisplayName("reply는 BoardAdminService에 boardId/userId/content를 전달한다")
    void reply() {
      ReplyRequest replyRequest = new ReplyRequest("관리자 답변");

      adminController.reply(replyRequest, 9L, "admin-1");

      verify(boardAdminService).reply(9L, "admin-1", "관리자 답변");
    }
  }
}
