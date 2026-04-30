<template>
  <div class="statistics">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩统计分析</span>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 14px; color: #666; margin-bottom: 10px">班级总数</div>
              <div style="font-size: 36px; font-weight: bold; color: #409EFF">
                {{ statistics.classCount || 0 }}
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 14px; color: #666; margin-bottom: 10px">学生总数</div>
              <div style="font-size: 36px; font-weight: bold; color: #67C23A">
                {{ statistics.studentCount || 0 }}
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 14px; color: #666; margin-bottom: 10px">课程总数</div>
              <div style="font-size: 36px; font-weight: bold; color: #E6A23C">
                {{ statistics.courseCount || 0 }}
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="text-align: center">
              <div style="font-size: 14px; color: #666; margin-bottom: 10px">待审批申请</div>
              <div style="font-size: 36px; font-weight: bold; color: #F56C6C">
                {{ statistics.pendingApplyCount || 0 }}
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-divider>班级成绩分布</el-divider>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="请选择课程"
            style="width: 300px"
            clearable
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
      </el-form>

      <div v-if="scoreDistribution.length > 0" class="distribution">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>成绩分段统计</span>
              </template>
              <el-table :data="scoreDistribution" stripe border>
                <el-table-column prop="range" label="分数段" align="center" />
                <el-table-column prop="count" label="人数" align="center" />
                <el-table-column label="占比" align="center">
                  <template #default="scope">
                    <el-progress
                      :percentage="getPercentage(scope.row.count, totalStudents)"
                      :stroke-width="20"
                      :text-inside="true"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>成绩等级分布</span>
              </template>
              <el-table :data="gradeDistribution" stripe border>
                <el-table-column prop="grade" label="等级" align="center" />
                <el-table-column prop="count" label="人数" align="center" />
                <el-table-column label="占比" align="center">
                  <template #default="scope">
                    <el-progress
                      :percentage="getPercentage(scope.row.count, totalStudents)"
                      :stroke-width="20"
                      :text-inside="true"
                      :color="getGradeColor(scope.row.grade)"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>

        <el-divider>详细成绩列表</el-divider>

        <el-table :data="courseScores" stripe border>
          <el-table-column prop="rank" label="排名" width="80" align="center">
            <template #default="scope">
              <el-tag :type="getRankType(scope.$index + 1)">
                {{ scope.$index + 1 }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="studentNo" label="学号" width="120" align="center" />
          <el-table-column prop="studentName" label="姓名" width="100" align="center" />
          <el-table-column prop="className" label="班级" align="center" />
          <el-table-column prop="score" label="成绩" width="100" align="center">
            <template #default="scope">
              <el-tag :type="getScoreType(scope.row.score)">
                {{ scope.row.score !== null ? scope.row.score : '-' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-empty v-else description="请选择课程查看统计信息" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import {
  classApi,
  studentApi,
  courseApi,
  scoreApi,
  applyApi
} from '../api'

const searchForm = reactive({
  courseId: null
})

const statistics = reactive({
  classCount: 0,
  studentCount: 0,
  courseCount: 0,
  pendingApplyCount: 0
})

const courseList = ref([])
const courseScores = ref([])
const totalStudents = ref(0)

const scoreDistribution = computed(() => {
  if (courseScores.value.length === 0) return []

  const ranges = [
    { range: '90-100', count: 0, min: 90, max: 100 },
    { range: '80-89', count: 0, min: 80, max: 89 },
    { range: '70-79', count: 0, min: 70, max: 79 },
    { range: '60-69', count: 0, min: 60, max: 69 },
    { range: '0-59', count: 0, min: 0, max: 59 }
  ]

  courseScores.value.forEach(item => {
    if (item.score !== null && item.score !== undefined) {
      const range = ranges.find(r => item.score >= r.min && item.score <= r.max)
      if (range) {
        range.count++
      }
    }
  })

  return ranges
})

const gradeDistribution = computed(() => {
  if (courseScores.value.length === 0) return []

  const grades = [
    { grade: '优秀(90-100)', count: 0, min: 90 },
    { grade: '良好(80-89)', count: 0, min: 80 },
    { grade: '中等(70-79)', count: 0, min: 70 },
    { grade: '及格(60-69)', count: 0, min: 60 },
    { grade: '不及格(<60)', count: 0, min: 0 }
  ]

  courseScores.value.forEach(item => {
    if (item.score !== null && item.score !== undefined) {
      let grade
      if (item.score >= 90) {
        grade = grades[0]
      } else if (item.score >= 80) {
        grade = grades[1]
      } else if (item.score >= 70) {
        grade = grades[2]
      } else if (item.score >= 60) {
        grade = grades[3]
      } else {
        grade = grades[4]
      }
      if (grade) {
        grade.count++
      }
    }
  })

  return grades
})

const getPercentage = (count, total) => {
  if (total === 0) return 0
  return Math.round((count / total) * 100)
}

const getRankType = (rank) => {
  if (rank === 1) return 'warning'
  if (rank === 2) return 'info'
  if (rank === 3) return 'danger'
  return ''
}

const getScoreType = (score) => {
  if (score === null || score === undefined) return 'info'
  if (score >= 90) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const getGradeColor = (grade) => {
  if (grade.includes('优秀')) return '#67C23A'
  if (grade.includes('良好')) return '#409EFF'
  if (grade.includes('中等')) return '#E6A23C'
  if (grade.includes('及格')) return '#909399'
  return '#F56C6C'
}

const getCourseList = async () => {
  try {
    const res = await courseApi.getAll()
    if (res.code === 200) {
      courseList.value = res.data
    }
  } catch (error) {
    console.error('获取课程列表失败')
  }
}

const handleCourseChange = async () => {
  if (!searchForm.courseId) {
    courseScores.value = []
    totalStudents.value = 0
    return
  }

  try {
    const res = await scoreApi.getByCourse(searchForm.courseId)
    if (res.code === 200) {
      // 按成绩降序排序
      courseScores.value = res.data
        .filter(item => item.score !== null)
        .sort((a, b) => b.score - a.score)
      totalStudents.value = courseScores.value.length
    }
  } catch (error) {
    console.error('获取课程成绩失败')
  }
}

const loadStatistics = async () => {
  try {
    // 获取班级数量
    const classRes = await classApi.getList({ pageNum: 1, pageSize: 1 })
    if (classRes.code === 200) {
      statistics.classCount = classRes.data.total
    }

    // 获取学生数量
    const studentRes = await studentApi.getList({ pageNum: 1, pageSize: 1 })
    if (studentRes.code === 200) {
      statistics.studentCount = studentRes.data.total
    }

    // 获取课程数量
    const courseRes = await courseApi.getList({ pageNum: 1, pageSize: 1 })
    if (courseRes.code === 200) {
      statistics.courseCount = courseRes.data.total
    }

    // 获取待审批数量
    const pendingRes = await applyApi.getPendingCount()
    if (pendingRes.code === 200) {
      statistics.pendingApplyCount = pendingRes.data
    }
  } catch (error) {
    console.error('获取统计数据失败')
  }
}

onMounted(() => {
  loadStatistics()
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

.distribution {
  margin-top: 20px;
}
</style>
