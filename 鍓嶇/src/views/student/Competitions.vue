<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">可申报竞赛</h2>
        <p class="page-desc">浏览当前开放申报的竞赛，选择参与并提交获奖申报</p>
      </div>
      <div class="header-filter">
        <el-button class="external-apply-btn" @click="handleExternalApply" style="margin-right: 12px">
          系统外获奖申报
        </el-button>
        <el-input-number
          v-model="filterYear"
          :min="2000"
          :max="2100"
          placeholder="筛选年度"
          controls-position="right"
          @change="fetchData"
          style="width: 140px"
        />
      </div>
    </div>

    <!-- 竞赛列表 -->
    <div v-loading="loading" class="competition-grid">
      <template v-if="competitions.length">
        <div 
          v-for="item in competitions" 
          :key="item.id" 
          class="competition-card hover-lift"
          @click="handleDetail(item)"
        >
          <!-- 卡片头部 -->
          <div class="card-header">
            <div class="card-tags">
              <span class="year-tag">{{ item.year }}年度</span>
              <span :class="['status-tag', item.isOpen ? 'open' : 'closed']">
                {{ item.isOpen ? '开放申报' : '未开放' }}
              </span>
            </div>
            <div class="form-type">
              <el-icon><User v-if="item.formType === 1" /><UserFilled v-else /></el-icon>
              <span>{{ item.formType === 1 ? '个人赛' : '团队赛' }}</span>
            </div>
          </div>

          <!-- 竞赛名称 -->
          <h3 class="card-title">{{ item.competitionName }}</h3>

          <!-- 竞赛信息 -->
          <div class="card-info">
            <div v-if="item.applyEndAt" class="info-item">
              <el-icon><Clock /></el-icon>
              <span>截止：{{ formatDate(item.applyEndAt) }}</span>
            </div>
            <div v-if="item.competitionDescription" class="info-item desc">
              <span>{{ item.competitionDescription }}</span>
            </div>
          </div>

          <!-- 卡片底部 -->
          <div class="card-footer">
            <el-button type="primary" link @click.stop="handleDetail(item)">
              查看详情
              <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
            <el-button
              type="primary"
              :disabled="!canApply(item)"
              @click.stop="handleApply(item)"
            >
              {{ canApply(item) ? '立即申报' : '已截止' }}
            </el-button>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <div class="empty-icon">
          <el-icon :size="64"><Document /></el-icon>
        </div>
        <h3>暂无可申报的竞赛</h3>
        <p>当前没有开放申报的竞赛，请稍后再来查看</p>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="竞赛详情" size="520px">
      <template v-if="currentItem">
        <!-- 竞赛头部 -->
        <div class="drawer-header">
          <div class="drawer-tags">
            <el-tag type="primary">{{ currentItem.year }}年度</el-tag>
            <el-tag :type="currentItem.isOpen ? 'success' : 'info'">
              {{ currentItem.isOpen ? '开放中' : '未开放' }}
            </el-tag>
            <el-tag :type="currentItem.formType === 1 ? 'success' : 'warning'">
              {{ currentItem.formType === 1 ? '个人赛' : '团队赛' }}
            </el-tag>
          </div>
          <h2 class="drawer-title">{{ currentItem.competitionName }}</h2>
        </div>

        <!-- 详情信息 -->
        <el-descriptions :column="1" border class="drawer-desc">
          <el-descriptions-item label="申报开始时间">
            {{ currentItem.applyStartAt ? formatDateTime(currentItem.applyStartAt) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="申报截止时间">
            {{ currentItem.applyEndAt ? formatDateTime(currentItem.applyEndAt) : '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 竞赛简介 -->
        <div v-if="currentItem.competitionDescription" class="drawer-section">
          <h4 class="section-title">
            <el-icon><InfoFilled /></el-icon>
            <span>竞赛简介</span>
          </h4>
          <div class="section-content">{{ currentItem.competitionDescription }}</div>
        </div>

        <!-- 备注说明 -->
        <div v-if="currentItem.remark" class="drawer-section">
          <h4 class="section-title">
            <el-icon><Document /></el-icon>
            <span>备注说明</span>
          </h4>
          <div class="section-content">{{ currentItem.remark }}</div>
        </div>

        <!-- 申报按钮 -->
        <div v-if="canApply(currentItem)" class="drawer-footer">
          <el-button type="primary" size="large" @click="handleApply(currentItem)">
            <el-icon><Edit /></el-icon>
            <span>立即申报</span>
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Clock, User, UserFilled, ArrowRight, Document, InfoFilled, Edit } from '@element-plus/icons-vue'
import { getOpenCompetitionYears } from '@/api/student'
import type { CompetitionYear } from '@/types'

interface CompetitionYearWithDesc extends CompetitionYear {
  competitionDescription?: string
}

const router = useRouter()
const loading = ref(false)
const competitions = ref<CompetitionYearWithDesc[]>([])
const filterYear = ref<number | undefined>()

const drawerVisible = ref(false)
const currentItem = ref<CompetitionYearWithDesc | null>(null)

async function fetchData() {
  loading.value = true
  try {
    const res = await getOpenCompetitionYears(filterYear.value)
    competitions.value = res.data.data
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

function formatDateTime(dateStr: string) {
  return new Date(dateStr).toLocaleString('zh-CN')
}

function canApply(item: CompetitionYear): boolean {
  if (!item.isOpen) return false
  const now = new Date()
  if (item.applyStartAt && new Date(item.applyStartAt) > now) return false
  if (item.applyEndAt && new Date(item.applyEndAt) < now) return false
  return true
}

function handleDetail(item: CompetitionYearWithDesc) {
  currentItem.value = item
  drawerVisible.value = true
}

function handleApply(item: CompetitionYear) {
  drawerVisible.value = false
  router.push({ path: '/student/submissions/new', query: { competitionYearId: item.id } })
}

function handleExternalApply() {
  router.push({ path: '/student/submissions/new', query: { sourceType: 'EXTERNAL' } })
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

.header-filter :deep(.el-input__wrapper) {
  background: #fff;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  border: none;
}

.header-filter :deep(.el-input__inner) {
  color: #0f172a;
}

.header-filter :deep(.el-input__inner::placeholder) {
  color: #94a3b8;
}

.external-apply-btn {
  border: none;
  color: #ffffff;
  font-weight: 700;
  letter-spacing: 0.2px;
  background: linear-gradient(135deg, #0ea35f 0%, #0b8f53 100%);
  box-shadow: 0 6px 14px rgba(14, 163, 95, 0.24);
}

.external-apply-btn:hover {
  background: linear-gradient(135deg, #13b56a 0%, #0ea35f 100%);
  color: #ffffff;
}

.external-apply-btn:focus-visible {
  outline: 2px solid rgba(14, 163, 95, 0.35);
  outline-offset: 2px;
}

/* 竞赛网格 */
.competition-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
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
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #64748b;
}

.card-title {
  font-size: 17px;
  font-weight: 600;
  color: #0f172a;
  margin: 0 0 12px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-info {
  flex: 1;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 6px;
}

.info-item.desc {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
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

/* 抽屉样式 */
.drawer-header {
  margin-bottom: 24px;
}

.drawer-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.drawer-title {
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
  line-height: 1.4;
}

.drawer-desc {
  margin-bottom: 24px;
}

.drawer-section {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #334155;
  margin: 0 0 12px;
}

.section-content {
  background: #f8fafc;
  padding: 16px;
  border-radius: 10px;
  color: #334155;
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.drawer-footer {
  margin-top: 32px;
  text-align: center;
}

.drawer-footer .el-button {
  min-width: 160px;
  height: 48px;
  font-size: 15px;
}
</style>
