package com.icc.qasker.domain.board.application;

import com.icc.qasker.domain.auth.application.UserService;
import com.icc.qasker.domain.board.dto.BoardCategory;
import com.icc.qasker.domain.board.dto.request.PostRequest;
import com.icc.qasker.domain.board.model.Board;
import com.icc.qasker.domain.board.model.BoardStatus;
import com.icc.qasker.domain.board.repository.BoardRepository;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시판 사용자 기능. mock 프로파일에서 자기정리(save→delete) write 구현({@code MockBoardService})으로 교체돼, 실 write
 * 엔드포인트를 순증 0으로 트레이스한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

  private final BoardRepository boardRepository;
  private final UserService userService;

  public Page<Board> findPosts(BoardCategory category, Pageable pageable) {
    return boardRepository.findByCategoryOrderByCreatedAtDesc(category, pageable);
  }

  /** 답변까지 읽은 게시글을 조회하고 조회수를 올린다. */
  @Transactional
  public Board getPost(Long boardId) {
    Board board =
        boardRepository
            .findByIdWithReplies(boardId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.POST_NOT_FOUND));
    board.incrementViewCount();
    return board;
  }

  @Transactional
  public void createPost(PostRequest request, String userId) {
    requireUserId(userId);
    userService.checkUserExists(userId);
    Board board =
        Board.builder().title(request.title()).content(request.content()).userId(userId).build();
    boardRepository.save(board);
  }

  @Transactional
  public void updatePost(Long boardId, PostRequest request, String userId) {
    requireUserId(userId);
    Board board =
        boardRepository
            .findById(boardId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.POST_NOT_FOUND));
    board.ensureModifiableBy(userId);
    board.update(request.title(), request.content());
  }

  @Transactional
  public void deletePost(Long boardId, String userId) {
    requireUserId(userId);
    Board board =
        boardRepository
            .findById(boardId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.POST_NOT_FOUND));
    board.ensureModifiableBy(userId);
    board.changeStatus(BoardStatus.DELETED);
  }

  private void requireUserId(String userId) {
    if (userId == null) {
      throw new CustomException(ExceptionMessage.UNAUTHORIZED);
    }
  }
}
