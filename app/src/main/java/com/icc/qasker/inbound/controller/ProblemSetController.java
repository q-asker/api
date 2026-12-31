package com.icc.qasker.inbound.controller;

import com.icc.qasker.domain.quizset.usecase.ChangeProblemSetTitleUseCase;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase;
import com.icc.qasker.domain.quizset.usecase.GetRegenerationConditionUseCase;
import com.icc.qasker.inbound.annotation.RateLimit;
import com.icc.qasker.inbound.annotation.UserId;
import com.icc.qasker.inbound.ratelimit.RateLimitTier;
import com.icc.qasker.inbound.request.ChangeTitleRequest;
import com.icc.qasker.inbound.response.ChangeTitleResponse;
import com.icc.qasker.inbound.response.ProblemSetResponse;
import com.icc.qasker.inbound.response.RegenerationConditionResponse;
import com.icc.qasker.util.HashUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "ProblemSet", description = "문제세트 관련 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/problem-set")
public class ProblemSetController {

  private final ChangeProblemSetTitleUseCase changeProblemSetTitleUseCase;
  private final GetProblemSetUseCase getProblemSetUseCase;
  private final GetRegenerationConditionUseCase getRegenerationConditionUseCase;
  private final HashUtil hashUtil;

  @Operation(summary = "문제세트 제목을 변경한다")
  @RateLimit(RateLimitTier.WRITE)
  @PatchMapping("/{id}/title")
  public ResponseEntity<ChangeTitleResponse> changeProblemSet(
      @UserId String userId,
      @PathVariable("id") String problemSetId,
      @Valid @RequestBody ChangeTitleRequest request) {
    return ResponseEntity.ok(
        ChangeTitleResponse.from(
            changeProblemSetTitleUseCase.invoke(request.toInput(userId, problemSetId, hashUtil))));
  }

  @Operation(summary = "문제세트를 가져온다")
  @GetMapping("/{id}")
  public ResponseEntity<ProblemSetResponse> getProblemSet(@PathVariable("id") String problemSetId) {
    return ResponseEntity.ok(
        ProblemSetResponse.from(
            getProblemSetUseCase.invoke(
                new GetProblemSetUseCase.Input(hashUtil.decode(problemSetId))),
            hashUtil));
  }

  @Operation(summary = "세트의 생성 조건을 되돌려준다(동일 재현·이어풀기용)")
  @GetMapping("/{id}/regeneration-condition")
  public ResponseEntity<RegenerationConditionResponse> getRegenerationCondition(
      @PathVariable("id") String problemSetId) {
    return ResponseEntity.ok(
        RegenerationConditionResponse.from(
            getRegenerationConditionUseCase.invoke(
                new GetRegenerationConditionUseCase.Input(hashUtil.decode(problemSetId)))));
  }
}
