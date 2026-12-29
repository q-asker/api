package com.icc.qasker.domain.ai.model;

import java.util.List;

/** ESSAY 채점 결과. AI 서비스 결과와 DB 스냅샷을 단일 record로 통일한다. */
public record EssayGradingResult(
    List<ElementScore> elementScores,
    int totalScore,
    int maxScore,
    String overallFeedback,
    String evidenceJson) {

  public record ElementScore(
      String element, int maxPoints, int earnedPoints, String level, String feedback) {}
}
