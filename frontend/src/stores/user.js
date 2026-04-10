import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useUserStore = defineStore('user', () => {
  // State
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || null)

  // Getters
  const isAuthenticated = computed(() => !!token.value)
  const userRole = computed(() => user.value?.role || null)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const isTeacher = computed(() => user.value?.role === 'TEACHER')
  const isStudent = computed(() => user.value?.role === 'STUDENT')

  // Actions
  async function login(credentials) {
    try {
      const { expectedRole, ...loginData } = credentials
      const response = await api.post('/auth/login', loginData)
      const { token: authToken, user: userData } = response.data.data
      
      // 验证用户角色是否匹配选择的角色
      if (expectedRole && userData.role !== expectedRole) {
        return { 
          success: false, 
          message: `您不是${getRoleName(expectedRole)}身份，请选择正确的角色登录` 
        }
      }
      
      token.value = authToken
      user.value = userData
      localStorage.setItem('token', authToken)
      localStorage.setItem('user', JSON.stringify(userData))
      
      return { success: true, user: userData }
    } catch (error) {
      return { 
        success: false, 
        message: error.response?.data?.message || '登录失败，请检查用户名和密码' 
      }
    }
  }

  async function register(userData) {
    try {
      const response = await api.post('/auth/register', userData)
      return { success: true, data: response.data.data }
    } catch (error) {
      return { 
        success: false, 
        message: error.response?.data?.message || '注册失败' 
      }
    }
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function fetchUserProfile() {
    if (!token.value) return
    
    try {
      const response = await api.get('/users/me')
      user.value = response.data.data
      localStorage.setItem('user', JSON.stringify(user.value))
    } catch (error) {
      console.error('Failed to fetch user profile:', error)
      logout()
    }
  }

  // 初始化时从localStorage恢复用户信息
  function initUser() {
    const savedUser = localStorage.getItem('user')
    if (savedUser && token.value) {
      user.value = JSON.parse(savedUser)
    }
  }

  // 获取角色中文名
  function getRoleName(role) {
    const roleNames = {
      'STUDENT': '学生',
      'TEACHER': '教师',
      'ADMIN': '管理员'
    }
    return roleNames[role] || role
  }

  // 初始化
  initUser()

  return {
    user,
    token,
    isAuthenticated,
    userRole,
    isAdmin,
    isTeacher,
    isStudent,
    login,
    register,
    logout,
    fetchUserProfile,
    getRoleName
  }
})
