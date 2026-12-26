package com.icc.qasker.domain.board.repository;

import com.icc.qasker.domain.board.model.Reply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReplyRepository extends JpaRepository<Reply, Long> {}
