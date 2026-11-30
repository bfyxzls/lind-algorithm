package com.lind.llm.nlp;

import java.util.List;

/**
 * 分词器抽象；进程内实现可基于词典（{@link DictionaryTextSegmenter}）或后续 HanLP 适配。
 */
@FunctionalInterface
public interface TextSegmenter {

	List<TextToken> segment(String text);

}