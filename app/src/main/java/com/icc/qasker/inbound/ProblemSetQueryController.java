package com.icc.qasker.inbound;

import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.ProblemSetResponse;
import com.icc.qasker.domain.quizset.usecase.GetRegenerationConditionUseCase;
import com.icc.qasker.domain.quizset.usecase.GetRegenerationConditionUseCase.RegenerationConditionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "ProblemSet", description = "문제세트 관련 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/problem-set")
public class ProblemSetQueryController {

  private final GetProblemSetUseCase getProblemSetUseCase;
  private final GetRegenerationConditionUseCase getRegenerationConditionUseCase;

  @Operation(summary = "문제세트를 가져온다")
  @GetMapping("/{id}")
  public ResponseEntity<ProblemSetResponse> getProblemSet(@PathVariable("id") String problemSetId) {
    return ResponseEntity.ok(getProblemSetUseCase.invoke(problemSetId));
  }

  @Operation(summary = "세트의 생성 조건을 되돌려준다(동일 재현·이어풀기용)")
  @GetMapping("/{id}/regeneration-condition")
  public ResponseEntity<RegenerationConditionResponse> getRegenerationCondition(
      @PathVariable("id") String problemSetId) {
    return ResponseEntity.ok(getRegenerationConditionUseCase.invoke(problemSetId));
  }
}
