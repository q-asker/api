package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.auth.application.UserService;
import com.icc.qasker.domain.board.application.BoardService;
import com.icc.qasker.domain.board.dto.BoardCategory;
import com.icc.qasker.domain.board.model.Board;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 게시글 목록을 조회한다. */
@Component
@RequiredArgsConstructor
public class GetPostsUseCase {

  private static final String UNKNOWN_USERNAME = "알 수 없음";

  private final BoardService boardService;
  private final UserService userService;

  @Transactional(readOnly = true)
  public PostPageResponse invoke(BoardCategory category, Pageable pageable) {
    Page<Board> boards = boardService.findPosts(category, pageable);

    if (category == BoardCategory.UPDATE_LOG) {
      List<PostResponse> posts = boards.map(board -> toPost(board, null)).getContent();
      return toPageResponse(boards, posts);
    }

    List<String> userIds = boards.stream().map(Board::getUserId).distinct().toList();
    Map<String, String> nicknames = userService.getNickNames(userIds);

    List<PostResponse> posts =
        boards
            .map(
                board -> toPost(board, nicknames.getOrDefault(board.getUserId(), UNKNOWN_USERNAME)))
            .getContent();

    return toPageResponse(boards, posts);
  }

  private static PostResponse toPost(Board board, String nickname) {
    boolean isUpdateLog = board.getCategory() == BoardCategory.UPDATE_LOG;
    return new PostResponse(
        board.getBoardId(),
        isUpdateLog ? Board.UPDATE_LOG_WRITER_NAME : nickname,
        board.getTitle(),
        board.getViewCount(),
        isUpdateLog ? null : board.getStatus().name(),
        board.getCreatedAt(),
        board.getCategory().name());
  }

  private static PostPageResponse toPageResponse(Page<Board> boards, List<PostResponse> posts) {
    return new PostPageResponse(
        posts,
        boards.getTotalElements(),
        boards.getTotalPages(),
        boards.getSize(),
        boards.getNumber());
  }

  public record PostPageResponse(
      List<PostResponse> posts, long totalElements, int totalPages, int size, int number) {}

  public record PostResponse(
      Long boardId,
      String userName,
      String title,
      Long viewCount,
      String status,
      Instant createdAt,
      String category) {}
}
