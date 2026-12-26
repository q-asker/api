package com.icc.qasker.domain.quizset.application.grade;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import com.icc.qasker.domain.quizset.dto.ferequest.GradeRequest;
import com.icc.qasker.domain.quizset.dto.ferequest.GradeRequest.GradeAnswer;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.domain.quizset.model.RealBlankGrader;
import com.icc.qasker.util.HashUtil;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * REAL_BLANK 무상태 채점 서비스(SSOT). {@link RealBlankGrader}로 결정적으로 판정한다. 저장하지 않으며 로그인 여부와 무관하게 동작한다.
 * REAL_BLANK 세트만 처리해 타 유형 채점을 건드리지 않는다(FR-007).
 */
@Service
@RequiredArgsConstructor
public class GradeService {

  private final ProblemSetReadService problemSetReadService;
  private final HashUtil hashUtil;

  /** 문항 번호 → 채점 결과. 순서는 세트의 문항 순서를 따른다. */
  public Map<Integer, RealBlankGrader.GradeOutcome> grade(GradeRequest request) {
    Long problemSetId = hashUtil.decode(request.problemSetId());
    ProblemSetSummary summary =
        problemSetReadService
            .findProblemSetById(problemSetId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
    if (summary.quizType() != QuizType.REAL_BLANK) {
      throw new CustomException(ExceptionMessage.GRADE_UNSUPPORTED_QUIZ_TYPE);
    }

    Map<Integer, String> inputByNumber =
        request.answers().stream()
            .collect(
                Collectors.toMap(
                    GradeAnswer::number, a -> a.textAnswer() == null ? "" : a.textAnswer()));

    Map<Integer, RealBlankGrader.GradeOutcome> outcomes = new LinkedHashMap<>();
    for (ProblemDetail problem : problemSetReadService.findProblemsByProblemSetId(problemSetId)) {
      outcomes.put(
          problem.number(),
          RealBlankGrader.grade(problem.selections(), inputByNumber.get(problem.number())));
    }
    return outcomes;
  }
}
