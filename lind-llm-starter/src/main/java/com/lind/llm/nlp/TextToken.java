package com.lind.llm.nlp;

/**
 * 分词结果的一个词元及在原文中的区间 {@code [start, end)}。
 */
public record TextToken(String term, int start, int end) {

	public TextToken {
		if (term == null || term.isEmpty()) {
			throw new IllegalArgumentException("term must not be blank");
		}
		if (start < 0 || end <= start) {
			throw new IllegalArgumentException("invalid span");
		}
	}

}