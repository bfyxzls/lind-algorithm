package com.lind.llm.nlp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.lind.algorithm.tree.Trie;

/**
 * 基于 {@link Trie} 词典的正向最大匹配分词（{@link Trie#segmentChinese}），并为每个词附带原文偏移。
 */
public final class DictionaryTextSegmenter implements TextSegmenter {

	private final Trie dictionary;

	public DictionaryTextSegmenter(Collection<String> words) {
		Objects.requireNonNull(words, "words");
		this.dictionary = new Trie();
		for (String word : words) {
			if (word != null && !word.isBlank()) {
				dictionary.insert(word.trim());
			}
		}
	}

	@Override
	public List<TextToken> segment(String text) {
		if (text == null || text.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> terms = dictionary.segmentChinese(text);
		if (terms.isEmpty()) {
			return Collections.emptyList();
		}
		List<TextToken> tokens = new ArrayList<>(terms.size());
		int cursor = 0;
		int len = text.length();
		for (String term : terms) {
			while (cursor < len && isSkippable(text.charAt(cursor))) {
				cursor++;
			}
			int end = cursor + term.length();
			if (end > len || !text.regionMatches(cursor, term, 0, term.length())) {
				throw new IllegalStateException("segment offset mismatch at cursor=" + cursor);
			}
			tokens.add(new TextToken(term, cursor, end));
			cursor = end;
		}
		return Collections.unmodifiableList(tokens);
	}

	private static boolean isSkippable(char ch) {
		return Character.isWhitespace(ch) || ",.?!:;\"'，。？！：；、（）()【】[]《》<>—…·".indexOf(ch) >= 0;
	}

}