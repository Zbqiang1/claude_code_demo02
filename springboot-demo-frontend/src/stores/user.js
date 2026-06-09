import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi } from '@/api/auth'
import { updateUser as updateUserApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // ==================== 状态 ====================
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  // ==================== 计算属性 ====================
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ROLE_ADMIN')
  const username = computed(() => userInfo.value?.username || '')

  // ==================== 方法 ====================

  /**
   * 登录
   */
  async function loginAction(loginForm) {
    const res = await loginApi({
      username: loginForm.username,
      password: loginForm.password
    })
    const { token: jwtToken, username: name, role } = res.data
    // 保存 Token
    token.value = jwtToken
    localStorage.setItem('token', jwtToken)
    // 保存用户信息
    userInfo.value = { username: name, role }
    localStorage.setItem('userInfo', JSON.stringify({ username: name, role }))
    return res
  }

  /**
   * 注册
   */
  async function registerAction(registerForm) {
    return await registerApi(registerForm)
  }

  /**
   * 更新个人信息
   */
  async function updateProfile(data) {
    await updateUserApi(data)
    // 如果用户名变更，更新缓存
    if (data.username && data.username !== userInfo.value?.username) {
      userInfo.value = { ...userInfo.value, username: data.username }
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  /**
   * 退出登录
   */
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    username,
    loginAction,
    registerAction,
    updateProfile,
    logout
  }
})
