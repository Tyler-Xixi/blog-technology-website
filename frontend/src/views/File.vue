<template>
  <div class="articles-container">
    <PageHeader />
    <main class="main-content">
      <div class="articles-page">
        <div class="articles-header">
          
          <div class="search-filter">
            <div class="search-input-wrapper">
              <svg class="hot-icon" viewBox="0 0 1024 1024" width="18" height="18">
                <path d="M692.945 992s466.742-269.79 127.465-726.526c0 0 19.01 139.5-76.451 155.728 0 0-0.56-325.863-331.502-389.202 0 0 40.005 196.25-76.462 285.458 0 0-63.124 44.157-153.022-51.866 0 0 31.896 133.925-51.014 233.474 0 0-222.917 336.3 254.932 492.934 0 0-248.7-278.31 25.448-467.055-24.553 57.538-2.61 124.846 50.928 155.717 0 0-38.118-194.536 127.466-259.46 0 0-3.332 127.573 51.003 181.596C751.572 701.323 773.353 867.488 692.945 992z" fill="#FD5945"/>
              </svg>
              <input 
                type="text" 
                v-model="searchQuery" 
                :placeholder="` ${searchKeywords[currentKeywordIndex]}`"  
                class="search-input"
              />
            </div>
          </div>
          <div class="category-scroller-container">
            <div class="category-scroller-wrapper">
              <button 
                v-if="showLeftArrow" 
                class="scroll-btn left" 
                @click="scrollCategories(-300)"
              >
                &lt;
              </button>
              <div 
                class="category-scroller"
                ref="categoryScrollerRef"
                @scroll="handleScroll"
              >
                <div 
                  v-for="category in categories" 
                  :key="category.id" 
                  :class="['category-item', { active: selectedCategory === category }]"
                  @click="selectedCategory = category"
                >
                  {{ category.name }}
                </div>
              </div>
              <button class="scroll-btn right" @click="scrollCategories(300)">
                &gt;
              </button>
            </div>
          </div>
        </div>

        <div v-if="loading" class="loading">加载中...</div>
        
        <div v-else-if="filteredFiles.length === 0" class="no-articles">
          暂无文件
        </div>

        <div class="articles-layout">
          <div class="articles-list">
            <div 
              v-for="file in paginatedFiles" 
              :key="file.id" 
              class="article-item"
            >
              <div :class="['article-content', { 'no-cover': !file.coverImage }]" @click="viewFile(file.id)">
                <div class="article-main">
                  <div class="article-author">
                    <div class="author-avatar1" style="margin-left: 10px;"  @click.stop="viewUserProfile(file.userId)">
                      <img :src="file.avatarUrl" alt="头像" class="avatar-img">
                    </div>
                    <span class="author-name"  @click.stop="viewUserProfile(file.userId)">{{ file.uploader || '匿名用户' }}</span>
                  </div>
                  <h3 class="article-title">{{ file.name }}</h3>
                  <p class="article-summary">{{ (file.description || '').substring(0, 100) + (file.description?.length > 100 ? '...' : '') }}</p>
                </div>
                <div v-if="file.coverImage" class="file-cover">
                  <img :src="file.coverImage" alt="封面" class="cover-img">
                </div>
                <div v-else class="file-cover-placeholder"></div>
              </div>
              
              <div class="article-meta">
                    <div class="article-stats">
                      <span class="views">{{ file.views || 0 }}阅读</span>
                      <span class="likes">{{ file.likes || 0 }}赞</span>
                        <span class="downloads">{{ file.downloads || 0 }}下载</span>
                      <div class="article-tags">
                        <span v-for="tag in file.tags" :key="tag.id" class="tag">{{ tag.name }}</span>
                        <span class="tag category-tag">{{ file.categoryName }}</span>
                      </div>
                    </div>
                  </div>
            </div>
          </div>
          
          <!-- 社区统计区域 -->
          <div class="recommendations-container">
            <div class="author-recommendation">
              <h3 class="recommendation-title">文件统计</h3>
              <div class="community-stats">
                <div class="stat-item">
                  <span class="stat-number">{{ fileCount }}</span>
                  <span class="stat-label">共享文件</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ totalDownloads }}</span>
                  <span class="stat-label">累计下载</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ totalContributors }}</span>
                  <span class="stat-label">共享者</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="pagination">
          <button 
            @click="currentPage = Math.max(1, currentPage - 1)" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            上一页
          </button>
          <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
          <button 
            @click="currentPage = Math.min(totalPages, currentPage + 1)" 
            :disabled="currentPage === totalPages"
            class="page-btn"
          >
            下一页
          </button>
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
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import { publicApi } from '@/config/api';
import { useRouter } from 'vue-router';
import { goToFile, goToUserProfile } from '@/utils/navigation';

