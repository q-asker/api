package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.board.usecase.GetPostsUseCase;
import com.icc.qasker.domain.board.usecase.GetPostsUseCase.PostSummary;
import java.time.Instant;
import java.util.List;

public record PostPageResponse(
    List<PostResponse> posts, long totalElements, int totalPages, int size, int number) {

  public static PostPageResponse from(GetPostsUseCase.Output page) {
    return new PostPageResponse(
        page.posts().stream().map(PostResponse::from).toList(),
        page.totalElements(),
        page.totalPages(),
        page.size(),
        page.number());
  }

  public record PostResponse(
      Long boardId,
      String userName,
      String title,
      Long viewCount,
      String status,
      Instant createdAt,
      String category) {

    private static PostResponse from(PostSummary post) {
      return new PostResponse(
          post.boardId(),
          post.userName(),
          post.title(),
          post.viewCount(),
          post.status(),
          post.createdAt(),
          post.category());
    }
  }
}
