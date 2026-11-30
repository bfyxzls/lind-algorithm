# `com.lind.llm.nlp`

Java 侧 NLP **统一门面**（对标 PaddleNLP Taskflow 的调用形态，能力分阶段补齐）。

## 与 PaddleNLP 的对应关系

| PaddleNLP 常用能力 | 本包 P0（当前） | 后续扩展 |
|---|---|---|
| 分词 | `DictionaryTextSegmenter` + `Trie` | HanLP 适配 |
| 关键词 / 规则命中 | `AhoCorasick` | 同左 |
| 敏感词 | `JdkTextAnalyzer` + 敏感词典 | 同左 |
| 文本分类 / 情感 | `ModelNlpBackend#classify` | Paddle HTTP / DJL |
| NER | `ModelNlpBackend#recognizeEntities` | HanLP / Paddle |
| 向量 | `ModelNlpBackend#embed` | HanLP / ONNX |

**训练与微调**仍建议在 Python（PaddleNLP）完成；Java 负责编排、规则链路与稳定推理契约。

## 快速使用

```java
TextAnalyzer analyzer = JdkTextAnalyzer.builder()
    .dictionaryWords(List.of("自然语言", "处理", "订单"))
    .keywords(List.of("退款", "投诉"))
    .sensitiveWords(List.of("违禁词"))
    .build();

TextAnalysisResult r = analyzer.analyze(userInput);
if (r.hasSensitive()) {
    // 拒收或脱敏
}
```

接入模型后端时实现 `ModelNlpBackend` 并 `builder().modelBackend(...)`，即可在同一 `TextAnalyzer` 上调用 `classify` / `recognizeEntities` / `embed`。

## 依赖

- 分词与 AC 实现在 **`lind-algorithm-framework`**（`Trie`、`AhoCorasick`、`WhitespaceSanitizer`）。
- 本包不引入 HanLP / DJL，保持默认可离线、可单测。

## 路线图

- **P0** ✅：`JdkTextAnalyzer`、类型与门面
- **P1**：`HanLpTextSegmenter`（optional 模块）
- **P2**：`PaddleNlpHttpBackend`（FastAPI 契约）
- **P3**：DJL 推理示例