<template>
  <div class="score-input">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩录入</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="请选择课程"
            style="width: 250px"
            @change="handleCourseChange"
          >
            <el-option
              v-for="item in courseList"
              :key="item.courseId"
              :label="`${item.courseName} (${item.semester})`"
              :value="item.courseId"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="tableData"
        stripe
        border
        v-loading="loading"
        style="margin-bottom: 20px"
      >
        <el-table-column prop="studentNo" label="学号" width="120" align="center" />
        <el-table-column prop="studentName" label="姓名" width="100" align="center" />
        <el-table-column prop="className" label="班级" align="center" />
        <el-table-column label="成绩" width="150" align="center">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.score"
              :min="0"
              :max="100"
              :precision="1"
              :step="1"
              placeholder="请输入成绩"
              @change="handleScoreChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
              {{ scope.row.status === 1 ? '已录入' : '未录入' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleSave(scope.row)">
              <el-icon><Check /></el-icon>
              保存
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="text-align: right">
        <el-button type="primary" @click="handleBatchSave" :disabled="!searchForm.courseId">
          <el-icon><DocumentChecked /></el-icon>
          批量保存
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  Check,
  DocumentChecked
} from '@element-plus/icons-vue'
import { scoreApi, courseApi, studentApi } from '../api'

const loading = ref(false)
const courseList = ref([])
const tableData = ref([])
const originalData = ref([])

const searchForm = reactive({
  courseId: null
})

const getCourseList = async () => {
  try {
    const res = await courseApi.getAll()
    if (res.code === 200) {
      courseList.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取课程列表失败')
  }
}

const handleCourseChange = () => {
  // 清空表格数据
  tableData.value = []
  originalData.value = []
}

const handleSearch = async () => {
  if (!searchForm.courseId) {
    ElMessage.warning('请先选择课程')
    return
  }

  loading.value = true
  try {
    // 先获取该课程已录入的成绩
    const scoreRes = await scoreApi.getByCourse(searchForm.courseId)
    if (scoreRes.code === 200) {
      // 将已有的成绩数据映射
      const existingScores = scoreRes.data.map(item => ({
        studentId: item.studentId,
        studentNo: item.studentNo,
        studentName: item.studentName,
        className: item.className,
        courseId: searchForm.courseId,
        score: item.score,
        status: item.status,
        scoreId: item.scoreId
      }))
      tableData.value = existingScores
      originalData.value = JSON.parse(JSON.stringify(existingScores))
    }
  } catch (error) {
    ElMessage.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

const handleScoreChange = (row) => {
  // 标记为已修改
  row.modified = true
}

const handleSave = async (row) => {
  if (row.score === null || row.score === undefined) {
    ElMessage.warning('请输入成绩')
    return
  }

  const scoreData = {
    studentId: row.studentId,
    courseId: searchForm.courseId,
    score: row.score
  }

  if (row.scoreId) {
    scoreData.scoreId = row.scoreId
  }

  try {
    const res = await scoreApi.add(scoreData)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      row.status = 1
      // 更新原始数据
      const originalIndex = originalData.value.findIndex(item => item.studentId === row.studentId)
      if (originalIndex !== -1) {
        originalData.value[originalIndex] = JSON.parse(JSON.stringify(row))
      }
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleBatchSave = async () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('没有可保存的数据')
    return
  }

  // 找出修改过的数据
  const modifiedData = tableData.value.filter(item => {
    const original = originalData.value.find(orig => orig.studentId === item.studentId)
    return item.score !== null && item.score !== undefined && (!original || original.score !== item.score)
  })

  if (modifiedData.length === 0) {
    ElMessage.warning('没有修改的数据需要保存')
    return
  }

  try {
    // 逐个保存（因为批量保存可能有问题）
    let successCount = 0
    for (const row of modifiedData) {
      const scoreData = {
        studentId: row.studentId,
        courseId: searchForm.courseId,
        score: row.score
      }
      if (row.scoreId) {
        scoreData.scoreId = row.scoreId
      }

      const res = await scoreApi.add(scoreData)
      if (res.code === 200) {
        successCount++
        row.status = 1
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功保存 ${successCount} 条记录`)
      // 更新原始数据
      originalData.value = JSON.parse(JSON.stringify(tableData.value))
    }
  } catch (error) {
    ElMessage.error('批量保存失败')
  }
}

onMounted(() => {
  getCourseList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
