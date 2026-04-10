<template>
  <div class="auth-container">
    <!-- 背景图片 -->
    <div class="background-image"></div>
    
    <!-- 双面板卡片 -->
    <div class="auth-card">
      <!-- 左侧面板 - 登录 -->
      <div class="panel left-panel" :class="{ active: isLoginActive }">
        <div class="panel-content">
          <h2>用户登录</h2>
          
          <!-- 角色选择标签 -->
          <div class="role-tabs">
            <div 
              class="role-tab" 
              :class="{ active: loginRole === 'STUDENT' }"
              @click="loginRole = 'STUDENT'"
            >
              <el-icon><User /></el-icon>
              <span>学生</span>
            </div>
            <div 
              class="role-tab" 
              :class="{ active: loginRole === 'TEACHER' }"
              @click="loginRole = 'TEACHER'"
            >
              <el-icon><Reading /></el-icon>
              <span>教师</span>
            </div>
            <div 
              class="role-tab" 
              :class="{ active: loginRole === 'ADMIN' }"
              @click="loginRole = 'ADMIN'"
            >
              <el-icon><Setting /></el-icon>
              <span>管理员</span>
            </div>
          </div>
          
          <el-form 
            ref="loginFormRef" 
            :model="loginForm" 
            :rules="loginRules" 
            class="auth-form"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="loginForm.username" 
                placeholder="用户名"
                class="custom-input"
                :prefix-icon="User"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="密码"
                class="custom-input"
                show-password
                :prefix-icon="Lock"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            
            <el-button 
              type="primary" 
              class="auth-button"
              :loading="loginLoading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form>
        </div>
        
        <!-- 切换到登录的遮罩 -->
        <div class="overlay" @click="togglePanel">
          <div class="overlay-content">
            <h3>欢迎回来!</h3>
            <p>已有账号？点击登录</p>
            <button class="ghost-button">去登录</button>
          </div>
        </div>
      </div>
      
      <!-- 右侧面板 - 注册 -->
      <div class="panel right-panel" :class="{ active: !isLoginActive }">
        <div class="panel-content">
          <h2>用户注册</h2>
          
          <!-- 注册角色选择（只有学生和教师） -->
          <div class="role-tabs">
            <div 
              class="role-tab" 
              :class="{ active: registerForm.role === 'STUDENT' }"
              @click="registerForm.role = 'STUDENT'"
            >
              <el-icon><User /></el-icon>
              <span>学生</span>
            </div>
            <div 
              class="role-tab" 
              :class="{ active: registerForm.role === 'TEACHER' }"
              @click="registerForm.role = 'TEACHER'"
            >
              <el-icon><Reading /></el-icon>
              <span>教师</span>
            </div>
          </div>
          
          <el-form 
            ref="registerFormRef" 
            :model="registerForm" 
            :rules="registerRules" 
            class="auth-form"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="registerForm.username" 
                placeholder="用户名"
                class="custom-input"
                :prefix-icon="User"
              />
            </el-form-item>
            
            <el-form-item prop="email">
              <el-input 
                v-model="registerForm.email" 
                placeholder="邮箱"
                class="custom-input"
                :prefix-icon="Message"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="registerForm.password" 
                type="password" 
                placeholder="密码（至少8位）"
                class="custom-input"
                show-password
                :prefix-icon="Lock"
              />
            </el-form-item>
            
            <el-button 
              type="primary" 
              class="auth-button"
              :loading="registerLoading"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form>
        </div>
        
        <!-- 切换到注册的遮罩 -->
        <div class="overlay" @click="togglePanel">
          <div class="overlay-content">
            <h3>欢迎来到学习平台!</h3>
            <p>还没有账号？点击注册</p>
            <button class="ghost-button">去注册</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Reading, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const isLoginActive = ref(true)
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const loginLoading = ref(false)
const registerLoading = ref(false)
const loginRole = ref('STUDENT')

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  role: 'STUDENT'
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名3-50个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码至少8位', trigger: 'blur' }
  ]
}

