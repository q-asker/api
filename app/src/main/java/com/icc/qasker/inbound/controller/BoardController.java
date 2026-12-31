package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.board.model.BoardCategory;
import com.icc.qasker.domain.board.usecase.CreatePostUseCase;
import com.icc.qasker.domain.board.usecase.DeletePostUseCase;
import com.icc.qasker.domain.board.usecase.GetPostUseCase;
import com.icc.qasker.domain.board.usecase.GetPostsUseCase;
import com.icc.qasker.domain.board.usecase.UpdatePostUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.PostRequest;
import com.icc.qasker.inbound.response.PostDetailResponse;
import com.icc.qasker.inbound.response.PostPageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Board", description = "게시글 관련 API")
@RestController
@RequestMapping("/boards")
@RequiredArgsConstructor
public class BoardController {

  private final GetPostsUseCase getPostsUseCase;
  private final GetPostUseCase getPostUseCase;
  private final CreatePostUseCase createPostUseCase;
  private final UpdatePostUseCase updatePostUseCase;
  private final DeletePostUseCase deletePostUseCase;

  @Operation(summary = "게시글 명단을 가져온다")
  @GetMapping
  public ResponseEntity<PostPageResponse> getPosts(
      @RequestParam BoardCategory category, @PageableDefault Pageable pageable) {
    return ResponseEntity.ok(
        PostPageResponse.from(
            getPostsUseCase.invoke(new GetPostsUseCase.Input(category, pageable))));
  }

  @Operation(summary = "단일 게시글 내용을 가져온다")
  @GetMapping("/{boardId}")
  public ResponseEntity<PostDetailResponse> getPost(
      @PathVariable Long boardId, @UserId String userId) {
    return ResponseEntity.ok(
        PostDetailResponse.from(getPostUseCase.invoke(new GetPostUseCase.Input(boardId, userId))));
  }

  @Operation(summary = "게시글 작성을 요청한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping()
  public ResponseEntity<?> createPost(@RequestBody PostRequest request, @UserId String userId) {
    createPostUseCase.invoke(request.toCreatePostInput(userId));
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "게시글을 수정한다")
  @RateLimit(RateLimitTier.WRITE)
  @PutMapping("/{boardId}")
  public ResponseEntity<?> updatePost(
      @PathVariable Long boardId, @RequestBody PostRequest request, @UserId String userId) {
    updatePostUseCase.invoke(request.toUpdatePostInput(boardId, userId));
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "게시글을 삭제한다")
  @RateLimit(RateLimitTier.WRITE)
  @DeleteMapping("/{boardId}")
  public ResponseEntity<?> deletePost(@PathVariable Long boardId, @UserId String userId) {
    deletePostUseCase.invoke(new DeletePostUseCase.Input(boardId, userId));
    return ResponseEntity.ok().build();
  }
}
