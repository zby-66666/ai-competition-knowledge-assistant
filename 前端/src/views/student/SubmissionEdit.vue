<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑申报' : (isExternalMode ? '系统外获奖申报' : '新建申报') }}</span>
          <el-tag v-if="submission?.statusDesc" :type="statusTagType">{{ submission.statusDesc }}</el-tag>
        </div>
      </template>

      <el-form ref="formRef" v-loading="pageLoading" :model="formData" :rules="formRules" label-width="120px" style="max-width: 900px">
        <el-divider content-position="left">竞赛信息</el-divider>
        <template v-if="isExternalMode">
          <el-form-item label="申报类型">
            <el-tag type="warning">系统外奖项申报</el-tag>
          </el-form-item>
          <el-form-item label="竞赛名称" prop="externalCompetitionName">
            <el-input v-model="formData.externalCompetitionName" placeholder="请输入系统外竞赛名称" />
          </el-form-item>
          <el-form-item label="年度" prop="externalCompetitionYear">
            <el-input-number v-model="formData.externalCompetitionYear" :min="2000" :max="2100" style="width: 100%" />
          </el-form-item>
          <el-form-item label="参赛形式" prop="externalFormType">
            <el-radio-group v-model="formData.externalFormType">
              <el-radio :value="1">个人赛</el-radio>
              <el-radio :value="2">团队赛</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="竞赛简介">
            <el-input v-model="formData.externalCompetitionDescription" type="textarea" :rows="3" placeholder="可选，便于管理员审核后纳入系统目录" />
          </el-form-item>
        </template>
        <template v-else>
          <el-form-item label="竞赛名称">
            <el-input :value="competitionYear?.competitionName" disabled />
          </el-form-item>
          <el-form-item label="年度">
            <el-input :value="competitionYear?.year?.toString()" disabled />
          </el-form-item>
          <el-form-item label="参赛形式">
            <el-tag :type="isTeamCompetition ? 'warning' : 'success'">{{ isTeamCompetition ? '团队赛' : '个人赛' }}</el-tag>
          </el-form-item>
        </template>

        <el-divider content-position="left">获奖信息</el-divider>
        <el-form-item label="作品名称" prop="workName">
          <el-input v-model="formData.workName" placeholder="请输入作品/项目名称" />
        </el-form-item>
        <el-form-item label="证书编号" prop="certificateNo">
          <el-input v-model="formData.certificateNo" placeholder="请输入证书编号（用于防重复提交）" :class="{ 'is-error': certificateNoError }" />
          <div v-if="certificateNoError" class="field-error">{{ certificateNoError }}</div>
        </el-form-item>
        <el-form-item label="获奖时间" prop="awardTime">
          <el-date-picker v-model="formData.awardTime" type="date" placeholder="选择获奖时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="获奖类别" prop="awardCategory">
          <el-select v-model="formData.awardCategory" placeholder="请选择获奖类别" style="width: 100%">
            <el-option
              v-for="item in awardCategoryOptions"
              :key="item.itemCode"
              :label="item.itemName"
              :value="item.itemName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="获奖等级" prop="awardLevel">
          <el-select v-model="formData.awardLevel" placeholder="请选择获奖等级" style="width: 100%">
            <el-option
              v-for="item in awardLevelOptions"
              :key="item.itemCode"
              :label="item.itemName"
              :value="item.itemName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="奖金金额">
          <el-input-number v-model="formData.awardAmount" :min="0" :precision="2" controls-position="right" style="width: 200px" />
          <span style="margin-left: 8px">元</span>
        </el-form-item>

        <template v-if="isTeamCompetition">
          <el-divider content-position="left">团队成员</el-divider>
          <el-form-item label="成员列表">
            <div v-if="memberError" class="member-error">
              <el-alert :title="memberError" type="error" :closable="false" show-icon />
            </div>
            <el-table :data="formData.members" border style="width: 100%" :row-class-name="getMemberRowClass">
              <el-table-column label="队长" width="70" align="center">
                <template #default="{ row }"><el-tag v-if="row.isLeader" type="success" size="small">队长</el-tag></template>
              </el-table-column>
              <el-table-column label="学号" width="210">
                <template #default="{ row, $index }">
                  <el-input
                    v-model="row.studentNo"
                    placeholder="输入学号后查询"
                    :disabled="row.isLeader"
                    size="small"
                    :class="{ 'is-error': memberFieldErrors[$index]?.studentNo }"
                    @blur="lookupMember($index)"
                    @keyup.enter="lookupMember($index)"
                  >
                    <template #append>
                      <el-button :disabled="row.isLeader" :loading="memberLookupLoading[$index]" @click="lookupMember($index)">查询</el-button>
                    </template>
                  </el-input>
                </template>
              </el-table-column>
              <el-table-column label="姓名" width="120">
                <template #default="{ row, $index }">
                  <el-input v-model="row.name" placeholder="查询后自动回填" disabled size="small" :class="{ 'is-error': memberFieldErrors[$index]?.name }" />
                </template>
              </el-table-column>
              <el-table-column label="学院/专业" min-width="180">
                <template #default="{ row, $index }">
                  <div :class="{ 'is-error-wrapper': memberFieldErrors[$index]?.college }">
                    <CollegeMajorSelector v-model:college="row.college" v-model:major="row.major" disabled compact size="small" />
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="{ row, $index }">
                  <el-button v-if="!row.isLeader" type="danger" link size="small" @click="removeMember($index)">删除</el-button>
                  <span v-else>-</span>
                </template>
              </el-table-column>
            </el-table>
            <div class="member-actions">
              <el-button type="primary" link @click="addMember">+ 添加队员</el-button>
              <span class="member-count">当前 {{ formData.members.length }} 人（最少2人，最多10人）</span>
            </div>
          </el-form-item>
        </template>

        <el-divider content-position="left">指导教师</el-divider>
        <el-form-item label="指导教师">
          <el-select
            v-model="selectedGuidanceTeacherIds"
            multiple
            filterable
            clearable
            placeholder="请选择指导教师"
            style="width: 100%"
            @change="handleGuidanceTeacherChange"
          >
            <el-option
              v-for="teacher in guidanceTeacherOptions"
              :key="teacher.id"
              :label="`${teacher.teacherName}（${teacher.college}）`"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="教师学院">
          <el-input :model-value="formData.guidanceTeacherCollege" disabled placeholder="选择指导教师后自动回填" />
        </el-form-item>

        <el-divider content-position="left">证书材料</el-divider>
        <el-form-item label="证书文件">
          <div v-if="formData.certificateFileId && certificateFileName" class="current-file">
            <el-icon><Document /></el-icon>
            <span>{{ certificateFileName }}</span>
          </div>
          <el-upload :auto-upload="false" :show-file-list="true" :limit="1" :on-change="handleFileChange" :on-remove="handleFileRemove" accept=".jpg,.jpeg,.png,.pdf">
            <el-button type="primary">{{ formData.certificateFileId ? '重新上传' : '选择文件' }}</el-button>
            <template #tip><div class="el-upload__tip">支持 jpg/png/pdf 格式，大小不超过 50MB</div></template>
          </el-upload>
        </el-form-item>

        <el-form-item label="申报备注" prop="submissionNote">
          <el-input
            v-model="formData.submissionNote"
            type="textarea"
            :rows="3"
            :placeholder="isExternalMode ? '请补充说明赛事主办方、获奖结果公示链接、证书编号或其他可核验信息，便于管理员验证真实性' : '可填写补充说明'"
          />
        </el-form-item>

        <el-alert v-if="submission?.status === 3 && submission?.reviewComment" type="error" :closable="false" style="margin-bottom: 20px">
          <template #title><strong>驳回意见：</strong>{{ submission.reviewComment }}</template>
        </el-alert>

        <el-form-item>
          <el-button @click="goBack">返回</el-button>
          <el-button type="info" :loading="saveLoading" @click="handleSaveDraft">保存草稿</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交申报</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { getOpenCompetitionYears, getSubmissionById, createSubmission, updateSubmission, submitSubmission, lookupMemberByStudentNo } from '@/api/student'
