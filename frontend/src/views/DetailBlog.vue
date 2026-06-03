<template>
  <div class="detail-blog-container">
    <PageHeader />
    <main class="main-content">
      <div class="blog-detail-page">
        <div v-if="loading" class="loading">
          <div class="loading-spinner"></div>
          <p>正在加载文章...</p>
        </div>
        
        <div v-else-if="!canViewArticle" class="not-public-notice">
          <div class="notice-icon">
            {{ articleStatus === 'pending_review' ? '⏳' : articleStatus === 'rejected' ? '❌' : '🔒' }}
          </div>
          <h2>
            {{ articleStatus === 'pending_review' ? '文章待审核' : 
               articleStatus === 'rejected' ? '文章审核未通过' : '文章未公开' }}
          </h2>
          <p>{{ articleStatusMessage }}</p>
          <button @click="goBack" class="back-btn">返回上一页</button>
        </div>
        
        <div v-else-if="article" class="blog-content">
          <article class="article-detail">
            <header class="article-header">
              <h1 class="article-title">{{ article.title }}</h1>
              <div class="article-meta">
                <div class="author-info">
                  <div @click="viewUserProfile(article.authorId)" class="author-avatar" :style="{ backgroundImage: article.avatarUrl ? `url(${article.avatarUrl})` : 'none', backgroundColor: article.avatarUrl ? 'transparent' : '#0d6efd' }">
                    <img :src="article.avatarUrl" alt="头像" class="avatar">
                  </div>
                    <div class="author-details" @click="viewUserProfile(article.authorId)">
                      <div class="author-name">{{ article.author }}</div>
                    </div>
                    <div style="margin-top: 2px;">
                      <span v-if="article.isOriginal" class="original-tag">原创</span>
                      <span v-else class="reprint-tag">转载</span>
                      <span class="publish-time">于{{ formatPublishDate(article.publishedAt) }}发布</span>
                      <span class="category-tag">{{ article.articleCategory.name}}</span>
                    </div>                   
               </div>
                <div class="article-stats">
                  <div>
                    <span @click="handleLike" :class="['likes', { 'user-liked': userHasLiked }]">{{ article.likes || 0 }}</span>
                  </div>
                  <span @click="scrollToComments" class="comments" style="cursor: pointer;">{{ article.comments || 0 }} </span>
                  <span class="views"> {{ formatNumber(article.views||0) }}</span>
                </div>               
              </div>
            </header>
            
             <div class="article-category">
              <div class="article-tags">
                <span class="tag-title">文章标签：</span>
                <span 
                  v-for="tag in article.tags" 
                  :key="tag" 
                  class="tag"
                >
                  {{ tag.name}}
                </span>
              </div>
            </div>
           
            
            <div class="article-body">
              <!-- 文章简介 -->
              <div class="file-intro">
                <h3 class="section-title">文章简介</h3>
                <div class="file-intro-content">
                  <p v-if="article.excerpt">{{ article.excerpt }}</p>
                  <p v-else>暂无文章简介</p>
                </div>
              </div>              
              <div v-html="sanitizedArticleContent" class="content-rendered"></div>
            </div>
            

          </article>
          
          <!-- 评论区 -->
          <section class="comment-section">
            <h3>评论区</h3>
            <div class="comment-form">
              <textarea 
                v-model="commentContent" 
                :placeholder="replyingTo ? `回复 @${replyAuthor}：` : '请输入您的评论...'"
                class="comment-input"
                rows="4"
              ></textarea>
              <div class="comment-form-actions">
                <button 
                  @click="cancelReply"
                  v-if="replyingTo"
                  class="cancel-reply-btn"
                >
                  取消回复
                </button>
                <button 
                  @click="submitComment" 
                  :disabled="!commentContent.trim() || submittingComment"
                  class="submit-comment-btn"
                >
                  {{ submittingComment ? '提交中...' : (replyingTo ? '回复' : '发表评论') }}
                </button>
              </div>
            </div>
            
            <div class="comments-list">
              <div 
                v-for="comment in comments" 
                :key="comment.id" 
                class="comment-item"
              >
                <div class="comment-avatar">
                  <img :src="comment.avatarUrl" alt="comment.author" class="avatar">
                </div>
                <div class="comment-content">
                  <div class="comment-header">
                   <span class="comment-author">
                      {{ comment.author || '匿名用户' }}
                      <span style="color: #6c757d; display: inline-block; margin-left: 10px;">
                        {{ formatDate(comment.createdAt) }}
                      </span>
                  </span>
                       <div class="comment-actions">
                        <span @click="handleCommentLike(comment)" :class="['likes', { 'user-liked': comment.userHasLiked }]">
                          {{ comment.likes > 0 ? comment.likes : '' }}
                        </span>
                        <button 
                          v-if="!isCurrentUser(comment.userId)" 
                          @click="startReply(comment.id, comment.author)"
                          class="reply-btn"
                        >
                          回复
                        </button>
                        <button 
                          v-if="isCurrentUser(comment.userId)" 
                          @click="deleteComment(comment.id)"
                          class="delete-btn"
                        >
                          删除
                        </button>
                      </div>   
                  </div>
                  <div class="comment-text">{{ comment.content }}
                  </div>
                 
          
                  
                  <!-- 子评论 -->
                   <div class="replies-container" v-if="comment.replies && comment.replies.length > 0">
                     <div class="comment-item reply-item" v-for="reply in comment.replies" :key="reply.id">
                       <img :src="reply.avatarUrl" alt="头像" class="avatar">
                       <div class="comment-content">
                         <div class="comment-header">
                           <span class="comment-author">{{ reply.author }} <span class="comment-time">{{ formatDate(reply.createdAt) }}</span></span>
                          <div class="comment-actions">
                           <span @click="handleCommentLike(reply)" :class="['likes', { 'user-liked': reply.userHasLiked }]">
                             {{ reply.likes > 0 ? reply.likes : '' }}
                           </span>
                           <button 
                             v-if="!isCurrentUser(reply.userId)" 
                             @click="startReply(reply.id, reply.author)"
                             class="reply-btn"
                           >
                             回复
                           </button>
                           <button 
                             v-if="isCurrentUser(reply.userId)" 
                             @click="deleteComment(reply.id)"
                             class="delete-btn"
                           >
                             删除
                           </button>
                         </div>
                          </div>
                         <div class="comment-text">
                           <span class="reply-to" v-if="reply.parentId">回复 @{{ getCommentAuthor(reply.parentId) }}：</span>
                           {{ reply.content }}
                         </div>
                       </div>
                     </div>
                   </div>
                </div>
              </div>
              
              <div v-if="comments.length === 0" class="no-comments">
                暂无评论，快来抢沙发吧！
              </div>
            </div>
          </section>
          
          <!-- 确认对话框 -->
          <div v-if="showConfirmDialog" class="confirm-dialog-overlay">
            <div class="confirm-dialog">
              <div class="confirm-dialog-header">{{ confirmDialogTitle }}</div>
              <div class="confirm-dialog-body">{{ confirmDialogMessage }}</div>
              <div class="confirm-dialog-footer">
                <button @click="cancelConfirm" class="confirm-btn cancel">取消</button>
                <button @click="confirmAction" class="confirm-btn confirm">确定</button>
              </div>
            </div>
          </div>
          
          <!-- 通知元素 -->
          <div 
            v-if="showNotification" 
            :class="['notification', notificationType, { show: showNotification }]"
          >
            {{ notificationMessage }}
          </div>
        </div>
        
        <div v-else class="error-message">
          <h3>文章不存在</h3>
          <p>抱歉，找不到您要查看的文章。</p>
          <button @click="goBack" class="back-btn">返回上一页</button>
        </div>
      </div>
    </main>
    
    <!-- 回到顶部按钮 -->
    <button 
      v-if="showBackToTop" 
      @click="scrollToTop" 
      class="back-to-top"
      title="回到顶部"
    ></button>
    
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import { publicApi, authApi } from '@/config/api';

