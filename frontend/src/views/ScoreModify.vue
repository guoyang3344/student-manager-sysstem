<template>
  <div class="score-modify">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩修改申请管理</span>
          <el-badge :value="pendingCount" class="item">
            <el-button type="primary" @click="handleAddApply">
              <el-icon><Plus /></el-icon>
              提交申请
            </el-button>
          </el-badge>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待审批" name="pending">
          <el-table :data="pendingData" stripe border v-loading="loading">
            <el-table-column prop="studentNo" label="学号" width="120" align="center" />
            <el-table-column prop="studentName" label="姓名" width="100" align="center" />
            <el-table-column prop="courseName" label="课程" align="center" />
            <el-table-column prop="originalScore" label="原成绩" width="100" align="center" />
            <el-table-column prop="requestedScore" label="申请成绩" width="100" align="center" />
            <el-table-column prop="reason" label="修改原因" min-width="200" />
            <el-table-column prop="createTime" label="申请时间" width="180" align="center">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" align="center" fixed="right">
              <template #default="scope">
                <el-button type="success" link size="small" @click="handleApprove(scope.row, 1)">
                  <el-icon><Check /></el-icon>
                  通过
                </el-button>
                <el-button type="danger" link size="small" @click="handleApprove(scope.row, 2)">
                  <el-icon><Close /></el-icon>
                  拒绝
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已审批" name="approved">
          <el-table :data="approvedData" stripe border v-loading="loading">
            <el-table-column prop="studentNo" label="学号" width="120" align="center" />
            <el-table-column prop="studentName" label="姓名" width="100" align="center" />
            <el-table-column prop="courseName" label="课程" align="center" />
            <el-table-column prop="originalScore" label="原成绩" width="100" align="center" />
            <el-table-column prop="requestedScore" label="申请成绩" width="100" align="center" />
            <el-table-column label="审批状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '已通过' : '已拒绝' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reason" label="修改原因" min-width="150" />
            <el-table-column prop="createTime" label="申请时间" width="180" align="center">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>

    <el-dialog
      v-model="applyDialogVisible"
      title="提交成绩修改申请"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="100px">
        <el-form-item label="学号" prop="studentNo">
          <el-autocomplete
            v-model="applyForm.studentNo"
            :fetch-suggestions="queryStudent"
            placeholder="请输入学号"
            @select="handleStudentSelect"
            value-key="studentNo"
            clearable
          />
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input v-model="applyForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select
            v-model="applyForm.courseId"
            placeholder="请选择课程"
            style="width: 100%"
            @change="handleCourseSelect"
            clearable
          >
            <el-option
              v-for="item in studentCourses"
              :key="item.courseId"
              :label="`${item.courseName} (成绩: ${item.score})`"
              :value="item.courseId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="当前成绩">
          <el-input v-model="applyForm.currentScore" disabled />
        </el-form-item>
        <el-form-item label="申请成绩" prop="requestedScore">
          <el-input-number
            v-model="applyForm.requestedScore"
            :min="0"
            :max="100"
            :precision="1"
            :step="1"
            placeholder="请输入申请的成绩"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="修改原因" prop="reason">
          <el-input
            v-model="applyForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入修改原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitApply">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Check,
  Close
} from '@element-plus/icons-vue'
import { applyApi, studentApi, scoreApi } from '../api'

const loading = ref(false)
const activeTab = ref('pending')
const pendingData = ref([])
const approvedData = ref([])
const pendingCount = ref(0)
const studentCourses = ref([])

const applyDialogVisible = ref(false)
const applyFormRef = ref(null)

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const applyForm = reactive({
  studentNo: '',
  studentName: '',
  courseId: null,
  currentScore: '',
  scoreId: null,
  requestedScore: null,
  reason: ''
})

const applyRules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  requestedScore: [{ required: true, message: '请输入申请成绩', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入修改原因', trigger: 'blur' }]
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

const getPendingCount = async () => {
  try {
    const res = await applyApi.getPendingCount()
    if (res.code === 200) {
      pendingCount.value = res.data
    }
  } catch (error) {
    console.error('获取待审批数量失败')
  }
}

const getList = async () => {
  loading.value = true
  try {
    // 获取待审批
    const pendingRes = await applyApi.getList({
      pageNum: 1,
      pageSize: 1000,
      status: 0
    })
    if (pendingRes.code === 200) {
      pendingData.value = pendingRes.data.records
    }

    // 获取已审批
    const approvedRes = await applyApi.getList({
      pageNum: 1,
      pageSize: 1000,
      status: 1
    })
    if (approvedRes.code === 200) {
      const approved1 = approvedRes.data.records
      const rejectedRes = await applyApi.getList({
        pageNum: 1,
        pageSize: 1000,
        status: 2
      })
      if (rejectedRes.code === 200) {
        approvedData.value = [...approved1, ...rejectedRes.data.records]
      }
    }

    pagination.total = pendingData.value.length + approvedData.value.length
  } catch (error) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  // 切换标签时刷新数据
  getList()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  getList()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
}

const handleApprove = (row, status) => {
  const message = status === 1 ? '确定要通过该申请吗？' : '确定要拒绝该申请吗？'
  ElMessageBox.confirm(message, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await applyApi.approve(row.applyId, status, '')
      if (res.code === 200) {
        ElMessage.success(status === 1 ? '审批通过' : '审批拒绝')
        getList()
        getPendingCount()
      } else {
        ElMessage.error(res.message || '审批失败')
      }
    } catch (error) {
      ElMessage.error('审批失败')
    }
  }).catch(() => {})
}

const handleAddApply = () => {
  applyForm.studentNo = ''
  applyForm.studentName = ''
  applyForm.courseId = null
  applyForm.currentScore = ''
  applyForm.scoreId = null
  applyForm.requestedScore = null
  applyForm.reason = ''
  studentCourses.value = []
  applyDialogVisible.value = true
}

const queryStudent = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  try {
    const res = await studentApi.getList({
      pageNum: 1,
      pageSize: 10,
      studentNo: queryString
    })
    if (res.code === 200) {
      cb(res.data.records)
    }
  } catch (error) {
    cb([])
  }
}

const handleStudentSelect = async (item) => {
  applyForm.studentName = item.studentName

  // 获取该学生的成绩列表
  try {
    const res = await scoreApi.getByStudent(item.studentId)
    if (res.code === 200) {
      // 只显示已录入的成绩
      studentCourses.value = res.data.filter(s => s.status === 1 && s.score !== null)
    }
  } catch (error) {
    ElMessage.error('获取学生成绩失败')
  }
}

const handleCourseSelect = (courseId) => {
  const course = studentCourses.value.find(item => item.courseId === courseId)
  if (course) {
    applyForm.currentScore = course.score
    applyForm.scoreId = course.scoreId
    applyForm.requestedScore = course.score
  }
}

const handleSubmitApply = async () => {
  if (!applyFormRef.value) return
  await applyFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          scoreId: applyForm.scoreId,
          requestedScore: applyForm.requestedScore,
          reason: applyForm.reason
        }
        const res = await applyApi.submit(data)
        if (res.code === 200) {
          ElMessage.success('申请提交成功')
          applyDialogVisible.value = false
          getList()
          getPendingCount()
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (error) {
        ElMessage.error('提交失败')
      }
    }
  })
}

onMounted(() => {
  getList()
  getPendingCount()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item {
  margin-top: 10px;
  margin-right: 40px;
}
</style>
