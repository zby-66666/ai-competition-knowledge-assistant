<template>
  <div class="college-major-selector" :class="{ compact }">
    <el-select
      :model-value="college"
      :disabled="disabled || loading"
      :size="size"
      :placeholder="collegePlaceholder"
      filterable
      clearable
      style="width: 100%"
      @update:model-value="handleCollegeChange"
    >
      <el-option
        v-for="item in collegeTree"
        :key="item.id"
        :label="item.collegeName"
        :value="item.collegeName"
      />
    </el-select>

    <el-select
      :model-value="major"
      :disabled="disabled || loading || !college"
      :size="size"
      :placeholder="majorPlaceholder"
      filterable
      clearable
      style="width: 100%"
      @update:model-value="handleMajorChange"
    >
      <el-option
        v-for="item in currentMajorOptions"
        :key="item.id"
        :label="item.majorName"
        :value="item.majorName"
      />
    </el-select>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useAcademicOptions } from '@/composables/useAcademicOptions'

const props = withDefaults(defineProps<{
  college?: string
  major?: string
  disabled?: boolean
  compact?: boolean
  size?: 'large' | 'default' | 'small'
  collegePlaceholder?: string
  majorPlaceholder?: string
}>(), {
  college: '',
  major: '',
  disabled: false,
  compact: false,
  size: 'default',
  collegePlaceholder: '请选择学院',
  majorPlaceholder: '请选择专业'
})

const emit = defineEmits<{
  'update:college': [value: string]
  'update:major': [value: string]
}>()

const { loading, collegeTree, loadAcademicOptions } = useAcademicOptions()

const currentMajorOptions = computed(() => {
  return collegeTree.value.find((item) => item.collegeName === props.college)?.majors ?? []
})

function handleCollegeChange(value: string | undefined) {
  const nextCollege = value || ''
  emit('update:college', nextCollege)

  const majors = collegeTree.value.find((item) => item.collegeName === nextCollege)?.majors.map((item) => item.majorName) ?? []
  if (!props.major || majors.includes(props.major)) return
  emit('update:major', '')
}

function handleMajorChange(value: string | undefined) {
  emit('update:major', value || '')
}

async function loadOptions() {
  await loadAcademicOptions()
}

onMounted(() => {
  loadOptions()
})
</script>

<style scoped>
.college-major-selector {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  width: 100%;
}

.college-major-selector.compact {
  grid-template-columns: 1fr;
  gap: 8px;
}
</style>
