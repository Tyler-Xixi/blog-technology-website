<template>
  <div class="home-container" :style="cardBackgroundUrl ? { backgroundImage: `url(${cardBackgroundUrl})`, backgroundSize: 'cover', backgroundPosition: 'center', backgroundAttachment: 'fixed', backgroundRepeat: 'no-repeat', imageRendering: 'crisp-edges' } : ''">
    <PageHeader />
    <main class="main-content">
      <div class="user-profile-page">
        <!-- 顶部用户信息卡片 -->
        <div class="user-info-card">
          <div class="card-header">
            <div class="user-avatar" @click="triggerAvatarUpload">
              <img :src="userAvatarUrl" alt="用户头像" class="avatar-image" />
              <input type="file" ref="avatarInputRef" class="avatar-upload-input" accept="image/*" @change="handleAvatarUpload" />
            </div>
            <div class="user-details">
              <h2 class="rainbow-text">{{ username }}</h2>
              <p class="join-date">登录次数：{{ loginCount }}</p>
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
              </div>
            </div>
            <div style="position: absolute; top: 10px; right: 10px;">
              <button @click="switchPath" class="edit-btn1 blue-theme-btn">修改密码</button>
              <button @click="openBackgroundModal" class="edit-btn1 blue-theme-btn">更换背景</button>
            </div>
          </div>  
        </div>

        <!-- 更换背景模态框 -->
        <div v-if="showBackgroundModal" class="modal-overlay" @click="closeBackgroundModal">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h3>选择背景图片</h3>
              <button class="close-btn" @click="closeBackgroundModal">&times;</button>
            </div>
            <div class="modal-body">
              <div class="search-section">
                <input 
                  type="text" 
                  v-model="backgroundSearchQuery" 
                  placeholder="输入关键词搜索图片..." 
                  class="search-input"
                  @keypress.enter="searchBackgroundImage"
                />
                <button @click="searchBackgroundImage" class="search-btn blue-theme-btn">搜索</button>
              </div>
              
              <!-- 搜索结果展示 -->
              <div v-if="searchedImages.length > 0" class="search-results">
                <h4>搜索结果 (共 {{ totalResults }} 张)</h4>
                <div class="image-grid">
                  <div 
                    v-for="(image, index) in searchedImages" 
                    :key="index"
                    class="image-item"
                    :class="{ 'selected': selectedImageUrl === (image?.src?.large || image?.src?.original || '') }"
                    @click="selectImage(image)"
                  >
                    <img :src="image?.src?.large || image?.src?.medium || ''" :alt="image?.alt || '搜索结果图片'" class="result-image" />
                  </div>
                </div>
                
                <!-- 加载更多按钮 -->
                <div v-if="searchedImages.length < totalResults" class="load-more-section">
                  <button @click="loadMoreImages" class="load-more-btn blue-theme-btn">加载更多</button>
                </div>
              </div>
              
              <!-- 选中图片预览 -->
              <div v-if="selectedImageUrl" class="image-preview">
                <h4>选中图片预览</h4>
                <img :src="selectedImageUrl" alt="选中的背景图片" class="preview-image" />
                <div class="preview-actions">
                  <button @click="applyBackground" class="apply-btn blue-theme-btn">应用此背景</button>
                  <button @click="clearBackground" class="clear-btn blue-theme-btn">清除背景</button>
                </div>
              </div>
              <div class="popular-images">
                <h4>热门图片推荐</h4>
                <div class="image-grid">
                  <div 
                    v-for="image in popularImages" 
                    :key="image.id"
                    class="image-item"
                    :class="{ 'selected': selectedImageUrl === (image.src?.original || image.src?.large || image.src?.medium) }"
                    @click="selectImage(image)"
                  >
                    <img :src="image.src?.large || image.src?.medium" :alt="image.alt" class="result-image" />
                    <div class="image-id" style="display: block;"></div>
                  </div>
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
          <!-- 用户信息标签页 -->
          <div v-if="activeTab === 'info'" class="tab-content">
            <div class="info-section">
              <div class="section-header">
                <h3>个人信息</h3>
                <div class="header-actions">
                  <button v-if="!isEditing" @click="startEdit" class="edit-btn blue-theme-btn">编辑信息</button>
                  <div v-else class="edit-controls">
                    <button @click="saveEdit" class="save-btn blue-theme-btn">保存</button>
                    <button @click="cancelEdit" class="cancel-btn blue-theme-btn">取消</button>
                  </div>
                </div>
              </div>
              <div class="info-item">
                <label>用户名：</label>
                <span v-if="!isEditing">{{ username }}</span>
                <div v-else class="username-input-container">
                  <input v-model="editUsername" type="text" class="edit-input" :class="{ 'error': usernameError }" />
                  <div class="error-message" :style="{ visibility: usernameError ? 'visible' : 'hidden' }">{{ usernameError || '&nbsp;' }}</div>
                </div>
              </div>
              <div class="info-item">
                <label>归属地：</label>
                <span>{{ ipLocation }}</span>
              </div>
              <div class="info-item">
                <label>IP地址：</label>
                <span>{{ ip }}</span>
              </div>
              <div class="info-item">
                <label>用户类型：</label>
                <span>{{ userType === 1 ? '管理员' : userType === 0 ? '普通用户' : '普通用户' }}</span>
              </div>
              <div class="info-item">
                <label>邮箱：</label>
                <span>{{ userEmail }}</span>
              </div>
              <div class="info-item">
                <label>性别：</label>
                <span v-if="!isEditing">{{ gender == 1 ? '男' : gender == 0 ? '女' : '未设置' }}</span>
                <select v-else v-model.number="editGender" class="edit-select">
                   <option value="1">男</option>
                   <option value="0">女</option>
                   <option value="-1">不选择</option>
                </select>
              </div>
              <div class="info-item">
                <label>生日：</label>
                <span v-if="!isEditing">{{ birthday || '未设置' }}</span>
                <input v-else v-model="editBirthday" type="date" class="edit-input" />
              </div>
              <div class="info-item">
                <label>个性签名：</label>
                <span v-if="!isEditing">{{ userBio || '未设置签名' }}</span>
                <textarea v-else v-model="editUserBio" class="edit-textarea" placeholder="请输入个人签名"></textarea>
              </div>
            </div>
          </div>

          <!-- 博客标签页 -->
          <div v-if="activeTab === 'blogs'" class="tab-content">
            <div class="section-header">
              <h3>我的博客</h3>
              <router-link to="/postblog" class="create-btn blue-theme-btn">发布博客</router-link>
            </div>
            
            <div v-if="userBlogs.length > 0" class="blogs-list">
              <div 
                v-for="blog in userBlogs" 
                :key="blog.id" 
                class="blog-item"
                :class="{ 
                  'unpublished': !blog.isPublic,
                  'pending': blog.isPublic && (!blog.isPassed || blog.isPassed === 0),
                  'published': blog.isPublic && blog.isPassed === 1,
                  'rejected': blog.isPublic && blog.isPassed === 2
                }"
              >
                <div class="blog-content">
                  <h4 class="blog-title" @click="viewArticle(blog.id)">{{ blog.title }}</h4>
                  <p class="blog-summary" @click="viewArticle(blog.id)">{{ blog.excerpt || '暂无摘要' }}</p>
                  <div class="blog-meta">
                  <span class="views">{{ formatNumber(blog.views || 0) }}阅读 </span>
                  <span class="likes">{{ blog.likes || 0 }}赞</span>
                  <span class="comments">{{ blog.comments || 0 }}评论</span>
                  <span class="blog-date">创建于{{ formatDate(blog.publishedAt) }}</span>
                  <span class="blog-category">{{ blog.articleCategory.name || '未分类' }}</span>
                  <span class="status-badge" :class="getBlogStatusClass(blog)">
                    {{ getBlogStatusText(blog) }}
                  </span>
                  </div>
                </div>
                <div class="blog-actions">
                  <button v-if="!blog.isPublic" class="action-btn publish-btn blue-theme-small-btn" @click="publishBlog(blog.id)">公开</button>
                  <button class="action-btn edit-btn blue-theme-small-btn" @click="editBlog(blog.id)">编辑</button>
                  <button class="action-btn delete-btn blue-theme-small-btn" @click="deleteBlog(blog.id)">删除</button>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>暂无博客，快去创建第一篇博客吧！</p>
            </div>
          </div>

          <!-- 文件标签页 -->
          <div v-if="activeTab === 'files'" class="tab-content">
            <div class="section-header">
              <h3>我的文件</h3>
              <router-link to="/postfile" class="upload-btn blue-theme-btn">上传文件</router-link>
            </div>
            
            <div v-if="userFiles.length > 0" class="files-list">
              <div 
                v-for="(file, index) in userFiles" 
                :key="file.id || file.name || index" 
                class="file-item"
                :class="{ 
                  'unpublished': !file.isPublic,
                  'pending': file.isPublic && (!file.isPassed || file.isPassed === 0),
                  'published': file.isPublic && file.isPassed === 1,
                  'rejected': file.isPublic && file.isPassed === 2
                }"
              >
               
                <div class="file-content">
                  <h4 class="file-title" @click="viewFile(file.id)">{{ file.title }}</h4>
                  <p class="file-summary" @click="viewFile(file.id)">{{ file.description || '暂无描述' }}</p>
                  <div class="blog-meta">
                    <span class="views">{{ userFiles[index].viewCount || 0 }}阅读</span>
                    <span class="likes">{{ userFiles[index].likeCount || 0 }}赞</span>
                     <span class="downloads">{{ userFiles[index].downloadCount || 0 }}下载</span>
                    <span class="blog-date">创建于{{ formatDate(file.uploadTime || file.createdAt || '') }}</span>
                    <span class="blog-category">{{ file.fileCategory.name || '未分类' }}</span>
                    <span class="status-badge" :class="getFileStatusClass(file)">
                      {{ getFileStatusText(file) }}
                    </span>
                  </div>
                </div>
                <div class="file-actions">
                  <button v-if="!file.isPublic" class="action-btn publish-btn blue-theme-small-btn" @click="publishFile(file.id)">公开</button>
                  <button class="action-btn download-btn blue-theme-small-btn" @click="downloadFile(file.id)">下载</button>
                  <button class="action-btn delete-btn blue-theme-small-btn" @click="deleteFile(file.id)">删除</button>
                </div>
              </div>
            </div>
            <div v-else class="empty-state">
              <p>暂无文件，快去上传第一个文件吧！</p>
            </div>
          </div>
        </div>
      </div>
    </main>
    <!-- 保存成功通知 -->
    <div v-if="showSaveSuccess" class="notification success-notification">
      用户信息保存成功！
    </div>
    
    <!-- 通用通知弹窗 -->
    <div v-if="showNotificationVisible" :class="['notification', showNotificationType + '-notification', 'show']">
      {{ showNotificationMessage }}
    </div>
    
    <!-- 确认删除对话框 -->
    <div v-if="showConfirmDialog" class="confirm-dialog-overlay" @click="closeConfirmDialog">
      <div class="confirm-dialog" @click.stop>
        <div class="confirm-dialog-header">确认删除</div>
        <div class="confirm-dialog-body">
          {{ confirmDialogMessage }}
        </div>
        <div class="confirm-dialog-footer">
          <button class="confirm-btn cancel" @click="closeConfirmDialog">取消</button>
          <button class="confirm-btn confirm" @click="confirmDelete">确认删除</button>
        </div>
      </div>
    </div>
    
    <!-- 头像上传确认对话框 -->
    <div v-if="showAvatarModal" class="confirm-dialog-overlay" @click="closeAvatarModal">
      <div class="confirm-dialog" @click.stop style="max-width: 500px;">
        <div class="confirm-dialog-header">确认头像上传</div>
        <div class="confirm-dialog-body" style="text-align: center;">
          <div v-if="selectedAvatarFile" class="avatar-preview-container">
            <img :src="avatarPreviewUrl" alt="头像预览" class="avatar-preview-image" />
            <div class="avatar-file-info">
              <p>{{ selectedAvatarFile.name }}</p>
              <p>{{ formatFileSize(selectedAvatarFile.size) }}</p>
            </div>
          </div>
          <div v-else>
            <p>请选择一张图片作为头像</p>
          </div>
        </div>
        <div class="confirm-dialog-footer">
          <button class="confirm-btn cancel" @click="closeAvatarModal">取消</button>
          <button class="confirm-btn confirm" @click="confirmAvatarUpload" :disabled="!selectedAvatarFile">确认上传</button>
        </div>
      </div>
    </div>
    
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import { publicApi, authApi } from '@/config/api';
import { goToArticle, goToFile } from '@/utils/navigation';

