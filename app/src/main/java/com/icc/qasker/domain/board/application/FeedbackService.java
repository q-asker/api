package com.icc.qasker.domain.board.application;

import com.icc.qasker.domain.board.model.FeedbackBoard;
import com.icc.qasker.domain.board.repository.FeedbackBoardRepository;
import com.icc.qasker.outbound.github.GithubIssueClient;
import com.icc.qasker.outbound.github.request.GithubIssueRequest;
import com.icc.qasker.outbound.slack.SlackNotifier;
import com.icc.qasker.outbound.slack.request.SlackFeedbackRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 피드백 등록. mock 프로파일에서 자기정리(save→delete) 구현({@code MockFeedbackService})으로 교체돼, 실 GitHub 이슈·Slack 알림
 * 없이 순증 0으로 트레이스한다.
 */
@Service
@RequiredArgsConstructor
public class FeedbackService {

  private final FeedbackBoardRepository feedbackBoardRepository;
  private final GithubIssueClient githubIssueClient;
  private final SlackNotifier slackNotifier;

  public void postFeedback(String userId, String content) {
    FeedbackBoard feedbackBoard = FeedbackBoard.builder().userId(userId).content(content).build();
    FeedbackBoard saved = feedbackBoardRepository.save(feedbackBoard);

    // 이슈 생성이 끝나면 그 링크로 Slack 알림을 쏜다. 이슈 생성이 비활성/실패면 링크가 null이라 Slack은 건너뛴다.
    githubIssueClient
        .asyncCreateIssue(GithubIssueRequest.from(saved))
        .thenAccept(
            issueUrl -> {
              if (issueUrl != null) {
                slackNotifier.asyncNotifyFeedback(SlackFeedbackRequest.of(saved, issueUrl));
              }
            });
  }
}
