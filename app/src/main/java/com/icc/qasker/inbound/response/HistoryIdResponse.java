package com.icc.qasker.inbound.response;

import com.icc.qasker.util.HashUtil;

public record HistoryIdResponse(String historyId) {

  public static HistoryIdResponse of(Long historyId, HashUtil hashUtil) {
    return new HistoryIdResponse(hashUtil.encode(historyId));
  }
}
