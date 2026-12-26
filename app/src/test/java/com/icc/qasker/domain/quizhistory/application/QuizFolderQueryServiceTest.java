package com.icc.qasker.domain.quizhistory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.icc.qasker.domain.quizhistory.model.QuizFolder;
import com.icc.qasker.domain.quizhistory.repository.FolderCount;
import com.icc.qasker.domain.quizhistory.repository.QuizFolderRepository;
import com.icc.qasker.domain.quizhistory.repository.QuizHistoryRepository;
import com.icc.qasker.domain.quizhistory.usecase.GetFoldersUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetFoldersUseCase.FolderListResponse;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QuizFolderQueryServiceTest {

  @Mock private QuizFolderRepository quizFolderRepository;
  @Mock private QuizHistoryRepository quizHistoryRepository;
  @Mock private HashUtil hashUtil;

  @InjectMocks private QuizFolderQueryService service;

  private record Count(Long folderId, long count) implements FolderCount {
    @Override
    public Long getFolderId() {
      return folderId;
    }

    @Override
    public long getCount() {
      return count;
    }
  }

  @Test
  @DisplayName("getFolders: 폴더별 count 매핑(집계 없는 폴더는 0) + unclassifiedCount 반환")
  void getFolders_mapsCountsAndUnclassified() {
    when(quizFolderRepository.findAllByUserIdOrderByCreatedAtDesc("u1"))
        .thenReturn(
            List.of(
                QuizFolder.builder().id(1L).userId("u1").name("수학").build(),
                QuizFolder.builder().id(2L).userId("u1").name("영어").build()));
    when(quizHistoryRepository.countGroupedByFolder("u1"))
        .thenReturn(List.of(new Count(1L, 12L))); // 2번 폴더는 집계 없음 → 0
    when(quizHistoryRepository.countByUserIdAndFolderIdIsNull("u1")).thenReturn(5L);
    lenient().when(hashUtil.encode(anyLong())).thenReturn("ENC");

    FolderListResponse response = new GetFoldersUseCase(service, hashUtil).invoke("u1");

    assertThat(response.folders()).hasSize(2);
    assertThat(response.folders().get(0).count()).isEqualTo(12L);
    assertThat(response.folders().get(1).count()).isEqualTo(0L);
    assertThat(response.unclassifiedCount()).isEqualTo(5L);
  }
}
