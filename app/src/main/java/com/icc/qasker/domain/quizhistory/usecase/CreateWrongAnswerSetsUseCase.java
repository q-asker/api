package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.wronganswer.WrongAnswerSetService;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult.CreatedSet;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult.EmptyReason;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 폴더의 오답을 모아 유형별 문제 세트를 만든다. */
@Component
@RequiredArgsConstructor
public class CreateWrongAnswerSetsUseCase {

  private final WrongAnswerSetService wrongAnswerSetService;

  public Output invoke(Input input) {
    String key =
        (input.idempotencyKey() == null || input.idempotencyKey().isBlank())
            ? UUID.randomUUID().toString()
            : input.idempotencyKey();
    return Output.from(
        wrongAnswerSetService.createFromFolder(input.userId(), input.folderId(), key));
  }

  /**
   * @param idempotencyKey 한 번의 사용자 조작을 가리키는 값. 같은 값으로 다시 들어오면 새로 만들지 않고 먼저 만들어진 것을 돌려준다. 없으면 멱등 보장
   *     없이 매번 새로 만든다.
   */
  public record Input(String userId, long folderId, String idempotencyKey) {}

  /** 각 값의 의미는 {@link WrongAnswerSetResult}와 같다. */
  public record Output(
      List<CreatedSet> createdSets,
      int excludedEssayCount,
      int deletedSourceCount,
      List<QuizType> failedTypes,
      EmptyReason emptyReason) {

    private static Output from(WrongAnswerSetResult result) {
      return new Output(
          result.createdSets(),
          result.excludedEssayCount(),
          result.deletedSourceCount(),
          result.failedTypes(),
          result.emptyReason());
    }
  }
}
