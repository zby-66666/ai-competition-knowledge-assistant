# 第3天：LangChain4j核心概念

## 今日目标

今天不要全看 LangChain4j 官网，只抓住本项目需要的最小闭环：

```text
ChatModel
EmbeddingModel
EmbeddingStore
EmbeddingStoreIngestor
ContentRetriever
RetrievalAugmentor
@Tool
```

能讲清这些对象各自负责什么，第3天就过关。

## 版本注意

很多教程会提到：

```text
ChatLanguageModel
```

但 LangChain4j 当前官方文档中更常见的是：

```text
ChatModel
```

在本项目里可以这样理解：

```text
旧教程里的 ChatLanguageModel ≈ 当前文档里的 ChatModel
```

它们在项目中的角色都是“调用大语言模型生成回复”。

## 1. ChatModel：负责生成答案

本项目用 Ollama 本地运行 Qwen3：

```text
Ollama + qwen3:8b
```

LangChain4j 里对应：

```java
ChatModel chatModel = OllamaChatModel.builder()
        .baseUrl("http://localhost:11434")
        .modelName("qwen3:8b")
        .temperature(0.2)
        .build();
```

它负责：

```text
输入：用户问题 + 检索到的规则片段
输出：自然语言答案
```

在“AI竞赛知识助手”里，ChatModel 不应该直接凭空回答，而是要根据检索内容回答。

## 2. EmbeddingModel：负责把文本变成向量

EmbeddingModel 的作用：

```text
把一句话、一段规则、一条问题转成向量
```

向量可以用来计算语义相似度。

例如：

```text
“挑战杯省赛一等奖创新学分”
```

和：

```text
“挑战杯省级一等奖可获得3个创新学分”
```

虽然文字不完全相同，但语义很接近，向量距离也应该更近。

### 推荐模型

中文竞赛规则问答优先用：

```powershell
ollama pull bge-m3
```

原因：

```text
bge-m3 是 embedding 模型，支持多语言，适合中文政策文档检索。
```

轻量备选：

```powershell
ollama pull nomic-embed-text
```

`nomic-embed-text` 更小，但中文场景优先推荐 `bge-m3`。

## 3. EmbeddingStore：负责保存向量

EmbeddingStore 可以理解为“向量数据库接口”。

第一版 Demo 可以先用内存向量库：

```text
InMemoryEmbeddingStore
```

优点：

```text
不用额外安装数据库，适合第4天最小Demo。
```

缺点：

```text
服务重启后知识库会丢失，不适合最终项目。
```

后续正式一点可以考虑：

```text
MySQL保存文档元数据
本地文件/向量库保存向量
Redis缓存热点问答
```

## 4. EmbeddingStoreIngestor：负责把文档入库

它可以理解为“知识库构建流水线”。

做的事情：

```text
Document
  -> 切片成 TextSegment
  -> 调用 EmbeddingModel 生成向量
  -> 存入 EmbeddingStore
```

伪代码：

```java
EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
        .embeddingModel(embeddingModel)
        .embeddingStore(embeddingStore)
        .documentSplitter(documentSplitter)
        .build();

ingestor.ingest(document);
```

在本项目中的含义：

```text
上传“竞赛规则.txt”
  -> 文档切片
  -> 每个片段生成向量
  -> 保存到知识库
```

## 5. ContentRetriever：负责检索相关片段

当用户提问时，ContentRetriever 会：

```text
1. 把问题转成向量
2. 去 EmbeddingStore 里找最相似的片段
3. 返回 topK 个规则片段
```

例如用户问：

```text
挑战杯省赛一等奖加多少创新学分？
```

检索器应该找回：

```text
挑战杯省赛一等奖可获得3个创新学分。
```

## 6. RetrievalAugmentor：负责把检索接入AI回答

RetrievalAugmentor 是 RAG 里的“增强器”。

它做的事情：

```text
用户问题
  -> 检索相关内容
  -> 把检索内容注入 Prompt
  -> 交给 ChatModel 生成答案
```

在简历里可以写：

```text
基于 RetrievalAugmentor 将向量检索结果注入大模型上下文，实现带来源依据的竞赛政策问答。
```

## 7. @Tool：后续Agent能力

RAG 解决的是：

```text
从文档里找答案
```

Agent 进一步解决的是：

```text
让模型在需要时调用系统能力
```

例如后续可以提供这些工具：

```java
@Tool("根据竞赛名称查询竞赛级别")
String queryCompetitionLevel(String competitionName) {
    // 调用已有 CompetitionService 查数据库
}

@Tool("查询学生某类奖项可获得的创新学分")
String queryInnovationCredits(String competitionName, String awardLevel) {
    // 调用数据库或规则服务
}
```

这样用户问：

```text
挑战杯属于什么级别？我获省一能加多少学分？
```

AI 可以：

```text
1. 从数据库查“挑战杯”的竞赛级别
2. 从规则知识库检索“省一创新学分”
3. 汇总成最终回答
```

第一版先做 RAG，Agent 放到增强阶段。

## 本项目依赖策略

当前项目是：

```text
Spring Boot 3.2.1
Java 17
```

LangChain4j 官方 Spring Boot Starter 文档目前更偏向 Spring Boot 3.5+。为了降低兼容风险，第一版先不用 Starter，而是使用低层 API：

```text
OllamaChatModel
OllamaEmbeddingModel
InMemoryEmbeddingStore
EmbeddingStoreIngestor
EmbeddingStoreContentRetriever
```

好处：

```text
1. 不依赖 Spring Boot 自动配置
2. 和当前毕设项目兼容风险更低
3. 更适合学习底层 RAG 流程
```

第4天最小 Demo 再正式改 `pom.xml` 和后端代码。

## 第3天自测

你能回答下面问题，就算第3天过关：

```text
1. ChatModel 在 RAG 中负责什么？
2. EmbeddingModel 为什么不能省？
3. EmbeddingStore 和 MySQL 的区别是什么？
4. 文档上传后，EmbeddingStoreIngestor 做了哪几步？
5. 用户提问时，ContentRetriever 做了什么？
6. RetrievalAugmentor 为什么能降低大模型幻觉？
7. RAG 和 Agent 的区别是什么？
```

## 第4天预备任务

进入第4天之前，建议你确认：

```powershell
ollama list
```

至少看到：

```text
qwen3:8b
```

并额外拉取 embedding 模型：

```powershell
ollama pull bge-m3
```

第4天我们会做：

```text
读取一个 txt 文件
  -> 构建内存知识库
  -> 调用 qwen3:8b 回答问题
```

测试问题：

```text
挑战杯属于什么级别竞赛？
```

## 参考资料

```text
LangChain4j Ollama:
https://docs.langchain4j.dev/integrations/language-models/ollama/

LangChain4j Ollama Embedding:
https://docs.langchain4j.dev/integrations/embedding-models/ollama/

LangChain4j RAG:
https://docs.langchain4j.dev/tutorials/rag/

LangChain4j Tools:
https://docs.langchain4j.dev/tutorials/tools/

Ollama bge-m3:
https://ollama.com/library/bge-m3
```