// 响应式数据
const router = useRouter();
const username = ref('');
const userEmail = ref('');
const userType = ref<number | string>(-1); // 用户类型 
const gender = ref<number | string>(-1); // 性别 
const birthday = ref(''); // 生日
const joinDate = ref('');
const loginCount = ref(0); // 登录次数
const blogCount = ref(0);
const fileCount = ref(0);
const userBio = ref('');
const ipLocation = ref(''); // 归属地
const ip = ref(''); // IP地址
const userAvatarUrl = ref(''); // 用户头像URL
const avatarInputRef = ref<HTMLInputElement | null>(null); // 头像上传输入框引用

// 头像上传相关数据
const showAvatarModal = ref(false); // 头像上传模态框显示状态
const selectedAvatarFile = ref<File | null>(null); // 选中的头像文件
const avatarPreviewUrl = ref(''); // 头像预览URL

// 背景相关数据
const cardBackgroundUrl = ref(''); // 用户卡片背景URL
const showBackgroundModal = ref(false); // 更换背景模态框显示状态
const backgroundSearchQuery = ref(''); // 背景图片搜索查询
const searchedImages = ref<any[]>([]); // 搜索到的背景图片列表
const selectedImageUrl = ref(''); // 选中的背景图片URL
const currentPage = ref(1); // 当前搜索页码
const totalResults = ref(0); // 搜索结果总数

