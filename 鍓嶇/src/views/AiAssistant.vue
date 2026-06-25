<template>
  <div class="ai-page">
    <section class="ai-shell">
      <header class="ai-header">
        <div>
          <h1>AI竞赛知识助手</h1>
          <div class="status-row">
            <el-tag :type="status?.ready ? 'success' : 'info'" effect="light">
              {{ status?.ready ? '知识库已加载' : '知识库未加载' }}
            </el-tag>
            <span v-if="status">文档 {{ status.documentCount }}</span>
            <span v-if="status">片段 {{ status.segmentCount }}</span>
            <span v-if="status">{{ status.chatModel }}</span>
            <span v-if="status">{{ status.embeddingModel }}</span>
          </div>
        </div>
        <div class="header-actions">
          <el-upload
            :show-file-list="false"
            :http-request="uploadKnowledge"
            accept=".txt,.pdf,.docx"
          >
            <el-button type="primary" :icon="UploadIcon" :loading="uploading">上传文档</el-button>
          </el-upload>
          <el-tooltip content="重新加载知识库" placement="bottom">
            <el-button :loading="reloading" :icon="Refresh" circle @click="reloadKnowledge" />
          </el-tooltip>
        </div>
      </header>

      <div class="document-row">
        <el-tag
          v-for="doc in documents"
          :key="doc.fileName"
          :closable="doc.sourceType === 'UPLOADED'"
          :type="doc.sourceType === 'BUILT_IN' ? 'info' : 'primary'"
          effect="light"
          @close="removeDocument(doc.fileName)"
        >
          {{ doc.fileName }}
        </el-tag>
      </div>

      <main ref="messageContainerRef" class="message-list">
        <div
          v-for="message in messages"
          :key="message.id"
          class="message-row"
          :class="message.role"
        >
          <div class="message-bubble">
            <div class="message-text">{{ message.content }}</div>
            <div v-if="message.sources?.length" class="source-list">
              <div
                v-for="(source, index) in message.sources"
                :key="`${message.id}-${index}`"
                class="source-item"
              >
                <div class="source-title">来源 {{ index + 1 }}</div>
                <div class="source-text">{{ source.content }}</div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="messages.length === 0" class="empty-state">
          <el-icon :size="42"><ChatDotRound /></el-icon>
          <span>输入竞赛规则问题</span>
        </div>
      </main>

      <div class="quick-row">
        <el-button
          v-for="item in quickQuestions"
          :key="item"
          size="small"
          @click="askQuickQuestion(item)"
        >
          {{ item }}
        </el-button>
      </div>

      <footer class="composer">
        <el-input
          v-model="question"
          :rows="3"
          resize="none"
          type="textarea"
          maxlength="500"
          show-word-limit
          placeholder="例如：挑战杯省赛一等奖加多少创新学分？"
          @keydown.enter.exact.prevent="sendQuestion"
        />
        <el-tooltip content="发送问题" placement="top">
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="sending"
            circle
            class="send-btn"
            @click="sendQuestion"
          />
        </el-tooltip>
      </footer>
    </section>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox, type UploadRequestOptions } from 'element-plus'
import { ChatDotRound, Promotion, Refresh, Upload as UploadIcon } from '@element-plus/icons-vue'
import {
  chatWithAi,
  deleteAiKnowledgeDocument,
  getAiKnowledgeDocuments,
  getAiKnowledgeStatus,
  reloadAiKnowledgeBase,
  uploadAiKnowledgeDocument,
  type AiKnowledgeDocument,
  type AiKnowledgeStatus,
  type AiSource
} from '@/api/ai'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  sources?: AiSource[]
}

const question = ref('')
const sending = ref(false)
const reloading = ref(false)
const uploading = ref(false)
const status = ref<AiKnowledgeStatus>()
const documents = ref<AiKnowledgeDocument[]>([])
const messages = ref<ChatMessage[]>([])
const messageContainerRef = ref<HTMLElement>()

const quickQuestions = [
  '挑战杯属于什么级别竞赛？',
  '挑战杯省赛一等奖加多少创新学分？',
  '中国国际大学生创新大赛国赛金奖加多少学分？'
]

onMounted(() => {
  refreshKnowledgeInfo()
})

async function refreshKnowledgeInfo() {
  await Promise.all([fetchStatus(), fetchDocuments()])
}

async function fetchStatus() {
  try {
    const res = await getAiKnowledgeStatus()
    status.value = res.data.data
  } catch (error) {}
}

async function fetchDocuments() {
  try {
    const res = await getAiKnowledgeDocuments()
    documents.value = res.data.data
  } catch (error) {}
}

