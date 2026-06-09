import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/profile',
    children: [
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人信息', requiresAuth: true }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { title: '会员管理', requiresAuth: true, role: 'ROLE_ADMIN' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 —— Token 校验 + 权限拦截
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 会员管理系统` : '会员管理系统'

  const token = localStorage.getItem('token')

  // 已登录用户访问登录页 → 重定向到首页
  if (to.path === '/login' && token) {
    return next('/profile')
  }

  // 需要认证的页面
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      return next('/login')
    }
    // 角色权限检查
    if (to.meta.role) {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      if (userInfo.role !== to.meta.role && userInfo.role !== 'ROLE_ADMIN') {
        ElMessage?.error('没有权限访问此页面')
        return next('/profile')
      }
    }
  }

  next()
})

export default router
