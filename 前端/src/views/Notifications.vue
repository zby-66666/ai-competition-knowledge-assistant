<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的消息</span>
          <div>
            <el-button type="primary" link @click="handleReadAll" :disabled="unreadCount === 0">
              全部已读
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选 -->
      <el-radio-group v-model="readFilter" @change="handleFilterChange" style="margin-bottom: 16px">
        <el-radio-button :value="undefined">全部</el-radio-button>
        <el-radio-button :value="0">未读 ({{ unreadCount }})</el-radio-button>
        <el-radio-button :value="1">已读</el-radio-button>
      </el-radio-group>
      
      <!-- 列表 -->
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="title" label="标题" width="150" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="readFlag" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.readFlag === 0 ? 'danger' : 'info'" size="small">
              {{ row.readFlag === 0 ? '未读' : '已读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button 
              v-if="row.readFlag === 0" 
              type="primary" 
              link 
              @click="handleRead(row)"
            >
              标记已读
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotifications, getUnreadCount, markAsRead, markAllAsRead, type Notification } from '@/api/notification'

const loading = ref(false)
const tableData = ref<Notification[]>([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const readFilter = ref<number | undefined>(undefined)
const unreadCount = ref(0)
const UNREAD_COUNT_UPDATED_EVENT = 'notification:unread-count-updated'

async function fetchData() {
  loading.value = true
  try {
    const res = await getNotifications({
      page: pagination.page,
      size: pagination.size,
      readFlag: readFilter.value
    })
    tableData.value = res.data.data.records
    pagination.total = res.data.data.total
  } finally {
    loading.value = false
  }
}

async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data.data
    window.dispatchEvent(new CustomEvent(UNREAD_COUNT_UPDATED_EVENT, { detail: unreadCount.value }))
  } catch (e) {}
}

function handleFilterChange() {
  pagination.page = 1
  fetchData()
}

async function handleRead(row: Notification) {
  try {
    await markAsRead(row.id)
    row.readFlag = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
    window.dispatchEvent(new CustomEvent(UNREAD_COUNT_UPDATED_EVENT, { detail: unreadCount.value }))
  } catch (e) {}
}

async function handleReadAll() {
  try {
    await markAllAsRead()
    ElMessage.success('已全部标记为已读')
    unreadCount.value = 0
    window.dispatchEvent(new CustomEvent(UNREAD_COUNT_UPDATED_EVENT, { detail: 0 }))
    fetchData()
  } catch (e) {}
}

onMounted(() => {
  fetchData()
  fetchUnreadCount()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