// 响应式数据
const files = ref<any[]>([]);
const loading = ref(false);
const searchQuery = ref('');
const currentPage = ref(1);
const filesPerPage = 12;

const router = useRouter();

// 搜索关键词数组
const searchKeywords = [
  '小游戏', '插件', '音频', '代码', 'nodejs', 'express', 'mongodb', 
  'mysql', 'postgresql', 'docker', 'kubernetes', 'git', 'github', 'npm', 'yarn'
];

// 当前搜索词索引
const currentKeywordIndex = ref(0);

// 随机切换搜索关键词
const switchSearchKeyword = () => {
  currentKeywordIndex.value = Math.floor(Math.random() * searchKeywords.length);
};

// 自动切换搜索关键词（5秒一次）
let keywordInterval: ReturnType<typeof setInterval> | null = null;
const startKeywordRotation = () => {
  if (keywordInterval) clearInterval(keywordInterval);
  keywordInterval = setInterval(switchSearchKeyword, 5000); // 5秒一次
};
const stopKeywordRotation = () => {
  if (keywordInterval) {
    clearInterval(keywordInterval);
    keywordInterval = null;
  }
};

// 分类相关数据
const categories = ref<any[]>([])
const selectedCategory = ref<any>(null);
const categoryScrollerRef = ref<HTMLElement>();
const showLeftArrow = ref(false);
const showRightArrow = ref(true);

// 回到顶部相关
const showBackToTop = ref(false);

// 滚动到顶部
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
const handleWindowScroll = () => {
  showBackToTop.value = window.scrollY > 300;
};


const viewFile = (id: number) => {
  goToFile(router, id);
};

// 获取后端分类
const getCategories = async () =>{
  try {
    const response = await publicApi.get('/fileCategories')
    
    // 确保 response.data 是一个数组
    let parsedData = response.data
    
    // 如果是字符串，尝试解析为 JSON
    if (typeof response.data === 'string') {
      try {
        parsedData = JSON.parse(response.data)
      } catch (parseError) {
        parsedData = []
      }
    }
    
    // 确保 parsedData 是数组
    if (!Array.isArray(parsedData)) {
      parsedData = []
    }
    
    // 添加'全部'选项作为第一个分类
    categories.value = [{ id: 0, name: '全部' }, ...parsedData]
    // 默认选择'全部'选项
    selectedCategory.value = categories.value[0]
  } catch (error) {
    console.error('获取分类失败:', error);
    // 出错时至少显示'全部'选项
    if (categories.value.length === 0) {
      categories.value = [{ id: 0, name: '全部' }]
      selectedCategory.value = categories.value[0]
    }
  }
}

