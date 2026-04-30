import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/student/index.vue'),
        meta: { title: '学生管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'class',
        name: 'Class',
        component: () => import('@/views/class/index.vue'),
        meta: { title: '班级管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/index.vue'),
        meta: { title: '课程管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'teacher',
        name: 'Teacher',
        component: () => import('@/views/teacher/index.vue'),
        meta: { title: '教师管理', roles: ['ADMIN'] }
      },
      {
        path: 'score',
        name: 'Score',
        component: () => import('@/views/score/index.vue'),
        meta: { title: '成绩管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'score-apply',
        name: 'ScoreApply',
        component: () => import('@/views/score-apply/index.vue'),
        meta: { title: '成绩修改申请', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'my-course',
        name: 'MyCourse',
        component: () => import('@/views/student/my-course.vue'),
        meta: { title: '我的课程', roles: ['STUDENT'] }
      },
      {
        path: 'my-score',
        name: 'MyScore',
        component: () => import('@/views/student/my-score.vue'),
        meta: { title: '我的成绩', roles: ['STUDENT'] }
      },
      {
        path: 'my-apply',
        name: 'MyApply',
        component: () => import('@/views/student/my-apply.vue'),
        meta: { title: '我的申请', roles: ['STUDENT'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 学生成绩管理系统' : '学生成绩管理系统'

  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  if (to.meta.noAuth) {
    if (token && userStore.userInfo) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next('/login')
    return
  }

  if (to.meta.roles && to.meta.roles.length > 0) {
    const hasPermission = to.meta.roles.includes(userStore.userInfo?.roleCode)
    if (!hasPermission) {
      next('/dashboard')
      return
    }
  }

  next()
})

export default router
