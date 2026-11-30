package com.lind.llm.nlp;

import java.util.List;

/**
 * 业务侧统一 NLP 入口，对标 PaddleNLP Taskflow 的「一次调用多种能力」形态（实现可分阶段增强）。
 */
public interface TextAnalyzer {

	boolean supports(NlpTask task);

	TextAnalysisResult analyze(String text);

	ClassificationResult classify(String text);

	List<NamedEntity> recognizeEntities(String text);

	float[] embed(String text);

}