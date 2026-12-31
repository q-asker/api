package com.icc.qasker.domain.quizset.exception;

/** 다시 검토할 문항이 없다. */
public class QualityReviewNoTargetException extends RuntimeException {

  public QualityReviewNoTargetException() {
    super("품질 재검토할 문항이 없는 세트입니다.");
  }
}
