package com.icc.qasker.domain.quizset.application.grade;

/** 채점할 답안. {@code textAnswer}는 다중 빈칸이면 U+001F로 결합된 직렬화 문자열, 단일 빈칸이면 raw 입력이다. */
public record SubmittedAnswer(int number, String textAnswer) {}
