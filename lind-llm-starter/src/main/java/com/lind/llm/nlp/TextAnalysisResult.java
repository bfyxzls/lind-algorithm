package com.lind.llm.nlp;

import java.util.List;

/**
 * 一次 {@link TextAnalyzer#analyze(String)} 的聚合结果。
 */
public record TextAnalysisResult(String normalizedText, List<TextToken> tokens, List<KeywordHit> keywordHits,
		List<KeywordHit> sensitiveHits) {

	public TextAnalysisResult {
		normalizedText = normalizedText == null ? "" : normalizedText;
		tokens = tokens == null ? List.of() : List.copyOf(tokens);
		keywordHits = keywordHits == null ? List.of() : List.copyOf(keywordHits);
		sensitiveHits = sensitiveHits == null ? List.of() : List.copyOf(sensitiveHits);
	}

	public boolean hasSensitive() {
		return !sensitiveHits.isEmpty();
	}

}