// 响应式数据
const router = useRouter();
const props = defineProps<{ articleId: string }>();
const article = ref<any>(null);
const loading = ref(true);
const userHasLiked = ref(false); 
const comments = ref<any[]>([]);
const commentContent = ref('');
const submittingComment = ref(false);
const replyingTo = ref<number | null>(null);
const replyAuthor = ref<string>('');

const allowedArticleTags = new Set([
  'a', 'blockquote', 'br', 'code', 'div', 'em', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
  'hr', 'img', 'li', 'ol', 'p', 'pre', 's', 'span', 'strong', 'table', 'tbody',
  'td', 'th', 'thead', 'tr', 'u', 'ul'
]);

const allowedArticleAttrs: Record<string, Set<string>> = {
  a: new Set(['href', 'title', 'target', 'rel']),
  img: new Set(['src', 'alt', 'title', 'width', 'height']),
  code: new Set(['class']),
  pre: new Set(['class']),
  span: new Set(['class']),
  div: new Set(['class']),
  p: new Set(['class'])
};

const isSafeArticleUrl = (value: string, image = false) => {
  const url = value.trim();
  if (!url) return false;
  if (url.startsWith('#') || url.startsWith('/')) return true;
  if (image && /^data:image\/(png|jpe?g|gif|webp|svg\+xml);base64,/i.test(url)) return true;
  return /^(https?:|mailto:)/i.test(url);
};

