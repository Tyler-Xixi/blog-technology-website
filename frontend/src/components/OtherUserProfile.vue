<template>
<div class="home-container" :style="backUrl ? { backgroundImage: `url('${backUrl}')`, backgroundSize: 'cover', backgroundPosition: 'center', backgroundAttachment: 'fixed', backgroundRepeat: 'no-repeat' } : ''">

    <PageHeader />
    <main class="main-content">
      <div class="user-profile-page">
        <!-- 顶部用户信息卡片 -->
        <div class="user-info-card">
          <div class="card-header">
            <div class="user-avatar">
              <img :src="userAvatarUrl" alt="用户头像" class="avatar-image" />
            </div>
            <div class="user-details">
              <h2 class="rainbow-text">{{ username }}</h2>
              <p class="join-date">上次在线：{{ formatRelativeTime(loginTime) }}</p>
              <p class="join-date">加入时间：{{ formatDate(joinDate) }}</p>
              <div class="user-stats">
                <div class="stat-item">
                  <span class="stat-number">{{ blogCount }}</span>
                  <span class="stat-label">博客</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ fileCount }}</span>
                  <span class="stat-label">文件</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ formatNumber(totalViews) }}</span>
                  <span class="stat-label">总阅读</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ formatNumber(totalLikes) }}</span>
                  <span class="stat-label">总点赞</span>
                </div>
              </div>
            </div>
          </div>  
        </div>

        <!-- 导航标签 -->
        <div class="profile-tabs">
          <button 
            v-for="tab in tabs" 
            :key="tab.key"
            :class="['tab-button', { active: activeTab === tab.key }]"
            @click="changeTab(tab.key)"
          >
            {{ tab.label }}
          </button>
        </div>

        <!-- 内容区域 -->
        <div class="profile-content">
          <!-- 个人信息标签页 -->
          <div v-if="activeTab === 'info'" class="tab-content">
            <div class="info-section">
              <div class="section-header">
                <h3>个人信息</h3>
              </div>
              <div class="info-item">
                <label>用户名：</label>
                <span>{{ username }}</span>
              </div>
              <div class="info-item">
                <label>归属地：</label>
                <span>{{ ipLocation }}</span>
              </div>
              <div class="info-item">
                <label>性别：</label>
                <span>{{genderText}}</span>
              </div>
              <div class="info-item">
                <label>生日：</label>
                <span>{{ birthday || '未设置' }}</span>
              </div>
              <div class="info-item">
                <label>个性签名：</label>
                <span>{{ userBio || '未设置签名' }}</span>
              </div>

            </div>
          </div>

          <!-- 博客标签页 -->
          <div v-if="activeTab === 'blogs'" class="tab-content">
            <div class="section-header">
              <h3>TA的博客</h3>
              <span class="blog-count">共 {{ userBlogs.length }} 篇</span>
            </div>
            
            <div v-if="userBlogs.length > 0" class="articles-list">
              <div 
                v-for="blog in userBlogs" 
                :key="blog.id" 
                class="article-item"
                @click="viewArticle(blog.id)"
              >
                <div class="article-main">
                  <div class="article-author">
                    <div class="author-avatar1">
                      <img :src="userAvatarUrl" alt="头像" class="avatar-img">
                    </div>
                    <span class="otherUser-name">{{ username }}</span>
                  </div>
                  <h3 class="article-title">{{ blog.title }}</h3>
                  <p class="article-summary">{{ blog.excerpt || blog.content?.substring(0, 150) + '...' }}</p>
                </div>
                <div class="article-meta">
                  <div class="article-stats">
                    <span class="views">{{ formatNumber(blog.views || 0) }}阅读</span>
                    <span class="likes">{{ blog.likes || 0 }}赞</span>
                    <span class="comments">{{ blog.comments || 0 }}评论</span>
                    <div class="article-tags">
                      <span 
                        v-for="tag in blog.tags" 
                        :key="tag.id" 
                        class="tag"
                      >
                        {{ tag.name }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>该用户还没有发布博客</p>
            </div>
          </div>

          <!-- 文件标签页 -->
          <div v-if="activeTab === 'files'" class="tab-content">
            <div class="section-header">
              <h3>TA的文件</h3>
              <span class="file-count">共 {{ userFiles.length }} 个</span>
            </div>
            
            <div v-if="userFiles.length > 0" class="articles-list">
              <div 
                v-for="file in userFiles" 
                :key="file.id" 
                class="article-item"
                @click="viewFile(file.id)"
              >
                <div class="article-main">
                  <div class="article-author">
                    <div class="author-avatar1">
                      <img :src="userAvatarUrl" alt="头像" class="avatar-img">
                    </div>
                    <span class="otherUser-name">{{ username }}</span>
                  </div>
                  <h3 class="article-title">{{ file.title }}</h3>
                  <p class="otheruser-summary">{{ file.description || '暂无描述' }}</p>
                </div>
                <div class="article-meta">
                  <div class="article-stats">
                    <span class="views">{{ formatNumber(file.viewCount || file.views || 0) }}阅读</span>
                    <span class="likes">{{ file.likeCount || file.likes || 0 }}赞</span>
                    <span class="downloads">{{ file.downloadCount || file.downloads || 0 }}下载</span>
                    <div class="article-tags">
                      <span 
                        v-for="tag in file.tags" 
                        :key="tag.id" 
                        class="tag"
                      >
                        {{ tag.name }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>该用户还没有上传文件</p>
            </div>
          </div>

        </div>
      </div>
    </main>
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import { publicApi } from '@/config/api';
import { goToArticle, goToFile } from '@/utils/navigation';

// 路由相关
const router = useRouter();
const props = defineProps<{ userId: string }>();

// 用户ID - 从路由参数获取
const userId = computed(() => props.userId);

// 响应式数据
const username = ref('');
const userEmail = ref('');
const gender = ref<number | string>(-1);
const birthday = ref('');
const joinDate = ref('');
const userBio = ref('');
const ipLocation = ref('未知地区');
const userAvatarUrl = ref('');
const loginTime = ref('');
const backUrl = ref('');
// 统计数据
const blogCount = ref(0);
const totalViews = ref(0);
const totalLikes = ref(0);

// 社交数据
const isFollowing = ref(false);
const followingList = ref<any[]>([]);
const followersList = ref<any[]>([]);

// 博客列表
const userBlogs = ref<any[]>([]);
const UserNumber =  ref<any[]>([]);
// 标签页配置
const tabs = [
  { key: 'info', label: '个人信息' },
  { key: 'blogs', label: 'TA的博客' },
  { key: 'files', label: 'TA的文件' },
];

// 文件列表
const userFiles = ref<any[]>([]);
// 文件计数
const fileCount = ref(0);

const activeTab = ref('info');

// 计算属性
const genderText = computed(() => {
  if (gender.value == 1) return '男';
  if (gender.value == 0) return '女';
  return '未设置';
});

// 格式化相对时间
const formatRelativeTime = (timeStr: string): string => {
  if (!timeStr || timeStr === '未知') return '未知';
  
  const loginDate = new Date(timeStr);
  const now = new Date();
  const diff = now.getTime() - loginDate.getTime();
  
  const seconds = Math.floor(diff / 1000);
  const minutes = Math.floor(seconds / 60);
  const hours = Math.floor(minutes / 60);
  const days = Math.floor(hours / 24);
  const months = Math.floor(days / 30);
  const years = Math.floor(days / 365);
  
  if (years >= 1) {
    return `${years}年前`;
  } else if (months >= 6) {
    return '半年前';
  } else if (months >= 1) {
    return `${months}月前`;
  } else if (days >= 1) {
    return `${days}天前`;
  } else if (hours >= 1) {
    return `${hours}小时前`;
  } else if (minutes >= 1) {
    return `${minutes}分钟前`;
  } else {
    return '几秒前';
  }
};

// 切换标签页
const changeTab = (tabKey: string) => {
  activeTab.value = tabKey;
  if (tabKey === 'blogs') {
    loadUserBlogs();
  } else if (tabKey === 'files') {
    loadUserFiles();
  }
};

// 加载用户文件
const loadUserFiles = async () => {
  try {
    const response = await publicApi.get(`/api/files/user/${userId.value}`);
    userFiles.value = response.data || [];
    fileCount.value = userFiles.value.length;
    
    // 重新计算总阅读和总点赞（包括文章和文件）
    calculateTotalStats();
  } catch (error) {
    console.error('加载用户文件失败:', error);
    userFiles.value = [];
    fileCount.value = 0;
  }
};

// 计算总统计数据（包括文章和文件）
const calculateTotalStats = () => {
  // 计算文章的统计数据
  const blogViews = userBlogs.value.reduce((sum, blog) => sum + (blog.views || 0), 0);
  const blogLikes = userBlogs.value.reduce((sum, blog) => sum + (blog.likes || 0), 0);
  
  // 计算文件的统计数据
  const fileViews = userFiles.value.reduce((sum, file) => sum + (file.viewCount || file.views || 0), 0);
  const fileLikes = userFiles.value.reduce((sum, file) => sum + (file.likeCount || file.likes || 0), 0);
  
  // 计算总统计数据
  totalViews.value = blogViews + fileViews;
  totalLikes.value = blogLikes + fileLikes;
};

// 加载用户基本信息
const loadUserInfo = async () => {
  try {
    const response = await publicApi.get(`/api/users/${userId.value}`);
    const userData = response.data;
    
    username.value = userData.username || '未知用户';
    gender.value = userData.gender || -1;
    birthday.value = userData.birthday || '';
    joinDate.value = userData.createTime || '未知';
    userBio.value = userData.personalProfile || '';
    ipLocation.value = userData.ipLocation || '未知地区';
    userAvatarUrl.value = userData.avatarUrl || '';
    loginTime.value = userData.loginTime || '未知';
    // 兼容不同的字段名（backUrl, backURL, backgroundUrl）
    backUrl.value = userData.backUrl || userData.backURL || userData.backgroundUrl || '';
    // 统计数据 - 这里可以根据实际情况从后端获取或前端计算
    // 由于后端API没有返回这些统计数据，暂时保持默认值
    blogCount.value = 0;
    totalViews.value = 0;
    totalLikes.value = 0;
    
    // 关注状态 - 这里需要根据实际情况从后端获取
    isFollowing.value = false;
    
  } catch (error) {
    console.error('加载用户信息失败:', error);
    // 使用默认数据
    username.value = '未知用户';
    userBio.value = '暂无个人介绍';
  }
}

// 加载用户博客
const loadUserBlogs = async () => {
  try {
    const response = await publicApi.get(`/api/articles/author/${userId.value}`);
    userBlogs.value = response.data || [];
    blogCount.value = userBlogs.value.length;

    // 重新计算总阅读和总点赞（包括文章和文件）
    calculateTotalStats();
  } catch (error) {
    console.error('加载用户博客失败:', error);
    userBlogs.value = [];
    blogCount.value = 0;
    
    // 重新计算总阅读和总点赞（包括文章和文件）
    calculateTotalStats();
  }
};

// 加载博客文件数量
const loadNumber = async () => {
  try{
    const blogNumResponse = await publicApi.get(`/api/articles/count/author/${userId.value}`);
    const fileNumResponse = await publicApi.get(`/api/files/count/author/${userId.value}`);
    blogCount.value = blogNumResponse.data || 0;
    fileCount.value = fileNumResponse.data || 0;
  } catch (error) {
    console.error('加载博客文件数量失败:', error);
    // 如果API调用失败，使用本地计算的数量
    blogCount.value = userBlogs.value.length;
    fileCount.value = userFiles.value.length;
  }
}

// 查看文章详情
const viewArticle = (articleId: number) => {
  goToArticle(router, articleId);
};

// 查看文件详情
const viewFile = (fileId: number) => {
  goToFile(router, fileId);
};

// 格式化日期
const formatDate = (dateString: string) => {
  if (!dateString) return '未知';
  try {
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  } catch (error) {
    return '未知';
  }
};

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万';
  }
  return num.toString();
};

// 生命周期
onMounted(async () => {
  await loadUserInfo();
  await loadUserBlogs();
  await loadUserFiles();
  await loadNumber();
});
</script>

<style>
@import "../assets/style/UserProfile.css";
@import "../assets/style/Articles.css";
@import "../assets/style/OtherUserProfile.css";
</style>
