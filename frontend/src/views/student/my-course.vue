<template>
  <div class="my-course-page">
    <el-card>
      <template #header>
        <span>我的课程</span>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="courseNo" label="课程编号" width="120" />
        <el-table-column prop="courseName" label="课程名称" width="150" />
        <el-table-column prop="term" label="学期" width="120" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="teacherName" label="授课教师" width="100" />
        <el-table-column prop="selectTime" label="选课时间" width="180">
          <template #default="{ row }">
            {{ row.selectTime ? new Date(row.selectTime).toLocaleString() : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleCancel(row)">取消选课</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无选课记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCurrentStudentSelectedCourses, cancelCourse } from '@/api/studentCourse'

const loading = ref(false)
const tableData = ref([])

onMounted(() => {
  getTableData()
})

async function getTableData() {
  loading.value = true
  try {
    const res = await getCurrentStudentSelectedCourses()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } finally {
    loading.value = false
  }
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定要取消该课程吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  const res = await cancelCourse(row.courseId)
  if (res.code === 200) {
    ElMessage.success('取消选课成功')
    getTableData()
  }
}
</script>

<style lang="scss" scoped>
.my-course-page {
}
</style>
