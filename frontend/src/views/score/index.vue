<template>
  <div class="score-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="课程">
          <el-select v-model="queryForm.courseId" placeholder="请选择课程" clearable style="width: 200px">
            <el-option v-for="item in courseList" :key="item.id" :label="item.courseName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
            <el-option label="已录入" :value="1" />
            <el-option label="未录入" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="courseName" label="课程名称" width="150" />
        <el-table-column prop="term" label="学期" width="120" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="usualScore" label="平时成绩" width="100">
          <template #default="{ row }">
            <el-input-number
              v-model="row.usualScore"
              :min="0"
              :max="100"
              :precision="2"
              size="small"
              @change="updateScore(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="finalScore" label="期末成绩" width="100">
          <template #default="{ row }">
            <el-input-number
              v-model="row.finalScore"
              :min="0"
              :max="100"
              :precision="2"
              size="small"
              @change="updateScore(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总成绩" width="100">
          <template #default="{ row }">
            <span :class="getScoreClass(row.totalScore)">
              {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="绩点" width="80">
          <template #default="{ row }">
            {{ row.gpa }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已录入' : '未录入' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.current"
        v-model:page-size="queryForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="getTableData"
        @current-change="getTableData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="录入成绩" width="500px">
      <el-form ref="formRef" :model="form" label-width="100px">
        <el-form-item label="学号">
          <el-input v-model="form.studentNo" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程">
          <el-input v-model="form.courseName" disabled />
        </el-form-item>
        <el-form-item label="平时成绩">
          <el-input-number v-model="form.usualScore" :min="0" :max="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="期末成绩">
          <el-input-number v-model="form.finalScore" :min="0" :max="100" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总成绩">
          <el-input v-model="form.totalScore" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getScorePage, inputScore } from '@/api/score'
import { getCurrentTeacherCourses } from '@/api/course'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const total = ref(0)
const courseList = ref([])

const queryForm = reactive({
  current: 1,
  size: 10,
  courseId: null,
  status: null
})

const tableData = ref([])

const form = reactive({
  id: null,
  studentNo: '',
  studentName: '',
  courseName: '',
  usualScore: null,
  finalScore: null,
  totalScore: null
})

const formRef = ref(null)

watch(
  () => [form.usualScore, form.finalScore],
  () => {
    if (form.usualScore !== null && form.finalScore !== null) {
      const total = form.usualScore * 0.3 + form.finalScore * 0.7
      form.totalScore = total.toFixed(2)
    } else if (form.usualScore !== null) {
      form.totalScore = form.usualScore.toFixed(2)
    } else if (form.finalScore !== null) {
      form.totalScore = form.finalScore.toFixed(2)
    }
  }
)

onMounted(() => {
  getTableData()
  getCourses()
})

async function getCourses() {
  const res = await getCurrentTeacherCourses()
  if (res.code === 200) {
    courseList.value = res.data
  }
}

async function getTableData() {
  loading.value = true
  try {
    const params = {
      current: queryForm.current,
      size: queryForm.size
    }
    if (queryForm.courseId) params.courseId = queryForm.courseId
    if (queryForm.status !== null) params.status = queryForm.status

    const res = await getScorePage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryForm.current = 1
  getTableData()
}

function handleReset() {
  queryForm.courseId = null
  queryForm.status = null
  handleSearch()
}

function handleEdit(row) {
  form.id = row.id
  form.studentNo = row.studentNo
  form.studentName = row.studentName
  form.courseName = row.courseName
  form.usualScore = row.usualScore
  form.finalScore = row.finalScore
  form.totalScore = row.totalScore
  dialogVisible.value = true
}

async function updateScore(row) {
  const data = {
    id: row.id,
    usualScore: row.usualScore,
    finalScore: row.finalScore
  }
  await inputScore(data)
}

async function handleSubmit() {
  submitLoading.value = true
  try {
    const data = {
      id: form.id,
      usualScore: form.usualScore,
      finalScore: form.finalScore
    }
    const res = await inputScore(data)
    if (res.code === 200) {
      ElMessage.success('成绩录入成功')
      dialogVisible.value = false
      getTableData()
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
.score-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }
}
</style>
