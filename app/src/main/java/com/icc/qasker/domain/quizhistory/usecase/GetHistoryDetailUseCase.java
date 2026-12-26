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
import com.icc.qasker.util.HashUtil;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 풀이 기록 상세를 조회한다. */
@Component
@RequiredArgsConstructor
public class GetHistoryDetailUseCase {

  private final QuizHistoryQueryService quizHistoryQueryService;
  private final HashUtil hashUtil;

  @Transactional(readOnly = true)
  public HistoryDetailResponse invoke(String userId, String historyId) {
    QuizHistory history = quizHistoryQueryService.getOwnedHistory(userId, historyId);
    Long problemSetId = history.getProblemSetId();
    ProblemSetSummary problemSet = quizHistoryQueryService.getProblemSet(problemSetId);
    List<ProblemDetail> problems = quizHistoryQueryService.findProblems(problemSetId);

    AnswerSnapshotView answers = AnswerSnapshotView.from(history.getAnswers());
    List<ProblemWithAnswer> problemWithAnswers =
        problems.stream().map(p -> toProblemWithAnswer(p, answers, problemSet.quizType())).toList();

    return new HistoryDetailResponse(
        hashUtil.encode(history.getId()),
        hashUtil.encode(problemSetId),
        problemSet.quizType(),
        problemSet.totalQuizCount(),
        history.getScore(),
        history.getTotalTime(),
        history.getCreatedAt(),
        problemWithAnswers);
  }

  /** REAL_BLANK는 텍스트 멤버십으로, 그 외 유형은 정답 인덱스와 사용자 답을 비교해 정오답을 판정한다(FR-006 결과·해설·기록 판정 일치). */
  private static ProblemWithAnswer toProblemWithAnswer(
      ProblemDetail problem, AnswerSnapshotView answers, QuizType quizType) {
    if (quizType == QuizType.REAL_BLANK) {
      return toRealBlankProblemWithAnswer(problem, answers);
    }
    List<SelectionDetail> rawSelections = problem.selections();
    int userAnswer = answers.userAnswer(problem.number());
    boolean correct = AnswerJudge.isCorrect(quizType, problem, answers);
    List<Selection> selections =
        IntStream.range(0, rawSelections.size())
            .mapToObj(
                i ->
                    new Selection(
                        i + 1, rawSelections.get(i).content(), rawSelections.get(i).correct()))
            .toList();
    return new ProblemWithAnswer(
        problem.number(),
        problem.title(),
        userAnswer,
        correct,
        answers.inReview(problem.number()),
        selections,
        answers.textAnswer(problem.number()),
        null);
  }

  /** REAL_BLANK 기록 상세: 서버 grader로 텍스트 멤버십 판정. 선택지는 노출하지 않고 대표정답만 answer로 준다. */
  private static ProblemWithAnswer toRealBlankProblemWithAnswer(
      ProblemDetail problem, AnswerSnapshotView answers) {
    String textAnswer = answers.textAnswer(problem.number());
    RealBlankGrader.GradeOutcome outcome = RealBlankGrader.grade(problem.selections(), textAnswer);
    return new ProblemWithAnswer(
        problem.number(),
        problem.title(),
        answers.userAnswer(problem.number()),
        outcome.isCorrect(),
        answers.inReview(problem.number()),
        List.of(),
        textAnswer,
        outcome.answer());
  }

  public record HistoryDetailResponse(
      String historyId,
      String problemSetId,
      QuizType quizType,
      int totalCount,
      int score,
      String totalTime,
      Instant takenAt,
      List<ProblemWithAnswer> problems) {}

  public record ProblemWithAnswer(
      int number,
      String title,
      int userAnswer,
      boolean correct,
      boolean inReview,
      List<Selection> selections,
      String textAnswer,
      String answer) {}

  public record Selection(int id, String content, boolean correct) {}
}
