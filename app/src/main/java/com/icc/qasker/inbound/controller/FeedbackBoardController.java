package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.board.usecase.PostFeedbackUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.PostFeedbackRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Board", description = "피드백 관련 API")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackBoardController {

  private final PostFeedbackUseCase postFeedbackUseCase;

  @Operation(summary = "피드백을 작성한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping
  public ResponseEntity<Void> postFeedback(
      @UserId String userId, @Valid @RequestBody PostFeedbackRequest request) {
    postFeedbackUseCase.invoke(request.toInput(userId));
    return ResponseEntity.accepted().build();
  }
}
