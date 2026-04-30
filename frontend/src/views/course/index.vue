<template>
  <div class="course-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程列表</span>
          <el-button type="primary" @click="handleAdd" v-if="isAdmin">
            <el-icon><Plus /></el-icon>
            新增课程
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="课程编号">
          <el-input v-model="queryForm.courseNo" placeholder="请输入课程编号" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input v-model="queryForm.courseName" placeholder="请输入课程名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="开课学期">
          <el-input v-model="queryForm.term" placeholder="例如：2023-2024-1" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="courseName" label="课程名称" width="150" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="period" label="学时" width="80" />
        <el-table-column prop="term" label="开课学期" width="120" />
        <el-table-column prop="teacherName" label="授课教师" width="100" />
        <el-table-column prop="studentCount" label="选课人数" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" v-if="isAdmin">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="课程编号" prop="courseNo">
          <el-input v-model="form.courseNo" placeholder="请输入课程编号" />
        </el-form-item>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="学分" prop="credit">
          <el-input-number v-model="form.credit" :min="0" :max="10" :precision="1" :step="0.5" />
        </el-form-item>
        <el-form-item label="学时" prop="period">
          <el-input-number v-model="form.period" :min="0" :max="200" />
        </el-form-item>
        <el-form-item label="开课学期" prop="term">
          <el-input v-model="form.term" placeholder="例如：2023-2024-1" />
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师" style="width: 100%" clearable>
            <el-option v-for="item in teacherList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input v-model="form.description" placeholder="请输入课程描述" type="textarea" :rows="3" />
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
import { useUserStore } from '@/stores/user'
import { getCoursePage, addCourse, updateCourse, deleteCourse } from '@/api/course'
import { getTeacherList } from '@/api/teacher'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isAdd = ref(true)
const total = ref(0)
const teacherList = ref([])

const queryForm = reactive({
  current: 1,
  size: 10,
  courseNo: '',
  courseName: '',
  term: ''
})

const tableData = ref([])

const form = reactive({
  id: null,
  courseNo: '',
  courseName: '',
  credit: 2.0,
  period: 32,
  term: '',
  teacherId: null,
  description: ''
})

const rules = {
  courseNo: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  term: [{ required: true, message: '请输入开课学期', trigger: 'blur' }]
}

const formRef = ref(null)

const dialogTitle = computed(() => isAdd.value ? '新增课程' : '编辑课程')

onMounted(() => {
  getTableData()
  getTeachers()
})

async function getTeachers() {
  const res = await getTeacherList()
  if (res.code === 200) {
    teacherList.value = res.data
  }
}

async function getTableData() {
  loading.value = true
  try {
    const params = {
      current: queryForm.current,
      size: queryForm.size
    }
    if (queryForm.courseNo) params.courseNo = queryForm.courseNo
    if (queryForm.courseName) params.courseName = queryForm.courseName
    if (queryForm.term) params.term = queryForm.term

    const res = await getCoursePage(params)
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
  queryForm.courseNo = ''
  queryForm.courseName = ''
  queryForm.term = ''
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
  form.courseNo = ''
  form.courseName = ''
  form.credit = 2.0
  form.period = 32
  form.term = ''
  form.teacherId = null
  form.description = ''
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const data = { ...form, status: 1 }
    let res
    if (isAdd.value) {
      res = await addCourse(data)
    } else {
      res = await updateCourse(data)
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
  await ElMessageBox.confirm('确定要删除该课程吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  const res = await deleteCourse(row.id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    getTableData()
  }
}
</script>

<style lang="scss" scoped>
.course-page {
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