const togglePanel = () => {
  isLoginActive.value = !isLoginActive.value
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true
      const result = await userStore.login({
        ...loginForm,
        expectedRole: loginRole.value
      })
      loginLoading.value = false
      
      if (result.success) {
        // 根据角色跳转到不同页面
        const role = result.user?.role || loginRole.value
        ElMessage.success('登录成功')
        
        if (role === 'ADMIN') {
          router.push('/admin/dashboard')
        } else if (role === 'TEACHER') {
          router.push('/teacher/dashboard')
        } else {
          router.push('/dashboard')
        }
      } else {
        ElMessage.error(result.message)
      }
    }
  })
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true
      const result = await userStore.register(registerForm)
      registerLoading.value = false
      
      if (result.success) {
        ElMessage.success('注册成功，请登录')
        isLoginActive.value = true
        // 切换到对应角色的登录
        loginRole.value = registerForm.role
      } else {
        ElMessage.error(result.message)
      }
    }
  })
}
</script>


<style lang="scss" scoped>
.auth-container {
  position: relative;
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.background-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: url('/images/login.png') center/cover no-repeat;
  z-index: 0;
}

.auth-card {
  position: relative;
  display: flex;
  width: 850px;
  height: 520px;
  background: transparent;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.3);
  z-index: 1;
}

.panel {
  position: relative;
  width: 50%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.6s ease-in-out;
}

.left-panel {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  
  &.active .overlay {
    opacity: 0;
    pointer-events: none;
  }
  
  &:not(.active) .panel-content {
    opacity: 0;
    pointer-events: none;
  }
}

.right-panel {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  
  &.active .overlay {
    opacity: 0;
    pointer-events: none;
  }
  
  &:not(.active) .panel-content {
    opacity: 0;
    pointer-events: none;
  }
}

.panel-content {
  width: 300px;
  text-align: center;
  transition: opacity 0.3s ease;
  
  h2 {
    font-size: 26px;
    font-weight: 500;
    margin-bottom: 20px;
    color: #fff;
  }
}

/* 角色选择标签样式 */
.role-tabs {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 20px;
}

.role-tab {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
  color: rgba(255, 255, 255, 0.8);
  
  .el-icon {
    font-size: 20px;
    margin-bottom: 4px;
  }
  
  span {
    font-size: 12px;
  }
  
  &:hover {
    background: rgba(255, 255, 255, 0.3);
  }
  
  &.active {
    background: rgba(26, 154, 154, 0.9);
    color: #fff;
    box-shadow: 0 4px 15px rgba(26, 154, 154, 0.4);
  }
}

.auth-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
  
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.95);
    border-radius: 25px;
    padding: 8px 20px;
    box-shadow: none;
    border: 1px solid #e0e0e0;
    
    &:hover, &.is-focus {
      box-shadow: none;
      border-color: #1a9a9a;
    }
  }
  
  :deep(.el-input__inner) {
    font-size: 14px;
    color: #666;
    
    &::placeholder {
      color: #999;
    }
  }
  
  :deep(.el-input__prefix) {
    color: #1a9a9a;
  }
}

.auth-button {
  width: 160px;
  height: 45px;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #1a9a9a 0%, #2d7d7d 100%);
  border: none;
  margin-top: 10px;
  
  &:hover {
    background: linear-gradient(135deg, #2d7d7d 0%, #1a9a9a 100%);
  }
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(26, 154, 154, 0.85);
  backdrop-filter: blur(5px);
  cursor: pointer;
  transition: opacity 0.3s ease;
}

.overlay-content {
  text-align: center;
  color: #fff;
  
  h3 {
    font-size: 24px;
    margin-bottom: 15px;
  }
  
  p {
    font-size: 14px;
    margin-bottom: 25px;
    opacity: 0.9;
  }
}

.ghost-button {
  padding: 12px 45px;
  border-radius: 25px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 1px;
  background: transparent;
  border: 2px solid #fff;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: #fff;
    color: #1a9a9a;
  }
}

@media (max-width: 768px) {
  .auth-card {
    flex-direction: column;
    width: 90%;
    height: auto;
    min-height: 650px;
  }
  
  .panel {
    width: 100%;
    min-height: 325px;
  }
  
  .role-tabs {
    flex-wrap: wrap;
  }
}
</style>
