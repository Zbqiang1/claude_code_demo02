<template>
  <router-view v-slot="{ Component, route }">
    <transition :name="route.meta.transition || 'fade'" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
</script>

<style>
/* ============================================================
   CSS 变量 —— "曜石俱乐部" 主题
   ============================================================ */
:root {
  /* 背景层级 */
  --bg-deep: #07070d;
  --bg-base: #0e0e17;
  --bg-surface: #161625;
  --bg-elevated: #1c1c30;
  --bg-glass: rgba(22, 22, 37, 0.7);

  /* 边框 */
  --border-subtle: rgba(255, 255, 255, 0.04);
  --border-default: rgba(255, 255, 255, 0.06);
  --border-strong: rgba(255, 255, 255, 0.1);
  --border-accent: rgba(212, 168, 83, 0.25);

  /* 文字 */
  --text-primary: #efeae0;
  --text-secondary: #8b8a94;
  --text-muted: #5c5b66;
  --text-accent: #d4a853;
  --text-accent-light: #e8c97a;

  /* 强调色 —— 暖琥珀金 */
  --accent: #d4a853;
  --accent-hover: #e0b95d;
  --accent-soft: rgba(212, 168, 83, 0.12);
  --accent-glow: rgba(212, 168, 83, 0.25);

  /* 金色上的文字色（暗色下为深黑，亮色下为白色） */
  --text-on-accent: #0a0a0f;

  /* 功能色 */
  --success: #4ade80;
  --success-soft: rgba(74, 222, 128, 0.1);
  --danger: #f87171;
  --danger-soft: rgba(248, 113, 113, 0.1);
  --info: #60a5fa;
  --info-soft: rgba(96, 165, 250, 0.1);
  --warning: #fbbf24;
  --warning-soft: rgba(251, 191, 36, 0.1);

  /* 圆角 & 阴影 */
  --radius-sm: 6px;
  --radius-md: 10px;
  --radius-lg: 16px;
  --radius-xl: 24px;
  --shadow-card: 0 1px 2px rgba(0,0,0,0.4), 0 4px 16px rgba(0,0,0,0.3);
  --shadow-elevated: 0 2px 4px rgba(0,0,0,0.5), 0 8px 32px rgba(0,0,0,0.4);
  --shadow-glow: 0 0 40px rgba(212, 168, 83, 0.08);

  /* 字体 */
  --font-display: 'Playfair Display', 'Noto Serif SC', 'SimSun', serif;
  --font-body: 'DM Sans', 'PingFang SC', 'Microsoft YaHei', 'Hiragino Sans GB', sans-serif;
  --font-mono: 'JetBrains Mono', 'Fira Code', 'Cascadia Code', monospace;

  /* 过渡 */
  --ease-out-expo: cubic-bezier(0.19, 1, 0.22, 1);
  --ease-spring: cubic-bezier(0.34, 1.56, 0.64, 1);
  --duration-fast: 150ms;
  --duration-normal: 300ms;
  --duration-slow: 500ms;
}

/* ============================================================
   亮色主题 —— "象牙会籍"
   通过 <html data-theme="light"> 激活
   ============================================================ */
[data-theme="light"] {
  /* 背景层级 */
  --bg-deep: #f5f2ed;
  --bg-base: #faf8f5;
  --bg-surface: #ffffff;
  --bg-elevated: #f7f5f0;
  --bg-glass: rgba(255, 255, 255, 0.8);

  /* 边框 */
  --border-subtle: rgba(0, 0, 0, 0.04);
  --border-default: rgba(0, 0, 0, 0.07);
  --border-strong: rgba(0, 0, 0, 0.12);
  --border-accent: rgba(184, 134, 11, 0.3);

  /* 文字 */
  --text-primary: #1a1a2e;
  --text-secondary: #6b6a74;
  --text-muted: #a09fa8;
  --text-accent: #b8860b;
  --text-accent-light: #c9a030;

  /* 强调色（亮色下稍深以保持可读性） */
  --accent: #b8860b;
  --accent-hover: #c9982a;
  --accent-soft: rgba(184, 134, 11, 0.08);
  --accent-glow: rgba(184, 134, 11, 0.15);

  /* 金色上的文字（亮色下为白色） */
  --text-on-accent: #ffffff;

  /* 阴影（亮色下更轻更柔和） */
  --shadow-card: 0 1px 2px rgba(0, 0, 0, 0.04), 0 4px 16px rgba(0, 0, 0, 0.06);
  --shadow-elevated: 0 2px 4px rgba(0, 0, 0, 0.06), 0 8px 32px rgba(0, 0, 0, 0.08);
  --shadow-glow: 0 0 40px rgba(184, 134, 11, 0.06);

  /* 表格条纹 */
  --table-stripe: rgba(0, 0, 0, 0.015);
}

