<template>
  <div class="profile-page">
    <el-card shadow="never">
      <template #header>
        <span class="card-title">个人信息</span>
      </template>

      <el-tabs v-model="activeTab">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名" :span="1">
              {{ form.username }}
            </el-descriptions-item>
            <el-descriptions-item label="角色" :span="1">
              <el-tag :type="isAdmin ? 'danger' : 'primary'" size="small">
                {{ isAdmin ? '管理员' : '普通用户' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="真实姓名" :span="1">
              {{ form.realName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱" :span="1">
              {{ form.email || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号" :span="1">
              {{ form.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="状态" :span="1">
              <el-tag :type="form.status === 1 ? 'success' : 'danger'" size="small">
                {{ form.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="注册时间" :span="2">
              {{ form.createTime || '-' }}
            </el-descriptions-item>
          </el-descriptions>

          <div style="margin-top:20px">
            <el-button type="primary" @click="activeTab = 'edit'">编辑信息</el-button>
          </div>
        </el-tab-pane>

        <!-- 修改信息 -->
        <el-tab-pane label="修改信息" name="edit">
          <el-form ref="formRef" :model="editForm" :rules="rules" label-width="100px" style="max-width:500px">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="editForm.realName" placeholder="请输入真实姓名" clearable />
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input v-model="editForm.email" placeholder="请输入邮箱" clearable />
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input v-model="editForm.phone" placeholder="请输入手机号" clearable />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
              <el-button @click="activeTab = 'info'">取消</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getUserById } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const saving = ref(false)
const formRef = ref(null)

const isAdmin = computed(() => userStore.isAdmin)

// 展示用的表单
const form = reactive({
  username: userStore.username,
  realName: '',
  email: '',
  phone: '',
  status: 1,
  createTime: '',
  userId: null
})

// 编辑用的表单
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
    // 从后端获取最新用户数据
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    // 通过用户名查询用户ID，再获取详情
    const username = userInfo.username || userStore.username
    // 先用分页接口查出用户（用户名精确匹配）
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
    // 如果查询失败，保留默认值
  }
})

async function fetchUserByName(username) {
  // 使用分页接口 + keyword 精确匹配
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
    // 更新展示信息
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
}

.card-title {
  font-size: 16px;
  font-weight: bold;
}
</style>