import { uploadCertificate } from '@/api/file'
import { getCurrentUser } from '@/api/auth'
import { getDictItems, type DictItem } from '@/api/dict'
import { getGuidanceTeachers, type GuidanceTeacherOption } from '@/api/academic'
import type { CompetitionYear, Submission, Member } from '@/types'
import CollegeMajorSelector from '@/components/CollegeMajorSelector.vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const submissionId = computed(() => route.params.id ? Number(route.params.id) : null)
const competitionYearId = computed(() => route.query.competitionYearId ? Number(route.query.competitionYearId) : null)

const pageLoading = ref(false)
const saveLoading = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const competitionYear = ref<CompetitionYear | null>(null)
const submission = ref<Submission | null>(null)
const selectedFile = ref<File | null>(null)
const certificateFileName = ref('')
const currentUserProfile = ref<any>(null)

const certificateNoError = ref('')
const memberError = ref('')
const memberFieldErrors = ref<Record<number, Record<string, boolean>>>({})
const memberLookupLoading = ref<Record<number, boolean>>({})
const awardCategoryOptions = ref<DictItem[]>([])
const awardLevelOptions = ref<DictItem[]>([])
const guidanceTeacherOptions = ref<GuidanceTeacherOption[]>([])
const selectedGuidanceTeacherIds = ref<number[]>([])

