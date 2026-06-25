# 第4天预案：最小TXT RAG Demo

## 目标

第4天只做最小闭环：

```text
读取一个 txt 文件
  -> 切片
  -> 生成向量
  -> 存入内存向量库
  -> 用户提问
  -> 检索相关片段
  -> Qwen3 生成回答
```

暂时不做：

```text
pdf/docx上传
永久化向量库
复杂聊天页面
多轮记忆
Agent工具调用
```

## 示例知识文件

建议新增：

```text
src/main/resources/knowledge/competition-rules.txt
```

内容先写简单一点：

```text
挑战杯属于A类学科竞赛。
挑战杯省赛一等奖可获得3个创新学分。
挑战杯省赛二等奖可获得2个创新学分。
中国国际大学生创新大赛属于A类学科竞赛。
中国国际大学生创新大赛国赛金奖可获得5个创新学分。
```

## 后端新增结构

建议新增：

```text
src/main/java/com/assf/competition/ai
├── controller
│   └── AiChatController.java
├── domain
│   ├── dto
│   │   └── AiChatRequest.java
│   └── vo
│       ├── AiChatResponse.java
│       └── AiSourceVO.java
└── service
    └── AiChatService.java
```

第4天先不拆太细，保证能跑通。

## 接口设计

```text
POST /api/ai/chat
```

请求：

```json
{
  "question": "挑战杯属于什么级别竞赛？"
}
```

响应：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "answer": "根据竞赛规则，挑战杯属于A类学科竞赛。",
    "sources": [
      {
        "content": "挑战杯属于A类学科竞赛。"
      }
    ]
  }
}
```

## Maven依赖策略

第一版优先用低层 API，不用 LangChain4j Spring Boot Starter：

```xml
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-ollama</artifactId>
    <version>1.11.8</version>
</dependency>
```

原因：

```text
当前项目是 Spring Boot 3.2.1，而官方 Starter 当前更偏向 Spring Boot 3.5+。
直接使用 OllamaChatModel/OllamaEmbeddingModel 兼容风险更低。
```

## Ollama模型

聊天模型：

```text
qwen3:8b
```

Embedding模型：

```text
bge-m3
```

第4天开始前先确认：

```powershell
ollama list
```

如果没有 `bge-m3`，执行：

```powershell
ollama pull bge-m3
```

## Prompt策略

第4天的 Prompt 要强约束：

```text
你是高校竞赛政策问答助手。
请只根据【参考资料】回答用户问题。
如果参考资料中没有答案，请回答“当前知识库中没有找到依据”。
回答时要简洁，并说明依据。
```

这样可以减少幻觉，简历里也能写：

```text
通过 Prompt 约束模型基于检索片段回答，并返回来源，降低幻觉。
```

## 验收标准

第4天完成时，至少能跑通：

```text
问题：挑战杯属于什么级别竞赛？
回答：挑战杯属于A类学科竞赛。
来源：挑战杯属于A类学科竞赛。
```

以及：

```text
问题：挑战杯省赛一等奖加多少创新学分？
回答：挑战杯省赛一等奖可获得3个创新学分。
来源：挑战杯省赛一等奖可获得3个创新学分。
```

