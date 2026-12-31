package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.board.usecase.GetPostUseCase;
import java.time.Instant;
import java.util.List;

public record PostDetailResponse(
    Long boardId,
    String username,
    String title,
    String content,
    Long viewCount,
    String status,
    Instant createdAt,
    List<String> replies,
    boolean isWriter,
    String category) {

  public static PostDetailResponse from(GetPostUseCase.Output post) {
    return new PostDetailResponse(
        post.boardId(),
        post.username(),
        post.title(),
        post.content(),
        post.viewCount(),
        post.status(),
        post.createdAt(),
        post.replies(),
        post.isWriter(),
        post.category());
  }
}