const sanitizeArticleHtml = (html: string) => {
  const doc = new DOMParser().parseFromString(html || '', 'text/html');
  const cleanNode = (node: Node) => {
    Array.from(node.childNodes).forEach(cleanNode);

    if (node.nodeType !== Node.ELEMENT_NODE) return;

    const element = node as HTMLElement;
    const tag = element.tagName.toLowerCase();

    if (tag === 'script' || tag === 'style') {
      element.remove();
      return;
    }

    if (!allowedArticleTags.has(tag)) {
      element.replaceWith(...Array.from(element.childNodes));
      return;
    }

    const allowedAttrs = allowedArticleAttrs[tag] || new Set<string>();
    Array.from(element.attributes).forEach((attr) => {
      const name = attr.name.toLowerCase();
      const value = attr.value;

      if (name.startsWith('on') || !allowedAttrs.has(name)) {
        element.removeAttribute(attr.name);
        return;
      }

      if ((name === 'href' || name === 'src') && !isSafeArticleUrl(value, tag === 'img')) {
        element.removeAttribute(attr.name);
      }
    });

    if (tag === 'a' && element.getAttribute('target') === '_blank') {
      element.setAttribute('rel', 'noopener noreferrer');
    }
  };

  cleanNode(doc.body);
  return doc.body.innerHTML;
};

const sanitizedArticleContent = computed(() => sanitizeArticleHtml(article.value?.content || ''));

// 当前登录用户信息
const currentUserId = ref<number | null>(null);
const currentUserType = ref<number | null>(null);

// 文章状态类型
type ArticleStatus = 'public' | 'not_public' | 'pending_review' | 'rejected';

// 获取文章状态
const articleStatus = computed<ArticleStatus>(() => {
  if (!article.value) return 'not_public';
  
  // 如果文章已公开且已审核通过
  if (article.value.isPublic && article.value.isPassed === 1) {
    return 'public';
  }
  
  // 如果文章未公开
  if (!article.value.isPublic) {
    return 'not_public';
  }
  
  // 如果文章已公开但未审核
  if (article.value.isPublic && article.value.isPassed === 0) {
    return 'pending_review';
  }
  
  // 如果文章已公开但审核未通过
  if (article.value.isPublic && article.value.isPassed === 2) {
    return 'rejected';
  }
  
  return 'not_public';
});

// 检查当前用户是否可以查看文章
const canViewArticle = computed(() => {
  if (!article.value) return false;
  
  // 如果文章已公开且已审核通过，所有人都可以查看
  if (article.value.isPublic && article.value.isPassed === 1) return true;
  
  // 如果文章未公开或未审核通过，只有作者或管理员可以查看
  const authorIdNum = Number(article.value.authorId);
  const currentUserIdNum = Number(currentUserId.value);
  
  // 检查是否是作者或管理员
  if (currentUserId.value && (authorIdNum === currentUserIdNum || currentUserType.value === 1)) {
    return true;
  }
  
  return false;
});

// 获取文章状态提示信息
const articleStatusMessage = computed(() => {
  if (!article.value) return '';
  
  const authorIdNum = Number(article.value.authorId);
  const currentUserIdNum = Number(currentUserId.value);
  const isAuthor = currentUserId.value && authorIdNum === currentUserIdNum;
  const isAdmin = currentUserType.value === 1;
  
  if (!article.value.isPublic) {
    return isAuthor || isAdmin ? '您的文章暂未公开' : '当前文章博主暂未公开，无法查看内容';
  }
  
  if (article.value.isPublic && article.value.isPassed === 0) {
    return isAuthor || isAdmin ? '您的文章正在审核中' : '当前文章正在审核中，无法查看内容';
  }
  
  if (article.value.isPublic && article.value.isPassed === 2) {
    return isAuthor || isAdmin ? '您的文章审核未通过' : '当前文章审核未通过，无法查看内容';
  }
  
  return '';
});

