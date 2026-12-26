package com.icc.qasker.domain.quizmake.application.generation;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizmake.model.GenerationProgress;
import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedProblem;
import com.icc.qasker.domain.quizmake.model.GenerationProgress.GeneratedSelection;
import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Component;

/**
 * 이 인스턴스가 생성 중인 세션의 진행 상황을 메모리에 들고 있어, 반복되는 폴링이 DB 에 닿지 않게 한다.
 *
 * <p>생성하는 쪽이 DB 커밋 직후 직접 갱신하므로 항상 최신이다. 다른 인스턴스가 생성 중이거나 재시작으로 사라진 세션은 여기에 없으며 DB 에서 읽어야 한다.
 */
@Component
public class GenerationProgressStore {

  // 생성 세션 상한(20분)보다 길어야 생성 도중 사라지지 않는다
  private static final Duration RETENTION = Duration.ofMinutes(30);
  private static final long MAX_SESSIONS = 1_000;

  private final Cache<String, GenerationProgress> progressBySession =
      Caffeine.newBuilder().expireAfterWrite(RETENTION).maximumSize(MAX_SESSIONS).build();

  public Optional<GenerationProgress> find(String sessionId) {
    return Optional.ofNullable(progressBySession.getIfPresent(sessionId));
  }

  void start(String sessionId, Long problemSetId) {
    progressBySession.put(sessionId, GenerationProgress.started(problemSetId));
  }

  void addProblem(String sessionId, QuizType quizType, QuizGeneratedFromAI quiz) {
    List<GeneratedSelection> selections =
        quiz.getSelections() == null || ProblemSet.hidesSelections(quizType)
            ? List.of()
            : quiz.getSelections().stream()
                .map(s -> new GeneratedSelection(s.getContent(), s.isCorrect()))
                .toList();
    GeneratedProblem problem =
        new GeneratedProblem(
            quiz.getNumber(), quiz.getTitle(), selections, quiz.getAppliedInstruction());
    update(sessionId, progress -> progress.withProblem(problem));
  }

  void complete(String sessionId) {
    update(sessionId, GenerationProgress::completed);
  }

  void fail(String sessionId, ExceptionMessage reason) {
    update(sessionId, progress -> progress.failed(reason));
  }

  /** 마감하지 못하고 끝난 세션을 비운다. 남겨 두면 끝난 생성이 계속 생성 중으로 보인다. */
  void discardUnfinished(String sessionId) {
    progressBySession
        .asMap()
        .computeIfPresent(
            sessionId,
            (id, progress) -> progress.status() == GenerationStatus.GENERATING ? null : progress);
  }

  // 밀려난 세션을 되살리지 않는다 — 앞 문항이 빠진 진행 상황이 온전한 것처럼 보이게 된다
  private void update(String sessionId, UnaryOperator<GenerationProgress> change) {
    progressBySession.asMap().computeIfPresent(sessionId, (id, progress) -> change.apply(progress));
  }
}
