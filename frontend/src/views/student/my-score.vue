<template>
  <div class="my-score-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>GPA</span>
          </template>
          <div class="gpa-display">
            <span class="gpa-value">{{ gpa }}</span>
            <span class="gpa-label">总绩点</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>已修课程</span>
          </template>
          <div class="stat-display">
            <span class="stat-value">{{ tableData.length }}</span>
            <span class="stat-label">门</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>及格课程</span>
          </template>
          <div class="stat-display">
            <span class="stat-value">{{ passedCount }}</span>
            <span class="stat-label">门</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>不及格课程</span>
          </template>
          <div class="stat-display">
            <span class="stat-value text-red">{{ failedCount }}</span>
            <span class="stat-label">门</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="mt-20">
      <template #header>
        <div class="card-header">
          <span>成绩列表</span>
          <el-button type="primary" @click="handleApply">
            <el-icon><EditPen /></el-icon>
            申请修改成绩
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="courseName" label="课程名称" width="150" />
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="term" label="学期" width="120" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="teacherName" label="授课教师" width="100" />
        <el-table-column prop="usualScore" label="平时成绩" width="100" />
        <el-table-column prop="finalScore" label="期末成绩" width="100" />
        <el-table-column prop="totalScore" label="总成绩" width="100">
          <template #default="{ row }">
            <span :class="getScoreClass(row.totalScore)">
              {{ row.totalScore !== null ? row.totalScore : '未录入' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="绩点" width="80">
          <template #default="{ row }">
            {{ row.gpa !== null ? row.gpa : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已录入' : '未录入' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无成绩记录" />
    </el-card>

    <el-dialog v-model="applyDialogVisible" title="申请修改成绩" width="500px">
      <el-form ref="applyFormRef" :model="applyForm" :rules="applyRules" label-width="100px">
        <el-form-item label="选择成绩" prop="scoreId">
          <el-select v-model="applyForm.scoreId" placeholder="请选择要申请修改的成绩" style="width: 100%">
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
          <el-input-number v-model="applyForm.applyScore" :min="0" :max="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="申请原因" prop="reason">
          <el-input v-model="applyForm.reason" type="textarea" :rows="4" placeholder="请输入申请原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApply" :loading="submitLoading">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCurrentStudentScores, getCurrentStudentGPA } from '@/api/student'
import { applyModify } from '@/api/scoreApply'

const loading = ref(false)
const submitLoading = ref(false)
const applyDialogVisible = ref(false)
const tableData = ref([])
const gpa = ref('-')
const selectedScore = ref(null)

const queryForm = reactive({
  current: 1,
  size: 100
})

const applyForm = reactive({
  scoreId: null,
  applyScore: null,
  reason: ''
})

const applyRules = {
  scoreId: [{ required: true, message: '请选择成绩', trigger: 'change' }],
  applyScore: [{ required: true, message: '请输入申请成绩', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

const applyFormRef = ref(null)

const passedCount = computed(() => {
  return tableData.value.filter(item => item.totalScore !== null && item.totalScore >= 60).length
})

const failedCount = computed(() => {
  return tableData.value.filter(item => item.totalScore !== null && item.totalScore < 60).length
})

const availableScores = computed(() => {
  return tableData.value.filter(item => item.status === 1)
})

watch(
  () => applyForm.scoreId,
  (id) => {
    if (id) {
      selectedScore.value = tableData.value.find(item => item.id === id)
    } else {
      selectedScore.value = null
    }
  }
)

onMounted(() => {
  getTableData()
  getGPA()
})

async function getTableData() {
  loading.value = true
  try {
    const res = await getCurrentStudentScores()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } finally {
    loading.value = false
  }
}

async function getGPA() {
  const res = await getCurrentStudentGPA()
  if (res.code === 200) {
    gpa.value = res.data
  }
}

function handleApply() {
  if (availableScores.value.length === 0) {
    ElMessage.warning('暂无已录入的成绩可申请修改')
    return
  }
  applyForm.scoreId = null
  applyForm.applyScore = null
  applyForm.reason = ''
  applyDialogVisible.value = true
}

async function submitApply() {
  const valid = await applyFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const res = await applyModify(applyForm)
    if (res.code === 200) {
      ElMessage.success('申请提交成功')
      applyDialogVisible.value = false
    }
  } finally {
    submitLoading.value = false
  }
}

function getScoreClass(score) {
  if (score === null || score === undefined) return ''
  if (score >= 90) return 'text-green'
  if (score >= 80) return 'text-blue'
  if (score >= 60) return 'text-orange'
  return 'text-red'
}
</script>

<style lang="scss" scoped>
.my-score-page {
  .gpa-display,
  .stat-display {
    text-align: center;
    padding: 10px 0;
  }

  .gpa-value {
    font-size: 36px;
    font-weight: bold;
    color: #409eff;
  }

  .stat-value {
    font-size: 28px;
    font-weight: bold;
    color: #333;
  }

  .gpa-label,
  .stat-label {
    font-size: 14px;
    color: #999;
    margin-left: 5px;
  }

  .mt-20 {
    margin-top: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .text-red {
    color: #f56c6c;
  }
}
</style>
