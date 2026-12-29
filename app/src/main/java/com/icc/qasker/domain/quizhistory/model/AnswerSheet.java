package com.icc.qasker.domain.quizhistory.model;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.SelectionDetail;
import com.icc.qasker.domain.quizset.model.RealBlankGrader;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 한 번의 풀이에서 제출한 답안지. 문항 번호로 답을 찾고 정오답을 판정한다. 정오답은 저장되지 않으므로(기록에는 답안과 총점만 남는다) 점수 저장, 기록 상세, 오답 수집이
 * 모두 이 판정을 거쳐야 같은 답을 얻는다.
 *
 * <p>ESSAY는 규칙으로 정오답이 갈리지 않아(AI 채점 점수만 있다) 판정하지 않는다.
 */
public final class AnswerSheet {

  private final Map<Integer, AnswerSnapshot> answers;

  private AnswerSheet(Map<Integer, AnswerSnapshot> answers) {
    this.answers = answers;
  }

  /** 같은 번호의 답안이 여러 번 오면 먼저 온 답을 쓴다. */
  public static AnswerSheet from(List<AnswerSnapshot> answers) {
    return new AnswerSheet(
        answers.stream()
            .collect(
                Collectors.toMap(
                    AnswerSnapshot::number, Function.identity(), (first, next) -> first)));
  }

  /** 고른 선택지의 1-based 위치. 미응답이면 0. */
  public int userAnswer(int number) {
    AnswerSnapshot answer = answers.get(number);
    return answer == null ? 0 : answer.userAnswer();
  }

  public boolean inReview(int number) {
    AnswerSnapshot answer = answers.get(number);
    return answer != null && answer.inReview();
  }

  public String textAnswer(int number) {
    AnswerSnapshot answer = answers.get(number);
    return answer == null ? null : answer.textAnswer();
  }

  /**
   * REAL_BLANK는 텍스트 정규화 + 인정 집합 멤버십으로, 그 외 유형은 정답 인덱스와 사용자 답을 비교해 판정한다. 미응답(userAnswer=0)은 어떤 정답
   * 인덱스와도 같지 않아 오답이 된다.
   */
  public boolean isCorrect(QuizType quizType, ProblemDetail problem) {
    if (quizType == QuizType.REAL_BLANK) {
      return RealBlankGrader.grade(problem.selections(), textAnswer(problem.number())).isCorrect();
    }
    return userAnswer(problem.number()) == correctIndex(problem.selections());
  }

  /** 맞힌 문항 수. */
  public int countCorrect(QuizType quizType, List<ProblemDetail> problems) {
    return (int) problems.stream().filter(problem -> isCorrect(quizType, problem)).count();
  }

  /** 정답 선택지의 1-based 위치. 정답 선택지가 없으면 어떤 답과도 같지 않도록 -1. */
  private static int correctIndex(List<SelectionDetail> selections) {
    if (selections == null) {
      return -1;
    }
    for (int i = 0; i < selections.size(); i++) {
      if (selections.get(i).correct()) {
        return i + 1;
      }
    }
    return -1;
  }
}