// 确认对话框相关数据
const showConfirmDialog = ref(false);
const confirmDialogTitle = ref('');
const confirmDialogMessage = ref('');
const confirmCallback = ref<(() => void) | null>(null);

// 通知相关数据
const showNotification = ref(false);
const notificationMessage = ref('');
const notificationType = ref<'success' | 'error' | 'warning' | 'info'>('info');

// 回到顶部按钮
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
const handleWindowScroll = () => {
  showBackToTop.value = window.scrollY > 300;
};

// 获取文章ID
const articleId = parseInt(props.articleId);

// 获取当前登录用户信息
const getCurrentUser = () => {
  try {
    const userInfo = localStorage.getItem('userInfo');
    if (userInfo) {
      const user = JSON.parse(userInfo);
      currentUserId.value = user.userId;
      currentUserType.value = Number(user.userType);
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
  }
};

// 获取文章详情
const fetchArticleDetail = async () => {
  try {
    // 获取当前用户信息
    getCurrentUser();
    
    // 首先获取文章详情
    const response = await publicApi.get(`/api/articles/${articleId}`);
    if (response.data) {
      // 获取作者信息
      if (response.data.authorId) {
        try {
          const authorResponse = await publicApi.get(`/api/users/${response.data.authorId}`);
          if (authorResponse.data) {
            article.value = {
              ...response.data,
              author: response.data.authorName || authorResponse.data.username,
              avatarUrl: authorResponse.data.avatarUrl,
              personalProfile: authorResponse.data.personalProfile
            };
          } else {
            article.value = {
              ...response.data,
              author: response.data.authorName || `作者${response.data.authorId}`,
              avatarUrl: null,
              personalProfile: ''
            };
          }
        
        } catch (error) {
          article.value = {
            ...response.data,
            author: response.data.authorName || `作者${response.data.authorId}`,
            avatarUrl: null,
            personalProfile: ''
          };
        }
      } else {
        article.value = response.data;
      }
    }
    
    // 检查用户是否已点赞该文章
    await checkUserLiked();
  } catch (error: any) {
    article.value = null;
  } finally {
    loading.value = false;
  }
};

// 用于存储时间差的响应式数据
const timeDiffs = ref<{ [key: string]: string }>({});

// 定时器ID存储
const timeUpdateTimer = ref<number | null>(null);

// 滚动到评论区
const scrollToComments = () => {
  const commentSection = document.querySelector('.comment-section');
  if (commentSection) {
    commentSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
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

// 格式化日期为相对时间
const formatDate = (dateString: string) => {
  if (!dateString) return '';
  
  // 使用时间戳作为唯一键
  const timeKey = dateString;
  
  // 如果还没有计算过这个时间，先计算一次
  if (!timeDiffs.value[timeKey]) {
    timeDiffs.value[timeKey] = calculateRelativeTime(new Date(dateString));
  }
  
  return timeDiffs.value[timeKey];
};

// 计算相对时间的辅助函数
const calculateRelativeTime = (date: Date) => {
  const now = new Date();
  const diffMs = now.getTime() - date.getTime();
  const diffSecs = Math.floor(diffMs / 1000);
  const diffMins = Math.floor(diffSecs / 60);
  const diffHours = Math.floor(diffMins / 60);
  const diffDays = Math.floor(diffHours / 24);
  const diffMonths = Math.floor(diffDays / 30);
  const diffYears = Math.floor(diffDays / 365);
  
  if (diffSecs < 60) {
    return `${diffSecs}秒前`;
  } else if (diffMins < 60) {
    return `${diffMins}分钟前`;
  } else if (diffHours < 24) {
    return `${diffHours}小时前`;
  } else if (diffDays < 30) {
    return `${diffDays}天前`;
  } else if (diffDays < 365) {
    if (diffMonths >= 6) {
      return `${diffMonths}个月前`;
    } else {
      return `${diffDays}天前`;
    }
  } else {
    if (diffYears >= 1) {
      return `${diffYears}年前`;
    } else {
      return `${Math.floor(diffDays / 30)}个月前`;
    }
  }
};

// 更新所有时间显示的函数
const updateTimeDisplays = () => {
  // 更新评论时间显示
  if (comments.value && comments.value.length > 0) {
    comments.value.forEach((comment: any) => {
      if (comment.createdAt) {
        timeDiffs.value[comment.createdAt] = calculateRelativeTime(new Date(comment.createdAt));
      }
      if (comment.replies && Array.isArray(comment.replies)) {
        comment.replies.forEach((reply: any) => {
          if (reply.createdAt) {
            timeDiffs.value[reply.createdAt] = calculateRelativeTime(new Date(reply.createdAt));
          }
        });
      }
    });
  }
};

// 显示确认对话框
const showConfirmDialogFn = (title: string, message: string, callback: () => void) => {
  confirmDialogTitle.value = title;
  confirmDialogMessage.value = message;
  confirmCallback.value = callback;
  showConfirmDialog.value = true;
};

// 确认操作
const confirmAction = () => {
  if (confirmCallback.value) {
    confirmCallback.value();
  }
  hideConfirmDialog();
};

// 取消确认
const cancelConfirm = () => {
  hideConfirmDialog();
};

// 隐藏确认对话框
const hideConfirmDialog = () => {
  showConfirmDialog.value = false;
  confirmDialogTitle.value = '';
  confirmDialogMessage.value = '';
  confirmCallback.value = null;
};

// 显示成功通知
const showSuccessNotification = (message: string, duration = 1000) => {
  notificationMessage.value = message;
  notificationType.value = 'success';
  showNotification.value = true;
  
  // 1秒后自动隐藏通知
  setTimeout(() => {
    hideNotification();
  }, duration);
};

// 显示通知
const showNotificationFn = (message: string, type: 'success' | 'error' | 'warning' | 'info' = 'info', duration = 3000) => {
  notificationMessage.value = message;
  notificationType.value = type;
  showNotification.value = true;
  
  // 自动隐藏通知
  setTimeout(() => {
    hideNotification();
  }, duration);
};

// 隐藏通知
const hideNotification = () => {
  showNotification.value = false;
};

// 在组件卸载时清理定时器
onUnmounted(() => {
  if (timeUpdateTimer.value) {
    clearInterval(timeUpdateTimer.value);
  }
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleWindowScroll);
});

const checkUserLiked = async () => {
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) { userHasLiked.value = false; return; }
  
  let userInfo;
  try { userInfo = JSON.parse(userInfoStr); } catch (error) { userHasLiked.value = false; return; }
  
  const userId = userInfo.userId;
  if (!userId) { userHasLiked.value = false; return; }
  
  try {
    const response = await authApi.post(`/api/articles/${articleId}/likes/check`);
    
    userHasLiked.value = response.status === 200 ? (response.data || false) : false;
  } catch (error: any) {
    const likedArticles = JSON.parse(localStorage.getItem('likedArticles') || '{}');
    const numericUserId = Number(userId);
    const userLikedKey = `${numericUserId}_${articleId}`;
    userHasLiked.value = !!likedArticles[userLikedKey];
  }
};
const formatNumber = (num: number) => {
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k';
  }
  return num.toString();
};

