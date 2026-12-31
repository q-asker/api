package com.icc.qasker.domain.ai.model;

import java.util.List;

public record AIProblem(
    String content,
    String bloomsLevel,
    List<AISelection> selections,
    List<Integer> referencedPages,
    String appliedInstruction) {

  public boolean hasAtMostSelections(int maxCount) {
    return selections == null || selections.size() <= maxCount;
  }
}