async function uploadKnowledge(options: UploadRequestOptions) {
  const file = options.file
  if (!file) {
    return
  }

  uploading.value = true
  try {
    const res = await uploadAiKnowledgeDocument(file)
    status.value = res.data.data
    await fetchDocuments()
    ElMessage.success('知识文档已上传')
    options.onSuccess?.(res.data)
  } catch (error) {
    options.onError?.(error as any)
  } finally {
    uploading.value = false
  }
}

async function removeDocument(fileName: string) {
  await ElMessageBox.confirm('确认删除该知识文档？', '删除确认', {
    type: 'warning',
    confirmButtonText: '删除',
    cancelButtonText: '取消'
  })
  const res = await deleteAiKnowledgeDocument(fileName)
  status.value = res.data.data
  await fetchDocuments()
  ElMessage.success('知识文档已删除')
}

async function reloadKnowledge() {
  reloading.value = true
  try {
    const res = await reloadAiKnowledgeBase()
    status.value = res.data.data
    await fetchDocuments()
    ElMessage.success('知识库已重新加载')
  } finally {
    reloading.value = false
  }
}

function askQuickQuestion(text: string) {
  question.value = text
  sendQuestion()
}

async function sendQuestion() {
  const text = question.value.trim()
  if (!text || sending.value) {
    return
  }

  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: text
  })
  question.value = ''
  await scrollToBottom()

  sending.value = true
  try {
    const res = await chatWithAi(text)
    const data = res.data.data
    messages.value.push({
      id: Date.now() + 1,
      role: 'assistant',
      content: data.answer,
      sources: data.sources
    })
    await fetchStatus()
  } finally {
    sending.value = false
    await scrollToBottom()
  }
}

async function scrollToBottom() {
  await nextTick()
  const el = messageContainerRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}
</script>

<style scoped>
.ai-page {
  height: calc(100vh - 112px);
  min-height: 560px;
  display: flex;
  flex-direction: column;
}

.ai-shell {
  min-height: 0;
  flex: 1;
  display: grid;
  grid-template-rows: auto auto 1fr auto auto;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
}

.ai-header {
  min-height: 84px;
  padding: 18px 22px;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.ai-header h1 {
  margin: 0 0 8px;
  font-size: 20px;
  line-height: 1.2;
  font-weight: 650;
  color: #0f172a;
}

.status-row,
.header-actions,
.document-row,
.quick-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.status-row {
  color: #64748b;
  font-size: 13px;
}

.document-row {
  min-height: 44px;
  padding: 10px 18px;
  border-bottom: 1px solid #e2e8f0;
  background: #ffffff;
}

.message-list {
  min-height: 0;
  padding: 22px;
  overflow-y: auto;
  background: #f8fafc;
}

.message-row {
  display: flex;
  margin-bottom: 16px;
}

.message-row.user {
  justify-content: flex-end;
}

.message-row.assistant {
  justify-content: flex-start;
}

.message-bubble {
  max-width: min(760px, 86%);
  border-radius: 8px;
  padding: 14px 16px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.06);
}

.message-row.user .message-bubble {
  background: #4f46e5;
  color: #ffffff;
}

.message-row.assistant .message-bubble {
  background: #ffffff;
  color: #0f172a;
  border: 1px solid #e2e8f0;
}

.message-text,
.source-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.message-text {
  line-height: 1.7;
  font-size: 14px;
}

.source-list {
  margin-top: 12px;
  display: grid;
  gap: 8px;
}

.source-item {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 10px 12px;
  color: #334155;
}

.source-title {
  font-size: 12px;
  font-weight: 650;
  color: #4f46e5;
  margin-bottom: 4px;
}

.source-text {
  font-size: 13px;
  line-height: 1.6;
}

.empty-state {
  height: 100%;
  min-height: 260px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 12px;
  color: #94a3b8;
  font-size: 14px;
}

.quick-row {
  padding: 12px 18px;
  border-top: 1px solid #e2e8f0;
  background: #ffffff;
}

.composer {
  padding: 16px 18px 18px;
  border-top: 1px solid #e2e8f0;
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: end;
  gap: 12px;
  background: #ffffff;
}

.send-btn {
  width: 42px;
  height: 42px;
}

@media (max-width: 768px) {
  .ai-page {
    height: calc(100vh - 88px);
    min-height: 520px;
  }

  .ai-header {
    height: auto;
    align-items: flex-start;
  }

  .message-list {
    padding: 16px;
  }

  .message-bubble {
    max-width: 94%;
  }

  .composer {
    grid-template-columns: 1fr;
  }

  .send-btn {
    justify-self: end;
  }
}
</style>