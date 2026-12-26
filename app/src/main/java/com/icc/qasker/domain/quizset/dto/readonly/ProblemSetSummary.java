package com.icc.qasker.domain.quizset.dto.readonly;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import java.time.Instant;

/** ProblemSet Entity의 read-only DTO. 모듈 경계를 넘어 ProblemSet 데이터를 전달할 때 사용. */
public record ProblemSetSummary(
    Long id,
    QuizType quizType,
    int totalQuizCount,
    String title,
    Instant createdAt,
    ProblemSetOrigin origin) {

  public ProblemSetSummary(
      Long id, QuizType quizType, int totalQuizCount, String title, Instant createdAt) {
    this(id, quizType, totalQuizCount, title, createdAt, ProblemSetOrigin.DOCUMENT);
  }
}
