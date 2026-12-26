package com.icc.qasker.domain.board.repository;

import com.icc.qasker.domain.board.model.FeedbackBoard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackBoardRepository extends JpaRepository<FeedbackBoard, Long> {}