// 获取后端所有文件
// 获取文件数据的方法
const fetchFiles = async () => {
  try {
    const response = await publicApi.get('/api/files');
    if (Array.isArray(response.data)) {
  // 收集所有唯一的用户ID
      const uniqueUserIds = [...new Set(response.data.map((file: any) => file.userId))];
      
      // 创建一个缓存来存储用户信息
      const userCache: Record<string, any> = {};
      
      // 并行获取所有用户信息
      const userPromises = uniqueUserIds.map(async (userId) => {
        try {
          const userResponse = await publicApi.get(`/api/users/${userId}`);
          if (userResponse.data) {
            userCache[userId] = {
              username: userResponse.data.username || `用户${userId}`,
              avatarUrl: userResponse.data.avatarUrl
            };
          } else {
            userCache[userId] = {
              username: `用户${userId}`,
              avatarUrl: null
            };
          }
        } catch (error) {
          userCache[userId] = {
            username: `用户${userId}`,
            avatarUrl: null
          };
        }
      });
      
      // 等待所有用户信息获取完成
      await Promise.all(userPromises);

      // 映射字段到前端期望的格式
      files.value = response.data.map((file: any) => {
        // 根据categoryId获取分类名称
        const category = categories.value.find(cat => cat.id === file.categoryId);
        const categoryName = category ? category.name : '未知分类';
        
        return {
          id: file.id,
          name: file.title, // 前端使用name字段
          title: file.title,
          filename: file.filename,
          filepath: file.filepath?.trim?.()?.replace?.(/^`|`$/g, ''), // 去除前后的反引号和空格
          description: file.description || `这是一个${getFileType(file.filename)}类型的文件`, // 使用描述作为摘要
          uploader: userCache[file.userId]?.username || `用户${file.userId}`, // 使用缓存的用户名
          author: userCache[file.userId]?.username || `用户${file.userId}`, // 兼容前端其他地方使用的author字段
          userId: file.userId, // 保存作者ID用于后续使用
          avatarUrl: userCache[file.userId]?.avatarUrl, // 作者头像
          uploadDate: new Date(file.createdAt), // 上传日期
          createTime: file.createdAt ? new Date(file.createdAt).toLocaleDateString('zh-CN') : '未知时间',
          categoryId: file.categoryId,
          categoryName: categoryName, // 分类名称
          tags: Array.isArray(file.tags) ? file.tags : [],
          coverImage: file.coverImage?.trim?.()?.replace?.(/^`|`$/g, ''), // 去除前后的反引号和空格
          views: file.viewCount || 0,
          likes: file.likeCount || 0,
          downloads: file.downloadCount || 0,
          filetype: file.filetype,
          size: file.filesize || 0,
          isPublic: file.isPublic,
          isOriginal: file.isOriginal
        };
      });
    } else {
      // 如果后端返回的是ResponseEntity格式
      console.error('Unexpected response format for articles');
    }
  } catch (error: any) {
    console.error('获取文件数据失败:', error);
    // 可以考虑在这里设置一个空数组或者显示错误信息
    files.value = [];
  }
};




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


// 查看用户资料
const viewUserProfile = (userId: string) => {
  goToUserProfile(router, userId);
}; 
// 分类滚动方法
const scrollCategories = (scrollAmount: number) => {
  if (categoryScrollerRef.value) {
    categoryScrollerRef.value.scrollBy({ left: scrollAmount, behavior: 'smooth' });
  }
};

const handleScroll = () => {
  if (categoryScrollerRef.value) {
    showLeftArrow.value = categoryScrollerRef.value.scrollLeft > 0;
    showRightArrow.value = categoryScrollerRef.value.scrollLeft < categoryScrollerRef.value.scrollWidth - categoryScrollerRef.value.clientWidth;
  }
};

// 过滤后的文件列表
const filteredFiles = computed(() => {
  let result = files.value.filter(file => {
    return file.name.toLowerCase().includes(searchQuery.value.toLowerCase());
  });
  
  // 按分类过滤
  if (selectedCategory.value && selectedCategory.value.id !== 0) {
    result = result.filter(file => {
      // 使用文件的实际分类属性进行过滤
      return file.categoryId === selectedCategory.value.id;
    });
  }
  
  return result;
});

// 分页计算
const paginatedFiles = computed(() => {
  const startIndex = (currentPage.value - 1) * filesPerPage;
  const endIndex = startIndex + filesPerPage;
  return filteredFiles.value.slice(startIndex, endIndex);
});

const totalPages = computed(() => Math.ceil(filteredFiles.value.length / filesPerPage));

// 社区统计数据
const fileCount = computed(() => files.value.length);
const totalDownloads = computed(() => {
  return files.value.reduce((sum, file) => sum + (file.downloads || 0), 0);
});
const totalContributors = computed(() => {
  const contributors = new Set(files.value.map(file => file.uploader));
  return contributors.size;
});

// 初始化数据
onMounted(async () => {
  loading.value = true;
  // 获取后端分类数据
  await getCategories();
  // 获取后端文件数据
  await fetchFiles();
  loading.value = false;
  
  // 初始化分类滚动
  nextTick(() => {
    handleScroll();
  });
  
  // 启动关键词轮换（5秒一次）
  startKeywordRotation();
  
  // 添加滚动事件监听
  window.addEventListener('scroll', handleWindowScroll);
});

// 组件卸载时清理定时器
onUnmounted(() => {
  stopKeywordRotation();
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleWindowScroll);
});
</script>

<style scoped>
@import '../assets/style/File.css';
@import '../assets/style/common.css';
</style>
