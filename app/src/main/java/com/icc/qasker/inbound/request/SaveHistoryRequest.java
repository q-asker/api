package com.icc.qasker.inbound.request;

import com.icc.qasker.domain.quizhistory.application.SaveHistoryCommand;
import com.icc.qasker.domain.quizhistory.model.AnswerSnapshot;
import com.icc.qasker.util.HashUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SaveHistoryRequest(
    @NotBlank(message = "problemSetId가 null입니다.") String problemSetId,
    String title,
    @Valid @NotNull(message = "userAnswers가 null입니다.") List<UserAnswer> userAnswers,
    int score,
    String totalTime) {

  public SaveHistoryCommand toCommand(HashUtil hashUtil) {
    List<AnswerSnapshot> answers =
        userAnswers.stream()
            .map(a -> new AnswerSnapshot(a.number(), a.userAnswer(), a.inReview(), a.textAnswer()))
            .toList();
    return new SaveHistoryCommand(hashUtil.decode(problemSetId), title, answers, score, totalTime);
  }
}
