package com.icc.qasker.inbound.response;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.usecase.GetRegenerationConditionUseCase;
import java.util.List;

/**
 * 세트의 생성 조건을 되돌려주는 응답(동일 재현·이어풀기용). 즉시생성 vs 옵션 화면 폴백의 판정은 프론트가 {@code documentAvailable &&
 * pageNumbers?.length && language}로 수행한다(서버에 reproducible 집계 플래그를 두지 않아 계약이 얇다).
 */
public record RegenerationConditionResponse(
    QuizType quizType,
    Integer quizCount,
    List<Integer> pageNumbers,
    String language,
    String customInstruction,
    String uploadedUrl,
    String title,
    boolean documentAvailable) {

  public static RegenerationConditionResponse from(
      GetRegenerationConditionUseCase.Output condition) {
    return new RegenerationConditionResponse(
        condition.quizType(),
        condition.quizCount(),
        condition.pageNumbers(),
        condition.language(),
        condition.customInstruction(),
        condition.uploadedUrl(),
        condition.title(),
        condition.documentAvailable());
  }
}