interface MemberForm {
  id?: number
  studentUserId?: number
  studentNo: string
  name: string
  college: string
  major: string
  isLeader: boolean
}

const formData = reactive({
  sourceType: 'CATALOG' as 'CATALOG' | 'EXTERNAL',
  competitionYearId: null as number | null,
  externalCompetitionName: '',
  externalCompetitionDescription: '',
  externalCompetitionYear: new Date().getFullYear(),
  externalFormType: 1,
  workName: '',
  certificateNo: '',
  awardTime: null as Date | null,
  awardCategory: '',
  awardLevel: '',
  awardAmount: 0,
  guidanceTeacherName: '',
  guidanceTeacherCollege: '',
  certificateFileId: null as number | null,
  submissionNote: '',
  members: [] as MemberForm[]
})

const isExternalMode = computed(() => formData.sourceType === 'EXTERNAL')
const isTeamCompetition = computed(() => {
  if (isExternalMode.value) return formData.externalFormType === 2
  return competitionYear.value?.formType === 2
})

const formRules: FormRules = {
  workName: [{ required: true, message: '请输入作品名称', trigger: 'blur' }],
  awardLevel: [{ required: true, message: '请选择获奖等级', trigger: 'change' }],
  submissionNote: [{
    validator: (_rule, value, callback) => {
      if (isExternalMode.value && !String(value || '').trim()) {
        callback(new Error('系统外获奖申报请补充说明，便于管理员验证真实性'))
        return
      }
      callback()
    },
    trigger: 'blur'
  }]
}

const statusTagType = computed(() => {
  const map: Record<number, 'info' | 'primary' | 'success' | 'danger'> = { 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }
  return map[submission.value?.status ?? 0] || 'info'
})

function getMemberRowClass({ rowIndex }: { row: MemberForm; rowIndex: number }) {
  const errors = memberFieldErrors.value[rowIndex]
  if (errors && Object.values(errors).some(Boolean)) return 'member-row-error'
  return ''
}

function validateMemberField(index: number, field: string) {
  if (!memberFieldErrors.value[index]) memberFieldErrors.value[index] = {}
  const member = formData.members[index]
  const leader = formData.members.find(m => m.isLeader)
  if (field === 'studentNo') {
    if (!member.studentNo?.trim()) {
      memberFieldErrors.value[index].studentNo = true
      return
    }
    memberFieldErrors.value[index].studentNo = formData.members.some((m, i) => i !== index && m.studentNo === member.studentNo)
  } else if (field === 'name') {
    memberFieldErrors.value[index].name = !member.name?.trim()
  } else if (field === 'college') {
    if (!member.college?.trim()) memberFieldErrors.value[index].college = true
    else memberFieldErrors.value[index].college = !!(leader?.college && member.college !== leader.college)
  }
}

async function lookupMember(index: number) {
  const member = formData.members[index]
  if (!member || member.isLeader) return
  const studentNo = member.studentNo?.trim()
  if (!studentNo) {
    clearMemberLookupResult(member)
    validateMemberField(index, 'studentNo')
    return
  }
  if (formData.members.some((m, i) => i !== index && m.studentNo === studentNo)) {
    clearMemberLookupResult(member)
    memberFieldErrors.value[index] = { ...(memberFieldErrors.value[index] || {}), studentNo: true }
    ElMessage.warning(`成员学号重复：${studentNo}`)
    return
  }

  memberLookupLoading.value[index] = true
  try {
    const res = await lookupMemberByStudentNo(studentNo)
    const student = res.data.data
    member.studentUserId = student.userId
    member.studentNo = student.studentNo
    member.name = student.name
    member.college = student.college || ''
    member.major = student.major || ''
    memberFieldErrors.value[index] = {}
    ElMessage.success('成员信息已自动回填')
  } catch (e) {
    clearMemberLookupResult(member)
    memberFieldErrors.value[index] = { ...(memberFieldErrors.value[index] || {}), studentNo: true }
  } finally {
    memberLookupLoading.value[index] = false
  }
}

