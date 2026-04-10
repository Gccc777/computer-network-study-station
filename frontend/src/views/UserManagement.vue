<template>
  <div class="user-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button
              class="back-button"
              text
              type="primary"
              :icon="ArrowLeft"
              @click="goBack"
            >
              返回
            </el-button>
            <span class="title">用户管理</span>
            <el-tag v-if="isUsingMockData" type="warning" size="small" style="margin-left: 12px">
              模拟数据
            </el-tag>
            <el-tag v-else type="success" size="small" style="margin-left: 12px">
              数据库数据
            </el-tag>
          </div>
          <el-button type="primary" @click="showAddDialog = true" :icon="Plus">
            添加用户
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、邮箱..."
          clearable
          style="width: 300px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="selectedRole"
          placeholder="筛选角色"
          clearable
          @change="handleRoleFilter"
          style="width: 150px"
        >
          <el-option label="全部角色" value="" />
          <el-option label="学生" value="STUDENT" />
          <el-option label="教师" value="TEACHER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-button @click="handleSearch" :icon="Search">搜索</el-button>
        <el-button @click="resetSearch" :icon="Refresh">重置</el-button>
      </div>

      <!-- 用户表格 -->
      <el-table
        :data="users"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px"
      >
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column label="姓名" width="150">
          <template #default="{ row }">
            {{ row.firstName || '' }} {{ row.lastName || '' }}
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">
              {{ getRoleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'danger'">
              {{ row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :src="row.avatar" :size="40">
              {{ row.username?.charAt(0).toUpperCase() }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="viewUser(row)"
              :icon="View"
            >
              查看
            </el-button>
            <el-button
              type="warning"
              size="small"
              @click="editUser(row)"
              :icon="Edit"
            >
              编辑
            </el-button>
            <el-button
              :type="row.enabled ? 'danger' : 'success'"
              size="small"
              @click="toggleUserStatus(row)"
            >
              {{ row.enabled ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="用户详情"
      width="600px"
    >
      <el-descriptions v-if="currentUser" :column="2" border>
        <el-descriptions-item label="用户ID">{{ currentUser.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="getRoleType(currentUser.role)">
            {{ getRoleName(currentUser.role) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="姓">{{ currentUser.firstName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="名">{{ currentUser.lastName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.enabled ? 'success' : 'danger'">
            {{ currentUser.enabled ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="头像">
          <el-avatar :src="currentUser.avatar" :size="60">
            {{ currentUser.username?.charAt(0).toUpperCase() }}
          </el-avatar>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button type="primary" @click="editUser(currentUser)">编辑</el-button>
      </template>
    </el-dialog>

    <!-- 编辑用户对话框 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑用户"
      width="500px"
    >
      <el-form
        v-if="editForm"
        :model="editForm"
        :rules="editRules"
        ref="editFormRef"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="姓" prop="firstName">
          <el-input v-model="editForm.firstName" />
        </el-form-item>
        <el-form-item label="名" prop="lastName">
          <el-input v-model="editForm.lastName" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="editForm.role" style="width: 100%">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 添加用户对话框 -->
    <el-dialog
      v-model="showAddDialog"
      title="添加用户"
      width="500px"
    >
      <el-alert
        title="提示"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        当前系统暂不支持直接添加用户，请引导用户通过注册页面自行注册。
      </el-alert>
      <template #footer>
        <el-button type="primary" @click="showAddDialog = false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search, Refresh, Plus, View, Edit, ArrowLeft
} from '@element-plus/icons-vue'
import api from '@/utils/api'

const router = useRouter()

// 数据
const users = ref([])
const loading = ref(false)
const saving = ref(false)
const searchKeyword = ref('')
const selectedRole = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const isUsingMockData = ref(false) // 标记是否使用模拟数据

// 对话框
const showDetailDialog = ref(false)
const showEditDialog = ref(false)
const showAddDialog = ref(false)
const currentUser = ref(null)
const editForm = ref(null)
const editFormRef = ref(null)

// 表单验证规则
const editRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// 加载用户列表
async function loadUsers() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }

    let url = '/users'
    
    // 如果有搜索关键词
    if (searchKeyword.value.trim()) {
      url = '/users/search'
      params.keyword = searchKeyword.value.trim()
    }
    // 如果有角色筛选
    else if (selectedRole.value) {
      url = `/users/role/${selectedRole.value}`
    }

    const response = await api.get(url, { params })
    
    console.log('📡 API响应:', response)
    console.log('📊 响应数据:', response.data)
    
    // 后端返回的是 code: 200，而不是 success: true
    if (response.data.code === 200) {
      const pageData = response.data.data
      console.log('📄 分页数据:', pageData)
      
      // 后端返回的data就是Page对象，包含content数组
      users.value = pageData.content || []
      total.value = pageData.totalElements || 0
      
      // 处理enabled字段（MySQL的TINYINT(1)可能返回0x01这样的Buffer）
      users.value = users.value.map(user => ({
        ...user,
        enabled: user.enabled === true || user.enabled === 1 || user.enabled === '1'
      }))
      
      isUsingMockData.value = false
      console.log('✅ 成功从数据库加载用户:', users.value.length, '条')
      console.log('👥 用户列表:', users.value)
    } else {
      console.warn('⚠️ API返回错误:', response.data)
      throw new Error(response.data.message || '加载失败')
    }
  } catch (error) {
    console.error('❌ 加载用户列表失败，使用模拟数据:', error.response?.data || error.message)
    ElMessage.warning('无法连接到服务器，显示模拟数据')
    
    // 使用模拟数据
    isUsingMockData.value = true
    users.value = generateMockUsers()
    total.value = users.value.length
  } finally {
    loading.value = false
  }
}

// 生成模拟数据
function generateMockUsers() {
  const roles = ['STUDENT', 'TEACHER', 'ADMIN']
  const mockUsers = []
  
  for (let i = 1; i <= 20; i++) {
    mockUsers.push({
      id: `user-${i}`,
      username: `user${i}`,
      email: `user${i}@example.com`,
      firstName: `姓${i}`,
      lastName: `名${i}`,
      role: roles[i % 3],
      enabled: i % 5 !== 0, // 每5个有一个禁用
      avatar: `https://api.dicebear.com/7.x/avataaars/svg?seed=user${i}`
    })
  }
  
  return mockUsers
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  loadUsers()
}

// 角色筛选
function handleRoleFilter() {
  currentPage.value = 1
  loadUsers()
}

// 重置搜索
function resetSearch() {
  searchKeyword.value = ''
  selectedRole.value = ''
  currentPage.value = 1
  loadUsers()
}

// 分页
function handlePageChange(page) {
  currentPage.value = page
  loadUsers()
}

function handleSizeChange(size) {
  pageSize.value = size
  currentPage.value = 1
  loadUsers()
}

// 返回上一页/管理员首页
function goBack() {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/admin/dashboard')
  }
}

// 查看用户
function viewUser(user) {
  currentUser.value = user
  showDetailDialog.value = true
}

// 编辑用户
function editUser(user) {
  showDetailDialog.value = false
  currentUser.value = user
  editForm.value = {
    id: user.id,
    username: user.username,
    email: user.email,
    firstName: user.firstName || '',
    lastName: user.lastName || '',
    role: user.role
  }
  showEditDialog.value = true
}

// 保存用户
async function saveUser() {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      // 更新用户资料
      const profileResponse = await api.put(
        `/users/${editForm.value.id}/profile`,
        {
          email: editForm.value.email,
          firstName: editForm.value.firstName,
          lastName: editForm.value.lastName
        }
      )
      
      // 如果角色改变，更新角色
      if (editForm.value.role !== currentUser.value.role) {
        await api.put(
          `/users/${editForm.value.id}/role`,
          null,
          { params: { role: editForm.value.role } }
        )
      }
      
      ElMessage.success('用户信息更新成功')
      showEditDialog.value = false
      loadUsers()
    } catch (error) {
      console.error('更新用户失败:', error)
      ElMessage.error(error.response?.data?.message || '更新用户失败')
    } finally {
      saving.value = false
    }
  })
}

// 切换用户状态
async function toggleUserStatus(user) {
  const action = user.enabled ? '禁用' : '启用'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}用户 ${user.username} 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    try {
      await api.put(
        `/users/${user.id}/enabled`,
        null,
        { params: { enabled: !user.enabled } }
      )
      
      ElMessage.success(`用户已${action}`)
      loadUsers()
    } catch (error) {
      console.error(`${action}用户失败:`, error)
      ElMessage.error(error.response?.data?.message || `${action}用户失败`)
    }
  } catch {
    // 用户取消操作
  }
}

// 辅助函数
function getRoleName(role) {
  const names = {
    'STUDENT': '学生',
    'TEACHER': '教师',
    'ADMIN': '管理员'
  }
  return names[role] || role
}

function getRoleType(role) {
  const types = {
    'STUDENT': 'primary',
    'TEACHER': 'success',
    'ADMIN': 'danger'
  }
  return types[role] || ''
}

// 生命周期
onMounted(() => {
  loadUsers()
})
</script>

<style lang="scss" scoped>
.user-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .header-left {
    display: flex;
    align-items: center;
  }
  
  .back-button {
    margin-right: 12px;
  }
  
  .title {
    font-size: 18px;
    font-weight: 600;
  }
}

.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
