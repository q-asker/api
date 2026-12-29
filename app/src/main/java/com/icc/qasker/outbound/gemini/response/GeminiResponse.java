package com.icc.qasker.outbound.gemini.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiResponse(
    @JsonPropertyDescription("문제 목록 — 문제+선택지+정답+해설 모두 포함") List<GeminiQuestion> questions) {}