function clearMemberLookupResult(member: MemberForm) {
  member.studentUserId = undefined
  member.name = ''
  member.college = ''
  member.major = ''
}

async function loadCurrentUser() {
  try {
    const res = await getCurrentUser()
    currentUserProfile.value = res.data.data
  } catch (error) {
    currentUserProfile.value = null
  }
}

async function loadDictOptions() {
  try {
    const [categoryRes, levelRes] = await Promise.all([
      getDictItems('AWARD_CATEGORY'),
      getDictItems('AWARD_LEVEL')
    ])
    awardCategoryOptions.value = categoryRes.data.data || []
    awardLevelOptions.value = levelRes.data.data || []
  } catch (error) {
    awardCategoryOptions.value = [
      { id: -1, typeCode: 'AWARD_CATEGORY', itemCode: 'NATIONAL', itemName: '国家级', sort: 1, enabled: true },
      { id: -2, typeCode: 'AWARD_CATEGORY', itemCode: 'PROVINCIAL', itemName: '省级', sort: 2, enabled: true },
      { id: -3, typeCode: 'AWARD_CATEGORY', itemCode: 'SCHOOL', itemName: '校级', sort: 3, enabled: true }
    ]
    awardLevelOptions.value = [
      { id: -11, typeCode: 'AWARD_LEVEL', itemCode: 'SPECIAL', itemName: '特等奖', sort: 1, enabled: true },
      { id: -12, typeCode: 'AWARD_LEVEL', itemCode: 'FIRST', itemName: '一等奖', sort: 2, enabled: true },
      { id: -13, typeCode: 'AWARD_LEVEL', itemCode: 'SECOND', itemName: '二等奖', sort: 3, enabled: true },
      { id: -14, typeCode: 'AWARD_LEVEL', itemCode: 'THIRD', itemName: '三等奖', sort: 4, enabled: true },
      { id: -15, typeCode: 'AWARD_LEVEL', itemCode: 'EXCELLENT', itemName: '优秀奖', sort: 5, enabled: true }
    ]
  }
}

async function loadGuidanceTeachers() {
  try {
    const res = await getGuidanceTeachers()
    guidanceTeacherOptions.value = res.data.data || []
    syncSelectedGuidanceTeachers()
  } catch (error) {
    guidanceTeacherOptions.value = []
  }
}

function handleGuidanceTeacherChange(ids: number[]) {
  const idSet = new Set(ids)
  const selected = guidanceTeacherOptions.value.filter(teacher => idSet.has(teacher.id))
  formData.guidanceTeacherName = selected.map(teacher => teacher.teacherName).join('，')
  formData.guidanceTeacherCollege = Array.from(new Set(selected.map(teacher => teacher.college))).join('，')
}

function syncSelectedGuidanceTeachers() {
  const names = splitJoinedText(formData.guidanceTeacherName)
  const colleges = splitJoinedText(formData.guidanceTeacherCollege)
  selectedGuidanceTeacherIds.value = guidanceTeacherOptions.value
    .filter(teacher => names.includes(teacher.teacherName) && (colleges.length === 0 || colleges.includes(teacher.college)))
    .map(teacher => teacher.id)
}

function splitJoinedText(value: string) {
  return String(value || '').split(/[，,]/).map(item => item.trim()).filter(Boolean)
}

function initLeaderMember() {
  const profile = currentUserProfile.value?.studentProfile
  formData.members = [{
    studentUserId: currentUserProfile.value?.userId,
    studentNo: profile?.studentNo || '',
    name: profile?.name || '',
    college: profile?.college || '',
    major: profile?.major || '',
    isLeader: true
  }]
}

function addMember() {
  if (formData.members.length >= 10) {
    ElMessage.warning('团队人数最多10人')
    return
  }
  formData.members.push({
    studentNo: '',
    name: '',
    college: formData.members[0]?.college || '',
    major: '',
    isLeader: false
  })
}

function removeMember(index: number) {
  if (formData.members[index].isLeader) return
  if (formData.members.length <= 2) {
    ElMessage.warning('团队人数至少2人')
    return
  }
  formData.members.splice(index, 1)
}

