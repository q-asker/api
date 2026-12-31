# 폴링 전환: 백엔드·프론트 연속 배포 체크리스트

생성 진행 상황 조회가 SSE(`GET /generation/{sessionId}/stream`)에서 폴링(`GET /generation/{sessionId}`)으로 바뀐다.
두 버전은 서로 호환되지 않아, 백엔드 전환부터 프론트 배포까지 생성 화면이 오류를 표시한다.
생성 자체는 서버에서 계속 진행되고 저장된다.

**순서: 백엔드 → 트래픽 전환 확인 → 프론트.** 백엔드는 헬스 체크에 실패하면 기존 버전이 유지되므로,
먼저 배포해야 실패했을 때 프론트를 건드리지 않고 멈출 수 있다. 예상 공백은 프론트 배포 시간인 약 2분이다.

## 1. 배포 전날까지

- [ ] 백엔드·프론트 변경을 각각 커밋하고 `develop` 에 병합
- [ ] 백엔드 `./gradlew build`, 프론트 `npm run build` 와 `npm run e2e` 통과
- [ ] 로컬에서 새 프론트 + 새 백엔드로 생성 성공·실패·새로고침 후 재진입 확인
- [ ] 이번 백엔드 배포 범위 확인: 폴링 외에 모듈 구조 변경과 마이그레이션 V22 가 함께 나간다
- [ ] `develop → main` PR 을 두 저장소에 만들고 승인까지 마침 (병합하면 바로 운영에 배포된다)
- [ ] 백엔드 PR 에 버전 범프 커밋이 들어갔는지 확인
- [ ] 롤백 기준 브랜치 생성. 백엔드와 프론트 저장소에서 각각 실행

```bash
git fetch origin
git push origin origin/main:refs/heads/rollback/pre-polling
```

## 2. 배포 직전

- [ ] 최근 30분 생성 요청이 0 에 가깝다. 생성은 길어도 10분 안팎이라, 0 이면 진행 중인 생성도 없다.
      평소 한가한 시간은 03~09시(전체 생성의 약 12%)이고, 시험 기간은 피한다

```promql
sum(increase(http_server_requests_seconds_count{uri="/generation",method="POST"}[30m]))
```

- [ ] Slack 배포 알림 채널과 두 저장소의 GitHub Actions 화면을 열어 둔다

## 3. 백엔드 배포

- [ ] 백엔드 PR 을 `main` 에 병합
- [ ] Slack 에 `헬스 체크 성공` → `Nginx 트래픽 전환` → `구 버전 컨테이너 중지` 순서로 표시

`Docker Pull`, 헬스 체크, `Nginx 설정 검증`, `Nginx 리로드` 중 하나라도 실패하면 **여기서 멈춘다.** 트래픽은 기존 버전에 남아 있고 프론트도 그대로다.

`구 버전 컨테이너 중지` 가 보이면 전환이 끝난 것이다. 진행 중이던 생성을 기다리느라 워크플로 종료까지
최대 21분이 걸릴 수 있으므로, **완료를 기다리지 말고 바로 4번으로 넘어간다.**

## 4. 프론트 배포 (공백 구간)

- [ ] 프론트 PR 을 즉시 `main` 에 병합
- [ ] `Cloudflare Pages 배포` 워크플로 성공
- [ ] `https://www.q-asker.com` 을 시크릿 창에서 열어 새 버전 확인

## 5. 확인

- [ ] 생성: 문항이 차례로 나타나고 완료까지 진행
- [ ] 생성 중 새로고침해도 이어서 표시
- [ ] 서술형을 포함한 풀이·채점·기록 조회
- [ ] PDF 와 PPT·DOCX 업로드
- [ ] 로그인과 토큰 갱신
- [ ] 백엔드 배포 워크플로가 성공으로 종료
- [ ] 폴링 응답에 404·429·5xx 가 늘지 않음

```promql
sum by (status) (increase(http_server_requests_seconds_count{uri="/generation/{sessionId}"}[15m]))
```

이전 화면을 열어 둔 사용자는 새로고침해야 한다. 안드로이드 앱은 웹뷰로 사이트를 열므로 앱을 다시 실행하면 된다.

## 6. 롤백

폴링과 SSE 가 호환되지 않으므로 **프론트까지 배포했다면 둘 다 되돌린다.** 백엔드만 배포했다면 백엔드만 되돌린다.

백엔드 저장소:

```bash
gh workflow run cd-prod_deploy.yml \
  --ref rollback/pre-polling
```

프론트 저장소:

```bash
gh workflow run prod_deploy.yml \
  --ref rollback/pre-polling
```

- 백엔드 롤백은 SSE 전용 설정이 있는 이전 Nginx 파일도 함께 복원한다.
- 롤백 배포도 기존 컨테이너의 종료를 기다리지만, 트래픽은 그 전에 이전 버전으로 넘어간다.
- V22 는 NULL 허용 컬럼 추가라 이전 버전과 함께 쓸 수 있다. DB 는 되돌리지 않는다.
- 롤백 뒤에는 `main` 의 병합 커밋을 revert 한다. 그대로 두면 다음 `main` 배포에서 다시 나간다.

## 7. 마무리

- [ ] 하루 동안 폴링 오류와 전체 요청 수 관찰
- [ ] 두 저장소의 `rollback/pre-polling` 브랜치 삭제
- [ ] [CloudFront 이관 절차](README.md) 1번으로 진행