// 热门Pexels图片推荐
const popularImages = ref<any[]>([]); // 热门图片列表
// 获取热门图片
const fetchPopularImages = async () => {
  try {
    // 调用后端Pexels API获取热门图片
    const response = await publicApi.get(`/pexels/curated`, {
      params: {
        page: 1,
        per_page: 16
      }
    });
    
    if (response.data && response.data.photos) {
      popularImages.value = response.data.photos;
    } else {
      popularImages.value = [];
    }
  } catch (error) {
    console.error('获取热门图片失败:', error);
    popularImages.value = [];
  }
};

// 编辑模式状态
const isEditing = ref(false);
const editUsername = ref('');
const editGender = ref<number | string>(-1);
const editBirthday = ref('');
const editUserBio = ref('');

// 保存成功通知
const showSaveSuccess = ref(false);

// 通知相关
const showNotificationMessage = ref('');
const showNotificationType = ref('success');
const showNotificationVisible = ref(false);

// 显示通知
const showNotification = (message: string, type: string = 'success') => {
  showNotificationMessage.value = message;
  showNotificationType.value = type;
  showNotificationVisible.value = true;
  
  // 3秒后自动隐藏
  setTimeout(() => {
    showNotificationVisible.value = false;
  }, 3000);
};

// 确认对话框
const showConfirmDialog = ref(false);
const confirmDialogMessage = ref('');
const confirmDialogAction = ref<string>(''); // 'blog' 或 'file'
const confirmDialogId = ref<number>(0);