function validateMembers() {
  if (!isTeamCompetition.value) return true
  memberError.value = ''
  memberFieldErrors.value = {}
  if (formData.members.length < 2) {
    memberError.value = '团队人数至少2人（含队长）'
    return false
  }
  if (!formData.members[0]?.isLeader) {
    memberError.value = '队长必须是第一位成员'
    return false
  }
  const leaderCollege = formData.members[0].college
  const studentNos = new Set<string>()
  for (let i = 0; i < formData.members.length; i++) {
    const m = formData.members[i]
    if (!m.studentNo?.trim() || !m.name?.trim() || !m.college?.trim()) {
      memberError.value = `第${i + 1}位成员信息不完整，请先通过学号查询并回填`
      return false
    }
    if (!m.studentUserId) {
      memberError.value = `第${i + 1}位成员未绑定系统学生，请先查询学号`
      return false
    }
    if (studentNos.has(m.studentNo)) {
      memberError.value = `成员学号重复：${m.studentNo}`
      return false
    }
    studentNos.add(m.studentNo)
    if (m.college !== leaderCollege) {
      memberError.value = `成员【${m.name}】学院必须与队长一致（${leaderCollege}）`
      return false
    }
  }
  return true
}

async function loadCompetitionYear(id: number) {
  const res = await getOpenCompetitionYears()
  const cy = res.data.data.find((c: CompetitionYear) => c.id === id)
  if (!cy) throw new Error('竞赛不存在或未开放申报')
  competitionYear.value = cy
  formData.competitionYearId = cy.id
  formData.sourceType = 'CATALOG'
  if (cy.formType === 2 && formData.members.length === 0) initLeaderMember()
}

async function loadSubmission(id: number) {
  pageLoading.value = true
  try {
    const res = await getSubmissionById(id)
    const data = res.data.data
    submission.value = data
    if (data.status !== 0 && data.status !== 3) throw new Error('当前状态不允许编辑')
    formData.sourceType = (data.sourceType || (data.competitionYearId ? 'CATALOG' : 'EXTERNAL')) as 'CATALOG' | 'EXTERNAL'
    formData.competitionYearId = data.competitionYearId || null
    formData.externalCompetitionName = data.sourceType === 'EXTERNAL' ? (data.competitionName || '') : ''
    formData.externalCompetitionDescription = data.externalCompetitionDescription || ''
    formData.externalCompetitionYear = data.year || new Date().getFullYear()
    formData.externalFormType = data.formType || 1
    formData.workName = data.workName || ''
    formData.certificateNo = data.certificateNo || ''
    formData.awardTime = data.awardTime ? new Date(data.awardTime) : null
    formData.awardCategory = data.awardCategory || ''
    formData.awardLevel = data.awardLevel || ''
    formData.awardAmount = data.awardAmount || 0
    formData.guidanceTeacherName = data.guidanceTeacherName || ''
    formData.guidanceTeacherCollege = data.guidanceTeacherCollege || ''
    syncSelectedGuidanceTeachers()
    formData.certificateFileId = data.certificateFileId || null
    formData.submissionNote = data.submissionNote || ''
    certificateFileName.value = data.certificateFile?.fileName || ''
    formData.members = (data.members || []).map((m: Member) => ({
      id: m.id,
      studentUserId: m.studentUserId,
      studentNo: m.studentNo || '',
      name: m.name || '',
      college: m.college || '',
      major: m.major || '',
      isLeader: !!m.isLeader
    }))
    if (formData.members.length === 0 && isTeamCompetition.value) initLeaderMember()
    competitionYear.value = data.competitionYearId ? {
      id: data.competitionYearId,
      competitionId: 0,
      competitionName: data.competitionName,
      year: data.year,
      formType: data.formType || 1,
      isOpen: true
    } as CompetitionYear : null
  } finally {
    pageLoading.value = false
  }
}

function handleFileChange(file: UploadFile) {
  selectedFile.value = file.raw || null
}

function handleFileRemove() {
  selectedFile.value = null
}

async function uploadFile() {
  if (!selectedFile.value) return formData.certificateFileId
  const res = await uploadCertificate(selectedFile.value)
  return res.data.data.id as number
}

