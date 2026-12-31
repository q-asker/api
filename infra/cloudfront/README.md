# api.q-asker.com CloudFront 이관 절차

| 파일 | 내용 |
|---|---|
| `infra/aws/` (별도 저장소) | ACM 인증서, WAF, CloudFront 배포, 정액 요금제 가입 |
| `infra/oci/cloudfront_ingress.tf` (별도 저장소) | API NSG 443 에 CloudFront 대역 추가. `enable_cloudfront_ingress` 기본 false |
| `00-polling-deploy.md` | 선행 조건인 폴링 전환 배포 체크리스트 |
| `01-dual-cdn.patch` | Cloudflare·CloudFront 를 동시에 받는 Nginx 설정 |
| `02-origin-verify.patch` | CloudFront 를 거친 요청만 허용. **전환이 끝난 뒤** 적용 |

패치는 `infra/blue-green/` 에 직접 반영하지 않았다. 이 폴더는 배포 때마다 서버로 복사되므로,
인증서가 서버에 준비되기 전에 반영하면 `nginx -t` 가 실패해 배포가 중단된다.

## 0. 폴링 배포 (선행 조건)

생성 진행 상황 조회를 SSE(`/generation/{sessionId}/stream`)에서 폴링(`/generation/{sessionId}`)으로 바꾼
백엔드와 프론트를 먼저 운영에 배포한다. `01-dual-cdn.patch` 는 SSE 전용 Nginx 설정이 없는 상태를 기준으로 하므로,
운영이 SSE 를 쓰는 동안 적용하면 진행 상황이 버퍼에 묶여 늦게 표시될 수 있다.

배포 순서와 확인·롤백 방법은 [폴링 배포 체크리스트](00-polling-deploy.md)를 따른다.

## 1. AWS 준비

프리 티어 계정은 정액 요금제에 가입할 수 없다. `q-asker` 프로필을 만든 뒤 인증서부터 발급한다.

```bash
cd infra/aws
terraform init
terraform apply -target=aws_acm_certificate.api
terraform output acm_validation_records
```

출력된 CNAME 2개를 Cloudflare DNS 에 DNS only 로 등록하고 나머지를 만든다.

```bash
terraform apply
terraform output
```

## 2. 원본 인증서 (API 서버)

Cloudflare 에서 `q-asker.com` 존의 DNS 편집 권한만 가진 토큰을 만들어
`/etc/cloudflare-dns.ini` 에 `dns_cloudflare_api_token = <토큰>` 으로 저장한다(권한 600).

```bash
sudo docker run --rm \
  -v /etc/letsencrypt:/etc/letsencrypt \
  -v /etc/cloudflare-dns.ini:/cf.ini:ro \
  certbot/dns-cloudflare certonly \
  --dns-cloudflare \
  --dns-cloudflare-credentials /cf.ini \
  -d api.q-asker.com \
  -d api-test.q-asker.com \
  -d origin-api.q-asker.com
```

갱신은 같은 이미지의 `renew` 를 주기 실행하고, 이어서 `docker exec nginx nginx -s reload` 를 실행한다.
인증서는 90일 이내에 만료되므로 전환 전에 자동 갱신까지 걸어 둔다.

## 3. Nginx 1단계

```bash
git apply infra/cloudfront/01-dual-cdn.patch
```

볼륨이 추가되므로 reload 만으로는 반영되지 않는다. 바뀐 파일을 서버 배포 폴더에 올린 뒤
Nginx 컨테이너를 한 번 다시 만든다. 수 초간 끊기므로 한가한 시간에 한다.

```bash
docker compose up -d --no-deps nginx
docker exec nginx nginx -t
```

Cloudflare 를 거친 기존 접속이 정상인지 확인하고 다음으로 넘어간다.

## 4. NSG

```bash
cd infra/oci
terraform apply -var enable_cloudfront_ingress=true
```

이후 `terraform.tfvars` 에도 `enable_cloudfront_ingress = true` 를 넣는다.
빠뜨리면 다음 apply 에서 규칙이 삭제되어 CloudFront 접속이 끊긴다.

## 5. 테스트

Cloudflare DNS 에 `api-test` → `api_distribution_domain` 을 DNS only CNAME 으로 등록한다.

- [ ] `curl -sI https://api-test.q-asker.com/status` 의 `x-amz-cf-pop` 이 `ICN` 으로 시작 (KT·SKB·LG U+·모바일)
- [ ] 앱 한도(50MB)에 가까운 파일을 느린 회선에서 업로드해도 성공 (전송에만 2분 가까이 걸린 사례가 있다)
- [ ] 문서 변환과 서술형 채점이 `origin_read_timeout`(120초) 안에 응답
- [ ] 생성과 2초 폴링이 끝까지 진행
- [ ] WAF 집계 로그에 정상 요청이 잡히지 않음 → `waf_managed_rules_block=true`
- [ ] 폴링 배포 후 월 API 요청 수가 100만 건 안쪽 (넘으면 `plan_tier="PRO"`).
      SSE 기준 최대 약 5.6만 건/30일, 폴링 전환 시 추정 최대 약 32만 건

소셜 로그인은 콜백 주소가 `api` 로 등록돼 있으면 `api-test` 에서 실패할 수 있다.

## 6. 전환과 롤백

- 전환: `api` 레코드를 `api_distribution_domain` 의 DNS only CNAME 으로 바꾼다.
- 롤백: `api` 를 원본 IP 의 A 레코드 + 프록시 켜짐으로 되돌린다. 1단계 설정은 두 CDN 을 모두 받는다.

## 7. Nginx 2단계

전환이 안정된 뒤 적용한다. 적용하면 Cloudflare 경유 요청은 403 이 되므로, 롤백하려면 이 패치부터 되돌린다.

서버의 `/etc/nginx-secrets/origin-verify.map` 에 `"<시크릿>" 1;` 한 줄을 먼저 만든다.
값은 `terraform output -raw origin_verify_secret` 로 확인한다.

```bash
git apply infra/cloudfront/02-origin-verify.patch
```

이후 Cloudflare 용 NSG 규칙과 `set_real_ip_from` 목록을 정리한다.
CloudFront 대역이 바뀌면 NSG 와 Nginx 목록을 함께 갱신한다.
