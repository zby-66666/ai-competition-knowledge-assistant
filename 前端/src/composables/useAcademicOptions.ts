import { computed, ref } from 'vue'
import { getAcademicTreeCached, type CollegeOption } from '@/api/academic'

export function useAcademicOptions() {
  const loading = ref(false)
  const collegeTree = ref<CollegeOption[]>([])

  const collegeOptions = computed(() => collegeTree.value.map((item) => item.collegeName))

  async function loadAcademicOptions() {
    loading.value = true
    try {
      collegeTree.value = await getAcademicTreeCached()
    } catch (error) {
      collegeTree.value = []
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    collegeTree,
    collegeOptions,
    loadAcademicOptions
  }
}
