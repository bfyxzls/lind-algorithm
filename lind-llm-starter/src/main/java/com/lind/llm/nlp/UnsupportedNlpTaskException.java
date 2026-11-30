package com.lind.llm.nlp;

/**
 * 当前 {@link TextAnalyzer} 未配置对应任务的后端（例如仅 JDK 时调用分类）。
 */
public final class UnsupportedNlpTaskException extends UnsupportedOperationException {

	private final NlpTask task;

	public UnsupportedNlpTaskException(NlpTask task) {
		super("NLP task not supported by current backend: " + task);
		this.task = task;
	}

	public NlpTask task() {
		return task;
	}

}