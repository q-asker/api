package com.icc.qasker.inbound;

import com.icc.qasker.domain.ai.model.EssayGradingResult;
import com.icc.qasker.domain.quizhistory.dto.ferequest.EssayGradeRequest;
import com.icc.qasker.domain.quizhistory.usecase.GradeEssayUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** ESSAY 채점 API. 문제별 개별 채점을 수행하고 결과를 반환한다. */
@Tag(name = "EssayGrade", description = "서술형 채점 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/essay")
public class EssayGradeController {

  private final GradeEssayUseCase gradeEssayUseCase;

  @Operation(summary = "서술형 문제를 채점한다")
  @RateLimit(RateLimitTier.WRITE)
  @PostMapping("/problem-sets/{problemSetId}/problems/{problemNumber}/grade")
  public ResponseEntity<EssayGradingResult> gradeEssay(
      @UserId String userId,
      @PathVariable String problemSetId,
      @PathVariable int problemNumber,
      @Valid @RequestBody EssayGradeRequest request) {
    EssayGradingResult response =
        gradeEssayUseCase.invoke(
            userId, problemSetId, problemNumber, request.textAnswer(), request.attemptCount());
    return ResponseEntity.ok(response);
  }
}
