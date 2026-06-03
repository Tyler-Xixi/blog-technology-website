<template>
  <div class="admin-panel">
    <PageHeader />
    
    <div v-if="showNotificationVisible" :class="['notification', showNotificationType + '-notification', 'show']">
      {{ showNotificationMessage }}
    </div>
    
    <div class="admin-header">
      <h1 class="admin-title">管理员后台</h1>
      <div class="admin-tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.key"
          :class="['tab-btn', { active: activeTab === tab.key }]"
          @click="activeTab = tab.key"
        >
          {{ tab.label }}
        </button>
      </div>
    </div>

    <div class="admin-content">
      <div v-if="activeTab === 'users'" class="tab-content">
        <div class="section-header">
          <h2>用户管理</h2>
          <div class="stats">
            <span class="stat-item">总计：{{ users.length }} 位用户</span>
          </div>
        </div>
        <div class="data-list">
          <div class="table-container">
            <table class="user-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户名</th>
                  <th>邮箱</th>
                  <th>用户类型</th>
                  <th>性别</th>
                  <th>生日</th>
                  <th>登录次数</th>
                  <th>注册时间</th>
                  <th>最后登录</th>
                  <th>IP地址</th>
                  <th>归属地</th>
                  <th>个人简介</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id" class="user-row">
                  <td>{{ user.id }}</td>
                  <td>{{ user.userName }}</td>
                  <td>{{ user.email }}</td>
                  <td>
                    <span class="user-type" :class="user.userType === 1 ? 'admin' : 'normal'">
                      {{ user.userType === 1 ? '管理员' : '普通用户' }}
                    </span>
                  </td>
                  <td>{{ getGenderText(user.gender) }}</td>
                  <td>{{ user.birthday || '-' }}</td>
                  <td>{{ user.loginCount || 0 }}</td>
                  <td>{{ formatDateTime(user.createTime) }}</td>
                  <td>{{ formatDateTime(user.loginTime) }}</td>
                  <td>{{ user.ip }}</td>
                  <td>{{ user.ipLocation || '-' }}</td>
                  <td class="profile-cell">{{ user.personalProfile || '-' }}</td>
                  <td class="actions-cell">
                    <button class="action-btn view-btn" @click="viewUserProfile(user.id)">查看</button>
                    <button class="action-btn delete-btn" @click="deleteUser(user.id)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'articles'" class="tab-content">
        <div class="section-header">
          <h2>文章管理</h2>
          <div class="stats">
            <span class="stat-item">总计：{{ articleTotalElements }} 篇文章</span>
            <span class="stat-item pending">当前页待审核：{{ pendingArticles.length }} 篇</span>
          </div>
        </div>
        <div class="filter-bar">
          <select v-model="articleFilter" class="filter-select">
            <option value="all">全部</option>
            <option value="pending">待审核</option>
            <option value="approved">已通过</option>
            <option value="rejected">已拒绝</option>
          </select>
        </div>
        <div class="data-list">
          <div class="table-container">
            <table class="article-table">
              <thead>
                <tr>
                  <th>文章ID</th>
                  <th>文章标题</th>
                  <th>用户</th>
                  <th>分类</th>
                  <th>标签数</th>
                  <th>阅读</th>
                  <th>点赞</th>
                  <th>评论</th>
                  <th>原创</th>
                  <th>状态</th>
                  <th>审核</th>
                  <th>允许评论</th>
                  <th>创建时间</th>
                  <th>发布时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="article in filteredArticles" :key="article.id" class="article-row" :class="{ 'pending': !article.isPassed }">
                  <td>{{ article.id }}</td>
                  <td class="title-cell">
                    <span class="article-title-link" @click="viewArticle(article.id)">{{ article.title }}</span>
                  </td>
                  <td>{{ userNames[article.authorId]}} ({{article.authorId}})</td>
                  <td>{{ article.articleCategory.name }}</td>
                   <td>{{ article.tagCount || 0 }}</td>
                  <td>{{ article.views || 0 }}</td>
                  <td>{{ article.likes || 0 }}</td>
                  <td>{{ article.comments || 0 }}</td>
                  <td>{{ article.isOriginal ? '是' : '否' }}</td>
                  <td>{{ article.isPublic ? '公开' : '私密' }}</td>
                  <td>
                    <span class="status-badge" :class="article.isPassed === 1 ? 'approved' : article.isPassed === 2 ? 'rejected' : 'pending'">
                      {{ article.isPassed === 1 ? '已通过' : article.isPassed === 2 ? '已拒绝' : '待审核' }}
                    </span>
                  </td>
                  <td>{{ article.allowComment ? '是' : '否' }}</td>
                 
                  <td>{{ formatDateTime(article.createdAt) }}</td>
                  <td>{{ formatDateTime(article.publishedAt) }}</td>
                  <td class="actions-cell">
                    <button v-if="article.isPassed !== 1 && article.isPassed !== 2" class="action-btn approve-btn" @click="approveArticle(article.id)">通过</button>
                    <button v-if="article.isPassed !== 1 && article.isPassed !== 2" class="action-btn reject-btn" @click="rejectArticle(article.id)">拒绝</button>
                    <button class="action-btn view-btn" @click="viewArticle(article.id)">查看</button>
                    <button class="action-btn delete-btn" @click="deleteArticle(article.id)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          
          <!-- 文章分页导航 -->
          <div v-if="articleTotalPages > 1" class="pagination">
            <div class="pagination-info">
              共 {{ articleTotalElements }} 篇文章，共 {{ articleTotalPages }} 页
            </div>
            <div class="pagination-controls">
              <button 
                class="page-btn" 
                :disabled="articlePage === 0"
                @click="prevArticlePage"
              >
                上一页
              </button>
              <div class="page-numbers">
                <button 
                  v-for="i in articleTotalPages" 
                  :key="i"
                  class="page-number"
                  :class="{ active: articlePage === i - 1 }"
                  @click="goToArticlePage(i - 1)"
                >
                  {{ i }}
                </button>
              </div>
              <button 
                class="page-btn" 
                :disabled="articlePage >= articleTotalPages - 1"
                @click="nextArticlePage"
              >
                下一页
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'files'" class="tab-content">
        <div class="section-header">
          <h2>文件管理</h2>
          <div class="stats">
            <span class="stat-item">总计：{{ fileTotalElements }} 个文件</span>
            <span class="stat-item pending">当前页待审核：{{ pendingFiles.length }} 个</span>
          </div>
        </div>
        <div class="filter-bar">
          <select v-model="fileFilter" class="filter-select">
            <option value="all">全部</option>
            <option value="pending">待审核</option>
            <option value="approved">已通过</option>
            <option value="rejected">已拒绝</option>
          </select>
        </div>
        <div class="data-list">
          <div class="table-container">
            <table class="file-table">
              <thead>
                <tr>
                  <th>文件ID</th>
                  <th>文件标题</th>
                  <th>用户</th>
                  <th>分类</th>
                  <th>标签数</th>
                  <th>阅读</th>
                  <th>点赞</th>
                  <th>下载</th>
                  <th>原创</th>
                  <th>状态</th>
                  <th>审核</th>
                  <th>上传时间</th>
                  <th>发布时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="file in filteredFiles" :key="file.id" class="file-row" :class="{ 'pending': !file.isPassed }">
                  <td>{{ file.id }}</td>
                  <td class="title-cell">
                    <span class="file-title-link" @click="viewFile(file.id)">{{ file.name || file.title }}</span>
                  </td>
                  <td>{{ userNames[file.userId]}} ({{file.userId}})</td>
                  <td>{{ file.categoryName || '-' }}</td>
                  <td>{{ file.tagCount || 0 }}</td>
                  <td>{{ file.viewCount || 0 }}</td>
                  <td>{{ file.likeCount || 0 }}</td>
                  <td>{{ file.downloadCount || 0 }}</td>
                  <td>{{ file.isOriginal ? '是' : '否' }}</td>
                  <td>{{ file.isPublic ? '公开' : '私密' }}</td>
                  <td>
                    <span class="status-badge" :class="file.isPassed === 1 ? 'approved' : file.isPassed === 2 ? 'rejected' : 'pending'">
                      {{ file.isPassed === 1 ? '已通过' : file.isPassed === 2 ? '已拒绝' : '待审核' }}
                    </span>
                  </td>
                  <td>{{ formatDateTime(file.createdAt) }}</td>
                  <td>{{ formatDateTime(file.publishedAt) }}</td>
                  <td class="actions-cell">
                    <button v-if="file.isPassed !== 1 && file.isPassed !== 2" class="action-btn approve-btn" @click="approveFile(file.id)">通过</button>
                    <button v-if="file.isPassed !== 1 && file.isPassed !== 2" class="action-btn reject-btn" @click="rejectFile(file.id)">拒绝</button>
                    <button class="action-btn view-btn" @click="viewFile(file.id)">查看</button>
                    <button class="action-btn delete-btn" @click="deleteFile(file.id)">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          
          <!-- 文件分页导航 -->
          <div v-if="fileTotalPages > 1" class="pagination">
            <div class="pagination-info">
              共 {{ fileTotalElements }} 个文件，共 {{ fileTotalPages }} 页
            </div>
            <div class="pagination-controls">
              <button 
                class="page-btn" 
                :disabled="filePage === 0"
                @click="prevFilePage"
              >
                上一页
              </button>
              <div class="page-numbers">
                <button 
                  v-for="i in fileTotalPages" 
                  :key="i"
                  class="page-number"
                  :class="{ active: filePage === i - 1 }"
                  @click="goToFilePage(i - 1)"
                >
                  {{ i }}
                </button>
              </div>
              <button 
                class="page-btn" 
                :disabled="filePage >= fileTotalPages - 1"
                @click="nextFilePage"
              >
                下一页
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'announcements'" class="tab-content">
        <div class="section-header">
          <h2>发布信息</h2>
          <div class="stats">
            <span class="stat-item">发布系统通知和公告</span>
          </div>
        </div>
        <div class="announcement-form">
          <div class="form-group">
            <label for="announcementTitle">标题</label>
            <input 
              type="text" 
              id="announcementTitle" 
              v-model="announcementTitle" 
              placeholder="请输入通知标题"
              class="form-input"
            >
          </div>
          <div class="form-group">
            <label for="announcementContent">内容</label>
            <textarea 
              id="announcementContent" 
              v-model="announcementContent" 
              placeholder="请输入通知内容"
              rows="6"
              class="form-textarea"
            ></textarea>
          </div>
          <div class="form-group">
            <label for="announcementType">类型</label>
            <select 
              id="announcementType" 
              v-model="announcementType"
              class="form-select"
            >
              <option value="system">系统通知</option>
              <option value="announcement">公告</option>
              <option value="reminder">提醒</option>
            </select>
          </div>
          <div class="form-actions">
            <button 
              class="action-btn publish-btn" 
              @click="publishAnnouncement"
              :disabled="!announcementTitle.trim() || !announcementContent.trim()"
            >
              发布通知
            </button>
            <button 
              class="action-btn cancel-btn" 
              @click="resetAnnouncementForm"
            >
              重置
            </button>
          </div>
        </div>
      </div>

    </div>
    <!-- 确认对话框 -->
    <div v-if="showConfirmDialog" class="confirm-dialog-overlay" @click="closeConfirmDialog">
      <div class="confirm-dialog" @click.stop>
        <div class="confirm-dialog-header">{{ confirmDialogTitle }}</div>
        <div class="confirm-dialog-body">
          {{ confirmDialogMessage }}
          <div v-if="confirmDialogAction === 'articleReject' || confirmDialogAction === 'fileReject'" class="reject-reason">
            <label for="rejectReason">拒绝理由：</label>
            <textarea 
              id="rejectReason" 
              v-model="rejectReason" 
              placeholder="请输入拒绝理由" 
              rows="3"
            ></textarea>
            <div class="common-reasons">
              <span class="common-reasons-title">常用理由：</span>
              <div class="common-reasons-list">
                <button 
                  v-for="(reason, index) in commonReasons" 
                  :key="index"
                  class="common-reason-btn"
                  @click="selectCommonReason(reason)"
                >
                  {{ reason }}
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="confirm-dialog-footer">
          <button class="confirm-btn cancel" @click="closeConfirmDialog">取消</button>
          <button class="confirm-btn confirm" @click="confirmDelete">{{ confirmDialogTitle === '确认删除' ? '确认删除' : confirmDialogTitle === '确认通过' ? '确认通过' : '确认拒绝' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { publicApi, authApi } from '@/config/api'
import PageHeader from './PageHeader.vue'
import { goToArticle, goToFile } from '@/utils/navigation'

const router = useRouter()

const showNotificationMessage = ref('')
const showNotificationType = ref('success')
const showNotificationVisible = ref(false)

// 确认对话框相关数据
const showConfirmDialog = ref(false)
const confirmDialogTitle = ref('')
const confirmDialogMessage = ref('')
const confirmDialogAction = ref<string>('')
const confirmDialogId = ref<number>(0)
const rejectReason = ref('')

// 常用拒绝理由
const commonReasons = [
  '内容不符合规范',
  '存在敏感信息',
  '质量不符合要求',
  '与平台主题不符',
  '重复内容'
]

// 选择常用拒绝理由
const selectCommonReason = (reason: string) => {
  rejectReason.value = reason
}

const showNotification = (message: string, type: string = 'success') => {
  showNotificationMessage.value = message
  showNotificationType.value = type
  showNotificationVisible.value = true
  
  setTimeout(() => {
    showNotificationVisible.value = false
  }, 3000)
}

// 打开确认对话框
const openConfirmDialog = (action: string, id: number, message: string) => {
  confirmDialogAction.value = action
  confirmDialogId.value = id
  confirmDialogMessage.value = message
  
  // 根据操作类型设置对话框标题
  if (action === 'user' || action === 'article' || action === 'file') {
    confirmDialogTitle.value = '确认删除'
  } else if (action === 'articlePassed' || action === 'filePassed') {
    confirmDialogTitle.value = '确认通过'
  } else if (action === 'articleReject' || action === 'fileReject') {
    confirmDialogTitle.value = '确认拒绝'
  } else {
    confirmDialogTitle.value = '确认操作'
  }
  
  showConfirmDialog.value = true
}

// 关闭确认对话框
const closeConfirmDialog = () => {
  showConfirmDialog.value = false
  confirmDialogTitle.value = ''
  confirmDialogAction.value = ''
  confirmDialogId.value = 0
  confirmDialogMessage.value = ''
  rejectReason.value = ''
}



const tabs = [
  { key: 'users', label: '用户管理' },
  { key: 'articles', label: '文章管理' },
  { key: 'files', label: '文件管理' },
  { key: 'announcements', label: '发布信息' }
]

const activeTab = ref('users')
const users = ref<any[]>([])
const articles = ref<any[]>([])
const files = ref<any[]>([])

// 发布信息相关数据
const announcementTitle = ref('')
const announcementContent = ref('')
const announcementType = ref('system')

const articleFilter = ref('all')
const fileFilter = ref('all')

const pendingArticles = computed(() => articles.value.filter(a => a.isPassed === 0))
const pendingFiles = computed(() => files.value.filter(f => f.isPassed === 0))

const filteredArticles = computed(() => {
  if (articleFilter.value === 'all') return articles.value
  if (articleFilter.value === 'pending') return articles.value.filter(a => a.isPassed === 0)
  if (articleFilter.value === 'approved') return articles.value.filter(a => a.isPassed === 1)
  if (articleFilter.value === 'rejected') return articles.value.filter(a => a.isPassed === 2)
  return []
})

const filteredFiles = computed(() => {
  if (fileFilter.value === 'all') return files.value
  if (fileFilter.value === 'pending') return files.value.filter(f => f.isPassed === 0)
  if (fileFilter.value === 'approved') return files.value.filter(f => f.isPassed === 1)
  if (fileFilter.value === 'rejected') return files.value.filter(f => f.isPassed === 2)
  return []
})

const formatDate = (dateStr: string) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const formatDateTime = (dateStr: string) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const getGenderText = (gender: number) => {
  const genderMap: any = {
    0: '未知',
    1: '男',
    2: '女'
  }
  return genderMap[gender] || '未知'
}

const fetchUsers = async () => {
  try {
    const response = await authApi.get('/api/users')  
    if (Array.isArray(response.data)) {
      users.value = response.data
    } else if (response.data && response.data.success !== undefined) {
      users.value = response.data.data || []
    } else {
      users.value = []
      showNotification('获取用户列表失败，数据格式错误', 'error')
    }
  } catch (error) {
    showNotification('获取用户列表失败', 'error')
  }
}

const articlePage = ref(0)
const articleSize = ref(10)
const articleTotalPages = ref(0)
const articleTotalElements = ref(0)

const filePage = ref(0)
const fileSize = ref(10)
const fileTotalPages = ref(0)
const fileTotalElements = ref(0)

// 获取用户名
const userNames = ref<Record<number, string>>({})

const getUserName = async (userId: number) => {
  try {
    const response = await authApi.get(`/api/users/${userId}`)
    if (response.data && response.data.username) {
      userNames.value[userId] = response.data.username
      return response.data.username
    } else {
      userNames.value[userId] = '未知'
      return '未知'
    }
  } catch (error) {
    userNames.value[userId] = '未知'
    return '未知'
  }
}

// 预加载用户名
const preloadUserNames = async (userIds: number[]) => {
  for (const userId of userIds) {
    if (!userNames.value[userId]) {
      await getUserName(userId)
    }
  }
}

const fetchArticles = async () => {
  try {
    const response = await authApi.get('/api/articles/page', {
      params: {
        page: articlePage.value,
        size: articleSize.value,
        sortBy: 'createdAt',
        direction: 'desc'
      }
    })
    
    if (response.data) {
      articles.value = response.data.content || []
      articleTotalPages.value = response.data.totalPages || 0
      articleTotalElements.value = response.data.totalElements || 0
      
      // 预加载用户名
      const userIds = articles.value.map((article: any) => article.authorId).filter((id: any) => id)
      if (userIds.length > 0) {
        await preloadUserNames(userIds)
      }
    } else {
      articles.value = []
      articleTotalPages.value = 0
      articleTotalElements.value = 0
      showNotification('获取文章列表失败', 'error')
    }
  } catch (error) {
    showNotification('获取文章列表失败', 'error')
  }
}

const fetchFiles = async () => {
  try {
    const response = await authApi.get('/api/files/page', {
      params: {
        page: filePage.value,
        size: fileSize.value,
        sortBy: 'createdAt',
        direction: 'desc'
      }
    })    
    if (response.data) {
      files.value = response.data.content || []
      fileTotalPages.value = response.data.totalPages || 0
      fileTotalElements.value = response.data.totalElements || 0
      
      // 预加载用户名
      const userIds = files.value.map((file: any) => file.userId || file.uploaderId).filter((id: any) => id)
      if (userIds.length > 0) {
        await preloadUserNames(userIds)
      }
    } else {
      files.value = []
      fileTotalPages.value = 0
      fileTotalElements.value = 0
      showNotification('获取文件列表失败', 'error')
    }
  } catch (error) {

    showNotification('获取文件列表失败', 'error')
  }
}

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


const viewArticle = (articleId: number) => {
  goToArticle(router, articleId)
}

const viewFile = (fileId: number) => {
  goToFile(router, fileId)
}

const rejectArticle = (articleId: number) => {
  openConfirmDialog('articleReject', articleId, '确定要拒绝这篇文章吗？请输入拒绝理由：')
}

const deleteArticle = (articleId: number) => {
  openConfirmDialog('article', articleId, '确定要删除这篇文章吗？')
}

const approveArticle = (articleId: number) => {
  openConfirmDialog('articlePassed', articleId, '确定要通过这篇文章吗？')
}


const approveFile = (fileId: number) => {
  openConfirmDialog('filePassed', fileId, '确定要通过这个文件吗？')
}

const confirmDelete = async () => {
  try {
    // 用户删除
    if (confirmDialogAction.value === 'user') {
      await authApi.delete(`/api/users/${confirmDialogId.value}`)
      await fetchUsers()
      showNotification('用户已删除')    
      
      // 文章删除
    } else if (confirmDialogAction.value === 'article') {
      await authApi.delete(`/api/articles/delete/${confirmDialogId.value}`)
      await fetchArticles()
      showNotification('文章已删除')
      
      // 文件删除
    } else if (confirmDialogAction.value === 'file') {
      await authApi.delete(`/api/files/${confirmDialogId.value}`)
      await fetchFiles()
      showNotification('文件已删除')
      
      // 文章通过
    } else if (confirmDialogAction.value === 'articlePassed') {
      await authApi.put(`/api/articles/${confirmDialogId.value}/passed`)
      await fetchArticles()
      showNotification('文章已通过')
      
      // 文件通过
    } else if (confirmDialogAction.value === 'filePassed') {
      await authApi.put(`/api/files/${confirmDialogId.value}/passed`)
      await fetchFiles()
      showNotification('文件已通过')
      
      // 文章拒绝
    } else if (confirmDialogAction.value === 'articleReject') {
      // 查找文章信息以获取用户ID
      const article = articles.value.find(a => a.id === confirmDialogId.value)
      if (!article) {
        showNotification('文章信息不存在', 'error')
        return
      }
      await authApi.put(`/api/articles/${confirmDialogId.value}/reject`, {
        reason: rejectReason.value || '内容不符合规范'
      })
      await fetchArticles()
      showNotification('文章已拒绝')
      
      // 文件拒绝
    } else if (confirmDialogAction.value === 'fileReject') {
      // 查找文件信息以获取用户ID
      const file = files.value.find(f => f.id === confirmDialogId.value)
      if (!file) {
        showNotification('文件信息不存在', 'error')
        return
      }
      await authApi.put(`/api/files/${confirmDialogId.value}/reject`, {
        reason: rejectReason.value || '文件内容不符合规范'
      })
      await fetchFiles()
      showNotification('文件已拒绝')
    }
  } catch (error) {
    showNotification('操作失败，请重试', 'error')
  } finally {
    closeConfirmDialog()
  }
}

const rejectFile = (fileId: number) => {
  openConfirmDialog('fileReject', fileId, '确定要拒绝这个文件吗？请输入拒绝理由：')
}

const deleteFile = (fileId: number) => {
  openConfirmDialog('file', fileId, '确定要删除这个文件吗？')
}

const deleteUser = (userId: number) => {
  openConfirmDialog('user', userId, '确定要删除这个用户吗？此操作不可恢复！')
}

// 文章分页导航
const goToArticlePage = (page: number) => {
  if (page >= 0 && page < articleTotalPages.value) {
    articlePage.value = page
    fetchArticles()
  }
}

const prevArticlePage = () => {
  if (articlePage.value > 0) {
    articlePage.value--
    fetchArticles()
  }
}

const nextArticlePage = () => {
  if (articlePage.value < articleTotalPages.value - 1) {
    articlePage.value++
    fetchArticles()
  }
}

// 文件分页导航
const goToFilePage = (page: number) => {
  if (page >= 0 && page < fileTotalPages.value) {
    filePage.value = page
    fetchFiles()
  }
}

const prevFilePage = () => {
  if (filePage.value > 0) {
    filePage.value--
    fetchFiles()
  }
}

const nextFilePage = () => {
  if (filePage.value < fileTotalPages.value - 1) {
    filePage.value++
    fetchFiles()
  }
}

// 发布通知
const publishAnnouncement = async () => {
  if (!announcementTitle.value.trim() || !announcementContent.value.trim()) {
    showNotification('请填写标题和内容', 'error')
    return
  }
  
  try {
    // 构建消息内容，包含标题和类型
    const content = `【${announcementTitle.value}】\n${announcementContent.value}\n\n类型：${announcementType.value === 'system' ? '系统通知' : announcementType.value === 'announcement' ? '公告' : '提醒'}`
    
    const response = await authApi.post('/api/messages/broadcast', 
      new URLSearchParams({ content: content }),
      {
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded'
        }
      }
    )
    
    if (response.status === 200) {
      const count = response.data
      showNotification(`通知发布成功，已发送给 ${count} 位用户`)
      resetAnnouncementForm()
    } else {
      showNotification('通知发布失败', 'error')
    }
  } catch (error) {
    showNotification('通知发布失败，请重试', 'error')
  }
}

// 重置表单
const resetAnnouncementForm = () => {
  announcementTitle.value = ''
  announcementContent.value = ''
  announcementType.value = 'system'
}

onMounted(() => {
  fetchUsers()
  fetchArticles()
  fetchFiles()
})
</script>

<style scoped>
@import url('@/assets/style/AdminPanel.css');


</style>
