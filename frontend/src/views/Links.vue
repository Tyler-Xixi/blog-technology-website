<template>
  <div class="links-container">
    <PageHeader />
    <main class="main-content">
      <div class="links-page">


        <!-- 友链列表 -->
        <div class="links-list-section">
          <div class="section-header">
            <h2 class="section-title">友链列表</h2>
            <p class="section-subtitle">共 {{ links.length }} 个友情链接</p>
          </div>
          <div v-if="links.length === 0" class="empty-links">
            <div class="empty-icon">🔗</div>
            <h3>暂无友链</h3>
            <p>添加友链开始建立您的友情链接网络</p>
            <button @click="scrollToForm" class="empty-action-btn">
              添加第一个友链
            </button>
          </div>
          <div v-else class="links-grid">
            <div 
              v-for="(link, index) in links" 
              :key="index" 
              class="link-card"
            >
              <div class="link-content">
                <div class="link-logo" v-if="link.logo">
                  <img :src="link.logo" :alt="link.siteName" @error="handleImageError">
                </div>
                <div class="link-logo no-logo" v-else>
                  <span>🔗</span>
                </div>
                <div class="link-info">
                  <h3 class="link-title">
                    <a :href="link.url" target="_blank" rel="noopener noreferrer" class="link-title-link">
                      {{ link.siteName }}
                    </a>
                  </h3>
                  <p class="link-description" v-if="link.description">
                    {{ link.description }}
                  </p>
                  <a :href="link.url" target="_blank" rel="noopener noreferrer" class="link-url">{{ formatUrl(link.url) }}</a>
                </div>
              </div>
              <div class="link-actions">
                <button @click="deleteLink(index)" class="delete-btn" title="删除友链">
                  ×
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 添加友链表单 -->
        <div class="links-form-section">
          <div class="section-header">
            <h2 class="section-title">添加友链</h2>
            <p class="section-subtitle">申请添加友情链接</p>
          </div>
          <form @submit.prevent="addLink" class="links-form">
            <div class="form-grid">
              <div class="form-group">
                <label for="siteName">网站名称 *</label>
                <input 
                  type="text" 
                  id="siteName" 
                  v-model="newLink.siteName" 
                  class="form-input"
                  placeholder="请输入网站名称"
                  required
                >
              </div>
              <div class="form-group">
                <label for="url">网站地址 *</label>
                <input 
                  type="url" 
                  id="url" 
                  v-model="newLink.url" 
                  class="form-input"
                  placeholder="请输入网站地址（https://...）"
                  required
                >
              </div>
            </div>
            <div class="form-grid">
              <div class="form-group">
                <label for="description">网站描述</label>
                <input 
                  type="text" 
                  id="description" 
                  v-model="newLink.description" 
                  class="form-input"
                  placeholder="请输入网站简单描述（可选）"
                >
              </div>
              <div class="form-group">
                <label for="logo">网站 Logo</label>
                <input 
                  type="text" 
                  id="logo" 
                  v-model="newLink.logo" 
                  class="form-input"
                  placeholder="请输入网站 Logo 图片地址（可选）"
                >
              </div>
            </div>
            <div class="form-actions">
              <button type="submit" class="submit-btn" :disabled="!newLink.siteName || !newLink.url">
                添加友链
              </button>
            </div>
          </form>
        </div>

        <!-- 投诉入口 -->
        <div class="report-section">
          <div class="section-header">
            <h2 class="section-title"> 联系管理员</h2>
            <p class="section-subtitle">不实文章 / 恶意评论 / 问题反馈</p>
          </div>
          <div class="report-container">
            <form @submit.prevent="submitReport" class="report-simple-form">
              <div class="form-grid">
                <div class="form-group">
                  <label>举报类型 *</label>
                  <select v-model="reportData.type" class="form-select" required>
                    <option value="">请选择举报类型</option>
                    <option value="不实文章">不实文章</option>
                    <option value="恶意评论">恶意评论</option>
                    <option value="其他问题">其他问题</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>举报作者</label>
                  <input 
                    type="text" 
                    v-model="reportData.authorName" 
                    class="form-input"
                    placeholder="请输入涉及的作者名称（可选）"
                  >
                </div>
                <div class="form-group">
                  <label>联系方式</label>
                  <input 
                    type="text" 
                    v-model="reportData.contact" 
                    class="form-input"
                    placeholder="您的邮箱/电话（可选，便于回复处理结果）"
                  >
                </div>
              </div>
              <div class="form-group">
                <label>详细说明 *</label>
                <textarea 
                  v-model="reportData.content" 
                  class="form-textarea"
                  rows="4"
                  placeholder="请详细说明举报理由，以便我们核实处理"
                  required
                ></textarea>
              </div>
              <div class="form-actions">
                <button type="submit" class="submit-report-btn" :disabled="isSubmitting">
                  {{ isSubmitting ? '提交中...' : '提交举报' }}
                </button>
              </div>
            </form>
          </div>
        </div>

        
      </div>
    </main>
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { publicApi } from '@/config/api';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';

