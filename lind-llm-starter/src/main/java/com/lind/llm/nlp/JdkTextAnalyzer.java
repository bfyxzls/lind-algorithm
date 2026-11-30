package com.lind.llm.nlp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.lind.algorithm.sanitize.WhitespaceSanitizer;
import com.lind.algorithm.stringmatch.AhoCorasick;

/**
 * 纯 JDK + {@code lind-algorithm-framework}：词典分词、关键词 / 敏感词 AC 扫描。 分类、NER、向量需另行注入
 * {@link ModelNlpBackend}。
 */
public final class JdkTextAnalyzer implements TextAnalyzer {

	private static final Set<NlpTask> JDK_TASKS = EnumSet.of(NlpTask.SEGMENT, NlpTask.KEYWORD, NlpTask.SENSITIVE);

	private final TextSegmenter segmenter;

	private final AhoCorasick keywords;

	private final AhoCorasick sensitiveWords;

	private final WhitespaceSanitizer whitespaceSanitizer;

	private final Optional<ModelNlpBackend> modelBackend;

	private JdkTextAnalyzer(TextSegmenter segmenter, AhoCorasick keywords, AhoCorasick sensitiveWords,
			WhitespaceSanitizer whitespaceSanitizer, Optional<ModelNlpBackend> modelBackend) {
		this.segmenter = Objects.requireNonNull(segmenter, "segmenter");
		this.keywords = Objects.requireNonNull(keywords, "keywords");
		this.sensitiveWords = Objects.requireNonNull(sensitiveWords, "sensitiveWords");
		this.whitespaceSanitizer = whitespaceSanitizer == null ? new WhitespaceSanitizer() : whitespaceSanitizer;
		this.modelBackend = modelBackend == null ? Optional.empty() : modelBackend;
	}

	public static Builder builder() {
		return new Builder();
	}

	@Override
	public boolean supports(NlpTask task) {
		if (JDK_TASKS.contains(task)) {
			return true;
		}
		return modelBackend.isPresent() && EnumSet.of(NlpTask.CLASSIFY, NlpTask.NER, NlpTask.EMBEDDING).contains(task);
	}

	@Override
	public TextAnalysisResult analyze(String text) {
		String normalized = whitespaceSanitizer.sanitize(text == null ? "" : text);
		List<TextToken> tokens = normalized.isEmpty() ? List.of() : segmenter.segment(normalized);
		List<KeywordHit> keywordHits = scan(keywords, normalized, NlpTask.KEYWORD);
		List<KeywordHit> sensitiveHits = scan(sensitiveWords, normalized, NlpTask.SENSITIVE);
		return new TextAnalysisResult(normalized, tokens, keywordHits, sensitiveHits);
	}

	@Override
	public ClassificationResult classify(String text) {
		return requireModel(NlpTask.CLASSIFY).classify(text);
	}

	@Override
	public List<NamedEntity> recognizeEntities(String text) {
		return requireModel(NlpTask.NER).recognizeEntities(text);
	}

	@Override
	public float[] embed(String text) {
		return requireModel(NlpTask.EMBEDDING).embed(text);
	}

	private ModelNlpBackend requireModel(NlpTask task) {
		return modelBackend.orElseThrow(() -> new UnsupportedNlpTaskException(task));
	}

	private static List<KeywordHit> scan(AhoCorasick automaton, String text, NlpTask kind) {
		if (text.isEmpty()) {
			return List.of();
		}
		List<KeywordHit> hits = new ArrayList<>();
		for (AhoCorasick.Match match : automaton.findAll(text)) {
			hits.add(new KeywordHit(match.keyword(), match.start(), match.end(), kind));
		}
		return List.copyOf(hits);
	}

	public static final class Builder {

		private Collection<String> dictionaryWords = List.of();

		private Collection<String> keywordList = List.of();

		private Collection<String> sensitiveList = List.of();

		private TextSegmenter segmenter;

		private ModelNlpBackend modelBackend;

		public Builder dictionaryWords(Collection<String> words) {
			this.dictionaryWords = words;
			return this;
		}

		public Builder keywords(Collection<String> words) {
			this.keywordList = words;
			return this;
		}

		public Builder sensitiveWords(Collection<String> words) {
			this.sensitiveList = words;
			return this;
		}

		public Builder segmenter(TextSegmenter segmenter) {
			this.segmenter = segmenter;
			return this;
		}

		public Builder modelBackend(ModelNlpBackend modelBackend) {
			this.modelBackend = modelBackend;
			return this;
		}

		public JdkTextAnalyzer build() {
			TextSegmenter effectiveSegmenter = segmenter != null ? segmenter
					: new DictionaryTextSegmenter(dictionaryWords);
			return new JdkTextAnalyzer(effectiveSegmenter, buildAutomaton(keywordList), buildAutomaton(sensitiveList),
					new WhitespaceSanitizer(), Optional.ofNullable(modelBackend));
		}

		private static AhoCorasick buildAutomaton(Collection<String> words) {
			AhoCorasick ac = new AhoCorasick();
			if (words != null) {
				for (String word : words) {
					if (word != null && !word.isBlank()) {
						ac.addKeyword(word.trim());
					}
				}
			}
			ac.build();
			return ac;
		}

	}

}