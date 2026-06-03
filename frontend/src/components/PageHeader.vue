<template>
  <header class="page-header">
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">
          <router-link to="/" class="logo-link">
            <img src="/logo.png" alt="Logo" class="logo-img" />
            <span class="rainbow-link">{{ isLoggedIn ? username.charAt(0).toUpperCase()+username.substring(1) + "'s Blog" : "Tyler's Blog" }}</span>
          </router-link>
        </div>
        <ul class="nav-list">
          <li 
            v-for="item in navItems" 
            :key="item.path" 
            class="nav-item"
          >
            <router-link 
              :to="item.path" 
              class="nav-link"
            >
              <i :class="['icon', item.iconClass]"></i>
              {{ item.title }}
            </router-link>
          </li>
          <li class="nav-item translation-nav-item">
           <TranslationSwitcher />
          </li>
        </ul>
           <div class="login-container">
          <template v-if="isLoggedIn">
            <div class="user-profile">
              <div class="avatar" @click="toggleDropdown" ref="avatarRef" title="点击展开菜单">
                <img :src="avatarUrl" :alt="username" class="avatar-img" />
              </div>
              <div class="user-info">
                <span class="username">{{ username }}</span>
              </div>
              <router-link to="/messages" class="message-btn" title="消息">
                <i class="icon icon-message"></i>
                <span class="message-text">消息</span>
                <span class="unread-badge" v-if="unreadMessageCount > 0">{{ unreadMessageCount }}</span>
              </router-link>
              <router-link v-if="isAdmin" to="/admin" class="message-btn" title="控制台">
                <i class="icon icon-admin"></i>
                <span class="message-text">控制台</span>
              </router-link>
              
              <!-- 下拉菜单 -->
              <div v-show="showDropdown" class="dropdown-menu" ref="dropdownRef">
                <router-link :to="{ name: 'UserProfile' }" class="dropdown-item" @click="closeDropdown">
                  <i class="icon icon-user"></i>
                  个人中心
                </router-link>
                <router-link to="/postblog" class="dropdown-item" @click="closeDropdown">
                  <i class="icon icon-write"></i>
                  发布博客
                </router-link>
                <router-link to="/postfile" class="dropdown-item" @click="closeDropdown">
                  <i class="icon icon-upload"></i>
                  上传文件
                </router-link>
                <div class="dropdown-divider"></div>
                <a href="#" class="dropdown-item logout-item" @click.prevent="handleLogout">
                  <i class="icon icon-logout"></i>
                  退出登录
                </a>
              </div>
            </div>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link login-link">
              <i class="icon icon-login"></i>
              登录
            </router-link>
          </template>
      </div>
      </div>
    </nav>
  </header>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, onUnmounted } from 'vue';
// import TranslationSwitcher from './TranslationSwitcher.vue';
import { authApi } from '@/config/api';

// 存储导航项信息
const navItems = reactive([
  { title: '首页', path: '/', iconClass: 'icon-home' },
  { title: '文章', path: '/articles', iconClass: 'icon-article' },
  { title: '文件', path: '/files', iconClass: 'icon-file' },
  { title: '友链', path: '/links', iconClass: 'icon-link' },
  { title: 'Openclaw', path: '/openclaw', iconClass: 'icon-ai' }
]);

// 用户信息
const isLoggedIn = ref(false);
const username = ref('');
const avatarUrl = ref('');
const showDropdown = ref(false);
const isAdmin = ref(false);
const unreadMessageCount = ref(0);

// 引用元素
const avatarRef = ref(null);
const dropdownRef = ref(null);

