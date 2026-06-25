# AI竞赛知识助手路线图

## 项目定位

本项目不是单独做一个孤立 Demo，而是在现有“创新创业学院学科竞赛管理系统”上增加 AI 能力：

```text
竞赛管理系统
  -> 已有能力：竞赛目录、年度竞赛、获奖申报、审核、统计
  -> 新增能力：竞赛规则文档知识库 + AI 问答助手
```

简历上可以写成：

```text
基于 RAG 技术为高校竞赛管理系统增加智能问答模块，支持竞赛规则检索、
政策咨询、获奖标准查询和创新学分问答，降低学生与管理员查询规则的成本。
```

## 7天推进计划

| 天数 | 目标 | 项目产物 | 验收标准 |
| --- | --- | --- | --- |
| 第1天 | 理解 RAG 流程 | `docs/ai-competition-assistant/01-rag-basics.md` | 能讲清“切片、Embedding、检索、生成” |
| 第2天 | 安装 Ollama 和模型 | 本地可运行 `qwen3:8b` | `ollama run qwen3:8b` 能正常对话 |
| 第3天 | 学 LangChain4j 核心接口 | 后端依赖和技术笔记 | 知道 `ChatLanguageModel`、`EmbeddingModel`、`RetrievalAugmentor` 各负责什么 |
| 第4天 | 最小 txt RAG Demo | 后端可读 `txt` 并回答 | 能回答“挑战杯属于什么级别竞赛？” |
| 第5天 | 支持文档上传建库 | 支持 `pdf/docx/txt` 上传 | 上传文档后可基于内容问答 |
| 第6天 | 加 Vue 聊天页面 | `AI助手` 页面 | 页面能提问并显示回答来源 |
| 第7天 | 优化和简历包装 | 项目说明、接口说明、简历文案 | 能完整演示并讲出技术亮点 |

## RAG系统架构

```mermaid
flowchart LR
    A["规则文档: pdf/docx/txt"] --> B["文档解析"]
    B --> C["文本切片"]
    C --> D["Embedding 向量化"]
    D --> E["向量库/知识库"]
    F["用户问题"] --> G["问题向量化"]
    G --> H["相似度检索"]
    E --> H
    H --> I["相关规则片段"]
    I --> J["Prompt 组装"]
    F --> J
    J --> K["Ollama + Qwen3"]
    K --> L["带依据的回答"]
```

## 推荐后端模块划分

后续可以在 `src/main/java/com/assf/competition` 下新增 `ai` 包：

```text
ai
├── controller
│   ├── AiChatController.java
│   └── AiKnowledgeController.java
├── domain
│   ├── dto
│   └── vo
├── service
│   ├── AiChatService.java
│   ├── KnowledgeDocumentService.java
│   └── KnowledgeIngestionService.java
└── rag
    ├── DocumentParser.java
    ├── TextChunker.java
    ├── EmbeddingStoreService.java
    └── PromptBuilder.java
```

第一版先追求“跑通”，不用一次性做复杂 Agent。等 RAG 问答稳定后，再考虑把“查询竞赛数据库、查询获奖记录、解释政策文档”组合成 Agent 工具调用。

## 推荐接口草案

```text
POST   /api/ai/knowledge/upload       上传规则文档并构建知识库
GET    /api/ai/knowledge/documents    查看已入库文档
DELETE /api/ai/knowledge/documents/{id}
POST   /api/ai/chat                   用户提问
```

`POST /api/ai/chat` 请求示例：

```json
{
  "question": "挑战杯省赛一等奖加多少创新学分？"
}
```

响应示例：

```json
{
  "answer": "根据《2025创新创业学院竞赛管理办法》，挑战杯省赛一等奖可获得3个创新学分。",
  "sources": [
    {
      "documentName": "2025创新创业学院竞赛管理办法.pdf",
      "content": "挑战杯省赛一等奖可获得3个创新学分..."
    }
  ]
}
```

## 简历表达方向

项目名称：

```text
AI竞赛知识助手
```

技术栈：

```text
Spring Boot、LangChain4j、Ollama、Qwen3、Redis、MySQL、Vue3、Element Plus
```

技术亮点：

```text
- 基于 LangChain4j 实现文档解析、文本切片、向量检索和大模型生成的 RAG 问答流程
- 使用本地 Ollama + Qwen3 部署大模型，降低外部 API 成本并保护校内政策文档数据
- 结合 Redis 缓存热点问题，减少重复问答的模型调用开销
- 通过 Prompt 约束模型必须基于检索片段回答，降低幻觉并返回可追溯来源
```
