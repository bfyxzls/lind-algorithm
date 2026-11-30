package com.lind.llm.nlp;

/**
 * NLP 任务类型；与 PaddleNLP Taskflow / 常用 API 粗粒度对齐。
 */
public enum NlpTask {

	/** 分词 / 子词切分 */
	SEGMENT,
	/** 关键词 / 词典命中（统计或规则） */
	KEYWORD,
	/** 敏感词检测 */
	SENSITIVE,
	/** 文本分类 / 情感（需模型后端） */
	CLASSIFY,
	/** 命名实体识别（需模型后端） */
	NER,
	/** 文本向量（需模型后端） */
	EMBEDDING

}