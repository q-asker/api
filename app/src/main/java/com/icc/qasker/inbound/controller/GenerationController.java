package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizmake.usecase.GenerateQuizUseCase;
import com.icc.qasker.domain.quizmake.usecase.GetGenerationProgressUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.GenerationRequest;
import com.icc.qasker.inbound.response.GenerationProgressResponse;
import com.icc.qasker.util.HashUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Generation", description = "문제 생성 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/generation")
public class GenerationController {

  private final GenerateQuizUseCase generateQuizUseCase;
  private final GetGenerationProgressUseCase getGenerationProgressUseCase;
  private final HashUtil hashUtil;

  @Operation(summary = "세션에 문제를 전송한다")
  @RateLimit(value = RateLimitTier.CRITICAL, global = true)
  @PostMapping
  @ResponseStatus(HttpStatus.ACCEPTED)
  public void generateQuiz(
      @UserId String userId, @Valid @RequestBody GenerationRequest generationRequest) {
    generateQuizUseCase.invoke(generationRequest.toInput(userId));
  }

  @Operation(summary = "세션의 생성 상태와 after 번호 뒤에 생성된 문제를 조회한다")
  @RateLimit(RateLimitTier.POLLING)
  @GetMapping("/{sessionId}")
  public ResponseEntity<GenerationProgressResponse> getGenerationProgress(
      @PathVariable @UUID String sessionId, @RequestParam(defaultValue = "0") int after) {
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(
            GenerationProgressResponse.from(
                getGenerationProgressUseCase.invoke(
                    new GetGenerationProgressUseCase.Input(sessionId, after)),
                hashUtil));
  }
}
