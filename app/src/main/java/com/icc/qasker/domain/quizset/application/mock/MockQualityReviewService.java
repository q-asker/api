package com.icc.qasker.domain.quizset.application.mock;

import com.icc.qasker.domain.ai.application.quality.QualityVerifier;
import com.icc.qasker.domain.quizset.application.quality.QualityReviewService;
import com.icc.qasker.domain.quizset.model.QualityReviewResult;
import com.icc.qasker.domain.quizset.repository.ProblemQualityLogRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** mock 프로파일 품질 재검토(@Primary). Gemini(QualityVerifier)를 호출하지 않으므로 재검토 결과도 남지 않는다. */
@Service
@Primary
@Profile("mock")
public class MockQualityReviewService extends QualityReviewService {

  public MockQualityReviewService(
      ProblemSetRepository problemSetRepository,
      ProblemQualityLogRepository qualityLogRepository,
      QualityVerifier qualityVerifier,
      TransactionTemplate transactionTemplate,
      @Qualifier("qualityReviewTaskExecutor") SimpleAsyncTaskExecutor reviewExecutor) {
    super(
        problemSetRepository,
        qualityLogRepository,
        qualityVerifier,
        transactionTemplate,
        reviewExecutor);
  }

  @Override
  public void review(List<Long> problemSetIds) {}

  @Override
  public void submitReviewBulk(List<Long> problemSetIds) {}

  @Override
  public Optional<QualityReviewResult> latestResult(Long problemSetId) {
    return Optional.empty();
  }
}
