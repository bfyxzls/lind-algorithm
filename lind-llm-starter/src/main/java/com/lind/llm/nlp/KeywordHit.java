package com.lind.llm.nlp;

/**
 * 关键词或敏感词在原文中的一次命中。
 */
public record KeywordHit(String keyword, int start, int end, NlpTask kind) {

	public KeywordHit {
		if (keyword == null || keyword.isEmpty()) {
			throw new IllegalArgumentException("keyword must not be blank");
		}
		if (kind != NlpTask.KEYWORD && kind != NlpTask.SENSITIVE) {
			throw new IllegalArgumentException("kind must be KEYWORD or SENSITIVE");
		}
		if (start < 0 || end <= start) {
			throw new IllegalArgumentException("invalid span");
		}
	}

}