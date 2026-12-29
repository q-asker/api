package com.icc.qasker.inbound;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.icc.qasker.domain.common.model.QuizType;
import com.icc.qasker.domain.quizhistory.model.HistoryScope;
import com.icc.qasker.domain.quizhistory.model.QuizHistory;
import com.icc.qasker.domain.quizhistory.usecase.AssignFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.CheckHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.CreateFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteAllHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.DeleteHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetEssayHistoryDetailUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetFoldersUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryDetailUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryListUseCase;
import com.icc.qasker.domain.quizhistory.usecase.GetHistoryListUseCase.HistoryPage;
import com.icc.qasker.domain.quizhistory.usecase.InitHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.RenameFolderUseCase;
import com.icc.qasker.domain.quizhistory.usecase.SaveHistoryUseCase;
import com.icc.qasker.domain.quizhistory.usecase.UpdateHistoryTitleUseCase;
import com.icc.qasker.domain.quizset.model.GenerationStatus;
import com.icc.qasker.domain.quizset.model.ProblemSetOrigin;
import com.icc.qasker.domain.quizset.model.Selection;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.ProblemSetDetail;
import com.icc.qasker.domain.quizset.usecase.GetProblemSetUseCase.Question;
import com.icc.qasker.inbound.handler.GlobalExceptionHandler;
import com.icc.qasker.inbound.response.ProblemSetResponse;
import com.icc.qasker.util.HashUtil;
import java.util.List;
import java.util.Optional;
import org.assertj.core.groups.Tuple;
import org.hashids.Hashids;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** 공개 ID 를 컨트롤러에서 풀고 응답에서 다시 붙이는 동작을 고정한다. */
class PublicIdTest {

  private static final String MALFORMED = "!!";

  private final HashUtil hashUtil = new HashUtil(new Hashids("test-salt", 8));
  private final AssignFolderUseCase assignFolder = mock(AssignFolderUseCase.class);
  private final CheckHistoryUseCase checkHistory = mock(CheckHistoryUseCase.class);
  private final GetHistoryListUseCase getHistoryList = mock(GetHistoryListUseCase.class);
  private final RenameFolderUseCase renameFolder = mock(RenameFolderUseCase.class);

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(
              new QuizHistoryController(
                  mock(InitHistoryUseCase.class),
                  mock(SaveHistoryUseCase.class),
                  mock(UpdateHistoryTitleUseCase.class),
                  assignFolder,
                  mock(DeleteHistoryUseCase.class),
                  mock(DeleteAllHistoryUseCase.class),
                  checkHistory,
                  getHistoryList,
                  mock(GetHistoryDetailUseCase.class),
                  mock(GetEssayHistoryDetailUseCase.class),
                  hashUtil),
              new QuizFolderController(
                  mock(CreateFolderUseCase.class),
                  renameFolder,
                  mock(DeleteFolderUseCase.class),
                  mock(GetFoldersUseCase.class),
                  hashUtil))
          .setControllerAdvice(new GlobalExceptionHandler())
          .build();

  @Test
  @DisplayName("유스케이스에는 내부 번호를 넘기고 응답에는 공개 ID 를 담는다")
  void decodesRequestAndEncodesResponse() throws Exception {
    when(checkHistory.invoke(any(), anyLong()))
        .thenReturn(Optional.of(QuizHistory.builder().id(7L).title("제목").build()));

    mvc.perform(get("/history/check/" + hashUtil.encode(10L)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.exists").value(true))
        .andExpect(jsonPath("$.historyId").value(hashUtil.encode(7L)))
        .andExpect(jsonPath("$.title").value("제목"));

    verify(checkHistory).invoke(null, 10L);
  }

  @Test
  @DisplayName("해석할 수 없는 ID 는 다른 검사보다 먼저 422 로 답하고 유스케이스를 부르지 않는다")
  void malformedIdIsUnprocessable() throws Exception {
    mvc.perform(
            patch("/history/" + hashUtil.encode(1L) + "/folder")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"folderId\":\"" + MALFORMED + "\"}"))
        .andExpect(status().is(422))
        .andExpect(jsonPath("$.message").value("유효하지 않은 url입니다"));
    mvc.perform(
            patch("/folders/" + MALFORMED)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \"}"))
        .andExpect(status().is(422))
        .andExpect(jsonPath("$.message").value("유효하지 않은 url입니다"));

    verify(assignFolder, never()).invoke(any(), anyLong(), any());
    verify(renameFolder, never()).invoke(any(), anyLong(), any());
  }

  @Test
  @DisplayName("폴더 ID 가 null 이면 해제로 넘긴다")
  void nullFolderIdMeansUnassign() throws Exception {
    mvc.perform(
            patch("/history/" + hashUtil.encode(1L) + "/folder")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"folderId\":null}"))
        .andExpect(status().isNoContent());

    verify(assignFolder).invoke(null, 1L, null);
  }

  @Test
  @DisplayName("기록 목록은 폴더 범위일 때만 폴더 ID 를 해석한다")
  void folderIdIsDecodedOnlyForFolderScope() throws Exception {
    when(getHistoryList.invoke(any(), any(), any(), anyInt(), anyInt()))
        .thenReturn(new HistoryPage(List.of(), 0, 0, 0, 20));

    mvc.perform(get("/history").param("folderId", MALFORMED)).andExpect(status().isOk());
    mvc.perform(get("/history").param("scope", "FOLDER").param("folderId", hashUtil.encode(5L)))
        .andExpect(status().isOk());
    mvc.perform(get("/history").param("scope", "FOLDER").param("folderId", " "))
        .andExpect(status().isOk());

    verify(getHistoryList).invoke(null, HistoryScope.ALL, null, 0, 20);
    verify(getHistoryList).invoke(null, HistoryScope.FOLDER, 5L, 0, 20);
    verify(getHistoryList).invoke(isNull(), eq(HistoryScope.FOLDER), isNull(), anyInt(), anyInt());
  }

  @Test
  @DisplayName("풀이 응답 경량화 — 해설은 값 null(필드 유지), 선택지는 1부터 번호를 붙인다")
  void problemSetResponseOmitsExplanations() {
    var response =
        ProblemSetResponse.from(
            new ProblemSetDetail(
                "sess",
                10L,
                "세트",
                GenerationStatus.COMPLETED,
                QuizType.MULTIPLE,
                1,
                ProblemSetOrigin.DOCUMENT,
                List.of(
                    new Question(
                        3,
                        "문항",
                        List.of(
                            new Selection("보기A", "설명A", false), new Selection("보기B", "설명B", true)),
                        "지침"))),
            hashUtil);

    assertThat(response.problemSetId()).isEqualTo(hashUtil.encode(10L));
    var quiz = response.quiz().get(0);
    assertThat(quiz.number()).isEqualTo(3);
    assertThat(quiz.userAnswer()).isZero();
    assertThat(quiz.check()).isFalse();
    assertThat(quiz.explanation()).isNull();
    assertThat(quiz.selections())
        .extracting("id", "content", "explanation", "correct")
        .containsExactly(Tuple.tuple(1, "보기A", null, false), Tuple.tuple(2, "보기B", null, true));
  }
}
