package com.lind.llm.nlp;

import java.util.List;

/**
 * 依赖预训练模型的 NLP 能力（分类、NER、向量等），由 HanLP / DJL / Paddle HTTP 等实现。
 */
public interface ModelNlpBackend {

	ClassificationResult classify(String text);

	List<NamedEntity> recognizeEntities(String text);

	float[] embed(String text);

}