// 检查用户是否已登录
const checkLoginStatus = () => {
  const token = localStorage.getItem('token');
  const userInfo = localStorage.getItem('userInfo');
  
  if (token && userInfo) {
    try {
      const parsedInfo = JSON.parse(userInfo);      
      username.value = parsedInfo.username;
      avatarUrl.value = parsedInfo.avatarUrl || '';
      isLoggedIn.value = true;
      
      // 判断是否是管理员
      isAdmin.value = Number(parsedInfo.userType) === 1;
      
      // 存储userId到localStorage
      const userId = parsedInfo.userId || parsedInfo.id;
      if (userId) {
        localStorage.setItem('userId', userId.toString());
      }
      
      // 获取未读消息数量
      fetchUnreadMessageCount();
    } catch (e) {
      // 如果解析失败，清除所有信息
      localStorage.removeItem('userInfo');
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      isLoggedIn.value = false;
      username.value = '';
      avatarUrl.value = '';
      isAdmin.value = false;
      unreadMessageCount.value = 0;
    }
  } else {
    // 如果没有token或userInfo，清除所有信息
    localStorage.removeItem('userInfo');
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    isLoggedIn.value = false;
    username.value = '';
    avatarUrl.value = '';
    isAdmin.value = false;
    unreadMessageCount.value = 0;
  }
};

// 获取未读消息数量
const fetchUnreadMessageCount = async () => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      return;
    }
    
    // 使用与Messages.vue相同的API获取消息列表
    const response = await authApi.get('/api/messages');
    
    if (response.data && Array.isArray(response.data)) {
      // 计算未读消息数量
      const unreadCount = response.data.filter((msg: any) => !msg.isRead).length;
      unreadMessageCount.value = unreadCount;
    }
  } catch (error) {
    console.error('获取未读消息数量失败:', error);
    unreadMessageCount.value = 0;
  }
};

// 监听用户信息更新事件
const handleUserInfoUpdate = (event: CustomEvent) => {
  const updatedUserInfo = event.detail;
  if (updatedUserInfo) {
    if (updatedUserInfo.username) {
      username.value = updatedUserInfo.username;
    }
    if (updatedUserInfo.avatarUrl !== undefined) {
      avatarUrl.value = updatedUserInfo.avatarUrl;
    }
    // 重新获取未读消息数量
    fetchUnreadMessageCount();
  }
};

// 监听未读消息数量更新事件
const handleUnreadMessageCountUpdate = (event: CustomEvent) => {
  const count = event.detail;
  unreadMessageCount.value = count;
};

// 切换下拉菜单显示/隐藏
const toggleDropdown = () => {
  showDropdown.value = !showDropdown.value;
};

// 关闭下拉菜单
const closeDropdown = () => {
  showDropdown.value = false;
};

// 点击外部区域关闭下拉菜单
const handleClickOutside = (event: MouseEvent) => {
  if (
    showDropdown.value &&
    avatarRef.value &&
    !(avatarRef.value as HTMLElement).contains(event.target as Node) &&
    dropdownRef.value &&
    !(dropdownRef.value as HTMLElement).contains(event.target as Node)
  ) {
    showDropdown.value = false;
  }
};

// 登出功能
const handleLogout = () => {
  // 清除所有用户相关信息
  localStorage.removeItem('userInfo');
  localStorage.removeItem('token');
  localStorage.removeItem('userId');
  
  isLoggedIn.value = false;
  username.value = '';
  avatarUrl.value = '';
  showDropdown.value = false; // 关闭下拉菜单
  
  // 跳转到首页
  window.location.href = '/';
};

// 组件挂载时检查登录状态
onMounted(() => {
  checkLoginStatus();
  
  // 添加点击外部区域关闭下拉菜单的事件监听器
  document.addEventListener('click', handleClickOutside);
  
  // 监听用户信息更新事件
  window.addEventListener('userInfoUpdated', handleUserInfoUpdate as EventListener);
  
  // 监听未读消息数量更新事件
  window.addEventListener('unreadMessageCountUpdated', handleUnreadMessageCountUpdate as EventListener);
  
  // 组件卸载时移除事件监听器
  onUnmounted(() => {
    document.removeEventListener('click', handleClickOutside);
    window.removeEventListener('userInfoUpdated', handleUserInfoUpdate as EventListener);
    window.removeEventListener('unreadMessageCountUpdated', handleUnreadMessageCountUpdate as EventListener);
  });
});

// 注意：需要在setup中声明onUnmounted
</script>

<style>
@import '../assets/style/PageHeader.css';

</style>
