package com.icc.qasker.domain.quizset;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * quizset 도메인 JPA 슬라이스 테스트용 부트 설정. 운영 진입점은 {@code QAskerApplication} 이며, @TestComponent 로
 * {@code @SpringBootTest} 의 전체 컴포넌트 스캔에서 제외돼 JPA Auditing 이 중복 등록되지 않는다.
 */
@SpringBootApplication
@TestComponent
@EnableJpaAuditing
public class QuizSetJpaTestApplication {}
