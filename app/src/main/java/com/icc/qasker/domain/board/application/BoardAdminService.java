package com.icc.qasker.domain.board.application;

import com.icc.qasker.domain.board.dto.BoardCategory;
import com.icc.qasker.domain.board.model.Board;
import com.icc.qasker.domain.board.repository.BoardRepository;
import com.icc.qasker.domain.board.repository.ReplyRepository;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 게시판 관리자 전용 기능. */
@Service
@RequiredArgsConstructor
public class BoardAdminService {

  private final BoardRepository boardRepository;
  private final ReplyRepository replyRepository;

  /** 업데이트 로그 게시글을 작성한다. */
  @Transactional
  public void createUpdateLog(String title, String content, String adminUserId) {
    Board board =
        Board.builder()
            .title(title)
            .content(content)
            .userId(adminUserId)
            .category(BoardCategory.UPDATE_LOG)
            .build();
    boardRepository.save(board);
  }

  /** 게시글에 관리자 답변(댓글)을 단다. */
  @Transactional
  public void reply(Long boardId, String adminUserId, String content) {
    Board board =
        boardRepository
            .findById(boardId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.POST_NOT_FOUND));
    replyRepository.save(board.answerBy(adminUserId, content));
  }

  /** 업데이트 로그 게시글을 수정한다. */
  @Transactional
  public void updateUpdateLog(Long boardId, String title, String content, String adminUserId) {
    Board board =
        boardRepository
            .findById(boardId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.POST_NOT_FOUND));
    board.ensureUpdateLog();
    board.update(title, content);
  }
}
