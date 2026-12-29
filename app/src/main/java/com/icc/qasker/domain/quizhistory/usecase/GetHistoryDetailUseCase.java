package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.application.QuizHistoryQueryService;
import com.icc.qasker.domain.quizhistory.model.AnswerJudge;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshotView;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.domain.quizset.dto.readonly.SelectionDetail;
import com.icc.qasker.domain.quizset.model.RealBlankGrader;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 풀이 기록 상세를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetHistoryDetailUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;

  @Transactional(readOnly = true)
  public Output invoke(Input input) {
    QuizHistory history =
        quizHistoryQueryService.getOwnedHistory(input.userId(), input.historyId());
    Long problemSetId = history.getProblemSetId();
    ProblemSetSummary problemSet = quizHistoryQueryService.getProblemSet(problemSetId);
    List<ProblemDetail> problems = quizHistoryQueryService.findProblems(problemSetId);

    AnswerSnapshotView answers = AnswerSnapshotView.from(history.getAnswers());
    List<AnsweredProblem> problemWithAnswers =
        problems.stream().map(p -> toAnsweredProblem(p, answers, problemSet.quizType())).toList();

    return new Output(
        history.getId(),
        problemSetId,
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        history.getScore(),
        history.getTotalTime(),
        history.getCreatedAt(),
        problemWithAnswers);
  }

  /** REAL_BLANK는 텍스트 멤버십으로, 그 외 유형은 정답 인덱스와 사용자 답을 비교해 정오답을 판정한다(FR-006 결과·해설·기록 판정 일치). */
  private static AnsweredProblem toAnsweredProblem(
      ProblemDetail problem, AnswerSnapshotView answers, QuizType quizType) {
    if (quizType == QuizType.REAL_BLANK) {
      return toRealBlankAnsweredProblem(problem, answers);
    }
    int userAnswer = answers.userAnswer(problem.number());
    boolean correct = AnswerJudge.isCorrect(quizType, problem, answers);
    return new AnsweredProblem(
        problem.number(),
        problem.title(),
        userAnswer,
        correct,
        answers.inReview(problem.number()),
        problem.selections(),
        answers.textAnswer(problem.number()),
        null);
  }

  /** REAL_BLANK 기록 상세: 서버 grader로 텍스트 멤버십 판정. 선택지는 노출하지 않고 대표정답만 answer로 준다. */
  private static AnsweredProblem toRealBlankAnsweredProblem(
      ProblemDetail problem, AnswerSnapshotView answers) {
    String textAnswer = answers.textAnswer(problem.number());
    RealBlankGrader.GradeOutcome outcome = RealBlankGrader.grade(problem.selections(), textAnswer);
    return new AnsweredProblem(
        problem.number(),
        problem.title(),
        answers.userAnswer(problem.number()),
        outcome.isCorrect(),
        answers.inReview(problem.number()),
        List.of(),
        textAnswer,
        outcome.answer());
  }

  public record Input(String userId, long historyId) {}

  public record Output(
      Long historyId,
      Long problemSetId,
      QuizType quizType,
      int totalCount,
      int score,
      String totalTime,
      Instant takenAt,
      List<AnsweredProblem> problems) {}

  public record AnsweredProblem(
      int number,
      String title,
      int userAnswer,
      boolean correct,
      boolean inReview,
      List<SelectionDetail> selections,
      String textAnswer,
      String answer) {}
}
