package com.icc.qasker.domain.quizhistory.exception;

/** 풀이 기록이 없다. */
public class QuizHistoryNotFoundException extends RuntimeException {

  public QuizHistoryNotFoundException() {
    super("퀴즈 히스토리를 찾을 수 없습니다.");
  }
}
