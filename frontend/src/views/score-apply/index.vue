<template>
  <div class="score-apply-page">
    <el-card>
      <template #header>
        <span>成绩修改申请列表</span>
      </template>

      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="通过" :value="1" />
            <el-option label="驳回" :value="2" />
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
        <el-table-column prop="auditRemark" label="审批备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleApprove(row)">通过</el-button>
              <el-button type="warning" link @click="handleReject(row)">驳回</el-button>
            </template>
            <template v-else>
              <el-button type="primary" link @click="handleView(row)">查看</el-button>
            </template>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学号">
          <el-input v-model="form.studentNo" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程">
          <el-input v-model="form.courseName" disabled />
        </el-form-item>
        <el-form-item label="原成绩">
          <el-input v-model="form.originalScore" disabled />
        </el-form-item>
        <el-form-item label="申请成绩">
          <el-input v-model="form.applyScore" disabled />
        </el-form-item>
        <el-form-item label="申请原因">
          <el-input v-model="form.reason" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="审批备注" v-if="isAudit">
          <el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="请输入审批备注" />
        </el-form-item>
        <el-form-item label="审批备注" v-else>
          <el-input v-model="form.auditRemark" type="textarea" :rows="3" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button v-if="isAudit" type="success" @click="submitApprove" :loading="submitLoading">通过</el-button>
        <el-button v-if="isAudit" type="warning" @click="submitReject" :loading="submitLoading">驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getApplyPage, approve, reject } from '@/api/scoreApply'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isAudit = ref(false)
const total = ref(0)
const auditRemark = ref('')

const queryForm = reactive({
  current: 1,
  size: 10,
  status: null
})

const tableData = ref([])

const form = reactive({
  id: null,
  studentNo: '',
  studentName: '',
  courseName: '',
  originalScore: null,
  applyScore: null,
  reason: '',
  auditRemark: '',
  status: null
})

const dialogTitle = computed(() => isAudit.value ? '审批申请' : '查看详情')

onMounted(() => {
  getTableData()
})

async function getTableData() {
  loading.value = true
  try {
    const params = {
      current: queryForm.current,
      size: queryForm.size
    }
    if (queryForm.status !== null) params.status = queryForm.status

    const res = await getApplyPage(params)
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
  queryForm.status = null
  handleSearch()
}

function handleApprove(row) {
  isAudit.value = true
  Object.assign(form, row)
  auditRemark.value = ''
  dialogVisible.value = true
}

function handleReject(row) {
  isAudit.value = true
  Object.assign(form, row)
  auditRemark.value = ''
  dialogVisible.value = true
}

function handleView(row) {
  isAudit.value = false
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submitApprove() {
  await ElMessageBox.confirm('确定要通过该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  submitLoading.value = true
  try {
    const res = await approve(form.id, auditRemark.value)
    if (res.code === 200) {
      ElMessage.success('审批通过')
      dialogVisible.value = false
      getTableData()
    }
  } finally {
    submitLoading.value = false
  }
}

async function submitReject() {
  await ElMessageBox.confirm('确定要驳回该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  submitLoading.value = true
  try {
    const res = await reject(form.id, auditRemark.value)
    if (res.code === 200) {
      ElMessage.success('已驳回')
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
.score-apply-page {
  .search-form {
    margin-bottom: 20px;
  }
}
</style>