/* ---- 亮色模式下的特殊覆盖 ---- */

[data-theme="light"] body::before {
  opacity: 0.02;
}

[data-theme="light"] ::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
}
[data-theme="light"] ::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.18);
}

[data-theme="light"] .el-table {
  --el-table-stripe-bg-color: rgba(0, 0, 0, 0.015);
}

[data-theme="light"] .el-button--primary {
  --el-button-active-bg-color: #a0780a;
  --el-button-active-border-color: #a0780a;
}

[data-theme="light"] .el-pagination .el-pager li:not(.is-disabled).is-active {
  color: var(--text-on-accent) !important;
}

[data-theme="light"] .el-overlay {
  background-color: rgba(0, 0, 0, 0.3) !important;
}
html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
  font-family: var(--font-body);
  font-size: 14px;
  color: var(--text-primary);
  background: var(--bg-deep);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 噪点纹理背景 */
body::before {
  content: '';
  position: fixed;
  inset: 0;
  z-index: -1;
  opacity: 0.035;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.65' numOctaves='3' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)' opacity='1'/%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 128px 128px;
  pointer-events: none;
}

/* 滚动条 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* 选中高亮 */
::selection {
  background: var(--accent-soft);
  color: var(--text-accent);
}

/* 链接 */
a {
  color: var(--text-accent);
  text-decoration: none;
}
a:hover {
  color: var(--text-accent-light);
}

/* ============================================================
   Element Plus 深度主题覆盖
   ============================================================ */

/* ---- 按钮 ---- */
.el-button--primary {
  --el-button-bg-color: var(--accent);
  --el-button-border-color: var(--accent);
  --el-button-hover-bg-color: var(--accent-hover);
  --el-button-hover-border-color: var(--accent-hover);
  --el-button-active-bg-color: #c49a3d;
  --el-button-active-border-color: #c49a3d;
  --el-button-text-color: var(--text-on-accent);
  font-weight: 600;
  letter-spacing: 0.02em;
}

.el-button--default {
  --el-button-bg-color: var(--bg-elevated);
  --el-button-border-color: var(--border-strong);
  --el-button-text-color: var(--text-secondary);
  --el-button-hover-bg-color: var(--bg-surface);
  --el-button-hover-border-color: var(--border-accent);
  --el-button-hover-text-color: var(--text-primary);
}

/* ---- 输入框 ---- */
.el-input__wrapper {
  background: var(--bg-surface) !important;
  border: 1px solid var(--border-default) !important;
  border-radius: var(--radius-sm) !important;
  box-shadow: none !important;
  transition: border-color var(--duration-normal) var(--ease-out-expo);
}
.el-input__wrapper:hover {
  border-color: var(--border-strong) !important;
}
.el-input__wrapper.is-focus {
  border-color: var(--accent) !important;
  box-shadow: 0 0 0 2px var(--accent-soft) !important;
}
.el-input__inner {
  color: var(--text-primary) !important;
}
.el-input__inner::placeholder {
  color: var(--text-muted) !important;
}

/* ---- 卡片 ---- */
.el-card {
  --el-card-bg-color: var(--bg-surface);
  --el-card-border-color: var(--border-subtle);
  border-radius: var(--radius-lg) !important;
  box-shadow: var(--shadow-card) !important;
}
.el-card__header {
  border-bottom: 1px solid var(--border-subtle) !important;
  color: var(--text-primary);
}

/* ---- 表格 ---- */
.el-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--bg-elevated);
  --el-table-border-color: var(--border-subtle);
  --el-table-text-color: var(--text-primary);
  --el-table-header-text-color: var(--text-secondary);
  --el-table-row-hover-bg-color: var(--bg-elevated);
  --el-table-current-row-bg-color: var(--accent-soft);
  --el-table-stripe-bg-color: rgba(255,255,255,0.015);
}

/* ---- 对话框 ---- */
.el-dialog {
  --el-dialog-bg-color: var(--bg-surface);
  --el-dialog-border-radius: var(--radius-xl);
  border: 1px solid var(--border-subtle);
  box-shadow: var(--shadow-elevated);
}
.el-dialog__header {
  border-bottom: 1px solid var(--border-subtle);
}
.el-dialog__title {
  color: var(--text-primary);
  font-weight: 600;
}

