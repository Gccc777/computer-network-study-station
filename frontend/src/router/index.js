import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/knowledge-graph',
    name: 'KnowledgeGraph',
    component: () => import('@/views/KnowledgeGraphView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/knowledge-graph/:courseId',
    name: 'KnowledgeGraphCourse',
    component: () => import('@/views/KnowledgeGraphView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/courses',
    name: 'Courses',
    component: () => import('@/views/CoursesView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/courses/:courseId',
    name: 'CourseDetail',
    component: () => import('@/views/CourseDetailView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/experiments',
    name: 'Experiments',
    component: () => import('@/views/ExperimentsView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/experiments/:id',
    name: 'ExperimentDetail',
    component: () => import('@/views/ExperimentDetailView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/experiments/:id/submit',
    name: 'ExperimentSubmit',
    component: () => import('@/views/ExperimentSubmitView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/experiments/:experimentId/submissions',
    name: 'ExperimentSubmissions',
    component: () => import('@/views/ExperimentSubmissionsView.vue'),
    meta: { requiresAuth: true, roles: ['TEACHER', 'ADMIN'] }
  },
  {
    path: '/submissions/:submissionId/result',
    name: 'SubmissionResult',
    component: () => import('@/views/SubmissionResultView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/teacher/submissions/:submissionId',
    name: 'TeacherSubmission',
    component: () => import('@/views/TeacherSubmissionView.vue'),
    meta: { requiresAuth: true, roles: ['TEACHER', 'ADMIN'] }
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/teacher/dashboard',
    name: 'TeacherDashboard',
    component: () => import('@/views/TeacherDashboard.vue'),
    meta: { requiresAuth: true, roles: ['TEACHER'] }
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/AdminDashboard.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/system-settings',
    name: 'AdminSystemSettings',
    component: () => import('@/views/AdminSystemSettings.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/admin/system-logs',
    name: 'AdminSystemLogs',
    component: () => import('@/views/AdminSystemLogs.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  },
  {
    path: '/teacher/analytics',
    name: 'TeacherAnalytics',
    component: () => import('@/views/TeacherAnalytics.vue'),
    meta: { requiresAuth: true, roles: ['TEACHER', 'ADMIN'] }
  },
  {
    path: '/admin/users',
    name: 'UserManagement',
    component: () => import('@/views/UserManagement.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const isAuthenticated = userStore.isAuthenticated
  const userRole = userStore.userRole

  // 检查是否需要认证
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
    return
  }

  // 检查角色权限
  if (to.meta.roles && to.meta.roles.length > 0) {
    if (!userRole || !to.meta.roles.includes(userRole)) {
      // 用户角色不匹配，重定向到对应的dashboard
      if (userRole === 'TEACHER') {
        next('/teacher/dashboard')
      } else if (userRole === 'ADMIN') {
        next('/admin/dashboard')
      } else {
        next('/dashboard')
      }
      return
    }
  }

  // 已登录用户访问登录/注册页面，重定向到对应dashboard
  if (!to.meta.requiresAuth && isAuthenticated && (to.path === '/login' || to.path === '/register')) {
    if (userRole === 'TEACHER') {
      next('/teacher/dashboard')
    } else if (userRole === 'ADMIN') {
      next('/admin/dashboard')
    } else {
      next('/dashboard')
    }
    return
  }

  next()
})

export default router
