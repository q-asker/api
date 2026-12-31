package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizhistory.usecase.CreateFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetFoldersUseCase;
import com.icc.qasker.domain.quizhistory.usecase.RenameFolderUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.CreateFolderRequest;
import com.icc.qasker.inbound.request.RenameFolderRequest;
import com.icc.qasker.inbound.response.FolderListResponse;
import com.icc.qasker.inbound.response.FolderResponse;
import com.icc.qasker.util.HashUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 퀴즈 기록 폴더 API (생성·이름변경·삭제, 폴더별/미분류 기록 수를 담은 목록 조회). */
@Tag(name = "QuizFolder", description = "퀴즈 기록 폴더 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/folders")
public class QuizFolderController {

  private final CreateFolderUseCase createFolderUseCase;
  private final RenameFolderUseCase renameFolderUseCase;
  private final DeleteFolderUseCase deleteFolderUseCase;
  private final GetFoldersUseCase getFoldersUseCase;
  private final HashUtil hashUtil;

  @Operation(summary = "폴더를 생성한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping
  public ResponseEntity<FolderResponse> createFolder(
      @UserId String userId, @RequestBody CreateFolderRequest request) {
    FolderResponse response =
        FolderResponse.from(createFolderUseCase.invoke(request.toInput(userId)), hashUtil);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Operation(summary = "폴더 이름을 변경한다")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{folderId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void renameFolder(
      @UserId String userId,
      @PathVariable String folderId,
      @RequestBody RenameFolderRequest request) {
    renameFolderUseCase.invoke(request.toInput(userId, folderId, hashUtil));
  }

  @Operation(summary = "폴더를 삭제한다 (소속 기록은 미분류로 이동)")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/{folderId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteFolder(@UserId String userId, @PathVariable String folderId) {
    deleteFolderUseCase.invoke(new DeleteFolderUseCase.Input(userId, hashUtil.decode(folderId)));
  }

  @Operation(summary = "내 폴더 목록과 폴더별/미분류 기록 수를 조회한다")
  @GetMapping
  public ResponseEntity<FolderListResponse> getFolders(@UserId String userId) {
    return ResponseEntity.ok(
        FolderListResponse.from(
            getFoldersUseCase.invoke(new GetFoldersUseCase.Input(userId)), hashUtil));
  }
}
