package com.icc.qasker.domain.quizhistory.application;

import com.icc.qasker.domain.quizhistory.model.AnswerSnapshot;
import java.util.List;

/** 풀이 결과 저장에 필요한 값. */
public record SaveHistoryCommand(
    String problemSetId, String title, List<AnswerSnapshot> answers, int score, String totalTime) {}
