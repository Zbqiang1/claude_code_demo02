<template>
  <el-container class="layout-container">
    <!-- ==================== 侧边栏 ==================== -->
    <aside class="sidebar" :class="{ collapsed: isCollapse }">
      <!-- Logo -->
      <div class="sidebar-brand" @click="$router.push('/profile')">
        <div class="brand-icon">
          <svg width="28" height="28" viewBox="0 0 48 48" fill="none">
            <rect x="4" y="12" width="40" height="28" rx="4" stroke="currentColor" stroke-width="1.5" />
            <circle cx="24" cy="26" r="6" stroke="currentColor" stroke-width="1.5" />
            <circle cx="24" cy="26" r="2" fill="currentColor" />
          </svg>
        </div>
        <span class="brand-text" v-show="!isCollapse">曜石会籍</span>
      </div>

      <!-- 导航菜单 -->
      <nav class="sidebar-nav">
        <router-link to="/profile" class="nav-item" :class="{ active: activeMenu === '/profile' }">
          <div class="nav-icon">
            <el-icon :size="18"><User /></el-icon>
          </div>
          <span class="nav-label" v-show="!isCollapse">个人信息</span>
          <div class="nav-indicator" v-if="activeMenu === '/profile'"></div>
        </router-link>

        <router-link
          v-if="isAdmin"
          to="/users"
          class="nav-item"
          :class="{ active: activeMenu === '/users' }"
        >
          <div class="nav-icon">
            <el-icon :size="18"><List /></el-icon>
          </div>
          <span class="nav-label" v-show="!isCollapse">会员管理</span>
          <div class="nav-indicator" v-if="activeMenu === '/users'"></div>
        </router-link>
      </nav>

      <!-- 底部操作区 -->
      <div class="sidebar-footer" v-show="!isCollapse">
        <button class="theme-toggle-btn" @click="themeStore.toggleTheme()">
          <el-icon :size="16"><Moon v-if="themeStore.isDark" /><Sunny v-else /></el-icon>
          <span>{{ themeStore.isDark ? '暗色模式' : '亮色模式' }}</span>
        </button>
        <button class="collapse-btn" @click="isCollapse = !isCollapse">
          <el-icon :size="16"><DArrowLeft /></el-icon>
          <span>收起菜单</span>
        </button>
      </div>
      <div class="sidebar-footer-collapsed" v-show="isCollapse">
        <button class="theme-toggle-btn icon-only" @click="themeStore.toggleTheme()">
          <el-icon :size="16"><Moon v-if="themeStore.isDark" /><Sunny v-else /></el-icon>
        </button>
        <button class="expand-btn" @click="isCollapse = !isCollapse">
          <el-icon :size="16"><DArrowRight /></el-icon>
        </button>
      </div>
    </aside>

    <!-- ==================== 右侧主体 ==================== -->
    <el-container class="main-area">
      <!-- 顶部导航 -->
      <header class="topbar">
        <div class="topbar-left">
          <div class="breadcrumb-custom">
            <span class="breadcrumb-root" @click="$router.push('/profile')">首页</span>
            <span class="breadcrumb-sep">/</span>
            <span class="breadcrumb-current">{{ currentTitle }}</span>
          </div>
        </div>

        <div class="topbar-right">
          <!-- 用户下拉 -->
          <el-dropdown trigger="click" popper-class="user-dropdown-popper">
            <div class="user-chip">
              <div class="avatar-circle">
                <span>{{ username.charAt(0) }}</span>
              </div>
              <span class="user-name">{{ username }}</span>
              <el-icon :size="14" class="chevron"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>
                  <span>个人信息</span>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="slide-up" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')
const username = computed(() => userStore.username)
const isAdmin = computed(() => userStore.isAdmin)
const isCollapse = ref(false)

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
/* ============================================================
   布局容器
   ============================================================ */
.layout-container {
  height: 100vh;
  background: var(--bg-deep);
}

/* ============================================================
   侧边栏
   ============================================================ */
.sidebar {
  width: 240px;
  display: flex;
  flex-direction: column;
  background: var(--bg-base);
  border-right: 1px solid var(--border-subtle);
  transition: width var(--duration-slow) var(--ease-out-expo);
  position: relative;
  z-index: 10;
}

.sidebar.collapsed {
  width: 68px;
}

