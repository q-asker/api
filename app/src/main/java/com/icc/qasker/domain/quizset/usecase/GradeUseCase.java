package com.icc.qasker.domain.quizset.usecase;

import com.icc.qasker.domain.quizset.application.grade.GradeService;
import com.icc.qasker.domain.quizset.application.grade.SubmittedAnswer;
import com.icc.qasker.domain.quizset.model.RealBlankGrader.GradeOutcome;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** REAL_BLANK 문제 세트를 무상태로 채점한다. */
@Component
@RequiredArgsConstructor
public class GradeUseCase {

  private final GradeService gradeService;

  public Output invoke(Input input) {
    return new Output(gradeService.grade(input.problemSetId(), input.answers()));
  }

  public record Input(long problemSetId, List<SubmittedAnswer> answers) {}

  /**
   * @param outcomes 문항 번호 → 채점 결과. 순서는 세트의 문항 순서를 따른다.
   */
  public record Output(Map<Integer, GradeOutcome> outcomes) {}
}