// 处理点赞
const handleLike = async () => {
  if (!article.value) return;
  
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) {
    showNotificationFn('请先登录后再点赞', 'warning');
    router.push('/login');
    return;
  }
  
  let userInfo;
  try {
    userInfo = JSON.parse(userInfoStr);
  } catch (error) {
    showNotificationFn('用户信息异常，请重新登录', 'error');
    router.push('/login');
    return;
  }
  
  const userId = userInfo.userId;
  if (!userId) {
    showNotificationFn('用户信息异常，请重新登录', 'error');
    router.push('/login');
    return;
  }
  
  try {
    const numericUserId = Number(userId);
    const endpoint = userHasLiked.value 
      ? `/api/articles/${articleId}/likes/decrement`
      : `/api/articles/${articleId}/likes/increment`;
    
    const response = await authApi.post(endpoint);
    
    if (response.status === 200) {
      article.value.likes = response.data;
      userHasLiked.value = !userHasLiked.value;
      
      const likedArticles = JSON.parse(localStorage.getItem('likedArticles') || '{}');
      const userLikedKey = `${numericUserId}_${articleId}`;
      if (userHasLiked.value) {
        likedArticles[userLikedKey] = true;
      } else {
        delete likedArticles[userLikedKey];
      }
      localStorage.setItem('likedArticles', JSON.stringify(likedArticles));
    }
  } catch (error) {
    showNotificationFn('点赞操作失败，请稍后重试', 'error');
  }
};

