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
                  :key="category" 
                  :class="['category-item', { active: selectedCategory === category }]"
                  @click="selectedCategory = category"
                >
                  {{ category }}
                </div>
              </div>
              <button class="scroll-btn right" @click="scrollCategories(300)">
                &gt;
              </button>
            </div>
          </div>
        </div>

        <div v-if="loading" class="loading">加载中...</div>
        
        <div v-else-if="filteredArticles.length === 0" class="no-articles">
          没有找到符合条件的文章
        </div>

        <div class="articles-layout">
          <div class="articles-list">
            <div 
              v-for="article in paginatedArticles" 
              :key="article.id" 
              class="article-item"
              
            >
              <div class="article-content" :class="{ 'no-cover': !article.coverImage }" @click="viewArticle(article.id)">
                <div class="article-main">
                  <div class="article-author">
                    <div 
                      class="author-avatar1" style="margin-left: 10px; cursor: pointer;" @click.stop="viewUserProfile(article.authorId)">
                        <img :src="article.avatarUrl" alt="头像" class="avatar-img">
                      </div>
                      <span class="author-name" style="cursor: pointer;" @click.stop="viewUserProfile(article.authorId)">{{ article.author }}</span>
                  </div>
                  <h3 class="article-title">{{ article.title }}</h3>
                  <p class="article-summary" style="cursor: pointer;">{{ article.summary || article.content }}</p>
                </div>
                <div v-if="article.coverImage!=null" class="article-cover">
                  <img :src="article.coverImage" alt="封面" class="cover-img">
                </div>
              </div>
              <div class="article-meta">
                <div class="article-stats">
                  <span class="views">{{ formatNumber(article.views || 0) }}阅读 </span>
                  <span class="likes">{{ article.likes || 0 }}赞</span>
                  <span class="comments">{{ article.comments || 0 }}评论</span>
                  <div class="article-tags">
                    <span 
                      v-for="tag in article.tags" 
                      :key="tag" 
                      class="tag"
                    >
                      {{ tag }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 推荐区域容器 -->
          <div class="recommendations-container">
            <!-- 作者推荐部分 -->
            <div class="author-recommendation">
              <h3 class="recommendation-title">作者推荐</h3>
              <div class="author-list">
                <div v-for="author in recommendedAuthors" :key="author.id" class="author-item">
                  <div class="author-info">
                     <div class="author-avatar1">
                      <img  :src="author.avatarUrl" :alt="author.name" class="avatar-img" />
                      
                    </div>
                    <div class="author-details">
                      <div @click="viewUserProfile(author.id)" class="author-name1">{{ author.name }}</div>
                      <div class="author-bio1">{{ author.bio}}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 精选博客部分 -->
            <div class="author-recommendation">
              <h3 class="recommendation-title">精选博客</h3>
              <div class="author-list">
                <div v-for="blog in featuredBlogs" :key="blog.id" class="author-item">
                  <div class="author-info">
                    <div class="author-avatar1">
                      <img :src="blog.avatarUrl" :alt="blog.author || blog.name" class="avatar-img" />
                    </div>
                    <div class="author-details">
                      <div  @click.stop="viewArticle(blog.id)" class="author-name1">{{ blog.name }}</div>
                      <div class="author-bio1">{{ blog.bio }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页组件 -->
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
import { ref, onMounted, onUnmounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import { publicApi } from '@/config/api';
import { goToArticle, goToUserProfile } from '@/utils/navigation';

// 响应式数据
const router = useRouter();
const articles = ref<any[]>([]);
const loading = ref(true);
const searchQuery = ref('');
const selectedCategory = ref('全部');
const currentPage = ref(1);
const articlesPerPage = 9;
const showLeftArrow = ref(false); // 控制左箭头显示状态
const categoryScrollerRef = ref<HTMLElement | null>(null); // 分类滚动容器引用
const viewArticle = (id: number) => {
  goToArticle(router, id);
};

// 查看用户资料
const viewUserProfile = (userId: string) => {
  goToUserProfile(router, userId);
};  
// 获取文章数据的方法
const fetchArticles = async () => {
  try {
    const response = await publicApi.get('/api/articles');
    if (Array.isArray(response.data)) {
      // 收集所有唯一的作者ID
      const uniqueAuthorIds = [...new Set(response.data.map((article: any) => article.authorId))];
      
      // 创建一个缓存来存储用户信息
      const authorCache: Record<string, any> = {};
      
      // 并行获取所有作者信息
      const authorPromises = uniqueAuthorIds.map(async (authorId) => {
        try {
          const authorResponse = await publicApi.get(`/api/users/${authorId}`);
          if (authorResponse.data) {
            authorCache[authorId] = {
              username: authorResponse.data.username || `作者${authorId}`,
              avatarUrl: authorResponse.data.avatarUrl,
              personalProfile: authorResponse.data.personalProfile
            };
          } else {
            authorCache[authorId] = {
              username: `作者${authorId}`,
              avatarUrl: null,
              personalProfile: ''
            };
          }
        } catch (error) {
          authorCache[authorId] = {
            username: `作者${authorId}`,
            avatarUrl: null,
            personalProfile: ''
          };
        }
      });
      
      // 等待所有作者信息获取完成
      await Promise.all(authorPromises);
      
      // 映射字段到前端期望的格式
      articles.value = response.data.map((article: any) => ({
        id: article.id,
        title: article.title,
        summary: article.excerpt, 
        content: article.content,
        author: article.authorName || authorCache[article.authorId]?.username, // 使用缓存的用户名
        authorId: article.authorId, // 保存作者 ID 用于后续使用
        avatarUrl: authorCache[article.authorId]?.avatarUrl, // 作者头像
        personalProfile: authorCache[article.authorId]?.personalProfile || article.personalProfile, // 作者个人简介
        createTime: article.publishedAt ? new Date(article.publishedAt).toLocaleDateString('zh-CN') : '未知时间',
        category: article.category?.name || article.category, // 如果 category 是对象，取其 name 属性
        tags: Array.isArray(article.tags) ? article.tags.map((tag: any) => tag.name || tag) : [],
        coverImage: article.coverImage,
        views: article.views || 0,
        likes: article.likes || 0,
        comments: article.comments || 0,
        favorites: article.favorites || 0
      }));
    } else {
      // 如果后端返回的是ResponseEntity格式
      console.error('Unexpected response format for articles');
    }
  } catch (error: any) {
    console.error('获取文章数据失败:', error);
    // 可以考虑在这里设置一个空数组或者显示错误信息
    articles.value = [];
  }
};

// 分类列表响应式数据
const categories = ref<string[]>([]);

// 获取分类数据的方法
const fetchCategories = async () => {
  try {
    const response = await publicApi.get('/api/categories');
    if (Array.isArray(response.data)) {
      // 提取name字段并添加"全部"选项
      categories.value = ['全部', ...response.data.map((item: any) => item.name)];
    } else if (response.data.success) {
      // 如果后端返回的是{ success: true, data: [...] }格式
      categories.value = ['全部', ...response.data.data.map((item: any) => item.name)];
    } else {
      console.error('获取分类数据失败:', response.data.message);
    }
  } catch (error: any) {
    console.error('请求分类数据时发生错误:', error);
  }
};



// 推荐作者数据
const recommendedAuthors = ref<any[]>([]);
// 精选博客数据
const featuredBlogs = ref<any[]>([]);
// 跳转精选博客
// 更新精选博客数据
const updateFeaturedBlogs = () => {
  // 按点赞量和浏览量综合排序，取前7篇热门文章
  const sortedBlogs = [...articles.value]
    .sort((a, b) => {
      // 综合评分 = 点赞数*2 + 浏览量/10
      const scoreA = a.likes * 2 + a.views / 10;
      const scoreB = b.likes * 2 + b.views / 10;
      return scoreB - scoreA; // 降序排列
    })
    .slice(0, 7)
    .map((article) => ({
      id: article.id,  // 使用原文章的真实id
      name: article.title,
      bio: article.summary || (article.content ? (article.content.substring(0, 50) + '...') : '暂无简介'),
      author: article.author,
      avatarUrl: article.avatarUrl
    }));
  
  featuredBlogs.value = sortedBlogs;
};

// 过滤后的文章列表
const filteredArticles = computed(() => {
  return articles.value.filter(article => {
    const matchesSearch = 
      article.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      article.summary.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      (article.content && article.content.toLowerCase().includes(searchQuery.value.toLowerCase()));
    
    const matchesCategory = selectedCategory.value === '全部' || article.category === selectedCategory.value;
    
    return matchesSearch && matchesCategory;
  });
});

// 分页计算
const totalPages = computed(() => Math.ceil(filteredArticles.value.length / articlesPerPage));

const paginatedArticles = computed(() => {
  const startIndex = (currentPage.value - 1) * articlesPerPage;
  const endIndex = startIndex + articlesPerPage;
  return filteredArticles.value.slice(startIndex, endIndex);
});

const formatNumber = (num: number) => {
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k';
  }
  return num.toString();
};

// 滚动事件处理函数
const handleScroll = () => {
  const scroller = categoryScrollerRef.value;
  if (scroller) {
    // 当滚动位置大于0时显示左箭头，否则隐藏
    showLeftArrow.value = scroller.scrollLeft > 0;
  }
};

// 滑动分类列表
const scrollCategories = (amount: number) => {
  const scroller = categoryScrollerRef.value;
  if (scroller) {
    scroller.scrollBy({ left: amount, behavior: 'smooth' });
    // 滑动后更新左箭头显示状态
    showLeftArrow.value = scroller.scrollLeft + amount > 0;
  }
};

// 随机切换搜索关键词
const switchSearchKeyword = () => {
  currentKeywordIndex.value = Math.floor(Math.random() * searchKeywords.length);
};

// 启动关键词循环定时器
const startKeywordRotation = () => {
  // 每5秒切换一次关键词
  keywordTimer.value = window.setInterval(switchSearchKeyword, 5000);
};

// 停止关键词循环定时器
const stopKeywordRotation = () => {
  if (keywordTimer.value) {
    clearInterval(keywordTimer.value);
    keywordTimer.value = null;
  }
};

// 搜索关键词数组
const searchKeywords = [
  'java', 'vue', 'react', 'angular', 'nodejs', 'express', 'mongodb', 
  'mysql', 'postgresql', 'docker', 'kubernetes', 'git', 'github', 'npm', 'yarn'
];

// 当前搜索词索引
const currentKeywordIndex = ref(0);
// 定时器ID
const keywordTimer = ref<number | null>(null);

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

// 更新推荐作者数据
const updateRecommendedAuthors = () => {
  // 统计每个作者的文章数量
  const authorArticleCount: Record<string, number> = {};
  articles.value.forEach(article => {
    const count = authorArticleCount[article.authorId];
    if (count !== undefined) {
      authorArticleCount[article.authorId] = (authorArticleCount[article.authorId] || 0) + 1;
    } else {
      authorArticleCount[article.authorId] = 1;
    }
  });

  // 使用Map来收集唯一的作者信息
  const authorMap = new Map();

  articles.value.forEach(article => {
    if (!authorMap.has(article.authorId)) {
      // 如果作者还没有被添加，则添加到map中
      authorMap.set(article.authorId, {
        id: article.authorId,
        name: article.author,
        bio: article.personalProfile || `发布了${authorArticleCount[article.authorId]}篇文章`,
        avatarUrl: article.avatarUrl || 'https://via.placeholder.com/100x100/4A90E2/FFFFFF?text=' + article.author.charAt(0).toUpperCase()
      });
    }
  });

  // 转换为数组并限制为前7个作者
  recommendedAuthors.value = Array.from(authorMap.values()).slice(0, 7);
};

// 监听文章数据变化，更新精选博客和推荐作者
watch(articles, () => {
  updateFeaturedBlogs();
  updateRecommendedAuthors();
}, { deep: true });

// 初始化数据
onMounted(async () => {
  try {
    // 实际项目中这里会调用API获取文章数据
    await fetchArticles();
    
    // 获取分类数据
    await fetchCategories();
    
    // 更新推荐作者数据
    updateRecommendedAuthors();
    
    // 更新精选博客数据
    updateFeaturedBlogs();
    
    // 启动搜索关键词循环
    startKeywordRotation();
    
    // 添加滚动事件监听
    window.addEventListener('scroll', handleWindowScroll);
  } catch (error) {
    console.error('获取文章数据失败:', error);
    // 错误处理已经在fetchArticles函数中完成
  } finally {
    loading.value = false;
  }
});

// 组件卸载时清理定时器
onUnmounted(() => {
  stopKeywordRotation();
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleWindowScroll);
});

// 监听筛选条件变化，重置到第一页
watch([searchQuery, selectedCategory], () => {
  currentPage.value = 1;
});
</script>

<style scoped>
@import '../assets/style/Articles.css';
@import '../assets/style/common.css';
</style>
