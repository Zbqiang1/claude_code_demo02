<template>
  <div class="profile-page">
    <!-- 个人信息卡片 -->
    <div class="profile-hero">
      <div class="hero-avatar">
        <span class="avatar-letter">{{ form.username ? form.username.charAt(0).toUpperCase() : 'U' }}</span>
      </div>
      <div class="hero-info">
        <h2 class="hero-name">{{ form.username }}</h2>
        <div class="hero-meta">
          <span class="meta-badge" :class="isAdmin ? 'admin' : 'user'">
            {{ isAdmin ? '管理员' : '普通用户' }}
          </span>
          <span class="meta-badge" :class="form.status === 1 ? 'active' : 'inactive'">
            {{ form.status === 1 ? '已启用' : '已禁用' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 标签切换 -->
    <div class="tabs-row">
      <button
        class="tab-btn"
        :class="{ active: activeTab === 'info' }"
        @click="activeTab = 'info'"
      >
        <el-icon :size="16"><Document /></el-icon>
        <span>基本信息</span>
      </button>
      <button
        class="tab-btn"
        :class="{ active: activeTab === 'edit' }"
        @click="activeTab = 'edit'"
      >
        <el-icon :size="16"><Edit /></el-icon>
        <span>编辑资料</span>
      </button>
    </div>

    <div class="tab-content">
      <!-- ====== 基本信息面板 ====== -->
      <div v-if="activeTab === 'info'" class="info-panel">
        <el-descriptions :column="2" border class="custom-descriptions">
          <el-descriptions-item label="用户名" :span="1">
            <span class="desc-value">{{ form.username }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="角色" :span="1">
            <span class="meta-badge" :class="isAdmin ? 'admin' : 'user'">
              {{ isAdmin ? '管理员' : '普通用户' }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="真实姓名" :span="1">
            <span class="desc-value">{{ form.realName || '—' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="邮箱" :span="1">
            <span class="desc-value">{{ form.email || '—' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="手机号" :span="1">
            <span class="desc-value">{{ form.phone || '—' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态" :span="1">
            <span class="meta-badge" :class="form.status === 1 ? 'active' : 'inactive'">
              {{ form.status === 1 ? '已启用' : '已禁用' }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间" :span="2">
            <span class="desc-value">{{ form.createTime || '—' }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="info-action">
          <el-button type="primary" @click="activeTab = 'edit'" :icon="Edit">
            编辑信息
          </el-button>
        </div>
      </div>

      <!-- ====== 编辑资料面板 ====== -->
      <div v-if="activeTab === 'edit'" class="edit-panel">
        <el-form
          ref="formRef"
          :model="editForm"
          :rules="rules"
          label-width="100px"
          class="edit-form"
        >
          <el-form-item label="真实姓名" prop="realName">
            <el-input
              v-model="editForm.realName"
              placeholder="请输入真实姓名"
              clearable
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="editForm.email"
              placeholder="请输入邮箱地址"
              clearable
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="editForm.phone"
              placeholder="请输入手机号码"
              clearable
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSave" :icon="Check">
              保存修改
            </el-button>
            <el-button @click="activeTab = 'info'">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Document, Edit, Check } from '@element-plus/icons-vue'

const userStore = useUserStore()
const activeTab = ref('info')
const saving = ref(false)
const formRef = ref(null)

const isAdmin = computed(() => userStore.isAdmin)

const form = reactive({
  username: userStore.username,
  realName: '',
  email: '',
  phone: '',
  status: 1,
  createTime: '',
  userId: null
})

const editForm = reactive({
  id: null,
  realName: '',
  email: '',
  phone: ''
})

const rules = {
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

onMounted(async () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const username = userInfo.username || userStore.username
    const pageRes = await fetchUserByName(username)
    if (pageRes) {
      Object.assign(form, {
        username: pageRes.username,
        realName: pageRes.realName || '',
        email: pageRes.email || '',
        phone: pageRes.phone || '',
        status: pageRes.status,
        createTime: pageRes.createTime,
        userId: pageRes.id
      })
      Object.assign(editForm, {
        id: pageRes.id,
        realName: pageRes.realName || '',
        email: pageRes.email || '',
        phone: pageRes.phone || ''
      })
    }
  } catch (e) {
    // 保持默认值
  }
})

async function fetchUserByName(username) {
  const { getUserPage } = await import('@/api/user')
  const res = await getUserPage({ page: 1, size: 10, keyword: username })
  if (res.data?.records?.length > 0) {
    return res.data.records.find(u => u.username === username)
  }
  return null
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (valid === false) return

  saving.value = true
  try {
    await userStore.updateProfile({ id: editForm.id, ...editForm })
    Object.assign(form, {
      realName: editForm.realName,
      email: editForm.email,
      phone: editForm.phone
    })
    ElMessage.success('个人信息更新成功')
    activeTab.value = 'info'
  } catch (e) {
    // 拦截器已处理
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
  animation: fadeIn 0.5s var(--ease-out-expo);
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

/* ============================================================
   个人信息卡片头部
   ============================================================ */
.profile-hero {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px;
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-xl);
  margin-bottom: 4px;
  position: relative;
  overflow: hidden;
}

.profile-hero::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -10%;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(212, 168, 83, 0.06) 0%, transparent 70%);
  border-radius: 50%;
}

.hero-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--accent) 0%, #b8860b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 20px rgba(212, 168, 83, 0.2);
}

.avatar-letter {
  font-family: var(--font-display);
  font-size: 30px;
  font-weight: 700;
  color: var(--text-on-accent);
}

.hero-info {
  position: relative;
  z-index: 1;
}

.hero-name {
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
  letter-spacing: 0.02em;
}

.hero-meta {
  display: flex;
  gap: 10px;
}

/* ---- 状态徽章 ---- */
.meta-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.meta-badge.admin {
  background: var(--danger-soft);
  color: var(--danger);
}
.meta-badge.user {
  background: var(--info-soft);
  color: var(--info);
}
.meta-badge.active {
  background: var(--success-soft);
  color: var(--success);
}
.meta-badge.inactive {
  background: var(--danger-soft);
  color: var(--danger);
}

/* ============================================================
   标签切换
   ============================================================ */
.tabs-row {
  display: flex;
  gap: 0;
  margin-bottom: 0;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 28px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--duration-normal) var(--ease-out-expo);
  position: relative;
  border-bottom: 2px solid transparent;
}

.tab-btn:hover {
  color: var(--text-secondary);
}

.tab-btn.active {
  color: var(--text-accent);
  border-bottom-color: var(--accent);
}

.tab-content {
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-top: none;
  border-radius: 0 0 var(--radius-xl) var(--radius-xl);
  padding: 28px;
}

/* ============================================================
   基本信息面板
   ============================================================ */
.info-panel {
  animation: panelIn 0.4s var(--ease-out-expo);
}

@keyframes panelIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.custom-descriptions {
  border-radius: var(--radius-md);
  overflow: hidden;
}

.desc-value {
  color: var(--text-primary);
  font-weight: 500;
}

.info-action {
  margin-top: 24px;
}

/* ============================================================
   编辑资料面板
   ============================================================ */
.edit-panel {
  animation: panelIn 0.4s var(--ease-out-expo);
}

.edit-form {
  max-width: 520px;
}

.edit-form :deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-weight: 500;
}
</style>
