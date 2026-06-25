<template>
  <div class="page-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">我负责的竞赛</h2>
        <p class="page-desc">管理您负责审核的竞赛，查看申报统计并进行审核操作</p>
      </div>
      <el-button :icon="Refresh" circle @click="fetchData" class="refresh-btn" />
    </div>

    <!-- 竞赛列表 -->
    <div v-loading="loading" class="competition-grid">
      <template v-if="competitions.length">
        <div 
          v-for="item in competitions" 
          :key="item.id" 
          class="competition-card hover-lift"
          @click="goToSubmissions(item)"
        >
          <!-- 卡片头部 -->
          <div class="card-top">
            <div class="card-tags">
              <span class="year-tag">{{ item.year }}年度</span>
              <span :class="['status-tag', item.isOpen ? 'open' : 'closed']">
                {{ item.isOpen ? '开放中' : '已关闭' }}
              </span>
            </div>
            <div class="form-type">
              {{ item.formTypeDesc || (item.formType === 1 ? '个人赛' : '团队赛') }}
            </div>
          </div>

          <!-- 竞赛名称 -->
          <h3 class="card-title">{{ item.competitionName }}</h3>

          <!-- 申报时间 -->
          <div v-if="item.applyStartAt" class="card-time">
            <el-icon><Clock /></el-icon>
            <span>{{ formatTime(item.applyStartAt) }} ~ {{ formatTime(item.applyEndAt) }}</span>
          </div>

          <!-- 统计数据 -->
          <div class="stats-grid">
            <div class="stat-item pending">
              <span class="stat-value">{{ item.pendingCount }}</span>
              <span class="stat-label">待审核</span>
            </div>
            <div class="stat-item approved">
              <span class="stat-value">{{ item.approvedCount }}</span>
              <span class="stat-label">已通过</span>
            </div>
            <div class="stat-item rejected">
              <span class="stat-value">{{ item.rejectedCount }}</span>
              <span class="stat-label">已驳回</span>
            </div>
            <div class="stat-item total">
              <span class="stat-value">{{ item.totalCount }}</span>
              <span class="stat-label">总计</span>
            </div>
          </div>

          <!-- 进度条 -->
          <div class="progress-section">
            <div class="progress-bar">
              <div 
                class="progress-approved" 
                :style="{ width: getApprovedPercent(item) + '%' }"
              ></div>
              <div 
                class="progress-rejected" 
                :style="{ width: getRejectedPercent(item) + '%' }"
              ></div>
            </div>
            <span class="progress-text">
              已审核 {{ item.approvedCount + item.rejectedCount }} / {{ item.totalCount }}
            </span>
          </div>

          <!-- 操作按钮 -->
          <div class="card-action">
            <el-button type="primary" @click.stop="goToSubmissions(item)">
              进入审核
              <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <div class="empty-icon">
          <el-icon :size="64"><Document /></el-icon>
        </div>
        <h3>暂无负责的竞赛</h3>
        <p>您当前没有被分配审核任务，请联系管理员</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh, ArrowRight, Clock, Document } from '@element-plus/icons-vue'
import { getMyCompetitionYears, type ReviewerCompetitionYear } from '@/api/reviewer'

const router = useRouter()
const loading = ref(false)
const competitions = ref<ReviewerCompetitionYear[]>([])

function formatTime(time?: string) {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 16)
}

function getApprovedPercent(item: ReviewerCompetitionYear): number {
  if (item.totalCount === 0) return 0
  return (item.approvedCount / item.totalCount) * 100
}

function getRejectedPercent(item: ReviewerCompetitionYear): number {
  if (item.totalCount === 0) return 0
  return (item.rejectedCount / item.totalCount) * 100
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyCompetitionYears()
    competitions.value = res.data.data || []
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

function goToSubmissions(item: ReviewerCompetitionYear) {
  router.push({
    path: '/reviewer/submissions',
    query: {
      competitionYearId: item.id,
      competitionName: item.competitionName,
      year: item.year
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding: 18px 20px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  color: #0f172a;
}

.page-title {
  font-size: 22px;
  font-weight: 650;
  margin: 0 0 8px;
}

.page-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.refresh-btn {
  background: #f8fafc !important;
  border: 1px solid #e2e8f0 !important;
  color: #334155 !important;
}

.refresh-btn:hover {
  background: #eef2ff !important;
  color: #4f46e5 !important;
}

/* 竞赛网格 */
.competition-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
  min-height: 200px;
}

/* 竞赛卡片 */
.competition-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.competition-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-tags {
  display: flex;
  gap: 8px;
}

.year-tag {
  padding: 4px 10px;
  background: #eef2ff;
  color: #4f46e5;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.open {
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
}

.status-tag.closed {
  background: rgba(107, 114, 128, 0.1);
  color: #6b7280;
}

.form-type {
  font-size: 12px;
  color: #64748b;
  padding: 4px 10px;
  background: #f3f4f6;
  border-radius: 20px;
}

.card-title {
  font-size: 17px;
  font-weight: 600;
  color: #0f172a;
  margin: 0 0 12px;
  line-height: 1.4;
}

.card-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #64748b;
  margin-bottom: 16px;
}

/* 统计网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;
  padding: 12px 8px;
  background: #f8fafc;
  border-radius: 10px;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 11px;
  color: #64748b;
}

.stat-item.pending .stat-value {
  color: #f59e0b;
}

.stat-item.approved .stat-value {
  color: #10b981;
}

.stat-item.rejected .stat-value {
  color: #ef4444;
}

.stat-item.total .stat-value {
  color: #4f46e5;
}

/* 进度条 */
.progress-section {
  margin-bottom: 16px;
}

.progress-bar {
  height: 6px;
  background: #e5e7eb;
  border-radius: 3px;
  overflow: hidden;
  display: flex;
  margin-bottom: 6px;
}

.progress-approved {
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
  transition: width 0.3s ease;
}

.progress-rejected {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 100%);
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 11px;
  color: #64748b;
}

/* 操作按钮 */
.card-action {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}

.card-action .el-button {
  width: 100%;
}

/* 空状态 */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 16px;
}

.empty-icon {
  width: 100px;
  height: 100px;
  background: #eef2ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: #4f46e5;
}

.empty-state h3 {
  font-size: 18px;
  color: #0f172a;
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}
</style>
