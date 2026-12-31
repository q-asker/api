package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizhistory.model.HistoryScope;
import com.icc.qasker.domain.quizhistory.usecase.AssignFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.CheckHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteAllHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryDetailUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryListUseCase;
import com.icc.qasker.domain.quizhistory.usecase.InitHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.SaveHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.UpdateHistoryTitleUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.AssignFolderRequest;
import com.icc.qasker.inbound.request.ChangeHistoryTitleRequest;
import com.icc.qasker.inbound.request.InitHistoryRequest;
import com.icc.qasker.inbound.request.SaveHistoryRequest;
import com.icc.qasker.inbound.response.EssayHistoryDetailResponse;
import com.icc.qasker.inbound.response.HistoryCheckResponse;
import com.icc.qasker.inbound.response.HistoryDetailResponse;
import com.icc.qasker.inbound.response.HistoryIdResponse;
import com.icc.qasker.inbound.response.HistoryPageResponse;
import com.icc.qasker.util.HashUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 퀴즈 히스토리 API (Shadow Copy 패턴)
 *
 * <p>원본 ProblemSet과 독립적으로 사용자가 독립적인 히스토리(제목, 답안, 점수)를 갖는다.
 */
@Tag(name = "QuizHistory", description = "퀴즈 히스토리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/history")
public class QuizHistoryController {

  private final InitHistoryUseCase initHistoryUseCase;
  private final SaveHistoryUseCase saveHistoryUseCase;
  private final UpdateHistoryTitleUseCase updateHistoryTitleUseCase;
  private final AssignFolderUseCase assignFolderUseCase;
  private final DeleteHistoryUseCase deleteHistoryUseCase;
  private final DeleteAllHistoryUseCase deleteAllHistoryUseCase;
  private final CheckHistoryUseCase checkHistoryUseCase;
  private final GetHistoryListUseCase getHistoryListUseCase;
  private final GetHistoryDetailUseCase getHistoryDetailUseCase;
  private final GetEssayHistoryDetailUseCase getEssayHistoryDetailUseCase;
  private final HashUtil hashUtil;

  @Operation(summary = "퀴즈 생성 시 히스토리를 초기화한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping("/init")
  public ResponseEntity<HistoryIdResponse> initHistory(
      @UserId String userId, @Valid @RequestBody InitHistoryRequest request) {
    InitHistoryUseCase.Output output = initHistoryUseCase.invoke(request.toInput(userId, hashUtil));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(HistoryIdResponse.of(output.historyId(), hashUtil));
  }

  @Operation(summary = "퀴즈 완료 후 답안 및 점수를 저장한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping
  public ResponseEntity<HistoryIdResponse> saveHistory(
      @UserId String userId, @Valid @RequestBody SaveHistoryRequest request) {
    SaveHistoryUseCase.Output output = saveHistoryUseCase.invoke(request.toInput(userId, hashUtil));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(HistoryIdResponse.of(output.historyId(), hashUtil));
  }

  @Operation(summary = "퀴즈 히스토리 제목을 변경한다")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{historyId}/title")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void updateHistoryTitle(
      @UserId String userId,
      @PathVariable String historyId,
      @Valid @RequestBody ChangeHistoryTitleRequest request) {
    updateHistoryTitleUseCase.invoke(request.toInput(userId, historyId, hashUtil));
  }

  @Operation(summary = "퀴즈 기록을 폴더에 배정하거나 미분류로 해제한다 (folderId=null이면 해제)")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{historyId}/folder")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void assignFolder(
      @UserId String userId,
      @PathVariable String historyId,
      @RequestBody AssignFolderRequest request) {
    assignFolderUseCase.invoke(request.toInput(userId, historyId, hashUtil));
  }

  @Operation(summary = "특정 퀴즈 기록을 삭제한다")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/{historyId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteHistory(@UserId String userId, @PathVariable String historyId) {
    deleteHistoryUseCase.invoke(new DeleteHistoryUseCase.Input(userId, hashUtil.decode(historyId)));
  }

  @Operation(summary = "모든 퀴즈 기록을 삭제한다")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/all")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAllHistory(@UserId String userId) {
    deleteAllHistoryUseCase.invoke(new DeleteAllHistoryUseCase.Input(userId));
  }

  @Operation(summary = "해당 문제세트에 대한 히스토리 존재 여부를 확인한다")
  @GetMapping("/check/{problemSetId}")
  public ResponseEntity<HistoryCheckResponse> checkHistory(
      @UserId String userId, @PathVariable String problemSetId) {
    return ResponseEntity.ok(
        HistoryCheckResponse.from(
            checkHistoryUseCase.invoke(
                new CheckHistoryUseCase.Input(userId, hashUtil.decode(problemSetId))),
            hashUtil));
  }

  @Operation(summary = "내 퀴즈 히스토리 목록을 페이지 단위로 조회한다 (전체/미분류/특정 폴더)")
  @GetMapping
  public ResponseEntity<HistoryPageResponse> getHistoryList(
      @UserId String userId,
      @RequestParam(defaultValue = "ALL") HistoryScope scope,
      @RequestParam(required = false) String folderId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    // 폴더 범위가 아니면 folderId 를 쓰지 않으므로 해석하지 않는다. 비어 있을 때의 안내는 도메인이 맡는다.
    Long decodedFolderId =
        scope == HistoryScope.FOLDER && folderId != null && !folderId.isBlank()
            ? hashUtil.decode(folderId)
            : null;
    return ResponseEntity.ok(
        HistoryPageResponse.from(
            getHistoryListUseCase.invoke(
                new GetHistoryListUseCase.Input(userId, scope, decodedFolderId, page, size)),
            hashUtil));
  }

  @Operation(summary = "퀴즈 히스토리 상세를 조회한다 (문제 + 답안 + 정답)")
  @GetMapping("/{historyId}")
  public ResponseEntity<HistoryDetailResponse> getHistoryDetail(
      @UserId String userId, @PathVariable String historyId) {
    return ResponseEntity.ok(
        HistoryDetailResponse.from(
            getHistoryDetailUseCase.invoke(
                new GetHistoryDetailUseCase.Input(userId, hashUtil.decode(historyId))),
            hashUtil));
  }

  @Operation(summary = "ESSAY 히스토리 상세를 조회한다 (문제 + 답안 + 최신 채점 결과)")
  @GetMapping("/{historyId}/essay")
  public ResponseEntity<EssayHistoryDetailResponse> getEssayHistoryDetail(
      @UserId String userId, @PathVariable String historyId) {
    return ResponseEntity.ok(
        EssayHistoryDetailResponse.from(
            getEssayHistoryDetailUseCase.invoke(
                new GetEssayHistoryDetailUseCase.Input(userId, hashUtil.decode(historyId))),
            hashUtil));
  }
}
