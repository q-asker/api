package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizset.usecase.GetExplanationUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.response.ExplanationResponse;
import com.icc.qasker.util.HashUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Explanation", description = "설명 관련 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/explanation")
public class ExplanationController {

  private final GetExplanationUseCase getExplanationUseCase;
  private final HashUtil hashUtil;

  @Operation(summary = "설명을 가져온다")
  @RateLimit(RateLimitTier.READ)
  @GetMapping("/{id}")
  public ResponseEntity<ExplanationResponse> getExplanation(
      @PathVariable("id") String problemSetId) {
    return ResponseEntity.ok(
        ExplanationResponse.from(
            getExplanationUseCase.invoke(
                new GetExplanationUseCase.Input(hashUtil.decode(problemSetId)))));
  }
}
