package com.icc.qasker.domain.quizhistory.model;

public record AnswerSnapshot(int number, int userAnswer, boolean inReview, String textAnswer) {}
