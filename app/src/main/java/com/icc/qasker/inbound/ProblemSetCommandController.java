package com.icc.qasker.inbound;

import com.icc.qasker.domain.quizset.dto.ferequest.ChangeTitleRequest;
import com.icc.qasker.domain.quizset.usecase.ChangeProblemSetTitleUseCase;
import com.icc.qasker.domain.quizset.usecase.ChangeProblemSetTitleUseCase.ChangeTitleResponse;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "ProblemSet", description = "문제세트 관련 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/problem-set")
public class ProblemSetCommandController {

  private final ChangeProblemSetTitleUseCase changeProblemSetTitleUseCase;

  @Operation(summary = "문제세트 제목을 변경한다")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{id}/title")
  public ResponseEntity<ChangeTitleResponse> changeProblemSet(
      @UserId String userId,
      @PathVariable("id") String problemSetId,
      @Valid @RequestBody ChangeTitleRequest request) {
    return ResponseEntity.ok(changeProblemSetTitleUseCase.invoke(userId, problemSetId, request));
  }
}
