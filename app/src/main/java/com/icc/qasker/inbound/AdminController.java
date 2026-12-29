package com.icc.qasker.inbound;

import com.icc.qasker.domain.board.usecase.CreateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.ReplyUseCase;
import com.icc.qasker.domain.board.usecase.UpdateUpdateLogUseCase;
import com.icc.qasker.domain.board.usecase.UploadImageUseCase;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizset.usecase.GetQualityReviewResultUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestExplanationReviewUseCase;
import com.icc.qasker.domain.quizset.usecase.RequestQualityReviewBulkUseCase;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.request.PostRequest;
import com.icc.qasker.inbound.request.ReplyRequest;
import com.icc.qasker.inbound.request.ReviewProblemSetsRequest;
import com.icc.qasker.inbound.response.ExplanationReviewResponse;
import com.icc.qasker.inbound.response.QualityReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Admin", description = "관리자 전용 API")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

  private final RequestQualityReviewBulkUseCase requestQualityReviewBulkUseCase;
  private final GetQualityReviewResultUseCase getQualityReviewResultUseCase;
  private final RequestExplanationReviewUseCase requestExplanationReviewUseCase;
  private final CreateUpdateLogUseCase createUpdateLogUseCase;
  private final UpdateUpdateLogUseCase updateUpdateLogUseCase;
  private final ReplyUseCase replyUseCase;
  private final UploadImageUseCase uploadImageUseCase;

  @Operation(summary = "여러 세트 품질 재검토를 일괄 요청한다(Pass 2, 비동기)")
  @PostMapping("/problem-sets/quality-review")
  public ResponseEntity<?> requestQualityReviewBulk(@RequestBody ReviewProblemSetsRequest request) {
    requestQualityReviewBulkUseCase.invoke(request.toQualityReviewInput());
    return ResponseEntity.accepted().build();
  }

  @Operation(summary = "세트 품질 재검토 결과를 조회한다")
  @GetMapping("/problem-sets/{setId}/quality-review")
  public ResponseEntity<QualityReviewResponse> getQualityReviewResult(@PathVariable Long setId) {
    return getQualityReviewResultUseCase
        .invoke(new GetQualityReviewResultUseCase.Input(setId))
        .result()
        .map(QualityReviewResponse::from)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
  }

  @Operation(summary = "여러 세트 해설 형식 검증(정규식)을 일괄 수행한다")
  @PostMapping("/problem-sets/explanation-review")
  public ResponseEntity<List<ExplanationReviewResponse>> requestExplanationReview(
      @RequestBody ReviewProblemSetsRequest request) {
    return ResponseEntity.ok(
        requestExplanationReviewUseCase
            .invoke(request.toExplanationReviewInput())
            .reviews()
            .stream()
            .map(ExplanationReviewResponse::from)
            .toList());
  }

  @Operation(summary = "업데이트 로그를 작성한다")
  @PostMapping("/boards/update-logs")
  public ResponseEntity<?> createUpdateLog(
      @RequestBody PostRequest request, @UserId String userId) {
    createUpdateLogUseCase.invoke(request.toCreateUpdateLogInput(userId));
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "업데이트 로그를 수정한다")
  @PutMapping("/boards/update-logs/{boardId}")
  public ResponseEntity<?> updateUpdateLog(
      @PathVariable Long boardId, @Valid @RequestBody PostRequest request, @UserId String userId) {
    updateUpdateLogUseCase.invoke(request.toUpdateUpdateLogInput(boardId, userId));
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "게시글에 관리자 답변을 단다")
  @PostMapping("/boards/{boardId}/replies")
  public ResponseEntity<?> reply(
      @RequestBody ReplyRequest replyRequest, @PathVariable Long boardId, @UserId String userId) {
    replyUseCase.invoke(replyRequest.toInput(boardId, userId));
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "업데이트 로그용 이미지를 업로드한다")
  @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
    try {
      UploadImageUseCase.Output output =
          uploadImageUseCase.invoke(
              new UploadImageUseCase.Input(
                  file.getInputStream(),
                  file.getSize(),
                  file.getContentType(),
                  file.getOriginalFilename()));
      return ResponseEntity.ok(Map.of("url", output.imageUrl()));
    } catch (IOException e) {
      throw new CustomException(ExceptionMessage.FILE_UPLOAD_FAILED);
    }
  }
}
