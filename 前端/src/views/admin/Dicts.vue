<template>
  <div class="dict-container">
    <el-row :gutter="16">
      <!-- 左侧：字典类型 -->
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>字典类型</span>
              <el-button type="primary" size="small" @click="handleAddType">新增</el-button>
            </div>
          </template>
          
          <el-form :inline="true" class="search-form">
            <el-form-item>
              <el-input v-model="typeKeyword" placeholder="搜索类型" clearable @clear="fetchTypes" @keyup.enter="fetchTypes" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchTypes">搜索</el-button>
            </el-form-item>
          </el-form>
          
          <el-table 
            v-loading="typeLoading" 
            :data="typeList" 
            highlight-current-row
            @current-change="handleTypeSelect"
            style="width: 100%"
          >
            <el-table-column prop="typeCode" label="编码" width="120" />
            <el-table-column prop="typeName" label="名称" />
            <el-table-column prop="enabled" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
                  {{ row.enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click.stop="handleEditType(row)">编辑</el-button>
                <el-button 
                  :type="row.enabled ? 'warning' : 'success'" 
                  link size="small" 
                  @click.stop="handleToggleType(row)"
                >
                  {{ row.enabled ? '禁用' : '启用' }}
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDeleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="typePage"
            v-model:page-size="typeSize"
            :total="typeTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="fetchTypes"
            @current-change="fetchTypes"
            style="margin-top: 16px"
          />
        </el-card>
      </el-col>
      
      <!-- 右侧：字典项 -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>字典项 {{ currentType ? `(${currentType.typeName})` : '' }}</span>
              <el-button type="primary" size="small" :disabled="!currentType" @click="handleAddItem">新增</el-button>
            </div>
          </template>
          
          <el-table v-loading="itemLoading" :data="itemList" style="width: 100%">
            <el-table-column prop="itemCode" label="编码" width="120" />
            <el-table-column prop="itemName" label="名称" />
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="enabled" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
                  {{ row.enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditItem(row)">编辑</el-button>
                <el-button 
                  :type="row.enabled ? 'warning' : 'success'" 
                  link size="small" 
                  @click="handleToggleItem(row)"
                >
                  {{ row.enabled ? '禁用' : '启用' }}
                </el-button>
                <el-button type="danger" link size="small" @click="handleDeleteItem(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="itemPage"
            v-model:page-size="itemSize"
            :total="itemTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="fetchItems"
            @current-change="fetchItems"
            style="margin-top: 16px"
          />
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 字典类型弹窗 -->
    <el-dialog v-model="typeDialogVisible" :title="typeForm.id ? '编辑字典类型' : '新增字典类型'" width="450px">
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="80px">
        <el-form-item label="类型编码" prop="typeCode">
          <el-input v-model="typeForm.typeCode" :disabled="!!typeForm.id" placeholder="如 AWARD_LEVEL" />
        </el-form-item>
        <el-form-item label="类型名称" prop="typeName">
          <el-input v-model="typeForm.typeName" placeholder="如 获奖等级" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="typeForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="typeSubmitting" @click="submitType">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 字典项弹窗 -->
    <el-dialog v-model="itemDialogVisible" :title="itemForm.id ? '编辑字典项' : '新增字典项'" width="450px">
      <el-form ref="itemFormRef" :model="itemForm" :rules="itemRules" label-width="80px">
        <el-form-item label="项编码" prop="itemCode">
          <el-input v-model="itemForm.itemCode" placeholder="如 FIRST" />
        </el-form-item>
        <el-form-item label="项名称" prop="itemName">
          <el-input v-model="itemForm.itemName" placeholder="如 一等奖" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="itemForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="itemForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="itemSubmitting" @click="submitItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  getDictTypes, createDictType, updateDictType, enableDictType, deleteDictType,
  getDictItemsPage, createDictItem, updateDictItem, enableDictItem, deleteDictItem,
  type DictType, type DictItem
} from '@/api/dict'

// 字典类型
const typeLoading = ref(false)
const typeList = ref<DictType[]>([])
const typePage = ref(1)
const typeSize = ref(10)
const typeTotal = ref(0)
const typeKeyword = ref('')
const currentType = ref<DictType | null>(null)

// 字典项
const itemLoading = ref(false)
const itemList = ref<DictItem[]>([])
const itemPage = ref(1)
const itemSize = ref(10)
const itemTotal = ref(0)

// 字典类型弹窗
const typeDialogVisible = ref(false)
const typeSubmitting = ref(false)
const typeFormRef = ref<FormInstance>()
const typeForm = reactive({
  id: null as number | null,
  typeCode: '',
  typeName: '',
  enabled: true
})
const typeRules: FormRules = {
  typeCode: [{ required: true, message: '请输入类型编码', trigger: 'blur' }],
  typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}

// 字典项弹窗
const itemDialogVisible = ref(false)
const itemSubmitting = ref(false)
const itemFormRef = ref<FormInstance>()
const itemForm = reactive({
  id: null as number | null,
  typeCode: '',
  itemCode: '',
  itemName: '',
  sort: 0,
  enabled: true
})
const itemRules: FormRules = {
  itemCode: [{ required: true, message: '请输入项编码', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入项名称', trigger: 'blur' }]
}

async function fetchTypes() {
  typeLoading.value = true
  try {
    const res = await getDictTypes({ page: typePage.value, size: typeSize.value, keyword: typeKeyword.value })
    typeList.value = res.data.data.records
    typeTotal.value = res.data.data.total
  } finally {
    typeLoading.value = false
  }
}

async function fetchItems() {
  if (!currentType.value) {
    itemList.value = []
    itemTotal.value = 0
    return
  }
  itemLoading.value = true
  try {
    const res = await getDictItemsPage({ page: itemPage.value, size: itemSize.value, typeCode: currentType.value.typeCode })
    itemList.value = res.data.data.records
    itemTotal.value = res.data.data.total
  } finally {
    itemLoading.value = false
  }
}

function handleTypeSelect(row: DictType | null) {
  currentType.value = row
  itemPage.value = 1
  fetchItems()
}

function handleAddType() {
  typeForm.id = null
  typeForm.typeCode = ''
  typeForm.typeName = ''
  typeForm.enabled = true
  typeDialogVisible.value = true
}

function handleEditType(row: DictType) {
  typeForm.id = row.id
  typeForm.typeCode = row.typeCode
  typeForm.typeName = row.typeName
  typeForm.enabled = row.enabled
  typeDialogVisible.value = true
}

async function handleToggleType(row: DictType) {
  try {
    await enableDictType(row.id, !row.enabled)
    ElMessage.success(row.enabled ? '已禁用' : '已启用')
    fetchTypes()
  } catch (e) {}
}

async function handleDeleteType(row: DictType) {
  try {
    await ElMessageBox.confirm('删除类型将同时删除其下所有字典项，确定删除？', '提示', { type: 'warning' })
    await deleteDictType(row.id)
    ElMessage.success('删除成功')
    if (currentType.value?.id === row.id) {
      currentType.value = null
      itemList.value = []
    }
    fetchTypes()
  } catch (e) {}
}

async function submitType() {
  if (!typeFormRef.value) return
  await typeFormRef.value.validate(async (valid) => {
    if (!valid) return
    typeSubmitting.value = true
    try {
      if (typeForm.id) {
        await updateDictType(typeForm.id, { typeCode: typeForm.typeCode, typeName: typeForm.typeName, enabled: typeForm.enabled })
      } else {
        await createDictType({ typeCode: typeForm.typeCode, typeName: typeForm.typeName, enabled: typeForm.enabled })
      }
      ElMessage.success(typeForm.id ? '修改成功' : '新增成功')
      typeDialogVisible.value = false
      fetchTypes()
    } finally {
      typeSubmitting.value = false
    }
  })
}

function handleAddItem() {
  if (!currentType.value) return
  itemForm.id = null
  itemForm.typeCode = currentType.value.typeCode
  itemForm.itemCode = ''
  itemForm.itemName = ''
  itemForm.sort = 0
  itemForm.enabled = true
  itemDialogVisible.value = true
}

function handleEditItem(row: DictItem) {
  itemForm.id = row.id
  itemForm.typeCode = row.typeCode
  itemForm.itemCode = row.itemCode
  itemForm.itemName = row.itemName
  itemForm.sort = row.sort
  itemForm.enabled = row.enabled
  itemDialogVisible.value = true
}

async function handleToggleItem(row: DictItem) {
  try {
    await enableDictItem(row.id, !row.enabled)
    ElMessage.success(row.enabled ? '已禁用' : '已启用')
    fetchItems()
  } catch (e) {}
}

async function handleDeleteItem(row: DictItem) {
  try {
    await ElMessageBox.confirm('确定删除该字典项？', '提示', { type: 'warning' })
    await deleteDictItem(row.id)
    ElMessage.success('删除成功')
    fetchItems()
  } catch (e) {}
}

async function submitItem() {
  if (!itemFormRef.value) return
  await itemFormRef.value.validate(async (valid) => {
    if (!valid) return
    itemSubmitting.value = true
    try {
      if (itemForm.id) {
        await updateDictItem(itemForm.id, { 
          typeCode: itemForm.typeCode, 
          itemCode: itemForm.itemCode, 
          itemName: itemForm.itemName, 
          sort: itemForm.sort, 
          enabled: itemForm.enabled 
        })
      } else {
        await createDictItem({ 
          typeCode: itemForm.typeCode, 
          itemCode: itemForm.itemCode, 
          itemName: itemForm.itemName, 
          sort: itemForm.sort, 
          enabled: itemForm.enabled 
        })
      }
      ElMessage.success(itemForm.id ? '修改成功' : '新增成功')
      itemDialogVisible.value = false
      fetchItems()
    } finally {
      itemSubmitting.value = false
    }
  })
}

onMounted(() => {
  fetchTypes()
})
</script>

<style scoped>
.dict-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 16px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
}
</style>
