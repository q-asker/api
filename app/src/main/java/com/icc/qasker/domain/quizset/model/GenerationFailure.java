package com.icc.qasker.domain.quizset.model;

import com.icc.qasker.domain.ai.exception.AiServerCommunicationException;
import com.icc.qasker.domain.ai.exception.UploadedFileDeletedException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 문제 생성이 실패한 이유. 이름이 DB 에 저장되므로 바꾸지 않는다. */
@Getter
@AllArgsConstructor
public enum GenerationFailure {
  AI_GENERATION_FAILED("문제 생성에 실패했습니다. 잠시 후 다시 시도해주세요."),
  AI_SERVER_COMMUNICATION_ERROR(AiServerCommunicationException.MESSAGE),
  UPLOADED_FILE_DELETED(UploadedFileDeletedException.MESSAGE);

  private final String message;
}