// 用户名错误提示
const usernameError = ref('');
const switchPath = () => {
  router.push('/forgot-password');
}
// 跳转到文章详情页面
const viewArticle = (id: number) => {
  goToArticle(router, id);
};
// 跳转到文章详情页面
const viewFile = (id: number) => {
  goToFile(router, id);
};
// 监听用户名输入变化，实时验证格式
watch(editUsername, (newVal) => {
  if (isEditing.value && newVal) {
    // 验证用户名格式：必须是4-10位的任意字符
    const usernameRegex = /^.{4,10}$/;
    if (!usernameRegex.test(newVal)) {
      if (newVal.length < 4) {
        usernameError.value = '用户名长度不能少于4位';
      } else if (newVal.length > 10) {
        usernameError.value = '用户名长度不能超过10位';
      } else {
        usernameError.value = '用户名必须是4-10位的任意字符';
      }
    } else {
      usernameError.value = '';
    }
  }
});

const activeTab = ref('info');
const userBlogs = ref<any[]>([]);
const userFiles = ref<any[]>([]);

// 标签页配置
const tabs = [
  { key: 'info', label: '个人信息' },
  { key: 'blogs', label: '我的博客' },
  { key: 'files', label: '我的文件' }
];

// 初始化用户信息
const initUserInfo = async () => {
  const userInfo = localStorage.getItem('userInfo');
  if (userInfo) {
    try {
      const parsedInfo = JSON.parse(userInfo);
      username.value = parsedInfo.username || '';
      userEmail.value = parsedInfo.email || '未设置邮箱';
      userType.value = parsedInfo.userType !== undefined && parsedInfo.userType !== null ? Number(parsedInfo.userType) : -1; // 用户类型（使用后端返回的数字值）
      gender.value = parsedInfo.gender !== undefined && parsedInfo.gender !== null ? Number(parsedInfo.gender) : -1; // 性别
      birthday.value = parsedInfo.birthday || ''; // 生日
      // 使用后端返回的createTime作为加入时间，如果没有则使用旧的joinDate
      joinDate.value = parsedInfo.createTime || parsedInfo.joinDate || '未知';
      // 尝试解析loginCount为数字，如果没有则默认为0
      loginCount.value = parsedInfo.loginCount ? parseInt(parsedInfo.loginCount) : 0;
      userBio.value = parsedInfo.bio || '';
      ipLocation.value = parsedInfo.ipLocation || '未知地区'; // 归属地
      ip.value = parsedInfo.ip || ''; // IP地址
      // 设置用户头像URL（如果后端提供了头像URL）
      userAvatarUrl.value = parsedInfo.avatarUrl || '';
      // 设置用户卡片背景URL - 优先使用后端存储的backURL
      cardBackgroundUrl.value = parsedInfo.backUrl || parsedInfo.backgroundUrl || '';
      // console.log('用户信息:', parsedInfo);
      
      // 从后端获取最新的用户信息，包括backUrl
          try {
            const userId = parsedInfo.userId || parsedInfo.id;
            if (userId) {
              const response = await authApi.get('/api/users/me');
              const userData = response.data;
              
              // 更新用户信息
              username.value = userData.username || username.value;
              gender.value = userData.gender || gender.value;
              birthday.value = userData.birthday || birthday.value;
              joinDate.value = userData.createTime || joinDate.value;
              ipLocation.value = userData.ipLocation || ipLocation.value;
              userAvatarUrl.value = userData.avatarUrl || userAvatarUrl.value;
              
              // 重点：更新背景图片URL
              if (userData.backUrl) {
                cardBackgroundUrl.value = userData.backUrl;
                // 同时更新localStorage
                parsedInfo.backURL = userData.backUrl;
                parsedInfo.backgroundUrl = userData.backUrl;
                localStorage.setItem('userInfo', JSON.stringify(parsedInfo));
              }
            }
          } catch (error) {
            console.error('从后端获取用户信息失败:', error);
            // 不影响页面加载，继续使用localStorage中的数据
          }
      
    } catch (e) {
      console.error('解析用户信息失败:', e);
    }
  }
};

