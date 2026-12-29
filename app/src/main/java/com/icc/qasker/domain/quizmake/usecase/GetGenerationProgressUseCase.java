package com.icc.qasker.domain.quizmake.usecase;

import com.icc.qasker.domain.quizmake.application.generation.GenerationProgressReader;
import com.icc.qasker.domain.quizmake.application.generation.GenerationProgressStore;
import com.icc.qasker.domain.quizmake.model.GenerationProgress;
import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedProblem;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** 퀴즈 생성 진행 상황을 조회한다. 클라이언트가 생성이 끝날 때까지 주기적으로 호출한다. */
@Component
@RequiredArgsConstructor
public class GetGenerationProgressUseCase {

  private final GenerationProgressStore progressStore;
  private final GenerationProgressReader progressReader;

  /** 메모리에 있으면 그대로 쓰고, 없을 때만 DB 를 읽는다. 여기에 트랜잭션을 걸면 메모리에서 답할 때도 커넥션을 잡게 된다. */
  public Output invoke(Input input) {
    GenerationProgress progress =
        progressStore
            .find(input.sessionId())
            .orElseGet(() -> progressReader.read(input.sessionId(), input.after()));
    return new Output(
        progress.problemSetId(),
        progress.status(),
        progress.errorMessage(),
        progress.problemsAfter(input.after()));
  }

  /**
   * @param after 클라이언트가 마지막으로 받은 문항 번호. 이보다 뒤에 저장된 문항만 돌려준다.
   */
  public record Input(String sessionId, int after) {}

  /**
   * @param errorMessage 생성이 FAILED 로 끝났을 때 사용자에게 보여줄 사유. 그 외 상태는 null.
   * @param problems 요청한 번호 뒤에 새로 생성된 문항. 없으면 빈 목록.
   */
  public record Output(
      Long problemSetId,
      GenerationStatus status,
      String errorMessage,
      List<GeneratedProblem> problems) {}
}
