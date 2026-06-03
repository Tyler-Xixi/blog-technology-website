<template>
  <div class="home">
    <PageHeader />
    <main class="main-content">
      <div class="home-page">
        <div class="hero-section">
          <div class="hero-content">
            <div class="news-section">
              <h2 class="news-title">技术资讯</h2>
              <div class="news-grid" v-if="news.length > 0">
                <div 
                  v-for="(item, index) in news" 
                  :key="index"
                  class="news-card"
                  @click="openNews(item.url)"
                >
                  <div v-if="item.image" class="news-image">
                    <img :src="item.image" :alt="item.title" />
                  </div>
                  <div class="news-content">
                    <h3 class="news-card-title">{{ item.title }}</h3>
           
                    <div class="news-meta">
                      <span class="news-source">{{ item.source }}</span>
                      <span class="news-time">{{ formatNewsTime(item.publishedAt) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="loading-news">
                <div class="loading-spinner"></div>
                <p>加载中...</p>
              </div>
            </div>
          </div>
        </div>

        <div class="content-layout">
          <div class="content-left">
            <div class="section-header">
              <h2 class="section-title">
                <svg class="title-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M692.945 992s466.742-269.79 127.465-726.526c0 0 19.01 139.5-76.451 155.728 0 0-0.56-325.863-331.502-389.202 0 0 40.005 196.25-76.462 285.458 0 0-63.124 44.157-153.022-51.866 0 0 31.896 133.925-51.014 233.474 0 0-222.917 336.3 254.932 492.934 0 0-248.7-278.31 25.448-467.055-24.553 57.538-2.61 124.846 50.928 155.717 0 0-38.118-194.536 127.466-259.46 0 0-3.332 127.573 51.003 181.596C751.572 701.323 773.353 867.488 692.945 992z" fill="#FD5945"/>
                </svg>
                热门文章              </h2>
              <router-link to="/articles" class="view-all">查看全部  ></router-link>
            </div>
            <div class="articles-list">
              <div 
                v-for="article in paginatedArticles" 
                :key="article.id" 
                class="article-item"
              >
                <div class="article-content" :class="{ 'no-cover': !article.coverImage }">
                  <div class="article-main">
                    <div class="article-author">
                      <div class="author-avatar1" @click.stop="viewUserProfile(article.authorId)">
                        <img :src="article.avatarUrl" alt="头像" class="avatar-img">
                      </div>
                      <span class="author-name" @click.stop="viewUserProfile(article.authorId)">{{ article.author }}</span>
                    </div>
                    <h3 class="article-title" @click="viewArticle(article.id)">{{ article.title }}</h3>
                    <p class="article-summary" @click="viewArticle(article.id)">{{ article.summary }}</p>
                  </div>
                  <div v-if="article.coverImage" class="article-cover">
                    <img :src="article.coverImage" alt="封面" class="cover-img">
                  </div>
                </div>
                <div class="article-meta">
                  <div class="article-stats">
                    <span class="views">{{ article.views || 0 }}阅读 </span>
                    <span class="likes">{{ article.likes || 0 }}赞</span>
                    <span class="comments">{{ article.comments || 0 }}评论</span>
                    <div class="article-tags">
                      <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="content-right">
            <div class="card">
              <h3 class="sidebar-title">
               
                最新动态
                <button @click="toggleShowAll" class="show-more-btn" v-if="logs.length > 5">
                  {{ showAllLogs ? '收起' : '更多' }}
                  <span class="arrow">{{ showAllLogs ? '<' : '>' }}</span>
                </button>
              </h3>
              <div class="activity-list" v-if="latestActivities && latestActivities.length > 0">
                <div
                  v-for="activity in latestActivities"
                  :key="activity.id"
                  class="activity-item"
                >
                  <div class="activity-dot" :class="activity.type"></div>
                  <div class="activity-content">
                    <p class="activity-text">
                      <span class="activity-user" @click.stop="viewUserProfile(activity.userId)">{{ activity.user }}</span>
                      <span class="activity-action">{{ activity.action }}</span>
                      <span class="activity-target" @click.stop="viewResource(activity)">{{ activity.target }}</span>
                    </p>
                    <span class="activity-time">{{ activity.time }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="empty-activity">
                <div class="empty-icon">📭</div>
                <p class="empty-text">暂无最新动态</p>
              </div>
            </div>
            <div class="card">
              <h3 class="sidebar-title">热门标签</h3>
              <div class="tags-cloud">
                <span
                  v-for="tag in hotTags"
                  :key="tag.name"
                  class="tag-item"
                  @click="searchByTag(tag.name)"
                >
                  {{ tag.name }} {{ tag.count }}
                </span>
              </div>
            </div>

            

            <div class="card quick-links-card">
              <h3 class="sidebar-title">快捷入口</h3>
              <div class="shortcuts-grid">
              <router-link to="/articles" class="shortcut-item">
                <div class="shortcut-icon">
                  <i class="icon icon-article"></i>
                </div>
                <span class="shortcut-label">文章</span>
              </router-link>
              <router-link to="/files" class="shortcut-item">
                <div class="shortcut-icon">
                  <i class="icon icon-file"></i>
                </div>
                <span class="shortcut-label">文件</span>
              </router-link>
              <router-link to="/links" class="shortcut-item">
                <div class="shortcut-icon">
                  <i class="icon icon-link"></i>
                </div>
                <span class="shortcut-label">友链</span>
              </router-link>
              <router-link to="/openclaw" class="shortcut-item">
                <div class="shortcut-icon">
                  <i class="icon icon-ai"></i>
                </div>
                <span class="shortcut-label">AI</span>
              </router-link>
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
import { ref, computed, onMounted, onActivated, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import PageHeader from '@/components/PageHeader.vue'
import PageFoot from '@/components/PageFoot.vue'
import { publicApi } from '@/config/api';
import { authApi } from '@/config/api';
import websocket from '@/utils/websocket';
import { goToArticle, goToFile, goToUserProfile } from '@/utils/navigation';

const router = useRouter();

const articles = ref<any[]>([]);
const tags = ref<any[]>([]);

const articleCount = ref(0);
const userCount = ref(0);

const animatedArticles = ref(0);
const animatedUsers = ref(0);

const currentPage = ref(1);
const articlesPerPage = 10;

const isLoggedIn = ref(false);
const username = ref('');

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

// 新闻相关
// 新闻数据
const news = ref<any[]>([]);

// 新闻数据接口
interface NewsItem {
  title: string;
  description: string;
  url: string;
  image: string;
  source: string;
  publishedAt: string;
}

// 最新动态相关
interface ArticleLog {
  id: number
  articleTitle: string
  userId: number
  username: string
  actionType: string
  actionDescription: string
  createdAt: string
  resourceId?: number
  resourceType: string
  articleId?: number
  operationType?: string
}

const logs = ref<ArticleLog[]>([])

const formatTime = (time: string) => {
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  
  if (minutes < 1) return '刚刚';
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return date.toLocaleDateString('zh-CN');
};

const handleNewLog = (log: ArticleLog) => {
  // 新消息添加到列表顶部
  logs.value.unshift(log)
  // 只保留最近 10 条
  if (logs.value.length > 10) {
    logs.value.pop()
  }
}

const animateNumber = (target: number, callback: (val: number) => void) => {
  const duration = 1500;
  const steps = 60;
  const increment = target / steps;
  let current = 0;
  const timer = setInterval(() => {
    current += increment;
    if (current >= target) {
      callback(target);
      clearInterval(timer);
    } else {
      callback(Math.floor(current));
    }
  }, duration / steps);
};

onMounted(async () => {
  // 检查登录状态
  const token = localStorage.getItem('token');  
  if (token) {
    isLoggedIn.value = true;
    try {
      const userRes = await authApi.get('/api/users/me');
      if (userRes.data && userRes.data.username) {
        username.value = userRes.data.username;
      }
    } catch (error) {
      isLoggedIn.value = false;
      username.value = '';
    }
  }

  try {
    const [articlesRes, tagsRes] = await Promise.all([
      publicApi.get('/api/articles'),
      publicApi.get('/api/tags')
    ]);

    if (Array.isArray(articlesRes.data)) {
      // 收集所有唯一的作者 ID
      const uniqueAuthorIds = [...new Set(articlesRes.data.map((article: any) => article.authorId))];
      
      // 创建作者信息缓存
      const authorCache: Record<string, any> = {};
      
      // 并行获取所有作者信息
      const authorPromises = uniqueAuthorIds.map(async (authorId) => {
        try {
          const authorResponse = await publicApi.get(`/api/users/${authorId}`);
          if (authorResponse.data) {
            authorCache[authorId] = {
              username: authorResponse.data.username || authorResponse.data.name || `作者${authorId}`,
              avatarUrl: authorResponse.data.avatarUrl
            };
          } else {
            authorCache[authorId] = {
              username: `作者${authorId}`,
              avatarUrl: null
            };
          }
        } catch (error) {
          authorCache[authorId] = {
            username: `作者${authorId}`,
            avatarUrl: null
          };
        }
      });
      
      // 等待所有作者信息获取完成
      await Promise.all(authorPromises);
      
      // 处理文章数据，格式化字段
      articles.value = articlesRes.data.map((article: any) => ({
        ...article,
        summary: article.excerpt || article.summary || (article.content ? article.content.substring(0, 80) + '...' : '暂无简介'),
        author: article.authorName || authorCache[article.authorId]?.username,
        avatarUrl: authorCache[article.authorId]?.avatarUrl || 'https://via.placeholder.com/40x40/4A90E2/FFFFFF?text=U',
        tags: Array.isArray(article.tags) ? article.tags.map((tag: any) => tag.name || tag) : [],
        coverImage: article.coverImage,
        views: article.views || 0,
        likes: article.likes || 0,
        comments: article.comments || 0
      }));
      articleCount.value = articlesRes.data.length;
      userCount.value = uniqueAuthorIds.length + 128;
    }

    if (Array.isArray(tagsRes.data)) {
      tags.value = tagsRes.data;
    }

    setTimeout(() => {
      animateNumber(articleCount.value, val => animatedArticles.value = val);
      animateNumber(userCount.value, val => animatedUsers.value = val);
    }, 300);
  } catch (error) {
    console.error('获取数据失败:', error);
    animateNumber(0, val => animatedArticles.value = val);
    animateNumber(128, val => animatedUsers.value = val);
  }

  // 加载最新动态
  try {
    const logsRes = await publicApi.get('/api/article-logs/recent');
    if (logsRes.data && logsRes.data.data && logsRes.data.data.length > 0) {
      logs.value = logsRes.data.data;
    } else {
    }
  } catch (error) {
    console.error('获取动态失败:', error);
  }

  // 连接 WebSocket 接收实时消息
  websocket.connect(handleNewLog);
  
  // 调用API获取新闻数据
  await fetchNews();
  
  // 添加滚动事件监听
  window.addEventListener('scroll', handleScroll);
});

// 组件卸载时清理
onUnmounted(() => {
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleScroll);
});

// 组件激活时检查登录状态（用于 keep-alive 缓存）
onActivated(async () => {
  const token = localStorage.getItem('token');
  
  if (token) {
    isLoggedIn.value = true;
    authApi.get('/api/users/me')
      .then(userRes => {
        if (userRes.data && userRes.data.username) {
          username.value = userRes.data.username;
        }
      })
      .catch((error) => {
        isLoggedIn.value = false;
        username.value = '';
      });
  } else {
    isLoggedIn.value = false;
    username.value = '';
  }
  
  // 组件激活时更新新闻数据
  await fetchNews();
});

const paginatedArticles = computed(() => {
  if (!articles.value || articles.value.length === 0) return [];
  const startIndex = (currentPage.value - 1) * articlesPerPage;
  const endIndex = startIndex + articlesPerPage;
  return articles.value.slice(startIndex, endIndex);
});

const hotTags = computed(() => {
  // 统计每个标签的文章数量
  const tagCountMap: Record<string, number> = {};
  
  articles.value.forEach(article => {
    if (Array.isArray(article.tags)) {
      article.tags.forEach((tag: any) => {
        const tagName = tag.name || tag;
        tagCountMap[tagName] = (tagCountMap[tagName] || 0) + 1;
      });
    }
  });
  
  // 转换为数组并按数量排序，取前 12 个
  return Object.entries(tagCountMap)
    .map(([name, count]) => ({ name, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 12);
});

const showAllLogs = ref(false)

const latestActivities = computed(() => {
  const limit = showAllLogs.value ? 20 : 5
  return logs.value.slice(0, limit).map(log => ({
    id: log.id,
    user: log.username,
    action: log.actionDescription,
    target: log.articleTitle,
    time: formatTime(log.createdAt),
    type: log.actionType,
    userId: log.userId,
    fileId: log.resourceType === 'FILE' ? log.resourceId : null,
    articleId: log.resourceType === 'ARTICLE' ? log.resourceId : null
  }));
})

const toggleShowAll = () => {
  showAllLogs.value = !showAllLogs.value
}

const viewResource = (activity: any) => {
  if (activity.articleId) {
    // 跳转到文章详情页
    goToArticle(router, activity.articleId);
  } else if (activity.fileId) {
    // 跳转到文件详情页
    goToFile(router, activity.fileId);
  }
};

const viewArticle = (id: number) => {
  goToArticle(router, id);
};

const viewUserProfile = (userId: number) => {
  goToUserProfile(router, userId);
};  

const searchByTag = (tag: string) => router.push({ path: '/articles', query: { tag } });

// 打开新闻链接
const openNews = (url: string) => {
  window.open(url, '_blank', 'noopener,noreferrer');
};

// 格式化新闻时间
const formatNewsTime = (time: string) => {
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  
  if (hours < 1) return '刚刚';
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return date.toLocaleDateString('zh-CN');
};

// 获取新闻数据 - 从后端API获取分类ID为13的文章
const fetchNews = async () => {
  try {
    // 调用后端API获取分类ID为13的文章
    const response = await publicApi.get('/api/articles/category/13');
    if (Array.isArray(response.data)) {
      // 收集所有唯一的作者ID
      const uniqueAuthorIds = [...new Set(response.data.map((article: any) => article.authorId))];
      
      // 创建作者信息缓存
      const authorCache: Record<string, any> = {};
      
      // 并行获取所有作者信息
      const authorPromises = uniqueAuthorIds.map(async (authorId) => {
        try {
          const authorResponse = await publicApi.get(`/api/users/${authorId}`);
          if (authorResponse.data) {
            authorCache[authorId] = {
              username: authorResponse.data.username || authorResponse.data.name || `作者${authorId}`,
              avatarUrl: authorResponse.data.avatarUrl
            };
          } else {
            authorCache[authorId] = {
              username: `作者${authorId}`,
              avatarUrl: null
            };
          }
        } catch (error) {
          authorCache[authorId] = {
            username: `作者${authorId}`,
            avatarUrl: null
          };
        }
      });
      
      // 等待所有作者信息获取完成
      await Promise.all(authorPromises);
      
      // 将后端返回的文章数据转换为新闻格式
      news.value = response.data.map((article: any) => ({
        title: article.title,
        description: article.summary || article.content?.substring(0, 80) + '...' || '暂无简介',
        url: `/articles/${article.id}`,
        image: article.coverImage || `https://via.placeholder.com/200x120/4f46e5/ffffff?text=${encodeURIComponent(article.title)}`,
        source: authorCache[article.authorId]?.username || '未知作者',
        publishedAt: article.createdAt || new Date().toISOString()
      }));
    }
  } catch (error) {
    console.error('获取新闻失败:', error);
    news.value = [];
  }
};
</script>

<style scoped>
@import '../assets/style/Home.css';
@import '../assets/style/common.css';
</style>
