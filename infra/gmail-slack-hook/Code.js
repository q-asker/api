// Gmail 받은편지함에 새로 온 메일을 Slack 채널로 알린다. 메일을 받는 계정의 Google Apps Script 에서 실행한다.
// 최초 1회: 스크립트 속성 SLACK_WEBHOOK_URL 을 등록하고 setup 을 실행한다.
const POLL_MINUTES = 5;

function setup() {
  const properties = PropertiesService.getScriptProperties();
  if (!/^https:\/\/hooks\.slack\.com\/services\//.test(properties.getProperty('SLACK_WEBHOOK_URL') || '')) {
    throw new Error('스크립트 속성 SLACK_WEBHOOK_URL 에 Slack 웹훅 URL 을 등록하세요.');
  }

  // 이 시점 이후에 온 메일부터 알린다.
  properties.setProperty('LAST_HISTORY_ID', currentHistoryId());
  ScriptApp.getProjectTriggers()
    .filter((trigger) => trigger.getHandlerFunction() === 'forwardNewMail')
    .forEach((trigger) => ScriptApp.deleteTrigger(trigger));
  ScriptApp.newTrigger('forwardNewMail').timeBased().everyMinutes(POLL_MINUTES).create();
}

function forwardNewMail() {
  const lock = LockService.getScriptLock();
  if (!lock.tryLock(0)) return;

  try {
    const properties = PropertiesService.getScriptProperties();
    const webhookUrl = properties.getProperty('SLACK_WEBHOOK_URL');
    for (const record of newRecords(properties)) {
      for (const { message } of record.messagesAdded || []) {
        const mail = findMail(message.id);
        if (mail) postToSlack(webhookUrl, toSlackText(mail));
      }
      // 전송에 성공한 지점까지만 기록해, 실패하면 다음 실행이 그 메일부터 다시 보낸다.
      properties.setProperty('LAST_HISTORY_ID', record.id);
    }
  } finally {
    lock.releaseLock();
  }
}

function newRecords(properties) {
  const records = [];
  let pageToken;
  try {
    do {
      const page = Gmail.Users.History.list('me', {
        startHistoryId: properties.getProperty('LAST_HISTORY_ID'),
        historyTypes: ['messageAdded'],
        labelId: 'INBOX',
        pageToken,
      });
      records.push(...(page.history || []));
      pageToken = page.nextPageToken;
    } while (pageToken);
  } catch (error) {
    if (!isNotFound(error)) throw error;
    // Gmail 은 오래된 변경 이력을 지운다. 이어갈 지점이 사라졌으면 현재부터 다시 시작한다.
    console.error('Gmail 변경 이력이 만료되어 현재 시점부터 다시 시작합니다.');
    properties.setProperty('LAST_HISTORY_ID', currentHistoryId());
    return [];
  }
  return records;
}

function findMail(id) {
  try {
    return Gmail.Users.Messages.get('me', id, { format: 'metadata', metadataHeaders: ['From', 'Subject'] });
  } catch (error) {
    if (isNotFound(error)) return null; // 알리기 전에 영구 삭제된 메일
    throw error;
  }
}

function toSlackText({ id, snippet, payload }) {
  const header = (name) =>
    ((payload.headers || []).find((h) => h.name.toLowerCase() === name) || {}).value || '';
  const account = encodeURIComponent(Gmail.Users.getProfile('me').emailAddress);
  const lines = [
    `📧 *${escapeSlack(header('subject') || '(제목 없음)')}*`,
    `보낸 사람: ${escapeSlack(header('from'))}`,
  ];
  if (snippet) lines.push(`> ${escapeSlack(unescapeHtml(snippet))}`);
  lines.push(`<https://mail.google.com/mail/?authuser=${account}#all/${id}|Gmail에서 열기>`);
  return lines.join('\n');
}

function postToSlack(webhookUrl, text) {
  UrlFetchApp.fetch(webhookUrl, {
    method: 'post',
    contentType: 'application/json',
    payload: JSON.stringify({ text, unfurl_links: false }),
  });
}

function currentHistoryId() {
  return String(Gmail.Users.getProfile('me').historyId);
}

function isNotFound(error) {
  return (error.details && error.details.code === 404) || /not found/i.test(error.message);
}

function unescapeHtml(text) {
  return text
    .replace(/&#39;/g, "'")
    .replace(/&quot;/g, '"')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&amp;/g, '&');
}

function escapeSlack(text) {
  return text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}
