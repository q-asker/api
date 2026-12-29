package com.icc.qasker.inbound.request;

import java.util.List;

/** 재검토할 문제 세트 목록. */
public record ReviewProblemSetsRequest(List<Long> setIds) {

  public ReviewProblemSetsRequest {
    if (setIds == null) {
      setIds = List.of();
    }
  }
}