// 返回上一页
const goBack = () => {
  router.go(-1);
};

// 增加文章浏览量
const incrementViews = async () => {
  try {
    const response = await publicApi.post(`/api/articles/${articleId}/views/increment`);
    if (response.status === 200 && article.value) {
      article.value.views = response.data;
    }
  } catch (error) {
    console.error('增加浏览量失败:', error);
  }
};

// 根据评论ID获取用户信息
const getUserInfoByCommentId = async (commentId: number) => {
  try {
    // 首先根据评论ID获取用户ID
    const userIdResponse = await publicApi.get(`/api/comments/${commentId}/userId`);
    
    // 尝试解析为JSON，如果失败则使用原始文本
    let userId;
    try {
      const userIdData = userIdResponse.data;
      userId = typeof userIdData === 'object' && userIdData.hasOwnProperty('data') ? 
               userIdData.data : userIdData;
    } catch (e) {
      // 如果不是JSON格式，直接转换为数字
      userId = parseInt(String(userIdResponse.data).trim());
    }
    
    // 然后根据用户ID获取用户详细信息
    const userInfoResponse = await publicApi.get(`/api/users/${userId}`);
    
    const userInfoData = userInfoResponse.data;
    
    return {
      userId: userId,
      username: userInfoData.username,
      avatarUrl: userInfoData.avatarUrl
    };
  } catch (error: any) {
    console.error('获取用户信息失败:', error.message || error);
    return null;
  }
};

// 获取评论
const fetchComments = async () => {
  try {
    const response = await publicApi.get(`/api/comments/article/${articleId}`);
    if (response.status === 200) {
      // 先获取所有顶级评论
      const topLevelComments = response.data.filter((comment: any) => !comment.parentId);
      
      // 为每个顶级评论获取其回复并补充用户信息
      const commentsWithReplies = await Promise.all(topLevelComments.map(async (comment: any) => {
        const replies = await fetchReplies(comment.id);
        // 为评论添加用户信息
        const commentUserInfo = await getUserInfoByCommentId(comment.id);
        const updatedReplies = await Promise.all(replies.map(async (reply: any) => {
          const replyUserInfo = await getUserInfoByCommentId(reply.id);
          return {
            ...reply,
            createdAt: reply.createdAt || reply.createTime,
            // 使用从API获取的用户信息，如果获取失败则保持原有信息
            author: replyUserInfo?.username || reply.author || '匿名用户',
            avatarUrl: replyUserInfo?.avatarUrl || reply.avatarUrl,
            userId: Number(replyUserInfo?.userId || reply.userId),
            userHasLiked: false, // 默认未点赞，后续可以根据后端接口获取实际状态
            likes: reply.likes || 0 // 确保点赞数有默认值
          };
        }));
        
        return {
          ...comment,
          createdAt: comment.createdAt || comment.createTime,
          // 使用从API获取的用户信息，如果获取失败则保持原有信息
          author: commentUserInfo?.username || comment.author || '匿名用户',
          avatarUrl: commentUserInfo?.avatarUrl || comment.avatarUrl,
          userId: Number(commentUserInfo?.userId || comment.userId),
          replies: updatedReplies,
          userHasLiked: false, // 默认未点赞，后续可以根据后端接口获取实际状态
          likes: comment.likes || 0 // 确保点赞数有默认值
        };
      }));
      
      comments.value = commentsWithReplies;
    }
  } catch (error) {
    console.error('获取评论失败:', error);
    comments.value = [];
  }
};

// 开始回复
const startReply = (commentId: number, author: string) => {
  // 检查用户是否尝试回复自己的评论
  const userInfoStr = localStorage.getItem('userInfo');
  if (userInfoStr) {
    try {
      const userInfo = JSON.parse(userInfoStr);
      if (userInfo.username === author) {
        showNotificationFn('不能回复自己的评论', 'warning');
        return;
      }
    } catch (error) {
      console.error('解析用户信息失败:', error);
    }
  }
  
  replyingTo.value = commentId;
  replyAuthor.value = author;
  // 将焦点移到评论框
  const commentInput = document.querySelector('.comment-input') as HTMLTextAreaElement;
  if (commentInput) {
    commentInput.focus();
  }
};

// 取消回复
const cancelReply = () => {
  replyingTo.value = null;
  replyAuthor.value = '';
  commentContent.value = '';
};

