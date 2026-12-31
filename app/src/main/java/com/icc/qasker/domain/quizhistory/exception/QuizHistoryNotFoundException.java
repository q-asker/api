package com.icc.qasker.domain.quizhistory.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 풀이 기록이 없다. */
public class QuizHistoryNotFoundException extends CustomException {

  public QuizHistoryNotFoundException() {
    super(ErrorType.NOT_FOUND, "QUIZ_HISTORY_NOT_FOUND", "퀴즈 히스토리를 찾을 수 없습니다.");
  }
}
