package com.icc.qasker.domain.quizset.application.generation.support;

import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizset.dto.airesponse.ProblemSetGeneratedEvent.QuizGeneratedFromAI;
import com.icc.qasker.domain.quizset.mapper.ProblemMapper;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.Problem;
import com.icc.qasker.domain.quizset.model.ProblemSet;
import com.icc.qasker.domain.quizset.repository.ProblemRepository;
import com.icc.qasker.domain.quizset.repository.ProblemSetRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Transactional
public class QuizCommandService {

  private final ProblemSetRepository problemSetRepository;
  private final ProblemRepository problemRepository;
  private final ProblemMapper problemMapper;

  public Long initProblemSet(
      String userId,
      String sessionId,
      String title,
      Integer totalQuizCount,
      QuizType quizType,
      String uploadUrl,
      String customInstruction,
      List<Integer> pageNumbers,
      String language) {
    ProblemSet problemSet =
        ProblemSet.builder()
            .sessionId(sessionId)
            .title(title)
            .userId(userId)
            .totalQuizCount(totalQuizCount)
            .quizType(quizType)
            .fileUrl(uploadUrl)
            .customInstruction(customInstruction)
            .pageNumbers(pageNumbers)
            .language(language)
            .build();
    ProblemSet saved = problemSetRepository.save(problemSet);
    return saved.getId();
  }

  public void updateStatus(Long problemSetId, GenerationStatus status) {
    ProblemSet problemSet =
        problemSetRepository
            .findById(problemSetId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
    problemSet.updateStatus(status);
  }

  public void markFailed(Long problemSetId, ExceptionMessage reason) {
    ProblemSet problemSet =
        problemSetRepository
            .findById(problemSetId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.PROBLEM_SET_NOT_FOUND));
    problemSet.failGeneration(reason);
  }

  public List<Integer> saveBatch(List<QuizGeneratedFromAI> generatedProblems, Long problemSetId) {
    ProblemSet problemSet = problemSetRepository.getReferenceById(problemSetId);

    List<Problem> problems =
        generatedProblems.stream()
            .map(quiz -> problemMapper.fromResponse(quiz, problemSet))
            .toList();

    List<Problem> savedProblems = problemRepository.saveAll(problems);
    return savedProblems.stream().map(problem -> problem.getId().getNumber()).toList();
  }
}
