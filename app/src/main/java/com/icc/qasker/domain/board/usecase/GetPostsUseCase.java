package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.auth.application.UserService;
import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.board.application.BoardService;
import com.icc.qasker.domain.board.model.Board;
import com.icc.qasker.domain.board.model.BoardCategory;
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
  public Output invoke(Input input) {
    Page<Board> boards = boardService.findPosts(input.category(), input.pageable());

    if (input.category() == BoardCategory.UPDATE_LOG) {
      List<PostSummary> posts = boards.map(board -> toPost(board, null)).getContent();
      return toPage(boards, posts);
    }

    List<String> userIds = boards.stream().map(Board::getUserId).distinct().toList();
    Map<String, User> users = userService.findUsers(userIds);

    List<PostSummary> posts =
        boards
            .map(
                board -> {
                  User writer = users.get(board.getUserId());
                  return toPost(board, writer == null ? UNKNOWN_USERNAME : writer.getNickname());
                })
            .getContent();

    return toPage(boards, posts);
  }

  private static PostSummary toPost(Board board, String nickname) {
    boolean isUpdateLog = board.getCategory() == BoardCategory.UPDATE_LOG;
    return new PostSummary(
        board.getBoardId(),
        isUpdateLog ? Board.UPDATE_LOG_WRITER_NAME : nickname,
        board.getTitle(),
        board.getViewCount(),
        isUpdateLog ? null : board.getStatus().name(),
        board.getCreatedAt(),
        board.getCategory().name());
  }

  private static Output toPage(Page<Board> boards, List<PostSummary> posts) {
    return new Output(
        posts,
        boards.getTotalElements(),
        boards.getTotalPages(),
        boards.getSize(),
        boards.getNumber());
  }

  public record Input(BoardCategory category, Pageable pageable) {}

  public record Output(
      List<PostSummary> posts, long totalElements, int totalPages, int size, int number) {}

  public record PostSummary(
      Long boardId,
      String userName,
      String title,
      Long viewCount,
      String status,
      Instant createdAt,
      String category) {}
}
