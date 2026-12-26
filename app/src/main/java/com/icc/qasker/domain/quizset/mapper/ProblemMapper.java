package com.icc.qasker.domain.quizset.mapper;

import static java.util.stream.Collectors.toList;

import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemId;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.model.Selection;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 전송 DTO → Problem(순수 서빙) 매핑. 품질/생성 근거는 problem_quality_log로 분리되어 여기서 다루지 않는다. */
@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProblemMapper {

  public Problem fromResponse(QuizGeneratedFromAI quizDto, ProblemSet problemSet) {
    Problem problem =
        Problem.builder()
            .id(ProblemId.builder().number(quizDto.getNumber()).build())
            .title(quizDto.getTitle())
            .problemSet(problemSet)
            .build();

    List<Selection> selections =
        quizDto.getSelections() == null
            ? new ArrayList<>()
            : quizDto.getSelections().stream()
                .map(
                    s ->
                        new Selection(
                            s.getContent(),
                            s.getExplanation(),
                            s.isCorrect(),
                            s.getAcceptedAnswers()))
                .collect(toList());

    List<Integer> referencedPages =
        quizDto.getReferencedPages() == null ? new ArrayList<>() : quizDto.getReferencedPages();

    problem.bindQuizData(selections, referencedPages);
    problem.updateExplanation(quizDto.getExplanation());
    problem.updateAppliedInstruction(quizDto.getAppliedInstruction());
    return problem;
  }
}
