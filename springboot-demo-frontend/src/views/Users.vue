<template>
  <div class="users-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">会员管理</h2>
        <span class="page-count" v-if="total > 0">共 {{ total }} 位会员</span>
      </div>
      <el-button type="primary" :icon="Plus" @click="handleAdd" class="add-btn">
        新增会员
      </el-button>
    </div>

    <!-- 搜索栏 + 批量操作 -->
    <div class="toolbar">
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="搜索用户名、姓名或手机号…"
          :prefix-icon="Search"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
          @clear="handleReset"
        />
        <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
        <el-button @click="handleReset" v-if="keyword">重置</el-button>
      </div>
      <div class="batch-actions" v-if="selectedRows.length > 0">
        <span class="selected-count">已选 {{ selectedRows.length }} 项</span>
        <el-button type="danger" :icon="Delete" plain @click="handleBatchDelete">
          批量删除
        </el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-wrapper">
      <el-table
        :data="tableData"
        v-loading="loading"
        class="custom-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="48" align="center" />
        <el-table-column prop="id" label="ID" width="72" align="center" />
        <el-table-column prop="username" label="用户名" min-width="130">
          <template #default="{ row }">
            <div class="cell-user">
              <span class="cell-avatar">{{ row.username.charAt(0) }}</span>
              <span class="cell-username">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="姓名" min-width="100">
          <template #default="{ row }">
            {{ row.realName || '—' }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180">
          <template #default="{ row }">
            <span :class="{ 'text-muted': !row.email }">{{ row.email || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130">
          <template #default="{ row }">
            <span :class="{ 'text-muted': !row.phone }">{{ row.phone || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="{ row }">
            <span class="meta-badge" :class="row.role === 'ROLE_ADMIN' ? 'admin' : 'user'">
              {{ row.role === 'ROLE_ADMIN' ? '管理员' : '普通用户' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <span class="status-dot" :class="row.status === 1 ? 'on' : 'off'"></span>
            {{ row.status === 1 ? '启用' : '禁用' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">
            <span class="text-muted time-text">{{ row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-tooltip
              :content="row.username === currentUsername ? '不能删除自己的账号' : ''"
              :disabled="row.username !== currentUsername"
              placement="top"
            >
              <el-button
                link
                type="danger"
                size="small"
                :disabled="row.username === currentUsername"
                @click="handleDelete(row)"
              >删除</el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-bar" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-if="!loading && tableData.length === 0">
      <div class="empty-icon">
        <el-icon :size="48"><User /></el-icon>
      </div>
      <p class="empty-text">{{ keyword ? '没有找到匹配的会员' : '暂无会员数据' }}</p>
      <p class="empty-hint" v-if="!keyword">点击「新增会员」按钮添加第一位会员</p>
    </div>

    <!-- ==================== 新增/编辑对话框 ==================== -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
      class="custom-dialog"
    >
      <el-form
        ref="dialogFormRef"
        :model="dialogForm"
        :rules="dialogRules"
        label-width="80px"
        class="dialog-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="dialogForm.username" :disabled="isEdit" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input
            v-model="dialogForm.password"
            type="password"
            placeholder="8-16位，含字母、数字、特殊符号"
            show-password
          />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="确认密码" prop="confirmPassword">
          <el-input
            v-model="dialogForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="dialogForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="dialogForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="dialogForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="dialogForm.role" placeholder="请选择角色" style="width:100%">
            <el-option label="普通用户" value="ROLE_USER" />
            <el-option label="管理员" value="ROLE_ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dialogForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">确认</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getUserPage, addUser, updateUser, deleteUser, deleteUserBatch } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Delete, User } from '@element-plus/icons-vue'

const userStore = useUserStore()
const currentUsername = computed(() => userStore.username)

// ==================== 表格数据 ====================
const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const selectedRows = ref([])

function handleSearch() {
  page.value = 1
  fetchData()
}

function handleReset() {
  keyword.value = ''
  page.value = 1
  fetchData()
}

function handleSelectionChange(rows) {
  selectedRows.value = rows
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getUserPage({
      page: page.value,
      size: size.value,
      keyword: keyword.value || undefined
    })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

// ==================== 新增/编辑 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const dialogFormRef = ref(null)

const dialogForm = reactive({
  id: null, username: '', password: '', confirmPassword: '',
  realName: '', email: '', phone: '', role: 'ROLE_USER', status: 1
})

const dialogRules = {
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
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== dialogForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑会员' : '新增会员')

function handleAdd() {
  isEdit.value = false
  Object.assign(dialogForm, {
    id: null, username: '', password: '', confirmPassword: '',
    realName: '', email: '', phone: '', role: 'ROLE_USER', status: 1
  })
  dialogFormRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(dialogForm, {
    id: row.id, username: row.username, password: '',
    realName: row.realName || '', email: row.email || '',
    phone: row.phone || '', role: row.role || 'ROLE_USER', status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await dialogFormRef.value?.validate().catch(() => false)
  if (valid === false) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateUser({ id: dialogForm.id, ...dialogForm, password: undefined })
      ElMessage.success('更新成功')
    } else {
      await addUser({ ...dialogForm, id: undefined })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitting.value = false
  }
}

// ==================== 删除 ====================
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除用户「${row.username}」吗？此操作不可撤销。`,
    '确认删除',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('已删除')
      fetchData()
    } catch (e) { /* 拦截器已处理 */ }
  }).catch(() => {})
}

async function handleBatchDelete() {
  const ids = selectedRows.value.map(r => r.id)
  ElMessageBox.confirm(
    `确定要删除选中的 ${ids.length} 个用户吗？此操作不可撤销。`,
    '批量删除',
    { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await deleteUserBatch(ids)
      ElMessage.success(`已删除 ${ids.length} 个用户`)
      selectedRows.value = []
      fetchData()
    } catch (e) { /* 拦截器已处理 */ }
  }).catch(() => {})
}

// ==================== 初始化 ====================
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.users-page {
  max-width: 1400px;
  margin: 0 auto;
  animation: fadeIn 0.5s var(--ease-out-expo);
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

/* ============================================================
   页面头部
   ============================================================ */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 14px;
}

.page-title {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 0.02em;
}

.page-count {
  font-size: 13px;
  color: var(--text-muted);
}

.add-btn {
  height: 40px !important;
  border-radius: var(--radius-sm) !important;
  font-weight: 600 !important;
  letter-spacing: 0.03em;
  padding: 0 22px !important;
}

/* ============================================================
   工具栏
   ============================================================ */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input {
  width: 320px;
}

.search-btn {
  border-radius: var(--radius-sm) !important;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: var(--danger-soft);
  border: 1px solid rgba(248, 113, 113, 0.2);
  border-radius: var(--radius-md);
  animation: slideIn 0.3s var(--ease-out-expo);
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(-8px); }
  to { opacity: 1; transform: translateX(0); }
}

.selected-count {
  font-size: 13px;
  font-weight: 600;
  color: var(--danger);
}

/* ============================================================
   表格
   ============================================================ */
.table-wrapper {
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.custom-table {
  border: none !important;
}

.custom-table :deep(.el-table__header th) {
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: var(--text-muted) !important;
  background: var(--bg-elevated) !important;
  border-bottom: 1px solid var(--border-subtle) !important;
  padding: 14px 0;
}

.custom-table :deep(.el-table__body td) {
  border-bottom: 1px solid var(--border-subtle) !important;
  padding: 14px 0;
}

.custom-table :deep(.el-table__body tr:hover > td) {
  background: var(--bg-elevated) !important;
}

.custom-table :deep(.el-table__body tr:last-child td) {
  border-bottom: none !important;
}

/* ---- 单元格内容 ---- */
.cell-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--bg-elevated);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: var(--text-accent);
  flex-shrink: 0;
}

.cell-username {
  font-weight: 500;
}

/* ---- 徽章 ---- */
.meta-badge {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 11px;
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

/* ---- 状态点 ---- */
.status-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 6px;
  vertical-align: middle;
}
.status-dot.on { background: var(--success); box-shadow: 0 0 6px rgba(74, 222, 128, 0.5); }
.status-dot.off { background: var(--danger); box-shadow: 0 0 6px rgba(248, 113, 113, 0.5); }

.text-muted { color: var(--text-muted); }
.time-text { font-size: 13px; }

/* ============================================================
   分页
   ============================================================ */
.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding: 0 4px;
}

/* ============================================================
   空状态
   ============================================================ */
.empty-state {
  text-align: center;
  padding: 72px 0;
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  margin-top: 16px;
}

.empty-icon {
  color: var(--text-muted);
  opacity: 0.3;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 15px;
  color: var(--text-secondary);
  margin: 0 0 8px 0;
}

.empty-hint {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0;
}

/* ============================================================
   对话框
   ============================================================ */
.dialog-form :deep(.el-form-item__label) {
  color: var(--text-secondary);
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
