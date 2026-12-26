package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.quizset.application.query.ExplanationService;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 문제 세트 해설을 조회한다. */
@Component
@RequiredArgsConstructor
public class GetExplanationUseCase {

  private final ExplanationService explanationService;
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public ExplanationResponse invoke(String problemSetId) {
    long id = hashUtil.decode(problemSetId);
    List<Problem> problems = explanationService.findProblemsWithExplanation(id);
    ProblemSet problemSet = explanationService.getProblemSet(id);
    if (problems.isEmpty()) {
      throw new CustomException(ExceptionMessage.PROBLEM_NOT_FOUND);
    }

    GenerationStatus status = problemSet.getGenerationStatus();
    List<ResultResponse> results =
        problems.stream().map(problem -> toResultResponse(problem, status)).toList();

    return new ExplanationResponse(results, problemSet.getFileUrl(), status);
  }

  /**
   * FE 하위호환: 현행 FE는 explanation null 분기가 없어(키 존재 기준) 치환 문자열을 유지한다. 치환 문구는 세트 상태에 따라 다르다 — 생성이
   * 종결(COMPLETED·FAILED)됐는데도 해설이 없으면 영구 부재이므로 "해설 없음", 아직 진행 중(GENERATING)이면 곧 생성되므로 "해설 준비 중" 안내.
   */
  private ResultResponse toResultResponse(Problem problem, GenerationStatus status) {
    String explanation = problem.getExplanationContent();
    if (explanation == null) {
      explanation =
          (status == GenerationStatus.COMPLETED || status == GenerationStatus.FAILED)
              ? "해설 없음"
              : "해설 준비 중입니다. 잠시 후 기다려 주세요.";
    }
    return new ResultResponse(
        problem.getId().getNumber(), explanation, problem.getReferencedPages());
  }

  /**
   * 세트 전체 해설 응답. 아직 진행 중(GENERATING)인데 해설이 없는 문항은 "해설 준비 중"으로, 생성이 종결(COMPLETED·FAILED)됐는데도 해설이 없는
   * 문항은 "해설 없음"으로 표기된다.
   */
  public record ExplanationResponse(
      List<ResultResponse> results, String fileUrl, GenerationStatus generationStatus) {}

  public record ResultResponse(int number, String explanation, List<Integer> referencedPages) {}
}