// 开始编辑用户信息
const startEdit = () => {
  isEditing.value = true;
  // 将当前用户信息复制到编辑字段
  editUsername.value = username.value;
  editGender.value = gender.value;
  editBirthday.value = birthday.value;
  editUserBio.value = userBio.value;
  // 清除可能存在的错误信息
  usernameError.value = '';
};

// 保存编辑的用户信息
const saveEdit = async () => {
  try {
    // 验证输入数据
    if (!editUsername.value.trim()) {
      usernameError.value = '用户名不能为空';
      return;
    }

    // 验证用户名格式：必须是4-10位的任意字符
    const usernameRegex = /^.{4,10}$/;
    if (!usernameRegex.test(editUsername.value)) {
      usernameError.value = '用户名必须是4-10位的任意字符';
      return;
    }

    // 清除错误信息
    usernameError.value = '';

    // 更新响应式变量
    username.value = editUsername.value;
    gender.value = editGender.value;
    birthday.value = editBirthday.value;
    userBio.value = editUserBio.value;

    // 保存到本地存储和后端
    await saveUserInfo();
    
    // 退出编辑模式
    isEditing.value = false;
  } catch (error) {
    console.error('保存用户信息失败:', error);
    showNotification('保存用户信息失败！');
  }
};

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false;
  // 恢复原始数据，不保存任何更改
  editUsername.value = username.value;
  editGender.value = gender.value;
  editBirthday.value = birthday.value;
  editUserBio.value = userBio.value;
};

const loadUserData = async () => {
  try {
    // 从本地存储获取用户信息以获取authorId
    let userInfo = localStorage.getItem('userInfo');
    if (!userInfo) {
      console.error('未找到用户信息');
      return;
    }
    
    let parsedInfo = JSON.parse(userInfo);
    const authorId = parsedInfo.userId || parsedInfo.id;
    
    // 调用后端API获取用户的文章列表
    const response = await authApi.get('/api/articles/me');
    userBlogs.value = response.data; // 假设后端返回的数据结构与我们需要的一致
    
    // 调用后端API获取用户的文件列表
    try {
      const filesResponse = await authApi.get('/api/files/me');
      userFiles.value = filesResponse.data;
      // 调用后端分类ID查询
      for (const file of userFiles.value) {
        if (file.categoryId){
          try{
            const categoryResponse = await publicApi.get(`/fileCategories/${file.categoryId}`);
            // 将分类信息存储在fileCategory属性中，保留原始的categoryId
            file.fileCategory = {
              id: categoryResponse.data.id,
              name: categoryResponse.data.name || '未知分类'
            };
          }catch(error){
            // 将分类信息存储在fileCategory属性中，保留原始的categoryId
            file.fileCategory = {
              id: file.categoryId,
              name: '未知分类'
            };
          }
        }else{
          // 如果没有categoryId，设置默认分类
          file.fileCategory = {
            name: '未分类'
          };
        }
      }
      
    } catch (filesError) {
      console.error('加载用户文件失败:', filesError);
      userFiles.value = [];
    }
    
    blogCount.value = userBlogs.value.length;
    fileCount.value = userFiles.value.length;
  } catch (error) {
    console.error('加载用户数据失败:', error);
    // 如果加载失败，可以保留原有的模拟数据或者清空
    userBlogs.value = [];
    userFiles.value = [];
    blogCount.value = 0;
    fileCount.value = 0;
  }
};

// 切换标签页
const changeTab = (tabKey: string) => {
  activeTab.value = tabKey;
};

// 阅读格式
const formatNumber = (num: number) => {
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k';
  }
  return num.toString();
};