/* ---- 下拉菜单 ---- */
.el-dropdown-menu {
  --el-dropdown-menuItem-hover-fill: var(--accent-soft);
  --el-dropdown-menuItem-hover-color: var(--text-accent);
  background: var(--bg-elevated) !important;
  border: 1px solid var(--border-subtle) !important;
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-elevated) !important;
  backdrop-filter: blur(20px);
}
.el-dropdown-menu__item {
  color: var(--text-secondary) !important;
}

/* ---- 标签 ---- */
.el-tag {
  border-radius: var(--radius-sm);
  font-weight: 500;
}

/* ---- Tabs ---- */
.el-tabs__header {
  border-bottom-color: var(--border-subtle) !important;
}
.el-tabs__item {
  color: var(--text-secondary) !important;
  font-weight: 500;
}
.el-tabs__item.is-active {
  color: var(--text-accent) !important;
}
.el-tabs__active-bar {
  background-color: var(--accent) !important;
}

/* ---- 分页 ---- */
.el-pagination {
  --el-pagination-button-bg-color: var(--bg-elevated);
  --el-pagination-hover-color: var(--text-accent);
  --el-pagination-bg-color: var(--bg-elevated);
}
.el-pagination .el-pager li:not(.is-disabled).is-active {
  background-color: var(--accent) !important;
  color: var(--text-on-accent) !important;
}

/* ---- 描述列表 ---- */
.el-descriptions {
  --el-descriptions-table-border: 1px solid var(--border-subtle);
  --el-fill-color-blank: var(--bg-surface);
}
.el-descriptions__label {
  color: var(--text-secondary) !important;
  background: var(--bg-elevated) !important;
}
.el-descriptions__content {
  color: var(--text-primary) !important;
  background: var(--bg-surface) !important;
}

/* ---- 面包屑 ---- */
.el-breadcrumb__inner {
  color: var(--text-secondary) !important;
  font-weight: 400;
}
.el-breadcrumb__item:last-child .el-breadcrumb__inner {
  color: var(--text-accent) !important;
  font-weight: 500;
}

/* ---- 消息框 ---- */
.el-message-box {
  --el-messagebox-bg-color: var(--bg-elevated);
  --el-messagebox-title-color: var(--text-primary);
  --el-messagebox-content-color: var(--text-secondary);
  --el-messagebox-close-hover-color: var(--text-primary);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-elevated);
  background: var(--bg-elevated);
}
/* 消息框头部 */
.el-message-box__header {
  border-bottom: 1px solid var(--border-subtle);
  padding: 18px 24px;
}
.el-message-box__title {
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}
/* 消息框关闭按钮 */
.el-message-box__headerbtn .el-message-box__close {
  color: var(--text-muted);
  transition: color var(--duration-fast);
}
.el-message-box__headerbtn:hover .el-message-box__close {
  color: var(--text-primary);
}
/* 消息框内容 */
.el-message-box__content {
  padding: 24px;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
}
/* 消息框状态图标（warning） */
.el-message-box__status {
  font-size: 20px !important;
}
/* 消息框底部按钮区 */
.el-message-box__btns {
  padding: 14px 24px;
  border-top: 1px solid var(--border-subtle);
}
/* 消息框按钮补正 */
.el-message-box .el-button--default {
  background: var(--bg-surface) !important;
  border-color: var(--border-strong) !important;
  color: var(--text-secondary) !important;
}
.el-message-box .el-button--default:hover {
  background: var(--bg-elevated) !important;
  border-color: var(--border-accent) !important;
  color: var(--text-primary) !important;
}
/* 消息框 prompt 输入 */
.el-message-box__input .el-input__wrapper {
  background: var(--bg-surface) !important;
}
/* 消息框遮罩 */
.el-overlay {
  background-color: rgba(0, 0, 0, 0.5) !important;
}

/* ---- Avatar ---- */
.el-avatar {
  --el-avatar-bg-color: var(--bg-elevated);
}

/* ---- Radio ---- */
.el-radio {
  --el-radio-text-color: var(--text-secondary);
}

/* ---- Select ---- */
.el-select__wrapper {
  background: var(--bg-surface) !important;
  border: 1px solid var(--border-default) !important;
  border-radius: var(--radius-sm) !important;
}

/* ============================================================
   过渡动画
   ============================================================ */
.fade-enter-active,
.fade-leave-active {
  transition: opacity var(--duration-normal) var(--ease-out-expo);
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-up-enter-active {
  transition: all var(--duration-slow) var(--ease-spring);
}
.slide-up-leave-active {
  transition: all var(--duration-normal) var(--ease-out-expo);
}
.slide-up-enter-from {
  opacity: 0;
  transform: translateY(24px);
}
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
