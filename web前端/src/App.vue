<template>
  <div class="app-container">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="brand-logo">销</div>
        <h1>商品销售管理系统</h1>
      </div>
      <el-menu
        default-active="$route.path"
        class="sidebar-menu"
        mode="vertical"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/statistics">
          <el-icon><BarChart3 /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/product">
          <el-icon><ShoppingCart /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/category">
          <el-icon><Folder /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/customer">
          <el-icon><User /></el-icon>
          <span>客户管理</span>
        </el-menu-item>
        <el-menu-item index="/order">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item v-if="role === 'admin'" index="/sys-user">
          <el-icon><Settings /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <header class="header">
        <div class="header-title">
          {{ currentTitle }}
        </div>
        <div class="header-right">
          <div class="user-info">
            <div class="avatar">{{ avatarChar }}</div>
            <span>欢迎, {{ username }}</span>
          </div>
          <el-button text @click="handleLogout" class="logout-btn">
            <el-icon><LogOut /></el-icon>
            <span>退出</span>
          </el-button>
        </div>
      </header>
      <div class="content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ShoppingCart, Folder, User, Document, Settings, LogOut, BarChart3 } from '@element-plus/icons-vue'

const route = useRoute()


const username = ref(sessionStorage.getItem('username') || '')
const role = ref(sessionStorage.getItem('role') || '')

const titleMap = {
  '/statistics': '数据统计',
  '/product': '商品管理',
  '/category': '分类管理',
  '/customer': '客户管理',
  '/order': '订单管理',
  '/sys-user': '用户管理'
}

const currentTitle = computed(() => {
  return titleMap[route.path] || '首页'
})

const avatarChar = computed(() => (username.value || 'U').charAt(0).toUpperCase())

const handleMenuSelect = (key) => {
  window.location.href = key
}

const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('username')
    sessionStorage.removeItem('role')
    window.location.href = '/login'
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.app-container {
  display: flex;
  height: 100vh;
}

/* 侧边栏：靛紫渐变 */
.sidebar {
  width: 220px;
  background: var(--gradient-sidebar);
  color: #fff;
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 20px rgba(79, 70, 229, 0.15);
}

.sidebar-header {
  padding: 22px 20px 18px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.brand-logo {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, #F59E0B, #EC4899);
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(236, 72, 153, 0.45);
}

.sidebar-header h1 {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.3;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  padding: 12px 0;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #C7D2FE;
  --el-menu-active-color: #fff;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.12);
  --el-menu-hover-text-color: #fff;
}

.sidebar-menu .el-menu-item {
  height: 46px;
  line-height: 46px;
  margin: 4px 12px;
  border-radius: 10px;
  font-size: 14px;
}

.sidebar-menu .el-menu-item .el-icon {
  color: #A5B4FC;
}

.sidebar-menu .el-menu-item:hover .el-icon,
.sidebar-menu .el-menu-item.is-active .el-icon {
  color: #fff;
}

.sidebar-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, #8B5CF6 0%, #EC4899 100%);
  color: #fff;
  box-shadow: 0 6px 16px rgba(236, 72, 153, 0.4);
}

/* 主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-body);
  min-width: 0;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(31, 41, 55, 0.06);
  z-index: 10;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: #1F2937;
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title::before {
  content: '';
  width: 8px;
  height: 20px;
  border-radius: 4px;
  background: linear-gradient(180deg, #6366F1, #EC4899);
}

.header-right {
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #6366F1, #EC4899);
}

.logout-btn {
  color: #EC4899;
}

.logout-btn:hover {
  color: #DB2777;
}

.content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>