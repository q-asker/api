package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.wronganswer.WrongAnswerSetService;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult.EmptyReason;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 폴더의 오답을 모아 유형별 문제 세트를 만든다. */
@Component
@RequiredArgsConstructor
public class CreateWrongAnswerSetsUseCase {

  private final WrongAnswerSetService wrongAnswerSetService;
  private final HashUtil hashUtil;

  /**
   * @param idempotencyKey 한 번의 사용자 조작을 가리키는 값. 같은 값으로 다시 들어오면 새로 만들지 않고 먼저 만들어진 것을 돌려준다. 없으면 멱등 보장
   *     없이 매번 새로 만든다.
   */
  public WrongAnswerSetResponse invoke(String userId, String folderId, String idempotencyKey) {
    String key =
        (idempotencyKey == null || idempotencyKey.isBlank())
            ? UUID.randomUUID().toString()
            : idempotencyKey;
    WrongAnswerSetResult result = wrongAnswerSetService.createFromFolder(userId, folderId, key);
    List<CreatedSet> createdSets =
        result.createdSets().stream()
            .map(
                set ->
                    new CreatedSet(
                        hashUtil.encode(set.problemSetId()),
                        set.historyId() == null ? null : hashUtil.encode(set.historyId()),
                        set.quizType(),
                        set.title(),
                        set.questionCount(),
                        set.truncated()))
            .toList();
    return new WrongAnswerSetResponse(
        createdSets,
        result.excludedEssayCount(),
        result.deletedSourceCount(),
        result.failedTypes(),
        result.emptyReason());
  }

  /** 오답 모아풀기 결과. 화면 문구는 이 사실들로 프론트가 만든다. 각 값의 의미는 {@link WrongAnswerSetResult}와 같다. */
  public record WrongAnswerSetResponse(
      List<CreatedSet> createdSets,
      int excludedEssayCount,
      int deletedSourceCount,
      List<QuizType> failedTypes,
      EmptyReason emptyReason) {}

  /**
   * @param problemSetId 인코딩된 문제 세트 id
   * @param historyId 인코딩된 풀이 기록 id. 찾지 못하면 null.
   * @param truncated 상한에 걸려 일부만 담겼는지. 걸리지 않은 유형은 false다.
   */
  public record CreatedSet(
      String problemSetId,
      String historyId,
      QuizType quizType,
      String title,
      int questionCount,
      boolean truncated) {}
}
