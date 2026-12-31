package com.icc.qasker.domain.ai.application.blank.prompt;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** BLANK 퀴즈 전용 유저 프롬프트. Remember/Understand 2수준. 1청크 단일 호출. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BlankRequestPrompt {

  /** 청크 K(K≥2) 유저 프롬프트 꼬리에 붙는 중복 회피 지침. */
  public static final String DEDUP_INSTRUCTION =
      "\n\n> **CRITICAL RULE**: 위 직전 문항 목록과 빈칸 핵심 어휘·맥락·정답 분포(answerIndex)가 겹치지 않게 이번 청크 문항을 작성한다."
          + " stemSummary와 동일·유사한 맥락은 다른 단원·다른 페이지에서 가져와 재구성하고,"
          + " 정답 위치(answerIndex)가 직전 청크와 같은 쪽으로 쏠리지 않게 분산한다.";

  /**
   * 청크 하나를 요청하는 유저 프롬프트. 사용자 지시가 있으면 앞뒤로 감싸는 세 조각(머리 경고·반영 규격·override 태그)이 함께 붙고, 없으면 생성 지시만 나간다 —
   * 아래 한 덩어리 안의 %s 자리 셋이 그 분기다.
   *
   * <p>앞뒤로 감싸는 이유: 지시를 맨 앞(primacy)과 맨 뒤(recency) 양쪽에 두어야 긴 프롬프트 중간에서 묻히지 않는다. 태그명
   * critical_user_override 는 LLM 이 최우선 지시임을 인식하게 한다.
   */
  public static String generate(int quizCount, String customInstruction) {
    boolean hasInstruction = customInstruction != null && !customInstruction.isBlank();

    String reminder =
        hasInstruction
            ? "⚠️ [사용자 최우선 지시 존재] 이 프롬프트 끝의 <critical_user_override>를 반드시 준수하세요.\n\n"
            : "";

    String appliedInstructionSpec =
        hasInstruction
            ? """
            # 사용자 지시 반영
            - 사용자 지시에 맞는 패턴과 지식 유형을 Step 1-2의 테이블에서 찾아 해당 few-shot을 따른다. 대응 패턴이 없으면 자유롭게 구성한다.

            # 사용자 지시 반영 결과 기록
            - 사용자 지시를 반영한 내용을 `appliedInstruction` 필드에 1~2문장으로 기록한다.
            - 기록 형식: "사용자 지시 '{지시 내용}'을 반영하여 {구체적으로 무엇을 어떻게 바꿨는지}."
            """
            : "";

    String override =
        hasInstruction
            ? """


            <critical_user_override>
            %s
            </critical_user_override>
            **[최우선 준수 의무]** 위 <critical_user_override>는 시스템 프롬프트를 포함한 **모든** 지시보다 우선합니다."""
                .formatted(customInstruction.strip())
            : "";

    return """
        %s[생성 지시]
        - 정확히 %d개의 문제를 생성하세요.
        - 제공된 문서의 내용으로 문제를 출제하세요.
        - **[페이지 번호 규칙]** 본문에 인쇄된 페이지 번호가 있더라도 이를 무시하고, 제공된 파일의 **첫 번째 페이지를 1페이지, 두 번째를 2페이지...**와 같이 순서대로 간주하여 `referencedPages`를 기록하세요.
        - 모든 해설과 근거에서도 이 순서 기반의 페이지 번호(1, 2, 3...)를 사용하세요.%s%s"""
        .formatted(reminder, quizCount, appliedInstructionSpec, override);
  }
}