function buildSubmitData(fileId: number | null) {
  return {
    sourceType: formData.sourceType,
    competitionYearId: isExternalMode.value ? undefined : (formData.competitionYearId || undefined),
    externalCompetitionName: isExternalMode.value ? formData.externalCompetitionName : undefined,
    externalCompetitionDescription: isExternalMode.value ? formData.externalCompetitionDescription : undefined,
    externalCompetitionYear: isExternalMode.value ? formData.externalCompetitionYear : undefined,
    externalFormType: isExternalMode.value ? formData.externalFormType : undefined,
    workName: formData.workName,
    certificateNo: formData.certificateNo || undefined,
    awardTime: formData.awardTime ? formData.awardTime.toISOString().slice(0, 10) : undefined,
    awardCategory: formData.awardCategory || undefined,
    awardLevel: formData.awardLevel || undefined,
    awardAmount: formData.awardAmount || undefined,
    guidanceTeacherName: formData.guidanceTeacherName || undefined,
    guidanceTeacherCollege: formData.guidanceTeacherCollege || undefined,
    certificateFileId: fileId || undefined,
    submissionNote: formData.submissionNote || undefined,
    members: isTeamCompetition.value ? formData.members : undefined
  }
}

function validateModeBase() {
  if (!isExternalMode.value && !formData.competitionYearId) {
    ElMessage.error('缺少竞赛信息')
    return false
  }
  if (isExternalMode.value && !formData.externalCompetitionName.trim()) {
    ElMessage.error('请填写系统外竞赛名称')
    return false
  }
  if (isExternalMode.value && !formData.externalCompetitionYear) {
    ElMessage.error('请填写系统外竞赛年度')
    return false
  }
  if (isExternalMode.value && ![1, 2].includes(formData.externalFormType)) {
    ElMessage.error('请选择系统外竞赛参赛形式')
    return false
  }
  if (isExternalMode.value && !formData.submissionNote.trim()) {
    ElMessage.error('系统外获奖申报请补充说明，便于管理员验证真实性')
    return false
  }
  return true
}

async function handleSaveDraft() {
  if (!validateModeBase()) return
  saveLoading.value = true
  try {
    const fileId = await uploadFile()
    const payload = buildSubmitData(fileId)
    if (isEdit.value && submissionId.value) await updateSubmission(submissionId.value, payload)
    else await createSubmission(payload)
    ElMessage.success('草稿保存成功')
    goBack()
  } catch (e: any) {
    handleBackendError(e)
  } finally {
    saveLoading.value = false
  }
}

async function handleSubmit() {
  if (!formRef.value || !validateModeBase()) return
  if (!validateMembers()) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const fileId = await uploadFile()
      const payload = buildSubmitData(fileId)
      let id = submissionId.value
      if (isEdit.value && id) await updateSubmission(id, payload)
      else {
        const res = await createSubmission(payload)
        id = res.data.data
      }
      await submitSubmission(id!)
      ElMessage.success('申报提交成功')
      goBack()
    } catch (e: any) {
      handleBackendError(e)
    } finally {
      submitLoading.value = false
    }
  })
}

function handleBackendError(e: any) {
  const message = e.message || ''
  const code = e.code
  if (code === 40002 || message.includes('证书编号')) {
    certificateNoError.value = message
    return
  }
  if (message.includes('成员') || message.includes('队长') || message.includes('团队')) {
    memberError.value = message
  }
}

function goBack() {
  router.push('/student/submissions')
}

watch(
  () => isTeamCompetition.value,
  (team) => {
    if (team && formData.members.length === 0) initLeaderMember()
    if (!team) formData.members = []
  }
)

onMounted(async () => {
  await Promise.all([loadDictOptions(), loadGuidanceTeachers()])
  await loadCurrentUser()
  try {
    if (isEdit.value && submissionId.value) {
      await loadSubmission(submissionId.value)
      return
    }
    if (route.query.sourceType === 'EXTERNAL') {
      formData.sourceType = 'EXTERNAL'
      return
    }
    if (competitionYearId.value) {
      await loadCompetitionYear(competitionYearId.value)
      return
    }
    throw new Error('缺少必要参数')
  } catch (error: any) {
    ElMessage.error(error.message || '加载失败')
    goBack()
  }
})
</script>

<style scoped>
.page-container { max-width: 1000px; margin: 0 auto; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.current-file { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; color: #409eff; }
.member-error { margin-bottom: 12px; }
.member-actions { display: flex; align-items: center; justify-content: space-between; margin-top: 8px; }
.member-count { font-size: 12px; color: #909399; }
.field-error { color: #f56c6c; font-size: 12px; margin-top: 4px; }
:deep(.is-error) { border-color: #f56c6c !important; }
.is-error-wrapper :deep(.el-select .el-input__wrapper) { box-shadow: 0 0 0 1px var(--el-color-danger) inset !important; }
:deep(.member-row-error),
:deep(.member-row-error td) { background-color: #fef0f0 !important; }
</style>
