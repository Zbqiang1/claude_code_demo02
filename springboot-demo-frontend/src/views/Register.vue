<template>
  <div class="auth-page">
    <!-- 背景装饰 -->
    <div class="bg-ornament">
      <div class="ornament-ring ring-1"></div>
      <div class="ornament-ring ring-2"></div>
      <div class="ornament-line line-1"></div>
      <div class="ornament-line line-2"></div>
      <div class="ornament-dot dot-1"></div>
      <div class="ornament-dot dot-2"></div>
    </div>

    <!-- 左侧品牌区 -->
    <div class="auth-brand">
      <div class="brand-content">
        <div class="brand-icon">
          <svg width="48" height="48" viewBox="0 0 48 48" fill="none">
            <rect x="4" y="12" width="40" height="28" rx="4" stroke="currentColor" stroke-width="1.5" />
            <path d="M16 12V8a4 4 0 0 1 8 0v4M24 12V8a4 4 0 0 1 8 0v4" stroke="currentColor" stroke-width="1.5" />
            <circle cx="24" cy="26" r="6" stroke="currentColor" stroke-width="1.5" />
            <circle cx="24" cy="26" r="2" fill="currentColor" />
            <path d="M20 34h8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
          </svg>
        </div>
        <h1 class="brand-name">加入曜石</h1>
        <p class="brand-desc">
          创建您的专属会籍账号。<br />
          即刻开启尊享体验。
        </p>
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>填写信息，一步注册</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>数据加密安全存储</span>
          </div>
          <div class="feature-item">
            <span class="feature-dot"></span>
            <span>注册即享完整功能</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单 -->
    <div class="auth-form-side">
      <div class="form-card">
        <div class="form-header">
          <h2 class="form-title">创建账号</h2>
          <p class="form-subtitle">填写以下信息完成注册</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @submit.prevent="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名（2-64位）"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码（8-16位，含字母、数字、特殊符号）"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="确认密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="realName">
            <el-input
              v-model="form.realName"
              placeholder="真实姓名（选填）"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="邮箱（选填）"
              :prefix-icon="Message"
              clearable
            />
          </el-form-item>

          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="手机号（选填）"
              :prefix-icon="Phone"
              clearable
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="submit-btn"
              native-type="submit"
              @click="handleRegister"
            >
              <span v-if="!loading">注 册</span>
              <span v-else>注册中…</span>
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">已有账号？</span>
          <el-link class="footer-link" @click="$router.push('/login')">立即登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Phone } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 64, message: '用户名长度需在2-64位之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 16, message: '密码长度需在8-16位之间', trigger: 'blur' },
    {
      pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?])/,
      message: '密码必须包含字母、数字和特殊符号',
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.registerAction({
      username: form.username,
      password: form.password,
      realName: form.realName || undefined,
      email: form.email || undefined,
      phone: form.phone || undefined
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 拦截器已处理错误提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ---- 共享布局（与 Login 一致） ---- */
.auth-page {
  display: flex;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.bg-ornament {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.ornament-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(212, 168, 83, 0.08);
}
.ring-1 {
  width: 600px; height: 600px;
  top: -200px; right: -150px;
  animation: ringFloat 20s ease-in-out infinite;
}
.ring-2 {
  width: 400px; height: 400px;
  bottom: -100px; left: 10%;
  border-color: rgba(212, 168, 83, 0.05);
  animation: ringFloat 25s ease-in-out infinite reverse;
}

@keyframes ringFloat {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  33% { transform: translate(30px, -20px) rotate(2deg); }
  66% { transform: translate(-20px, 10px) rotate(-1deg); }
}

.ornament-line {
  position: absolute;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(212, 168, 83, 0.1), transparent);
}
.line-1 { width: 300px; top: 30%; right: 5%; transform: rotate(-15deg); }
.line-2 { width: 200px; bottom: 25%; left: 40%; transform: rotate(10deg); }

.ornament-dot {
  position: absolute;
  width: 4px; height: 4px;
  border-radius: 50%;
  background: rgba(212, 168, 83, 0.2);
}
.dot-1 { top: 20%; left: 15%; }
.dot-2 { top: 60%; right: 20%; animation: dotPulse 3s ease-in-out infinite; }

@keyframes dotPulse {
  0%, 100% { opacity: 0.2; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.8); }
}

/* ---- 左侧品牌区 ---- */
.auth-brand {
  flex: 0 0 45%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  background: radial-gradient(ellipse at 30% 50%, rgba(212, 168, 83, 0.04) 0%, transparent 70%);
}

.brand-content {
  max-width: 380px;
  padding: 60px;
}

.brand-icon {
  color: var(--text-accent);
  margin-bottom: 24px;
  animation: fadeInUp 0.8s var(--ease-out-expo);
}

.brand-name {
  font-family: var(--font-display);
  font-size: 40px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 12px 0;
  letter-spacing: 0.03em;
  animation: fadeInUp 0.8s 0.1s var(--ease-out-expo) both;
}

.brand-desc {
  font-size: 15px;
  color: var(--text-secondary);
  line-height: 1.8;
  margin: 0 0 40px 0;
  animation: fadeInUp 0.8s 0.2s var(--ease-out-expo) both;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  animation: fadeInUp 0.8s 0.3s var(--ease-out-expo) both;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: var(--text-secondary);
}

.feature-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: var(--accent);
  opacity: 0.6;
}

/* ---- 右侧表单区 ---- */
.auth-form-side {
  flex: 0 0 55%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  background: radial-gradient(ellipse at 70% 50%, rgba(212, 168, 83, 0.03) 0%, transparent 60%);
}

.form-card {
  width: 460px;
  padding: 44px 44px;
  background: var(--bg-glass);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  animation: cardEnter 0.8s var(--ease-out-expo) both;
}

@keyframes cardEnter {
  from { opacity: 0; transform: translateY(20px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  letter-spacing: 0.02em;
}

.form-subtitle {
  font-size: 14px;
  color: var(--text-muted);
  margin: 0;
}

/* ---- 表单 ---- */
:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item__error) {
  font-size: 12px;
  padding-top: 2px;
}

:deep(.el-input__prefix) {
  color: var(--text-muted);
}

.submit-btn {
  width: 100%;
  height: 46px !important;
  font-size: 15px !important;
  letter-spacing: 0.08em;
  border-radius: var(--radius-sm) !important;
  margin-top: 4px;
  position: relative;
  overflow: hidden;
}

.submit-btn::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, transparent 0%, rgba(255,255,255,0.1) 50%, transparent 100%);
  transform: translateX(-100%);
  transition: transform 0.6s ease;
}

.submit-btn:hover::after {
  transform: translateX(100%);
}

.form-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}

.footer-text { color: var(--text-muted); }

.footer-link {
  font-weight: 600 !important;
  color: var(--text-accent) !important;
  margin-left: 4px;
}
.footer-link:hover { color: var(--text-accent-light) !important; }

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .auth-brand { display: none; }
  .auth-form-side { flex: 1; padding: 20px; }
  .form-card { width: 100%; padding: 36px 28px; }
}
</style>
