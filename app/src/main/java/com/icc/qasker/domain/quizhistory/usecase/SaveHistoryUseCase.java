package com.icc.qasker.domain.quizhistory.usecase;

import com.icc.qasker.domain.quizhistory.application.QuizHistoryCommandService;
import com.icc.qasker.domain.quizhistory.application.SaveHistoryCommand;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshot;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 풀이 기록을 저장한다. */
@Component
@RequiredArgsConstructor
public class SaveHistoryUseCase {

  private final QuizHistoryCommandService quizHistoryCommandService;

  public Output invoke(Input input) {
    SaveHistoryCommand command =
        new SaveHistoryCommand(
            input.problemSetId(), input.title(), input.answers(), input.score(), input.totalTime());
    return new Output(quizHistoryCommandService.saveHistory(input.userId(), command).getId());
  }

  public record Input(
      String userId,
      Long problemSetId,
      String title,
      List<AnswerSnapshot> answers,
      int score,
      String totalTime) {}

  public record Output(Long historyId) {}
}
