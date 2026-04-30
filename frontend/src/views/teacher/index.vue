<template>
  <div class="teacher-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>教师列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增教师
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="工号">
          <el-input v-model="queryForm.teacherNo" placeholder="请输入工号" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="queryForm.name" placeholder="请输入姓名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="queryForm.title" placeholder="请输入职称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="teacherNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 0 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="职称" width="100" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="email" label="邮箱" width="150" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPassword(row)">重置密码</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="工号" prop="teacherNo">
          <el-input v-model="form.teacherNo" placeholder="自动生成" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="0">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-select v-model="form.title" placeholder="请选择职称" style="width: 100%" clearable>
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
            <el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTeacherPage, addTeacher, updateTeacher, deleteTeacher } from '@/api/teacher'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isAdd = ref(true)
const total = ref(0)

const queryForm = reactive({
  current: 1,
  size: 10,
  teacherNo: '',
  name: '',
  title: ''
})

const tableData = ref([])

const form = reactive({
  id: null,
  teacherNo: '',
  name: '',
  gender: 1,
  title: '',
  phone: '',
  email: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const formRef = ref(null)

const dialogTitle = computed(() => isAdd.value ? '新增教师' : '编辑教师')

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
    if (queryForm.teacherNo) params.teacherNo = queryForm.teacherNo
    if (queryForm.name) params.name = queryForm.name
    if (queryForm.title) params.title = queryForm.title

    const res = await getTeacherPage(params)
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
  queryForm.teacherNo = ''
  queryForm.name = ''
  queryForm.title = ''
  handleSearch()
}

function handleAdd() {
  isAdd.value = true
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isAdd.value = false
  resetForm()
  Object.assign(form, row)
  dialogVisible.value = true
}

function resetForm() {
  form.id = null
  form.teacherNo = ''
  form.name = ''
  form.gender = 1
  form.title = ''
  form.phone = ''
  form.email = ''
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = { ...form, status: 1 }
    let res
    if (isAdd.value) {
      res = await addTeacher(data)
    } else {
      res = await updateTeacher(data)
    }
    if (res.code === 200) {
      ElMessage.success(isAdd.value ? '添加成功' : '更新成功')
      dialogVisible.value = false
      getTableData()
    }
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该教师吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  const res = await deleteTeacher(row.id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    getTableData()
  }
}

async function handleResetPassword(row) {
  await ElMessageBox.confirm('确定要重置该教师的密码吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  row.password = '123456'
  const res = await updateTeacher(row)
  if (res.code === 200) {
    ElMessage.success('密码已重置为 123456')
  }
}
</script>

<style lang="scss" scoped>
.teacher-page {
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
