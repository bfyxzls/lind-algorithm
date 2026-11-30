package com.lind.llm.nlp;

/**
 * 文本分类结果。
 */
public record ClassificationResult(String label, double confidence) {

	public ClassificationResult {
		if (label == null || label.isBlank()) {
			throw new IllegalArgumentException("label must not be blank");
		}
	}

}