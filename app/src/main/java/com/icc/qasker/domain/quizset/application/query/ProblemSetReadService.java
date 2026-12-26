package com.icc.qasker.domain.quizset.application.query;

import com.icc.qasker.domain.quizset.dto.readonly.ProblemDetail;
import com.icc.qasker.domain.quizset.dto.readonly.ProblemSetSummary;
import com.icc.qasker.domain.quizset.dto.readonly.SelectionDetail;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ProblemSet/Problem 데이터를 read-only DTO로 제공한다. quizhistory 도메인에서 사용. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProblemSetReadService {

  private final ProblemSetRepository problemSetRepository;
  private final ProblemRepository problemRepository;

  public Optional<ProblemSetSummary> findProblemSetById(Long id) {
    return problemSetRepository.findById(id).map(this::toSummary);
  }

  /** 세션 식별자로 세트를 찾는다. 같은 요청이 두 번 들어왔을 때 이미 만들어진 세트를 그대로 돌려주기 위해 쓴다. */
  public Optional<ProblemSetSummary> findProblemSetBySessionId(String sessionId) {
    return problemSetRepository
        .findFirstBySessionIdOrderByCreatedAtDesc(sessionId)
        .map(this::toSummary);
  }

  public List<ProblemSetSummary> findProblemSetsByIds(List<Long> ids) {
    return problemSetRepository.findAllById(ids).stream().map(this::toSummary).toList();
  }

  public List<ProblemDetail> findProblemsByProblemSetId(Long problemSetId) {
    // toDetail이 explanationContent(@LazyGroup)를 읽으므로, @EntityGraph로 한 쿼리에 함께 페치해
    // 문항마다 explanation을 개별 SELECT하는 N+1을 막는다.
    return problemRepository.findExplanationsBySetId(problemSetId).stream()
        .map(this::toDetail)
        .toList();
  }

  private ProblemSetSummary toSummary(ProblemSet ps) {
    return new ProblemSetSummary(
        ps.getId(),
        ps.getQuizType(),
        ps.getTotalQuizCount(),
        ps.getTitle(),
        ps.getCreatedAt(),
        ps.getOrigin());
  }

  private ProblemDetail toDetail(Problem p) {
    List<SelectionDetail> selections =
        p.getSelections().stream()
            .map(s -> new SelectionDetail(s.content(), s.correct(), s.acceptedAnswers()))
            .toList();
    return new ProblemDetail(
        p.getId().getNumber(),
        p.getTitle(),
        selections,
        p.getExplanationContent(),
        p.getOriginProblemSetId(),
        p.getOriginNumber());
  }
}
