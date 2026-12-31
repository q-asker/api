package com.icc.qasker.outbound.slack.request;

import com.icc.qasker.domain.board.model.FeedbackBoard;

/** 새 피드백 알림. */
public record SlackFeedbackRequest(String text) {

  private static final int PREVIEW_LIMIT = 100;

  public static SlackFeedbackRequest of(FeedbackBoard feedback, String issueUrl) {
    return new SlackFeedbackRequest(
        """
        :memo: *새 피드백이 등록되었습니다*

        > %s

        <%s|GitHub 이슈에서 보기>"""
            .formatted(previewOf(feedback), issueUrl));
  }

  private static String previewOf(FeedbackBoard feedback) {
    String content = feedback.getContent() == null ? "" : feedback.getContent().strip();
    String preview = content.replaceAll("\\s+", " ");
    if (preview.length() > PREVIEW_LIMIT) {
      preview = preview.substring(0, PREVIEW_LIMIT) + "…";
    }
    return preview.isBlank() ? "(내용 없음)" : preview;
  }
}
