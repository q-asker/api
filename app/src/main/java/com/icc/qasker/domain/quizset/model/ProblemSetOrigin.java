package com.icc.qasker.domain.quizset.model;

/** 문제 세트가 어디서 왔는지. DOCUMENT = 업로드한 자료로 생성, WRONG_ANSWER = 틀린 문항을 모아 재출제. */
public enum ProblemSetOrigin {
  DOCUMENT,
  WRONG_ANSWER
}
