package com.icc.qasker.domain.quizhistory.dto.ferequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SaveHistoryRequest(
    @NotBlank(message = "problemSetId가 null입니다.") String problemSetId,
    String title,
    @Valid @NotNull(message = "userAnswers가 null입니다.") List<UserAnswer> userAnswers,
    int score,
    String totalTime) {}
