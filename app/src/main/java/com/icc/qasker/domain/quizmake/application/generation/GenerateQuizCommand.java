package com.icc.qasker.domain.quizmake.application.generation;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.model.Language;
import java.util.List;
import java.util.Set;

/** 퀴즈 생성에 필요한 값. 유형마다 고를 수 있는 문제 수가 정해져 있고, 언어를 고르지 않으면 한국어로 만든다. */
public record GenerateQuizCommand(
    String customInstruction,
    String sessionId,
    String uploadedUrl,
    String title,
    int quizCount,
    QuizType quizType,
    List<Integer> pageNumbers,
    Language language) {

  private static final Set<Integer> ESSAY_ALLOWED_COUNTS = Set.of(5, 10);
  private static final Set<Integer> DEFAULT_ALLOWED_COUNTS = Set.of(5, 10, 15, 20, 25, 30);

  public GenerateQuizCommand {
    Set<Integer> allowed =
        quizType == QuizType.ESSAY ? ESSAY_ALLOWED_COUNTS : DEFAULT_ALLOWED_COUNTS;
    if (!allowed.contains(quizCount)) {
      throw new CustomException(
          ExceptionMessage.QUIZ_COUNT_NOT_ALLOWED,
          "퀴즈 생성 요청 quizType=" + quizType + " quizCount=" + quizCount);
    }

    if (language == null) {
      language = Language.KO;
    }
  }
}
