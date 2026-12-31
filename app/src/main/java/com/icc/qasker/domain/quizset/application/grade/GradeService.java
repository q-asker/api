package com.icc.qasker.domain.quizset.application.grade;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.application.query.ProblemSetReadService;
import com.icc.qasker.domain.quizset.exception.GradeUnsupportedQuizTypeException;
import com.icc.qasker.domain.quizset.exception.ProblemSetNotFoundException;
import com.icc.qasker.domain.quizset.model.ProblemDetail;
import com.icc.qasker.domain.quizset.model.ProblemSetSummary;
import com.icc.qasker.domain.quizset.model.RealBlankGrader;
import com.icc.qasker.domain.quizset.model.SubmittedAnswer;
import java.util.LinkedHashMap;
import java.util.List;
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

  /** 문항 번호 → 채점 결과. 순서는 세트의 문항 순서를 따른다. */
  public Map<Integer, RealBlankGrader.GradeOutcome> grade(
      long problemSetId, List<SubmittedAnswer> answers) {
    ProblemSetSummary summary =
        problemSetReadService
            .findProblemSetById(problemSetId)
            .orElseThrow(() -> new ProblemSetNotFoundException());
    if (summary.quizType() != QuizType.REAL_BLANK) {
      throw new GradeUnsupportedQuizTypeException();
    }

    Map<Integer, String> inputByNumber =
        answers.stream()
            .collect(
                Collectors.toMap(
                    SubmittedAnswer::number, a -> a.textAnswer() == null ? "" : a.textAnswer()));

    Map<Integer, RealBlankGrader.GradeOutcome> outcomes = new LinkedHashMap<>();
    for (ProblemDetail problem : problemSetReadService.findProblemsByProblemSetId(problemSetId)) {
      outcomes.put(
          problem.number(),
          RealBlankGrader.grade(problem.selections(), inputByNumber.get(problem.number())));
    }
    return outcomes;
  }
}
