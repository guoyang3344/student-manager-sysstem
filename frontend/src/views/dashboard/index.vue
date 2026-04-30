<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in cards" :key="item.title">
        <el-card class="box-card" shadow="hover">
          <div class="card-content">
            <div class="card-icon" :style="{ background: item.color }">
              <el-icon :size="32" color="#fff">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="card-info">
              <div class="card-value">{{ item.value }}</div>
              <div class="card-title">{{ item.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <el-button type="primary" @click="goTo('/student')">学生管理</el-button>
          <el-button type="success" @click="goTo('/course')">课程管理</el-button>
          <el-button type="warning" @click="goTo('/score')">成绩管理</el-button>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户信息</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名">{{ userInfo?.username }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ userInfo?.name }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag :type="roleTagType">{{ roleName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag type="success">正常</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)

const roleTagType = computed(() => {
  const code = userInfo.value?.roleCode
  if (code === 'ADMIN') return 'danger'
  if (code === 'TEACHER') return 'warning'
  return 'info'
})

const roleName = computed(() => {
  const code = userInfo.value?.roleCode
  if (code === 'ADMIN') return '管理员'
  if (code === 'TEACHER') return '教师'
  if (code === 'STUDENT') return '学生'
  return '未知'
})

const cards = ref([
  { title: '学生管理', value: '-', icon: 'User', color: '#409eff' },
  { title: '课程管理', value: '-', icon: 'Reading', color: '#67c23a' },
  { title: '成绩管理', value: '-', icon: 'Document', color: '#e6a23c' },
  { title: '用户管理', value: '-', icon: 'UserFilled', color: '#f56c6c' }
])

function goTo(path) {
  router.push(path)
}
</script>

<style lang="scss" scoped>
.dashboard {
  .box-card {
    margin-bottom: 20px;
  }

  .card-content {
    display: flex;
    align-items: center;

    .card-icon {
      width: 70px;
      height: 70px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .card-info {
      margin-left: 20px;

      .card-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }

      .card-title {
        font-size: 14px;
        color: #999;
        margin-top: 5px;
      }
    }
  }

  .mt-20 {
    margin-top: 20px;
  }
}
</style>
