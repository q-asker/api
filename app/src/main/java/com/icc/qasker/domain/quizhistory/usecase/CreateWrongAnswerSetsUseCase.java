package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.wronganswer.WrongAnswerSetService;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 폴더의 오답을 모아 유형별 문제 세트를 만든다. */
@Component
@RequiredArgsConstructor
public class CreateWrongAnswerSetsUseCase {

  private final WrongAnswerSetService wrongAnswerSetService;

  /**
   * @param idempotencyKey 한 번의 사용자 조작을 가리키는 값. 같은 값으로 다시 들어오면 새로 만들지 않고 먼저 만들어진 것을 돌려준다. 없으면 멱등 보장
   *     없이 매번 새로 만든다.
   */
  public WrongAnswerSetResult invoke(String userId, long folderId, String idempotencyKey) {
    String key =
        (idempotencyKey == null || idempotencyKey.isBlank())
            ? UUID.randomUUID().toString()
            : idempotencyKey;
    return wrongAnswerSetService.createFromFolder(userId, folderId, key);
  }
}