// 保存用户信息
const saveUserInfo = async () => {
  try {
    // 获取当前存储的用户信息
    let userInfo = localStorage.getItem('userInfo');
    if (!userInfo) {
      console.error('未找到用户信息');
      return;
    }

    let parsedInfo = JSON.parse(userInfo);

    // 更新用户信息
    parsedInfo.username = username.value || '';
    parsedInfo.email = userEmail.value || '';
    parsedInfo.userType = userType.value !== -1 ? userType.value : 0; 
    parsedInfo.gender = gender.value !== -1 ? gender.value : 0; // 使用0作为默认值，避免null
    parsedInfo.birthday = birthday.value || ''; 
    parsedInfo.bio = userBio.value || '';
    parsedInfo.ipLocation = ipLocation.value || ''; 

    // 保存到localStorage
    localStorage.setItem('userInfo', JSON.stringify(parsedInfo));

    // 触发用户信息更新事件，通知其他组件（如PageHeader）更新用户信息
    window.dispatchEvent(new CustomEvent('userInfoUpdated', { detail: parsedInfo }));

    // 同时更新到后端
    const updateData = {
      username: parsedInfo.username,
      gender: parsedInfo.gender,
      birthday: parsedInfo.birthday,
      bio: parsedInfo.bio,
    };
    await authApi.put('/api/users/me', updateData);
    
    // 显示成功通知
    showSaveSuccess.value = true;
    
    // 1秒后自动隐藏通知
    setTimeout(() => {
      showSaveSuccess.value = false;
    }, 1000);
  } catch (error) {
    console.error('保存用户信息失败:', error);
    showNotification('保存用户信息失败！');
  }
};

// 编辑博客
const editBlog = (blogId: number) => {
  // 跳转到编辑博客页面
};

// 打开确认删除对话框
const openConfirmDialog = (action: string, id: number, message: string) => {
  confirmDialogAction.value = action;
  confirmDialogId.value = id;
  confirmDialogMessage.value = message;
  showConfirmDialog.value = true;
};

// 关闭确认删除对话框
const closeConfirmDialog = () => {
  showConfirmDialog.value = false;
  confirmDialogAction.value = '';
  confirmDialogId.value = 0;
  confirmDialogMessage.value = '';
};

// 确认删除
const confirmDelete = async () => {
  try {
    if (confirmDialogAction.value === 'blog') {
      // 删除博客
      await authApi.delete(`/api/articles/delete/${confirmDialogId.value}`);
      
      // 从前端数据中移除已删除的博客
      userBlogs.value = userBlogs.value.filter(blog => blog.id !== confirmDialogId.value);
      
      // 重新获取最新数量
      await loadNumber();
      
      // 显示删除成功的通知
      showNotification('博客删除成功！');
    } else if (confirmDialogAction.value === 'file') {
      // 删除文件
      await authApi.delete(`/api/files/${confirmDialogId.value}`);
      
      // 从前端数据中移除已删除的文件
      userFiles.value = userFiles.value.filter(file => file.id !== confirmDialogId.value);
      
      // 重新获取最新数量
      await loadNumber();
      
      // 显示删除成功的通知
      showNotification('文件删除成功！');
    }
  } catch (error) {
    console.error('删除失败:', error);
    showNotification('删除失败，请稍后重试！', 'error');
  } finally {
    closeConfirmDialog();
  }
};

// 删除博客
const deleteBlog = (blogId: number) => {
  openConfirmDialog('blog', blogId, '确定要删除这篇博客吗？');
};

// 发布博客
const publishBlog = async (blogId: number) => {
  try {
    await authApi.put(`/api/articles/${blogId}/public`);
    await loadUserData();
    showNotification('博客发布成功！');
  } catch (error) {
    console.error('发布博客失败:', error);
    showNotification('发布失败，请重试');
  }
};



const publishFile = async (fileID: number) => {
  try {
    await authApi.put(`/api/files/${fileID}/public`);
    await loadUserData();
    showNotification('文件发布成功！');
  } catch (error: any) {
    console.error('发布失败:', error);
    showNotification('发布失败，请重试');
  }
}

// 下载文件
const downloadFile = async (fileId: number) => {
  try {
    const file = userFiles.value.find(f => f.id === fileId);
    if (!file) {
      showNotification('文件不存在', 'error');
      return;
    }
    
    const link = document.createElement('a');
    link.href = file.filepath;
    link.download = file.filename || file.title;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    showNotification('文件下载成功！');
  } catch (error) {
    console.error('下载文件失败:', error);
    showNotification('下载失败，请重试', 'error');
  }
};

// 删除文件
const deleteFile = (fileId: number) => {
  openConfirmDialog('file', fileId, '确定要删除这个文件吗？');
};

