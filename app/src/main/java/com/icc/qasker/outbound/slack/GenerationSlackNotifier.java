package com.icc.qasker.outbound.slack;

import com.icc.qasker.config.properties.QAskerProperties;
import com.icc.qasker.outbound.slack.request.SlackGenerationRequest;
import com.icc.qasker.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GenerationSlackNotifier {

  private final SlackNotifier slackNotifier;
  private final HashUtil hashUtil;
  private final QAskerProperties qAskerProperties;

  public void notify(SlackGenerationRequest request) {
    String encodedId = hashUtil.encode(request.problemSetId());
    slackNotifier.asyncNotifyText(request.toText(encodedId, buildQuizUrl(encodedId)));
  }

  private String buildQuizUrl(String encodedId) {
    return qAskerProperties.getFrontendDeployUrl() + "/quiz/" + encodedId;
  }
}
