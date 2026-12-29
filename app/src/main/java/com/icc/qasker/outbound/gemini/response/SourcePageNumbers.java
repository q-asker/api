package com.icc.qasker.outbound.gemini.response;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Gemini 는 잘라 보낸 PDF 기준으로 쪽 번호를 답한다. 그 번호를 원본 문서의 쪽 번호로 되돌린다. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SourcePageNumbers {

  // [Np] > 패턴을 찾는 정규표현식. N을 그룹 1로 캡처한다.
  private static final Pattern PAGE_PATTERN = Pattern.compile("\\[(\\d+)p\\]\\s*>");

  /** 텍스트 내의 [Np] > 패턴을 찾아 원본 페이지 번호로 변환한다. 예: "[1p] >" -> "[10p] >" */
  static String remapText(String text, List<Integer> sourcePages) {
    if (text == null || sourcePages == null || sourcePages.isEmpty()) {
      return text;
    }

    StringBuilder sb = new StringBuilder();
    Matcher matcher = PAGE_PATTERN.matcher(text);
    int lastEnd = 0;

    while (matcher.find()) {
      // 매칭된 부분 이전의 텍스트 추가
      sb.append(text, lastEnd, matcher.start());

      try {
        int aiPage = Integer.parseInt(matcher.group(1));
        int index = aiPage - 1;

        if (index >= 0 && index < sourcePages.size()) {
          // [원본p] > 형태로 교체하여 추가
          sb.append("[").append(sourcePages.get(index)).append("p] >");
        } else {
          // 범위를 벗어나면 원본 매칭 텍스트(예: [1p] >) 그대로 유지
          sb.append(matcher.group());
        }
      } catch (NumberFormatException e) {
        sb.append(matcher.group());
      }

      lastEnd = matcher.end();
    }
    // 남은 텍스트 추가
    sb.append(text.substring(lastEnd));

    return sb.toString();
  }

  static List<Integer> remapPages(List<Integer> aiPages, List<Integer> sourcePages) {
    if (aiPages == null) return List.of();
    if (sourcePages == null || sourcePages.isEmpty()) return aiPages;

    return aiPages.stream()
        .map(
            page -> {
              // AI가 준 페이지는 1-based 인덱스로 가정
              int index = page - 1;
              if (index >= 0 && index < sourcePages.size()) {
                return sourcePages.get(index);
              }
              return page; // 범위를 벗어나면 원래 값 유지
            })
        .distinct()
        .sorted()
        .toList();
  }
}