// 背景相关函数
// 打开更换背景模态框
const openBackgroundModal = () => {
  showBackgroundModal.value = true;
  fetchPopularImages(); // 获取热门图片
};

// 关闭更换背景模态框
const closeBackgroundModal = () => {
  showBackgroundModal.value = false;
  backgroundSearchQuery.value = '';
  searchedImages.value = [];
  selectedImageUrl.value = '';
  currentPage.value = 1;
  totalResults.value = 0;
};

// 搜索背景图片
const searchBackgroundImage = async () => {
  if (!backgroundSearchQuery.value.trim()) {
    showNotification('请输入搜索关键词');
    return;
  }

  try {
    currentPage.value = 1;
    // 调用后端Pexels API进行关键词搜索
    const response = await publicApi.get(`/pexels/search`, {
      params: {
        query: backgroundSearchQuery.value,
        page: currentPage.value,
        per_page: 16
      }
    });
    
    if (response.data && response.data.photos) {
      searchedImages.value = response.data.photos;
      totalResults.value = response.data.total_results;
      selectedImageUrl.value = '';
    } else {
      searchedImages.value = [];
      totalResults.value = 0;
      showNotification('未找到相关图片');
    }
  } catch (error) {
    console.error('搜索背景图片失败:', error);
    showNotification('搜索图片失败，请稍后重试');
  }
};

// 加载更多图片
const loadMoreImages = async () => {
  if (!backgroundSearchQuery.value.trim() || searchedImages.value.length >= totalResults.value) {
    return;
  }

  try {
    currentPage.value++;
    // 调用后端Pexels API加载更多图片
    const response = await publicApi.get(`/pexels/search`, {
      params: {
        query: backgroundSearchQuery.value,
        page: currentPage.value,
        per_page: 16
      }
    });
    
    if (response.data && response.data.photos) {
      searchedImages.value = [...searchedImages.value, ...response.data.photos];
    }
  } catch (error) {
    console.error('加载更多图片失败:', error);
    showNotification('加载更多图片失败，请稍后重试');
  }
};

// 选择图片
const selectImage = (image: any) => {
  if (image && image.src) {
    // 优先使用最高分辨率的图片，避免背景模糊
    selectedImageUrl.value = image.src.original || image.src.large || image.src.medium;
  }
};

// 应用背景图片
const applyBackground = async () => {
  if (selectedImageUrl.value) {
    cardBackgroundUrl.value = selectedImageUrl.value;
    
    // 保存背景设置到本地存储 - 同时更新backURL和backgroundUrl
    const userInfo = localStorage.getItem('userInfo');
    if (userInfo) {
      try {
        const parsedInfo = JSON.parse(userInfo);
        parsedInfo.backgroundUrl = selectedImageUrl.value;
        parsedInfo.backURL = selectedImageUrl.value; // 确保后端存储的backURL也被更新
        localStorage.setItem('userInfo', JSON.stringify(parsedInfo));
        
        // 检查是否有用户id（同时检查userId和id字段）
        const token = localStorage.getItem('token');
        if (token) {
          // 调用后端API保存背景图片URL到数据库
          try {
            // 发送JSON格式的数据
            
            const response = await authApi.put('/api/users/me/background', {
              imageUrl: selectedImageUrl.value
            });
            // console.log('背景图片URL保存到数据库成功:', response.data);
          } catch (error) {
            console.error('保存背景图片URL到数据库失败:', error);
            // 不影响用户体验，仅记录错误
          }
        } else {
          console.error('无法获取用户ID，无法保存背景图片URL到数据库');
        }
      } catch (e) {
        console.error('保存背景设置失败:', e);
      }
    }
    
    closeBackgroundModal();
  }
};

// 清除背景图片
const clearBackground = () => {
  cardBackgroundUrl.value = '';
  selectedImageUrl.value = '';
  // 清除本地存储中的背景设置 - 同时清除backURL和backgroundUrl
  const userInfo = localStorage.getItem('userInfo');
  if (userInfo) {
    try {
      const parsedInfo = JSON.parse(userInfo);
      delete parsedInfo.backgroundUrl;
      delete parsedInfo.backURL; // 同时清除后端存储的backURL
      localStorage.setItem('userInfo', JSON.stringify(parsedInfo));
    } catch (e) {
      console.error('清除背景设置失败:', e);
    }
  }
  closeBackgroundModal();
};

// 触发头像上传
const triggerAvatarUpload = () => {
  if (avatarInputRef.value) {
    avatarInputRef.value.click();
  }
};

