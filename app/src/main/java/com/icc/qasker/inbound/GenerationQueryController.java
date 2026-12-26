package com.icc.qasker.inbound;

import com.icc.qasker.domain.quizmake.usecase.GetGenerationProgressUseCase;
import com.icc.qasker.domain.quizmake.usecase.GetGenerationProgressUseCase.GenerationProgressResponse;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Generation", description = "문제 생성 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/generation")
public class GenerationQueryController {

  private final GetGenerationProgressUseCase getGenerationProgressUseCase;

  @Operation(summary = "세션의 생성 상태와 after 번호 뒤에 생성된 문제를 조회한다")
  @RateLimit(RateLimitTier.POLLING)
  @GetMapping("/{sessionId}")
  public ResponseEntity<GenerationProgressResponse> getGenerationProgress(
      @PathVariable @UUID String sessionId, @RequestParam(defaultValue = "0") int after) {
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(getGenerationProgressUseCase.invoke(sessionId, after));
  }
}
