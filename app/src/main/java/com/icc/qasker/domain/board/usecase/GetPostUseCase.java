package com.icc.qasker.domain.board.usecase;

import com.icc.qasker.domain.auth.application.UserService;
import com.icc.qasker.domain.board.application.BoardService;
import com.icc.qasker.domain.board.model.Board;
import com.icc.qasker.domain.board.model.BoardCategory;
import com.icc.qasker.domain.board.model.Reply;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 게시글 상세를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetPostUseCase {

  private final BoardService boardService;
  private final UserService userService;

  @Transactional
  public Output invoke(Input input) {
    Board board = boardService.getPost(input.boardId());

    boolean isUpdateLog = board.getCategory() == BoardCategory.UPDATE_LOG;
    String nickname = isUpdateLog ? null : userService.getUser(board.getUserId()).getNickname();
    boolean isWriter = Objects.equals(input.userId(), board.getUserId());
    List<String> replies =
        isUpdateLog ? List.of() : board.getReplies().stream().map(Reply::getContent).toList();
    return new Output(
        board.getBoardId(),
        isUpdateLog ? Board.UPDATE_LOG_WRITER_NAME : nickname,
        board.getTitle(),
        board.getContent(),
        board.getViewCount(),
        isUpdateLog ? null : board.getStatus().name(),
        board.getCreatedAt(),
        replies,
        !isUpdateLog && isWriter,
        board.getCategory().name());
  }

  public record Input(Long boardId, String userId) {}

  public record Output(
      Long boardId,
      String username,
      String title,
      String content,
      Long viewCount,
      String status,
      Instant createdAt,
      List<String> replies,
      boolean isWriter,
      String category) {}
}
