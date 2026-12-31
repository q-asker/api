package com.icc.qasker.inbound.ratelimit;

/**
 * Rate Limit 등급 정의.
 *
 * <p>각 등급의 capacity와 refillPerMinute는 application.yml의 q-asker.rate-limit.tiers 섹션에서 관리한다.
 */
public enum RateLimitTier {
  // AI + S3 + 파일변환 등 고비용 API
  CRITICAL,
  // 생성 진행 상황 조회처럼 클라이언트가 주기적으로 반복 호출하는 API
  POLLING,
  // 게시글/댓글 쓰기 등 변경 API
  WRITE,
  // 인증 관련 API
  STANDARD,
  // 일반 조회 API
  READ,
  // 헬스체크 등 제한 없음
  NONE;
}
