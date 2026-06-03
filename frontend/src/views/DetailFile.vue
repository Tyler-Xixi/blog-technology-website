<template>
  <div class="detail-blog-container">
    <PageHeader />
    <main class="main-content">
      <div class="blog-detail-page">
        <div v-if="loading" class="loading">
          <div class="loading-spinner"></div>
          <p>正在加载文件...</p>
        </div>
        
        <div v-else-if="!canViewFile" class="not-public-notice">
          <div class="notice-icon">{{ fileStatus === 'pending_review' ? '⏳' : '🔒' }}</div>
          <h2>{{ fileStatus === 'pending_review' ? '文件待审核' : '文件未公开' }}</h2>
          <p>{{ fileStatusMessage }}</p>
          <button @click="goBack" class="back-btn">返回上一页</button>
        </div>
        
        <div v-else-if="file" class="file-details">
          <div class="article-detail">
            <header class="article-header">
              <h1 class="article-title">{{ file.title }}</h1>
              <div class="article-meta">
                <div class="author-info">
                  <div class="author-avatar" :style="{ backgroundImage: file.avatarUrl ? `url(${file.avatarUrl})` : 'none', backgroundColor: file.avatarUrl ? 'transparent' : '#0d6efd' }">
                    <img :src="file.avatarUrl" alt="头像" class="avatar">
                  </div>
                  <div class="author-details">
                    <div class="author-name">{{ file.uploader }}</div>
                  </div>
                  <div style="margin-top: 2px;">
                    <span v-if="file.isOriginal" class="original-tag">原创</span>
                    <span v-else class="reprint-tag">转载</span>
                    <span class="publish-time">于{{ formatPublishDate(file.uploadDate) }}上传</span>
                     <span class="category-tag">{{ file.categoryName }}</span>
                  </div>
                </div>
                <div class="article-stats">
                  <span class="downloads">{{ file.downloads }}</span>
                  <span 
                    class="likes" 
                    :class="{ 'liked': isLiked }"
                    @click="toggleLike"
                  >
                    {{ file.likes }}
                  </span>
                  <span class="views">{{ file.views }}</span>
                  
                </div>
              </div>
            </header>
            
            <!-- 文件标签 -->
            <div class="article-category">
              <div class="article-tags">
                <span class="tag-title">文件标签：</span>
                <span 
                  v-for="(tag, index) in file.tags" 
                  :key="index" 
                  class="tag"
                >
                  {{ tag }}
                </span>
                
              </div>
            </div>
            
            <!-- 文件信息卡片 -->
            <div class="file-info-card">
              <div class="file-info">
                <div class="file-basic-info">
                  <div class="file-icon">
                    <span v-if="getFileType(file.filename) === 'image'">🖼️</span>
                    <span v-else-if="getFileType(file.filename) === 'document'">📄</span>
                    <span v-else-if="getFileType(file.filename) === 'zip'">📦</span>
                    <span v-else>📁</span>
                  </div>
                  <div class="file-details">
                    <h2 class="filename">{{ file.filename }}</h2>
                    <div class="file-meta-info">
                      <span class="file-size">文件类型：{{file.filetype}}</span>
                      <span class="file-size">大小:{{ formatFileSize(file.size) }}</span>
                    </div>
                  </div>
                </div>
                <div class="file-actions">
                  <button class="action-btn download-btn" @click="downloadFile(file)">
                    <span class="btn-icon">⬇️</span>
                    立即下载
                  </button>
                </div>
              </div>
            </div>
            
            <div class="article-body">
              <!-- 文件简介 -->
              <div class="file-intro">
                <h3 class="section-title">文件简介</h3>
                <div class="file-intro-content">
                  <p v-if="file.description">{{ file.description }}</p> 
                  <p v-else>暂无文件简介</p>
                </div>
              </div>              
            </div>
          </div>
        </div>
        
        <!-- 回到顶部按钮 -->
        <button 
          v-show="showBackToTop" 
          class="back-to-top" 
          @click="scrollToTop"
          title="回到顶部"
        ></button>
      </div>
    </main>
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { publicApi, authApi } from '@/config/api';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';

// 响应式数据
const router = useRouter();
const props = defineProps<{ fileId: string }>();
const file = ref<any>(null);
const relatedFiles = ref<any[]>([]);
const loading = ref(true);
const isLiked = ref(false);

// 回到顶部相关
const showBackToTop = ref(false);

