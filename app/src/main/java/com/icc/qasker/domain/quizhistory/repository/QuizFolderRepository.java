package com.icc.qasker.domain.quizhistory.repository;

import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizFolderRepository extends JpaRepository<QuizFolder, Long> {

  long countByUserId(String userId);

  Optional<QuizFolder> findByIdAndUserId(Long id, String userId);

  List<QuizFolder> findAllByUserIdOrderByCreatedAtDesc(String userId);
}
