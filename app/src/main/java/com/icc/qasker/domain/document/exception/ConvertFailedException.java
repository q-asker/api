package com.icc.qasker.domain.document.exception;

import com.icc.qasker.domain.common.exception.CustomException;
import com.icc.qasker.domain.common.exception.ErrorType;

/** PDF 로 변환하지 못했다. */
public class ConvertFailedException extends CustomException {

  public ConvertFailedException(String context, Throwable cause) {
    super(ErrorType.SERVER_FAILURE, "CONVERT_FAILED", "파일 변환에 실패했습니다.", context, cause);
  }
}