// 友链数据结构
interface Link {
  siteName: string;
  url: string;
  description: string;
  logo: string;
}

// 友链列表
const links = ref<Link[]>([]);

// 新友链表单
const newLink = ref<Link>({
  siteName: '',
  url: '',
  description: '',
  logo: ''
});

// 从本地存储加载友链
const loadLinks = () => {
  try {
    const storedLinks = localStorage.getItem('links');
    if (storedLinks) {
      links.value = JSON.parse(storedLinks);
    }
  } catch (error) {
    console.error('加载友链失败:', error);
    links.value = [];
  }
};

// 保存友链到本地存储
const saveLinks = () => {
  try {
    localStorage.setItem('links', JSON.stringify(links.value));
  } catch (error) {
    console.error('保存友链失败:', error);
  }
};

// 添加友链
const addLink = () => {
  if (newLink.value.siteName && newLink.value.url) {
    // 确保URL格式正确
    if (!newLink.value.url.startsWith('http://') && !newLink.value.url.startsWith('https://')) {
      newLink.value.url = 'http://' + newLink.value.url;
    }
    
    links.value.push({ ...newLink.value });
    saveLinks();
    
    // 重置表单
    newLink.value = {
      siteName: '',
      url: '',
      description: '',
      logo: ''
    };
    
    // 显示成功提示
    alert('友链添加成功！');
  }
};

// 删除友链
const deleteLink = (index: number) => {
  if (confirm('确定要删除这个友链吗？')) {
    links.value.splice(index, 1);
    saveLinks();
    // 显示成功提示
    alert('友链删除成功！');
  }
};

// 举报表单相关
const isSubmitting = ref(false);

interface ReportData {
  type: string;
  authorName: string;
  contact: string;
  content: string;
}

const reportData = ref<ReportData>({
  type: '',
  authorName: '',
  contact: '',
  content: ''
});

// 提交举报 - 调用后端API
const submitReport = async () => {
  if (!reportData.value.type || !reportData.value.content) {
    alert('请填写举报类型和详细说明');
    return;
  }

  try {
    isSubmitting.value = true;
    
    const response = await publicApi.post('/api/submit', {
      type: reportData.value.type,
      authorName: reportData.value.authorName,
      contact: reportData.value.contact,
      content: reportData.value.content
    });

    if (response.data.code === 200) {
      alert(response.data.message || '举报提交成功，管理员将尽快处理！');
      // 重置表单
      reportData.value = {
        type: '',
        authorName: '',
        contact: '',
        content: ''
      };
    } else {
      alert(response.data.message || '举报提交失败');
    }
  } catch (error: any) {
    console.error('举报提交失败:', error);
    const errorMsg = error.response?.data?.message || '举报提交失败，请稍后重试';
    alert(errorMsg);
  } finally {
    isSubmitting.value = false;
  }
};

// 滚动到表单区域
const scrollToForm = () => {
  document.querySelector('.links-form-section')?.scrollIntoView({ behavior: 'smooth' });
};

// 格式化URL显示
const formatUrl = (url: string) => {
  return url.replace(/^https?:\/\//, '').replace(/\/$/, '');
};

// 处理图片加载错误
const handleImageError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.style.display = 'none';
  const parent = target.parentElement;
  if (parent) {
    parent.innerHTML = '<span>🔗</span>';
    parent.classList.add('no-logo');
  }
};

// 页面加载时读取友链
onMounted(() => {
  loadLinks();
});
</script>

<style scoped>
@import '@/assets/style/Links.css';
</style>
