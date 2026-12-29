package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult;
import com.icc.qasker.domain.quizhistory.model.WrongAnswerSetResult.EmptyReason;
import com.icc.qasker.domain.quizhistory.usecase.CreateWrongAnswerSetsUseCase;
import com.icc.qasker.util.HashUtil;
import java.util.List;

/** 오답 모아풀기 결과. 화면 문구는 이 사실들로 프론트가 만든다. 각 값의 의미는 {@link WrongAnswerSetResult}와 같다. */
public record WrongAnswerSetResponse(
    List<CreatedSet> createdSets,
    int excludedEssayCount,
    int deletedSourceCount,
    List<QuizType> failedTypes,
    EmptyReason emptyReason) {

  public static WrongAnswerSetResponse from(
      CreateWrongAnswerSetsUseCase.Output result, HashUtil hashUtil) {
    return new WrongAnswerSetResponse(
        result.createdSets().stream().map(set -> CreatedSet.from(set, hashUtil)).toList(),
        result.excludedEssayCount(),
        result.deletedSourceCount(),
        result.failedTypes(),
        result.emptyReason());
  }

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
      boolean truncated) {

    private static CreatedSet from(WrongAnswerSetResult.CreatedSet set, HashUtil hashUtil) {
      return new CreatedSet(
          hashUtil.encode(set.problemSetId()),
          set.historyId() == null ? null : hashUtil.encode(set.historyId()),
          set.quizType(),
          set.title(),
          set.questionCount(),
          set.truncated());
    }
  }
}