// 平滑滚动到顶部（自定义速度）
const scrollToTop = () => {
  const duration = 1000; // 滚动持续时间（毫秒）
  const startTime = performance.now();
  const startPosition = window.scrollY;
  
  const animateScroll = (currentTime: number) => {
    const elapsed = currentTime - startTime;
    const progress = Math.min(elapsed / duration, 1);
    // 使用缓动函数使滚动更自然
    const easeProgress = 1 - Math.pow(1 - progress, 3);
    
    window.scrollTo(0, startPosition * (1 - easeProgress));
    
    if (progress < 1) {
      requestAnimationFrame(animateScroll);
    }
  };
  
  requestAnimationFrame(animateScroll);
};

// 监听滚动事件
const handleScroll = () => {
  showBackToTop.value = window.scrollY > 300;
};

// 当前登录用户信息
const currentUserId = ref<number | null>(null);

// 文件状态类型
type FileStatus = 'public' | 'not_public' | 'pending_review';

// 获取文件状态
const fileStatus = computed<FileStatus>(() => {
  if (!file.value) return 'not_public';
  
  // 如果文件已公开且已审核通过
  if (file.value.isPublic && file.value.isPassed) {
    return 'public';
  }
  
  // 如果文件未公开
  if (!file.value.isPublic) {
    return 'not_public';
  }
  
  // 如果文件已公开但未审核通过
  if (file.value.isPublic && !file.value.isPassed) {
    return 'pending_review';
  }
  
  return 'not_public';
});

// 检查当前用户是否可以查看文件
const canViewFile = computed(() => {
  
  if (!file.value) {
    return false;
  }
  
  // 如果文件已公开且已审核通过，所有人都可以查看
  if (file.value.isPublic && file.value.isPassed) {
    return true;
  }
  
  // 如果文件未公开或未审核通过，只有作者可以查看
  const userIdNum = Number(file.value.userId);
  const currentUserIdNum = Number(currentUserId.value);
  
  
  if (currentUserId.value && userIdNum === currentUserIdNum) {
    return true;
  }
  
  return false;
});

// 获取文件状态提示信息
const fileStatusMessage = computed(() => {
  if (!file.value) return '';
  
  const userIdNum = Number(file.value.userId);
  const currentUserIdNum = Number(currentUserId.value);
  const isAuthor = currentUserId.value && userIdNum === currentUserIdNum;
  
  if (!file.value.isPublic) {
    return isAuthor ? '您的文件暂未公开' : '当前文件暂未公开，无法查看内容';
  }
  
  if (file.value.isPublic && !file.value.isPassed) {
    return isAuthor ? '您的文件正在审核中' : '当前文件正在审核中，无法查看内容';
  }
  
  return '';
});

// 获取文件ID
const fileId = computed(() => props.fileId);
const categories =  ref<any>(null);

