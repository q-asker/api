package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.query.ProblemSetService;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 문제 세트의 재생성 조건을 조회한다. */
@Component
@RequiredArgsConstructor
public class GetRegenerationConditionUseCase {

  private final ProblemSetService problemSetService;

  public RegenerationConditionResponse invoke(String problemSetId) {
    ProblemSet ps = problemSetService.getProblemSetByEncodedId(problemSetId);
    // 자료 능동 만료검사는 이번 스코프 미도입 → 자료 기반 세트는 documentAvailable 항상 true(후속에 실 판정으로 대체).
    // 오답 모아풀기로 만든 세트는 근거 자료 자체가 없으므로 false. 404로 막지 않는 것은 의도다 — 프론트가 이 응답을 받아
    // 폴백 경로로 degrade 하고, 진입점을 실제로 감추는 것은 응답의 origin 을 보는 프론트 쪽 판단이다.
    boolean documentAvailable = ps.getOrigin() != ProblemSetOrigin.WRONG_ANSWER;
    return new RegenerationConditionResponse(
        ps.getQuizType(),
        ps.getTotalQuizCount(),
        emptyToNull(ps.getPageNumbers()),
        ps.getLanguage(),
        ps.getCustomInstruction(),
        ps.getFileUrl(),
        ps.getTitle(),
        documentAvailable);
  }

  // legacy 세트는 컬럼 NULL이 IntegerListConverter를 거쳐 빈 리스트로 읽힌다. 계약대로 null로 정규화해 프론트 폴백 판정을 명확히 한다.
  private static List<Integer> emptyToNull(List<Integer> pageNumbers) {
    return (pageNumbers == null || pageNumbers.isEmpty()) ? null : pageNumbers;
  }

  /**
   * 세트의 생성 조건을 되돌려주는 응답(동일 재현·이어풀기용). 즉시생성 vs 옵션 화면 폴백의 판정은 프론트가 {@code documentAvailable &&
   * pageNumbers?.length && language}로 수행한다(서버에 reproducible 집계 플래그를 두지 않아 계약이 얇다).
   *
   * <p>{@code documentAvailable}은 원본 자료가 지금 유효한지의 서버 소유 판정 자리다. 자료 능동 만료검사는 이번 스코프에서 미도입(후속 과제)이라 현
   * 단계 항상 {@code true}. legacy 세트(pageNumbers·language 미저장)는 두 값이 null로 내려가 프론트 폴백으로 유도된다.
   */
  public record RegenerationConditionResponse(
      QuizType quizType,
      Integer quizCount,
      List<Integer> pageNumbers,
      String language,
      String customInstruction,
      String uploadedUrl,
      String title,
      boolean documentAvailable) {}
}
