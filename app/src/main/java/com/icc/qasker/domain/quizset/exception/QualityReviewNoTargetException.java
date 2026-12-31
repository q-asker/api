package com.icc.qasker.domain.quizset.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** 다시 검토할 문항이 없다. */
public class QualityReviewNoTargetException extends CustomException {

  public QualityReviewNoTargetException() {
    super(ErrorType.INVALID_REQUEST, "QUALITY_REVIEW_NO_TARGET", "품질 재검토할 문항이 없는 세트입니다.");
  }
}