// 获取当前登录用户信息
const getCurrentUser = () => {
  try {
    const userInfo = localStorage.getItem('userInfo');
    if (userInfo) {
      const user = JSON.parse(userInfo);
      currentUserId.value = user.userId || user.id;
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
  }
};

// 获取文件详情
const fetchFileDetail = async () => {
  try {
    // 获取当前用户信息
    getCurrentUser();
    
    
    const response = await publicApi.get(`/api/files/${fileId.value}`);
    
    if (response.data) {
      // 获取上传者信息
  const userResponse = await publicApi.get(`/api/users/${response.data.userId}`);
  const userInfo = userResponse.data || {};
  
  // 获取标签名称
  
  // 映射字段到前端期望的格式
  file.value = {
    id: response.data.id,
    title: response.data.title,
    filename: response.data.filename,
    filepath: response.data.filepath?.trim?.()?.replace?.(/^`|`$/g, ''),
    description: response.data.description,
    uploader: userInfo.username || `用户${response.data.userId}`,
    uploaderId: response.data.userId,
    avatarUrl: userInfo.avatarUrl,
    uploadDate: response.data.createdAt,
    size: response.data.filesize || 0,
    downloads: response.data.downloadCount || 0,
    views: response.data.viewCount || 0,
    likes: response.data.likeCount || 0,
    tags: response.data.tagNames || [],
    filetype: response.data.filetype,
    isOriginal: response.data.isOriginal === 1 || response.data.isOriginal === true,
    categoryId: response.data.categoryId,
    categoryName: response.data.categoryName || '未知分类',
    isPublic: response.data.isPublic,
    isPassed: response.data.isPassed,
    userId: response.data.userId,
  };
  
  // 检查用户是否已点赞
  await checkUserLikeStatus();
      
  // 获取相关文件
  await fetchRelatedFiles();
    }
  } catch (error) {
    console.error('获取文件详情失败:', error);
  } finally {
    loading.value = false;
  }
};

// 检查用户是否已点赞
const checkUserLikeStatus = async () => {
  try {
    const token = localStorage.getItem('token');
    if (token) {
      // 确保fileId是数字格式
      const numericFileId = parseInt(fileId.value);
      if (!isNaN(numericFileId)) {
        const response = await authApi.post(`/api/files/${numericFileId}/likes/check`);
        isLiked.value = response.data;
      }
    }
  } catch (error) {
    console.error('检查点赞状态失败:', error);
    isLiked.value = false;
  }
};

// 获取相关文件
const fetchRelatedFiles = async () => {
  try {
    // 这里可以根据文件的标签或分类获取相关文件
    // 暂时返回空数组，实际项目中需要实现相关逻辑
    relatedFiles.value = [];
  } catch (error) {
    console.error('获取相关文件失败:', error);
    relatedFiles.value = [];
  }
};

// 下载文件
const downloadFile = (file: any) => {
  if (file.filepath) {
    const link = document.createElement('a');
    link.href = file.filepath;
    link.download = file.filename;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  } else {
    alert('文件下载链接不存在');
  }
};

const goBack = () => {
  router.back();
};
// 获取文件类型
const getFileType = (fileName: string) => {
  const ext = fileName.split('.').pop()?.toLowerCase();
  if (['jpg', 'jpeg', 'png', 'gif', 'webp'].includes(ext || '')) {
    return 'image';
  } else if (['pdf', 'doc', 'docx', 'txt', 'md'].includes(ext || '')) {
    return 'document';
  } else if (['zip', 'rar', '7z', 'tar', 'gz'].includes(ext || '')) {
    return 'zip';
  }
  return 'other';
};

// 格式化文件大小
const formatFileSize = (size: number) => {
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  if (size < 1024 * 1024 * 1024) return `${(size / (1024 * 1024)).toFixed(1)} MB`;
  return `${(size / (1024 * 1024 * 1024)).toFixed(1)} GB`;
};

// 格式化日期为具体格式（YYYY年MM月DD日 HH:mm）
const formatPublishDate = (dateString: string) => {
  if (!dateString) return '';
  
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  
  return `${year}年${month}月${day}日 ${hours}:${minutes}`;
};

// 格式化日期
const formatDate = (date: Date) => {
  if (!date || isNaN(new Date(date).getTime())) {
    return '未知时间';
  }
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 点赞/取消点赞
const toggleLike = async () => {
  try {
    // 检查是否有token
    const token = localStorage.getItem('token');
    if (!token) {
      alert('请先登录');
      router.push('/login');
      return;
    }
    
    // 确保fileId是数字格式
    const numericFileId = parseInt(fileId.value);
    if (isNaN(numericFileId)) {
      alert('文件ID无效');
      return;
    }
    
    const apiUrl = isLiked.value 
      ? `/api/files/${numericFileId}/likes/decrement` 
      : `/api/files/${numericFileId}/likes/increment`;
    
    // 确保userId作为字符串传递
    await authApi.post(apiUrl);
    
    // 更新本地状态
    isLiked.value = !isLiked.value;
    file.value.likes = isLiked.value 
      ? file.value.likes + 1 
      : Math.max(0, file.value.likes - 1);
    
  } catch (error) {
    console.error('操作失败:', error);
    alert('操作失败，请重试');
  }
};

const fileReadViewCount = async () => {
  try {
    await publicApi.post(`/api/files/${fileId.value}/read/increment`);
  } catch (error) {
    console.error('增加文件阅读量失败:', error);
  }
  
};
// 初始化数据
onMounted(async () => {
  await fetchFileDetail();
  await fileReadViewCount();
  
  // 添加滚动事件监听
  window.addEventListener('scroll', handleScroll);
});

// 组件卸载时清理
onUnmounted(() => {
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleScroll);
});
</script>

<style scoped>
@import '../assets/style/DetailBlog.css';
@import '../assets/style/DetailFile.css';
@import '../assets/style/common.css';
</style>