// 提交评论
const submitComment = async () => {
  if (!commentContent.value.trim()) return;
  
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) {
    showNotificationFn('请先登录后再发表评论', 'warning');
    router.push('/login');
    return;
  }
  
  let userInfo;
  try {
    userInfo = JSON.parse(userInfoStr);
  } catch (error) {
    showNotificationFn('用户信息异常，请重新登录', 'error');
    router.push('/login');
    return;
  }
  
  const userId = userInfo.userId;
  if (!userId) {
    showNotificationFn('用户信息异常，请重新登录', 'error');
    router.push('/login');
    return;
  }
  
  submittingComment.value = true;
  
  try {
    const response = await authApi.post(
      '/api/comments',
      {
        content: commentContent.value,
        articleId: articleId,
        parentId: replyingTo.value, // 如果是回复，则设置父评论ID
        status: 1 // 假设1为正常状态
      },
      { headers: { 'Content-Type': 'application/json' } }
    );
    
    if (response.status === 200 || response.status === 201) {
      // 添加新评论到列表顶部或对应父评论下
      const newComment = {
        id: response.data.id || Date.now(),
        content: commentContent.value,
        author: userInfo.username || userInfo.nickname || '匿名用户',
        createdAt: new Date().toISOString(),
        userId: Number(userId),
        articleId: articleId,
        parentId: replyingTo.value,
        userHasLiked: false,
        likes: 0
      };
      
      if (replyingTo.value) {
        // 如果是回复，则查找对应评论并添加到其回复列表中
        const addReplyToComment = (commentsList: any[]) => {
          for (const comment of commentsList) {
            if (comment.id === replyingTo.value) {
              if (!comment.replies) {
                comment.replies = [];
              }
              // 为新回复获取用户信息
              const updatedNewComment = {
                ...newComment,
                author: userInfo.username || userInfo.nickname || '匿名用户',
                avatarUrl: userInfo.avatarUrl || null,
                userId: Number(userId)
              };
              comment.replies.unshift(updatedNewComment);
              return true;
            }
            // 递归检查已有回复中是否需要添加
            if (comment.replies && comment.replies.length > 0) {
              if (addReplyToComment(comment.replies)) {
                return true;
              }
            }
          }
          return false;
        };
        
        addReplyToComment(comments.value);
      } else {
        // 如果是顶级评论，则直接添加到主列表
        // 为新评论获取用户信息
        const updatedNewComment = {
          ...newComment,
          author: userInfo.username || userInfo.nickname || '匿名用户',
          avatarUrl: userInfo.avatarUrl || null,
          userId: Number(userId)
        };
        comments.value.unshift(updatedNewComment);
      }
      
      // 清空输入框并重置回复状态
      commentContent.value = '';
      replyingTo.value = null;
      replyAuthor.value = '';
      
      // 更新文章评论数
      if (article.value) {
        article.value.comments = (article.value.comments || 0) + 1;
      }

      // 调用后端接口增加文章评论数
      try {
        await authApi.post(`/api/articles/${articleId}/comments/increment`);
      } catch (incrementError) {
        console.error('更新文章评论数失败:', incrementError);
      }
      
      // 使用自定义成功通知
      showSuccessNotification('评论发表成功！');
    }
  } catch (error: any) {
    console.error('提交评论失败:', error);
    // 使用自定义错误通知
    showNotificationFn('评论发表失败，请稍后重试', 'error');
  } finally {
    submittingComment.value = false;
  }
};
// 获取评论作者名称
const getCommentAuthor = (commentId: number) => {
  // 查找评论作者名称
  const findAuthor = (commentsList: any[]): string | null => {
    for (const comment of commentsList) {
      if (comment.id === commentId) {
        return comment.author;
      }
      if (comment.replies && comment.replies.length > 0) {
        const author: string | null = findAuthor(comment.replies);
        if (author) return author;
      }
    }
    return null;
  };
  
  const author = findAuthor(comments.value);
  return author || '未知用户';
};

// 检查是否是当前用户
const isCurrentUser = (userId: number) => {
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) return false;
  
  try {
    const userInfo = JSON.parse(userInfoStr);
    // 确保类型一致后再比较
    return Number(userInfo.userId) === userId;
  } catch (error) {
    console.error('解析用户信息失败:', error);
    return false;
  }
};

