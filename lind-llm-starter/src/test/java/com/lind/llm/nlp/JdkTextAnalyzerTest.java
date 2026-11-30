package com.lind.llm.nlp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class JdkTextAnalyzerTest {

	private static final List<String> DICT = List.of("自然语言", "处理", "Java", "业务", "开发");

	@Test
	void analyzeSegmentsKeywordsAndSensitive() {
		JdkTextAnalyzer analyzer = JdkTextAnalyzer.builder().dictionaryWords(DICT).keywords(List.of("自然语言", "Java"))
				.sensitiveWords(List.of("违禁词")).build();

		TextAnalysisResult result = analyzer.analyze("  用 Java 做自然语言处理，业务开发。  ");

		assertThat(result.tokens()).extracting(TextToken::term).containsExactly("用", "Java", "做", "自然语言", "处理", "业务",
				"开发");
		assertThat(result.keywordHits()).extracting(KeywordHit::keyword).contains("Java", "自然语言");
		assertThat(result.sensitiveHits()).isEmpty();
		assertThat(result.hasSensitive()).isFalse();
	}

	@Test
	void sensitiveHitDetected() {
		JdkTextAnalyzer analyzer = JdkTextAnalyzer.builder().dictionaryWords(DICT).sensitiveWords(List.of("违禁"))
				.build();

		TextAnalysisResult result = analyzer.analyze("包含违禁内容");
		assertThat(result.sensitiveHits()).hasSize(1);
		assertThat(result.sensitiveHits().get(0).kind()).isEqualTo(NlpTask.SENSITIVE);
	}

	@Test
	void modelTasksNeedBackend() {
		JdkTextAnalyzer analyzer = JdkTextAnalyzer.builder().dictionaryWords(DICT).build();

		assertThat(analyzer.supports(NlpTask.SEGMENT)).isTrue();
		assertThat(analyzer.supports(NlpTask.CLASSIFY)).isFalse();

		assertThatThrownBy(() -> analyzer.classify("test")).isInstanceOf(UnsupportedNlpTaskException.class)
				.extracting(ex -> ((UnsupportedNlpTaskException) ex).task()).isEqualTo(NlpTask.CLASSIFY);
	}

	@Test
	void modelBackendEnablesClassify() {
		ModelNlpBackend stub = new ModelNlpBackend() {
			@Override
			public ClassificationResult classify(String text) {
				return new ClassificationResult("positive", 0.9);
			}

			@Override
			public List<NamedEntity> recognizeEntities(String text) {
				return List.of();
			}

			@Override
			public float[] embed(String text) {
				return new float[] { 0.1f, 0.2f };
			}
		};

		JdkTextAnalyzer analyzer = JdkTextAnalyzer.builder().dictionaryWords(DICT).modelBackend(stub).build();

		assertThat(analyzer.supports(NlpTask.NER)).isTrue();
		assertThat(analyzer.classify("好").label()).isEqualTo("positive");
		assertThat(analyzer.embed("x")).hasSize(2);
	}

}