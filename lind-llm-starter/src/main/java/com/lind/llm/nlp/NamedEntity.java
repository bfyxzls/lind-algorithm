package com.lind.llm.nlp;

/**
 * 命名实体识别结果的一个 span。
 */
public record NamedEntity(String type, String text, int start, int end) {

	public NamedEntity {
		if (type == null || type.isBlank()) {
			throw new IllegalArgumentException("type must not be blank");
		}
		if (text == null || text.isEmpty()) {
			throw new IllegalArgumentException("text must not be blank");
		}
		if (start < 0 || end <= start) {
			throw new IllegalArgumentException("invalid span");
		}
	}

}