/* ---- Logo ---- */
.sidebar-brand {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  cursor: pointer;
  border-bottom: 1px solid var(--border-subtle);
  transition: background var(--duration-fast);
  flex-shrink: 0;
}
.sidebar-brand:hover {
  background: var(--bg-surface);
}

.sidebar.collapsed .sidebar-brand {
  justify-content: center;
  padding: 0;
}

.brand-icon {
  color: var(--text-accent);
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.brand-text {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 0.03em;
  white-space: nowrap;
}

/* ---- 导航 ---- */
.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  text-decoration: none;
  position: relative;
  transition: all var(--duration-normal) var(--ease-out-expo);
  cursor: pointer;
}

.nav-item:hover {
  background: var(--bg-elevated);
  color: var(--text-primary);
}

.nav-item.active {
  background: var(--accent-soft);
  color: var(--text-accent);
}

.nav-icon {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  width: 20px;
  height: 20px;
  justify-content: center;
}

.nav-label {
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
}

.nav-indicator {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 24px;
  background: var(--accent);
  border-radius: 0 3px 3px 0;
}

.sidebar.collapsed .nav-item {
  justify-content: center;
  padding: 12px;
}

/* ---- 底部 ---- */
.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.sidebar-footer-collapsed {
  padding: 12px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.theme-toggle-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 8px 12px;
  border: none;
  background: var(--accent-soft);
  color: var(--text-accent);
  font-size: 13px;
  font-weight: 500;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-fast) var(--ease-out-expo);
}
.theme-toggle-btn:hover {
  background: var(--accent-glow);
}
.theme-toggle-btn.icon-only {
  width: 36px;
  height: 36px;
  justify-content: center;
  padding: 0;
}

.collapse-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 8px 12px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  font-size: 13px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-fast);
}
.collapse-btn:hover {
  background: var(--bg-elevated);
  color: var(--text-secondary);
}

.expand-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-fast);
}
.expand-btn:hover {
  background: var(--bg-elevated);
  color: var(--text-secondary);
}

/* ============================================================
   顶部栏
   ============================================================ */
.main-area {
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: var(--bg-base);
  border-bottom: 1px solid var(--border-subtle);
  flex-shrink: 0;
}

/* ---- 面包屑 ---- */
.breadcrumb-custom {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.breadcrumb-root {
  color: var(--text-muted);
  cursor: pointer;
  transition: color var(--duration-fast);
}
.breadcrumb-root:hover {
  color: var(--text-accent);
}

.breadcrumb-sep {
  color: var(--text-muted);
  opacity: 0.4;
}

.breadcrumb-current {
  color: var(--text-accent);
  font-weight: 500;
}

/* ---- 用户芯片 ---- */
.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 14px 6px 6px;
  border-radius: 40px;
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  cursor: pointer;
  transition: all var(--duration-normal) var(--ease-out-expo);
}
.user-chip:hover {
  border-color: var(--border-accent);
  background: var(--bg-elevated);
}

.avatar-circle {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--accent) 0%, #b8860b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  color: var(--text-on-accent);
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.chevron {
  color: var(--text-muted);
  transition: transform var(--duration-fast);
}

/* ============================================================
   内容区域
   ============================================================ */
.content-area {
  flex: 1;
  padding: 28px;
  overflow-y: auto;
  background: var(--bg-deep);
}

/* ============================================================
   页面过渡
   ============================================================ */
.slide-up-enter-active {
  transition: all 0.4s var(--ease-spring);
}
.slide-up-leave-active {
  transition: all 0.25s var(--ease-out-expo);
}
.slide-up-enter-from {
  opacity: 0;
  transform: translateY(16px);
}
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>

<style>
/* 下拉菜单弹出层（非 scoped） */
.user-dropdown-popper {
  background: var(--bg-elevated) !important;
  border: 1px solid var(--border-subtle) !important;
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-elevated) !important;
  backdrop-filter: blur(20px);
  padding: 6px !important;
}
.user-dropdown-popper .el-dropdown-menu__item {
  color: var(--text-secondary) !important;
  border-radius: var(--radius-sm);
  padding: 10px 14px;
  transition: all var(--duration-fast);
}
.user-dropdown-popper .el-dropdown-menu__item:hover {
  background: var(--accent-soft) !important;
  color: var(--text-accent) !important;
}
.user-dropdown-popper .el-dropdown-menu__item .el-icon {
  margin-right: 8px;
}
</style>
