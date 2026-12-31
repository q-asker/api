package com.icc.qasker.outbound.gemini.response;

import org.springframework.ai.converter.BeanOutputConverter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Gemini 응답의 JSON 스키마. customInstruction 유무에 따라 appliedInstruction 필드를 포함하거나 뺀다.
 *
 * <p>지시사항이 없으면 appliedInstruction 필드를 스키마에서 제외하여 Gemini가 불필요한 값을 생성하지 않도록 한다. 응답 타입 하나에서 파생하므로 필드
 * 정의 중복이 없다.
 *
 * @param withInstruction appliedInstruction 포함 스키마 (사용자 지시사항 있을 때)
 * @param withoutInstruction appliedInstruction 제외 스키마 (사용자 지시사항 없을 때)
 */
public record GeminiResponseSchema(String withInstruction, String withoutInstruction) {

  public static GeminiResponseSchema of(Class<?> responseType) {
    String schema = new BeanOutputConverter<>(responseType).getJsonSchema();
    return new GeminiResponseSchema(schema, stripAppliedInstruction(schema));
  }

  /** customInstruction 유무에 따라 적절한 스키마를 반환한다. */
  public String forInstruction(String customInstruction) {
    if (customInstruction == null || customInstruction.isBlank()) {
      return withoutInstruction;
    }
    return withInstruction;
  }

  /** JSON 스키마에서 appliedInstruction 프로퍼티와 required 항목을 제거한다. */
  private static String stripAppliedInstruction(String schema) {
    try {
      ObjectMapper om = new ObjectMapper();
      JsonNode root = om.readTree(schema);
      stripFieldRecursive(root, "appliedInstruction");
      return om.writeValueAsString(root);
    } catch (JacksonException e) {
      // 스키마 조작 실패 시 원본 반환 (안전 폴백)
      return schema;
    }
  }

  /** 모든 $defs와 properties를 재귀 탐색하여 대상 필드를 제거한다. */
  private static void stripFieldRecursive(JsonNode node, String fieldName) {
    if (!node.isObject()) return;

    ObjectNode obj = (ObjectNode) node;

    // properties에서 필드 제거
    if (obj.has("properties") && obj.get("properties").has(fieldName)) {
      ((ObjectNode) obj.get("properties")).remove(fieldName);

      // required 배열에서도 제거
      if (obj.has("required") && obj.get("required").isArray()) {
        ArrayNode required = (ArrayNode) obj.get("required");
        ArrayNode filtered = required.arrayNode();
        for (JsonNode item : required) {
          if (!fieldName.equals(item.asText())) {
            filtered.add(item);
          }
        }
        obj.set("required", filtered);
      }
    }

    // 하위 노드 재귀 탐색 ($defs, properties 내부 등)
    obj.properties()
        .forEach(
            entry -> {
              if (entry.getValue().isObject()) {
                stripFieldRecursive(entry.getValue(), fieldName);
              }
            });
  }
}