// 处理头像上传
const handleAvatarUpload = (event: Event) => {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  
  if (!file) {
    return;
  }

  // 验证文件类型
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
  if (!validTypes.includes(file.type)) {
    showNotification('请选择有效的图片文件 (JPEG, JPG, PNG, GIF)', 'error');
    return;
  }

  // 验证文件大小 (例如限制为5MB)
  const maxSize = 5 * 1024 * 1024; // 5MB
  if (file.size > maxSize) {
    showNotification('图片大小不能超过5MB', 'error');
    return;
  }

  // 设置选中的文件和预览URL
  selectedAvatarFile.value = file;
  avatarPreviewUrl.value = URL.createObjectURL(file);
  
  // 显示头像上传确认对话框
  showAvatarModal.value = true;
};

// 关闭头像上传模态框
const closeAvatarModal = () => {
  showAvatarModal.value = false;
  selectedAvatarFile.value = null;
  avatarPreviewUrl.value = '';
  // 重置文件输入
  if (avatarInputRef.value) {
    avatarInputRef.value.value = '';
  }
};

// 确认头像上传
const confirmAvatarUpload = async () => {
  if (!selectedAvatarFile.value) {
    return;
  }

  try {
    // 获取用户ID
    const userInfo = localStorage.getItem('userInfo');
    if (!userInfo) {
      showNotification('请先登录', 'error');
      closeAvatarModal();
      return;
    }

    const parsedInfo = JSON.parse(userInfo);

    // 创建FormData对象
    const formData = new FormData();
    formData.append('avatar', selectedAvatarFile.value);

    // 发送POST请求到后端上传头像
    const response = await authApi.post('/api/users/me/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    if (response.data.avatarUrl) {
      // 更新头像URL
      userAvatarUrl.value = response.data.avatarUrl;
      
      // 更新本地存储中的用户信息
      parsedInfo.avatarUrl = response.data.avatarUrl;
      localStorage.setItem('userInfo', JSON.stringify(parsedInfo));
      
      // 触发用户信息更新事件，通知其他组件
      window.dispatchEvent(new CustomEvent('userInfoUpdated', { detail: parsedInfo }));
      
      showNotification('头像更新成功！');
    } else {
      showNotification('头像上传失败', 'error');
    }
  } catch (error) {
    console.error('上传头像失败:', error);
    showNotification('头像上传失败，请稍后重试', 'error');
  } finally {
    // 关闭模态框
    closeAvatarModal();
  }
};

// 格式化文件大小
const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};

// 日期格式化函数
const formatDate = (dateString: string) => {
  try {
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    });
  } catch (e) {
    return dateString; // 如果格式化失败，返回原始字符串
  }
};

// 获取博客状态类
const getBlogStatusClass = (blog: any) => {
  if (!blog.isPublic) return 'unpublished';
  if (blog.isPassed === 2) return 'rejected';
  if (!blog.isPassed || blog.isPassed === 0) return 'pending';
  return 'published';
};

// 获取博客状态文本
const getBlogStatusText = (blog: any) => {
  if (!blog.isPublic) return '未公开';
  if (blog.isPassed === 2) return '审核拒绝';
  if (!blog.isPassed || blog.isPassed === 0) return '待审核';
  return '已发布';
};

// 获取文件状态类名
const getFileStatusClass = (file: any) => {
  if (!file.isPublic) return 'unpublished';
  if (file.isPassed === 2) return 'rejected';
  if (!file.isPassed || file.isPassed === 0) return 'pending';
  return 'published';
};

// 获取文件状态文本
const getFileStatusText = (file: any) => {
  if (!file.isPublic) return '未公开';
  if (file.isPassed === 2) return '审核拒绝';
  if (!file.isPassed || file.isPassed === 0) return '待审核';
  return '已发布';
};

// 加载博客文件数量
const loadNumber = async () => {
  try {
    // 从本地存储获取用户信息以获取authorId
    let userInfo = localStorage.getItem('userInfo');
    if (!userInfo) {
      console.error('未找到用户信息');
      return;
    }
    
    let parsedInfo = JSON.parse(userInfo);
    const authorId = parsedInfo.userId || parsedInfo.id;
    
    const blogNumResponse = await authApi.get('/api/articles/me/count');
    const fileNumResponse = await authApi.get('/api/files/me/count');
    blogCount.value = blogNumResponse.data || 0;
    fileCount.value = fileNumResponse.data || 0;
  } catch (error) {
    console.error('加载博客文件数量失败:', error);
    // 如果API调用失败，使用本地计算的数量
    blogCount.value = userBlogs.value.length;
    fileCount.value = userFiles.value.length;
  }
};

// 组件挂载时初始化数据
onMounted(async () => {
  await initUserInfo();
  await loadUserData();
  await loadNumber();
});
</script>

<style scoped>
@import '../assets/style/UserProfile.css';
@import '../assets/style/common.css';
</style>
