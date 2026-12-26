package com.icc.qasker.inbound;

import com.icc.qasker.domain.quizhistory.dto.ferequest.AssignFolderRequest;
import com.icc.qasker.domain.quizhistory.dto.ferequest.ChangeHistoryTitleRequest;
import com.icc.qasker.domain.quizhistory.dto.ferequest.InitHistoryRequest;
import com.icc.qasker.domain.quizhistory.dto.ferequest.SaveHistoryRequest;
import com.icc.qasker.domain.quizhistory.dto.feresponse.HistoryIdResponse;
import com.icc.qasker.domain.quizhistory.usecase.AssignFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteAllHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.InitHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.SaveHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.UpdateHistoryTitleUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 퀴즈 히스토리 커맨드 API (Shadow Copy 패턴)
 *
 * <p>원본 ProblemSet과 독립적으로 사용자가 독립적인 히스토리(제목, 답안, 점수)를 갖는다.
 */
@Tag(name = "QuizHistory", description = "퀴즈 히스토리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/history")
public class QuizHistoryCommandController {

  private final InitHistoryUseCase initHistoryUseCase;
  private final SaveHistoryUseCase saveHistoryUseCase;
  private final UpdateHistoryTitleUseCase updateHistoryTitleUseCase;
  private final AssignFolderUseCase assignFolderUseCase;
  private final DeleteHistoryUseCase deleteHistoryUseCase;
  private final DeleteAllHistoryUseCase deleteAllHistoryUseCase;

  @Operation(summary = "퀴즈 생성 시 히스토리를 초기화한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping("/init")
  public ResponseEntity<HistoryIdResponse> initHistory(
      @UserId String userId, @Valid @RequestBody InitHistoryRequest request) {
    String historyId = initHistoryUseCase.invoke(userId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(new HistoryIdResponse(historyId));
  }

  @Operation(summary = "퀴즈 완료 후 답안 및 점수를 저장한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping
  public ResponseEntity<HistoryIdResponse> saveHistory(
      @UserId String userId, @Valid @RequestBody SaveHistoryRequest request) {
    String historyId = saveHistoryUseCase.invoke(userId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(new HistoryIdResponse(historyId));
  }

  @Operation(summary = "퀴즈 히스토리 제목을 변경한다")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{historyId}/title")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void updateHistoryTitle(
      @UserId String userId,
      @PathVariable String historyId,
      @Valid @RequestBody ChangeHistoryTitleRequest request) {
    updateHistoryTitleUseCase.invoke(userId, historyId, request.title());
  }

  @Operation(summary = "퀴즈 기록을 폴더에 배정하거나 미분류로 해제한다 (folderId=null이면 해제)")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{historyId}/folder")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void assignFolder(
      @UserId String userId,
      @PathVariable String historyId,
      @RequestBody AssignFolderRequest request) {
    assignFolderUseCase.invoke(userId, historyId, request.folderId());
  }

  @Operation(summary = "특정 퀴즈 기록을 삭제한다")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/{historyId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteHistory(@UserId String userId, @PathVariable String historyId) {
    deleteHistoryUseCase.invoke(userId, historyId);
  }

  @Operation(summary = "모든 퀴즈 기록을 삭제한다")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/all")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAllHistory(@UserId String userId) {
    deleteAllHistoryUseCase.invoke(userId);
  }
}
