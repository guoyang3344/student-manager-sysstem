<template>
  <div class="my-apply-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的申请</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增申请
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="courseName" label="课程名称" width="150" />
        <el-table-column prop="originalScore" label="原成绩" width="100" />
        <el-table-column prop="applyScore" label="申请成绩" width="100" />
        <el-table-column prop="reason" label="申请原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审批备注" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.auditRemark || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无申请记录" />
    </el-card>

    <el-dialog v-model="dialogVisible" title="申请修改成绩" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="选择成绩" prop="scoreId">
          <el-select v-model="form.scoreId" placeholder="请选择要申请修改的成绩" style="width: 100%">
            <el-option
              v-for="item in availableScores"
              :key="item.id"
              :label="`${item.courseName} - ${item.totalScore}分`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原成绩">
          <el-input v-model="selectedScore?.totalScore" disabled />
        </el-form-item>
        <el-form-item label="申请成绩" prop="applyScore">
          <el-input-number v-model="form.applyScore" :min="0" :max="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="申请原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请输入申请原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyApplications, applyModify } from '@/api/scoreApply'
import { getCurrentStudentScores } from '@/api/student'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const scores = ref([])
const selectedScore = ref(null)

const form = reactive({
  scoreId: null,
  applyScore: null,
  reason: ''
})

const rules = {
  scoreId: [{ required: true, message: '请选择成绩', trigger: 'change' }],
  applyScore: [{ required: true, message: '请输入申请成绩', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

const formRef = ref(null)

const availableScores = computed(() => {
  return scores.value.filter(item => item.status === 1)
})

watch(
  () => form.scoreId,
  (id) => {
    if (id) {
      selectedScore.value = scores.value.find(item => item.id === id)
    } else {
      selectedScore.value = null
    }
  }
)

onMounted(() => {
  getTableData()
  getScores()
})

async function getTableData() {
  loading.value = true
  try {
    const res = await getMyApplications()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } finally {
    loading.value = false
  }
}

async function getScores() {
  const res = await getCurrentStudentScores()
  if (res.code === 200) {
    scores.value = res.data
  }
}

function handleAdd() {
  if (availableScores.value.length === 0) {
    ElMessage.warning('暂无已录入的成绩可申请修改')
    return
  }
  resetForm()
  dialogVisible.value = true
}

function resetForm() {
  form.scoreId = null
  form.applyScore = null
  form.reason = ''
  selectedScore.value = null
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const res = await applyModify(form)
    if (res.code === 200) {
      ElMessage.success('申请提交成功')
      dialogVisible.value = false
      getTableData()
    }
  } finally {
    submitLoading.value = false
  }
}

function getStatusType(status) {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  return 'danger'
}

function getStatusText(status) {
  if (status === 0) return '待审批'
  if (status === 1) return '通过'
  return '驳回'
}
</script>

<style lang="scss" scoped>
.my-apply-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