// 处理评论点赞
const handleCommentLike = async (comment: any) => {
  // 检查用户是否已登录
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) {
    showNotificationFn('请先登录后再进行点赞操作', 'warning');
    router.push('/login');
    return;
  }
  
  try {
    if (comment.userHasLiked) {
      // 取消点赞
      await authApi.post(`/api/comments/${comment.id}/unlike`);
      comment.likes = Math.max(0, (comment.likes || 1) - 1);
      comment.userHasLiked = false;
    } else {
      // 点赞
      await authApi.post(`/api/comments/${comment.id}/like`);
      comment.likes = (comment.likes || 0) + 1;
      comment.userHasLiked = true;
    }
  } catch (error: any) {
    console.error('评论点赞/取消点赞失败:', error);
    showNotificationFn('操作失败，请稍后重试', 'error');
  }
};

// 删除评论
const deleteComment = async (commentId: number) => {
  // 使用自定义确认对话框
  showConfirmDialogFn(
    '删除评论',
    '确定要删除这条评论吗？此操作不可撤销。',
    async () => {
      try {
        // 发送删除请求
        const response = await authApi.delete(`/api/comments/${commentId}`);
        
        if (response.status === 200) {
          // 从评论列表中移除被删除的评论
          const removeCommentFromList = (commentsList: any[]): any[] => {
            return commentsList
              .filter(comment => comment.id !== commentId)
              .map(comment => {
                if (comment.replies && comment.replies.length > 0) {
                  return {
                    ...comment,
                    replies: comment.replies.filter((reply: any) => reply.id !== commentId)
                  };
                }
                return comment;
              });
          };
          
          // 更新评论列表，触发Vue响应式更新
          comments.value = removeCommentFromList(comments.value);
          
          // 使用自定义通知
          showNotificationFn('评论删除成功', 'success');
        }
      } catch (error: any) {
        console.error('删除评论失败:', error);
        // 使用自定义通知
        showNotificationFn('评论删除失败，请稍后重试', 'error');
      }
    }
  );
};

// 获取特定评论的回复
const fetchReplies = async (parentCommentId: number) => {
  try {
    const response = await publicApi.get(`/api/comments/replies/${parentCommentId}`);
    const replies = response.data || [];
    
    // 为每个回复获取用户信息
    const repliesWithUserInfo = await Promise.all(replies.map(async (reply: any) => {
      const userInfo = await getUserInfoByCommentId(reply.id);
      return {
        ...reply,
        // 使用从API获取的用户信息，如果获取失败则保持原有信息
        author: userInfo?.username || reply.author || '匿名用户',
        avatarUrl: userInfo?.avatarUrl || reply.avatarUrl,
        userId: Number(userInfo?.userId || reply.userId)
      };
    }));
    
    return repliesWithUserInfo;
  } catch (error) {
    console.error(`获取评论 ${parentCommentId} 的回复失败:`, error);
    return [];
  }
};


// 查看用户资料
const viewUserProfile = (userId: string) => {
  // 获取当前登录用户信息
  const userInfoStr = localStorage.getItem('userInfo');
  if (userInfoStr) {
    try {
      const userInfo = JSON.parse(userInfoStr);
      // 比较点击的用户id和当前登录用户的id
      if (Number(userInfo.userId) === Number(userId)) {
        // 如果是当前登录用户，跳转到自己的个人主页
        router.push({ name: 'UserProfile' });
      } else {
        // 如果是其他用户，跳转到otheruserprofile页面
        router.push({ name: 'OtherUserProfile', params: { userId: String(userId) } });
      }
    } catch (error) {
      console.error('解析用户信息失败:', error);
      // 解析失败时，默认跳转到otheruserprofile页面
      router.push({ name: 'OtherUserProfile', params: { userId: String(userId) } });
    }
  } else {
    // 未登录时，跳转到otheruserprofile页面
    router.push({ name: 'OtherUserProfile', params: { userId: String(userId) } });
  }
}; 

// 初始化数据和启动时间更新
onMounted(async () => {
  await fetchArticleDetail();
  // 获取文章详情后增加浏览量
  incrementViews();
  // 获取评论
  await fetchComments();
  
  // 启动时间更新定时器
  timeUpdateTimer.value = window.setInterval(updateTimeDisplays, 1000);
  
  // 添加滚动事件监听
  window.addEventListener('scroll', handleWindowScroll);
  // 初始化检查
  handleWindowScroll();
});
</script>
<style scoped>
@import '../assets/style/DetailBlog.css';
@import '../assets/style/common.css';
</style>
