<template>
  <div class="score-query">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>学生成绩查询</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="学号">
          <el-input v-model="searchForm.studentNo" placeholder="请输入学号" style="width: 200px">
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>

      <div v-if="studentInfo" class="student-info">
        <el-descriptions title="学生基本信息" :column="4" border>
          <el-descriptions-item label="学号">{{ studentInfo.student.studentNo }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ studentInfo.student.studentName }}</el-descriptions-item>
          <el-descriptions-item label="性别">
            {{ studentInfo.student.gender === 'M' ? '男' : '女' }}
          </el-descriptions-item>
          <el-descriptions-item label="班级">{{ studentInfo.student.className }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ studentInfo.student.major }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ studentInfo.student.grade }}</el-descriptions-item>
        </el-descriptions>

        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="6">
            <el-card shadow="hover">
              <div style="text-align: center">
                <div style="font-size: 14px; color: #666; margin-bottom: 10px">GPA</div>
                <div style="font-size: 32px; font-weight: bold; color: #409EFF">
                  {{ studentInfo.gpa }}
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div style="text-align: center">
                <div style="font-size: 14px; color: #666; margin-bottom: 10px">班级排名</div>
                <div style="font-size: 32px; font-weight: bold; color: #67C23A">
                  {{ studentInfo.rank }} / {{ studentInfo.classTotal }}
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div style="text-align: center">
                <div style="font-size: 14px; color: #666; margin-bottom: 10px">平均分</div>
                <div style="font-size: 32px; font-weight: bold; color: #E6A23C">
                  {{ studentInfo.averageScore }}
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div style="text-align: center">
                <div style="font-size: 14px; color: #666; margin-bottom: 10px">已修课程数</div>
                <div style="font-size: 32px; font-weight: bold; color: #909399">
                  {{ studentInfo.validCount }}
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-divider>成绩详情</el-divider>

        <el-table :data="studentInfo.scores" stripe border>
          <el-table-column prop="courseNo" label="课程编号" width="100" align="center" />
          <el-table-column prop="courseName" label="课程名称" min-width="150" />
          <el-table-column prop="credit" label="学分" width="80" align="center" />
          <el-table-column prop="semester" label="开课学期" width="150" align="center" />
          <el-table-column prop="score" label="成绩" width="80" align="center">
            <template #default="scope">
              <el-tag :type="getScoreType(scope.row.score)">
                {{ scope.row.score !== null ? scope.row.score : '-' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="gpa" label="GPA点" width="80" align="center">
            <template #default="scope">
              {{ scope.row.gpa || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
                {{ scope.row.status === 1 ? '已录入' : '未录入' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-empty v-else description="请输入学号查询学生成绩" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { scoreApi } from '../api'

const searchForm = reactive({
  studentNo: ''
})

const studentInfo = ref(null)

const getScoreType = (score) => {
  if (score === null || score === undefined) return 'info'
  if (score >= 90) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const handleSearch = async () => {
  if (!searchForm.studentNo) {
    ElMessage.warning('请输入学号')
    return
  }

  try {
    // 先通过学号获取学生ID
    const studentRes = await scoreApi.getByStudentNo(searchForm.studentNo)
    if (studentRes.code !== 200 || studentRes.data.length === 0) {
      ElMessage.error('未找到该学生')
      studentInfo.value = null
      return
    }

    // 获取学生详情（包含GPA和排名）
    const studentId = studentRes.data[0].studentId
    const detailRes = await scoreApi.getStudentDetail(studentId)
    if (detailRes.code === 200) {
      studentInfo.value = detailRes.data
    } else {
      ElMessage.error(detailRes.message || '获取学生信息失败')
    }
  } catch (error) {
    ElMessage.error('查询失败')
  }
}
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

.student-info {
  margin-top: 20px;
}
</style>
