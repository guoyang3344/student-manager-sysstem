import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo, logout } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isAdmin = computed(() => userInfo.value?.roleCode === 'ADMIN')
  const isTeacher = computed(() => userInfo.value?.roleCode === 'TEACHER')
  const isStudent = computed(() => userInfo.value?.roleCode === 'STUDENT')

  async function handleLogin(loginForm) {
    const res = await login(loginForm)
    if (res.code === 200) {
      token.value = res.data.token
      userInfo.value = res.data.user
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data.user))
    }
    return res
  }

  async function fetchUserInfo() {
    if (!token.value) return
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    }
    return res
  }

  async function handleLogout() {
    await logout()
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isAdmin,
    isTeacher,
    isStudent,
    handleLogin,
    fetchUserInfo,
    handleLogout
  }
})
