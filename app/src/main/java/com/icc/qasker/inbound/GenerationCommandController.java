package com.icc.qasker.inbound;

import com.icc.qasker.domain.quizmake.dto.ferequest.GenerationRequest;
import com.icc.qasker.domain.quizmake.usecase.GenerateQuizUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Generation", description = "문제 생성 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/generation")
public class GenerationCommandController {

  private final GenerateQuizUseCase generateQuizUseCase;

  @Operation(summary = "세션에 문제를 전송한다")
  @RateLimit(value = RateLimitTier.CRITICAL, global = true)
  @PostMapping
  @ResponseStatus(HttpStatus.ACCEPTED)
  public void generateQuiz(
      @UserId String userId, @Valid @RequestBody GenerationRequest generationRequest) {
    generateQuizUseCase.invoke(userId, generationRequest);
  }
}
