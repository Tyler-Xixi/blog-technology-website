<template>
  <PageHeader />
  <div class="post-file-container">
    <div class="post-header">
      <div class="post-title-container">
        <h1 class="post-title">上传文件</h1>
      </div>
      <div class="post-actions">
        <button class="save-draft-btn">保存草稿</button>
        <button class="publish-btn" @click="submitFile" :disabled="isSubmitting">
          {{ isSubmitting ? '发布中...' : '上传文件' }}
        </button>
      </div>
    </div>
    
    <div class="post-content">
      <!-- 文件上传区域 -->
      <div class="file-upload-section">
        <div class="upload-area" 
             @dragover.prevent @dragenter.prevent @drop="handleDrop"
             @click="triggerFileInput"
             :class="{ 'dragover': isDragover }"
        >
          <input 
            type="file" 
            ref="fileInputRef" 
            @change="handleFileUpload" 
            style="display: none"
            multiple
          >
          <div class="upload-icon">+</div>
          <h3 class="upload-title">拖拽文件到此处或点击上传</h3>
          <p class="upload-tip">支持上传文档、图片、压缩包等多种格式文件</p>
        </div>
        
        <!-- 上传后的文件显示区域 -->
        <div class="uploaded-files-section" v-if="selectedFiles.length > 0">
          <h3 class="uploaded-files-title">已选择的文件</h3>
          <div class="file-grid">
            <div 
              v-for="(file, index) in selectedFiles" 
              :key="index"
              class="file-card"
            >
              <div class="file-card-header">
                <span class="file-card-name">{{ file.name }}</span>
                <button class="file-card-remove" @click="removeFile(index)">×</button>
              </div>
              <div class="file-card-body">
                <div class="file-card-meta">
                  <span class="file-card-size">{{ formatFileSize(file.size) }}</span>
                  <span class="file-card-type">{{ file.typeName || '文件' }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="settings-section settings-below-editor">
      <!-- 文件信息表单 -->
      <div class="file-info-section">
        <div class="form-group">
          <label class="form-label">文件标题</label>
          <input 
            type="text" 
            v-model="fileData.title" 
            placeholder="请输入文件标题" 
            class="form-input" 
            maxlength="100"
            required
          >
          <span class="input-counter">{{ fileData.title.length }}/100</span>
        </div>
        
        <!-- 文件简介 -->
        <div class="form-group">
          <label class="form-label">文件简介</label>
          <textarea 
            v-model="fileData.summary" 
            placeholder="请输入文件简介，帮助其他用户了解文件内容" 
            class="form-textarea" 
            maxlength="500"
            rows="4"
          ></textarea>
          <span class="input-counter">{{ fileData.summary.length }}/500</span>
        </div>
        
        <!-- 文件分类 -->
        <div class="form-group">
          <label class="form-label">文件分类</label>
          <div class="category-input-container">
            <div class="category-display" v-if="fileData.category">
              <span class="category-item">
                {{ fileData.category }}
                <span class="category-remove" @click="removeCategory">×</span>
              </span>
            </div>
            <button class="add-category-btn" @click="showCategoryDialog = true">+ 选择分类</button>
          </div>
        </div>
        
        <!-- 分类选择对话框 -->
        <div v-if="showCategoryDialog" class="category-dialog-overlay" @click="showCategoryDialog = false">
          <div class="category-dialog" @click.stop>
            <div class="category-dialog-header">
              <h3>选择分类</h3>
              <button class="category-dialog-close" @click="showCategoryDialog = false">×</button>
            </div>
            <div class="category-dialog-content">
              <div class="category-list">
                <span 
                  v-for="category in categories" 
                  :key="category.id"
                  :class="['category-option', { selected: fileData.category === category.name }]"
                  @click="selectCategory(category)"
                >
                  {{ category.name }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 文件标签 -->
        <div class="form-group">
          <label class="form-label">文件标签</label>
          <div class="tag-input-container">
            <div class="tags-display">
              <span 
                v-for="(tagName, index) in tagNames" 
                :key="index" 
                class="tag-item"
              >
                {{ tagName }}
                <span class="tag-remove" @click="removeTag(index)">×</span>
              </span>
            </div>
            <button class="add-tag-btn" @click="showTagDialog = true">+ 添加标签</button>
          </div>
        </div>
        
  <!-- 标签选择对话框 -->
        <div v-if="showTagDialog" class="tag-dialog-overlay" @click="showTagDialog = false">
          <div class="tag-dialog" @click.stop>
            <div class="tag-dialog-header">
              <h3>标签</h3>
              <button class="tag-dialog-close" @click="showTagDialog = false">×</button>
            </div>
            <div class="tag-dialog-content">
              <input 
                type="text" 
                v-model="tagSearch" 
                placeholder="请输入关键词搜索" 
                class="tag-search-input"
              >
              <div class="tag-dialog-body">
                <div class="tag-recommendations">
                  <h4>推荐</h4>
                  <div class="tag-category">
                    <div 
                      v-for="(name, category) in tagCategories" 
                      :key="category"
                      class="category-name"
                      :class="{ active: selectedCategory === category }"
                      @click="changeCategory(category)"
                    >
                      {{ name }}
                    </div>
                  </div>
                </div>
              <div class="tag-selection">
                <h4>添加标签</h4>
                <div class="tag-list">
                  <span 
                    v-for="tag in filteredTags" 
                    :key="tag.id"
                    class="tag-option"
                    :class="{ 'tag-selected': fileData.tags.includes(tag.id) }"
                    @click="toggleTag(tag)"
                  >
                    {{ tag.name }}
                  </span>
                </div>
               </div>
              </div>
            </div>
            <div class="tag-dialog-footer">
              <span class="tag-count">还可添加{{ maxTags - fileData.tags.length }}个标签</span>
            </div>
          </div>
        </div>
        <!-- 文件图片 -->
        <div class="form-group">
          <label class="form-label">文件图片</label>
          <div class="image-upload">
            <div class="upload-btn" @click="triggerImageInput">
              <input 
                type="file" 
                ref="imageInputRef" 
                @change="handleImageUpload" 
                style="display: none"
                accept="image/*"
              >
              <span class="upload-icon">+</span>
              <span class="upload-text">从本地上传</span>
            </div>
            <div class="image-preview" v-if="fileData.fileImage">
              <img :src="fileData.fileImage" alt="文件图片预览" class="preview-image">
              <button class="remove-image" @click="removeImage">×</button>
            </div>
          </div>
        </div>

        <!-- 文件设置 -->
        <div class="form-group">
          <label class="form-label">文件设置</label>
          <div class="file-settings">
            <div class="setting-item">
              <span class="setting-text">是否原创</span>
              <label class="switch">
                <input type="checkbox" v-model="fileData.isOriginal">
                <span class="slider"></span>
              </label>
            </div>
            <div class="setting-item">
              <span class="setting-text">是否公开</span>
              <label class="switch">
                <input type="checkbox" v-model="fileData.isPublic">
                <span class="slider"></span>
              </label>
            </div>
          </div>
        </div>
      </div>
      </div>
    </div>
    
    <!-- 通用通知弹窗 -->
    <div v-if="showNotificationVisible" :class="['notification', showNotificationType, 'show']">
      {{ showNotificationMessage }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import PageHeader from './PageHeader.vue'
import { publicApi, authApi } from '@/config/api'

const router = useRouter()

// 通知相关变量
const showNotificationMessage = ref('')
const showNotificationType = ref('success')
const showNotificationVisible = ref(false)

const showNotification = (message: string, type: string = 'success') => {
  showNotificationMessage.value = message
  showNotificationType.value = type
  showNotificationVisible.value = true
  setTimeout(() => {
    showNotificationVisible.value = false
  }, 2500)
}

// 文件输入引用
const fileInputRef = ref<HTMLInputElement | null>(null)
const imageInputRef = ref<HTMLInputElement | null>(null)

// 拖拽状态
const isDragover = ref(false)

// 选择的文件列表，包含文件类型信息
const selectedFiles = ref<Array<File & { typeName?: string }>>([])

// 文件类型缓存，避免重复调用接口
const fileTypeCache = ref<{ [key: string]: string }>({})

// 分类列表
const categories = ref<any[]>([])
const categoryMap = ref<{[key: string]: number}>({})
// 文件数据
const fileData = reactive({
  title: '',
  summary: '',
  category: '',
  tags: [] as number[],
  fileImage: '',
  isOriginal: true,
  isPublic: true,
  typeName: ''
})

// 标签管理
const showTagDialog = ref(false)
const tagSearch = ref('')
const maxTags = 10
const selectedCategory = ref('all')

// 分类管理
const showCategoryDialog = ref(false)

// 后端标签数据
const backendTags = ref<any[]>([])

// 后端获取分类
const fetchCategories = async () => {
  try {
    const response = await publicApi.get('/fileCategories')
    
    // 确保 categories.value 是一个数组
    let parsedData = response.data
    
    // 如果是字符串，尝试解析为 JSON
    if (typeof response.data === 'string') {
      try {
        parsedData = JSON.parse(response.data)
      } catch (parseError) {
        parsedData = []
      }
    }
    
    if (Array.isArray(parsedData)) {
      categories.value = parsedData
    } else if (parsedData && parsedData.data && Array.isArray(parsedData.data)) {
      // 处理 { success: true, data: [...] } 格式
      categories.value = parsedData.data
    } else {
      categories.value = []
    }
    
    // 填充分类映射，用于通过分类名称查找分类ID
    categories.value.forEach(category => {
      if (category.name && category.id) {
        categoryMap.value[category.name] = category.id
      }
    })
  } catch (error) {
    console.error('获取分类失败:', error)
    categories.value = []
  }
}

// 从后端加载标签数据
const loadTags = async () => {
  try {
    const response = await publicApi.get('/api/tags')
    if (Array.isArray(response.data)) {
      backendTags.value = response.data
    } else {
      console.error('获取标签数据失败: 返回格式不正确')
    }
  } catch (error) {
    console.error('获取标签数据失败:', error)
  }
}

// 标签分类
const tagCategories = computed(() => {
  const categories: Record<string, string> = {
    'all': '全部'
  }
  
  if (backendTags.value.length > 0) {
    // 从后端标签数据中提取所有唯一的description作为分类，并进行汉化
    const uniqueDescriptions = [...new Set(backendTags.value.map(tag => tag.description || 'other'))]
    uniqueDescriptions.forEach(desc => {
      // 汉化特定分类名称
      let displayName = desc
      switch(desc) {
        case 'Programming':
          displayName = '编程语言'
          break
        case 'Data':
          displayName = '数据算法'
          break
        case 'Tools':
          displayName = '开发工具'
          break
        case 'other':
          displayName = '其他'
          break
        default:
          displayName = desc
          break
      }
      categories[desc] = displayName
    })
  }
  
  return categories
})

// 按分类分组的标签
const tagsByCategory = computed(() => {
  const groupedTags: Record<string, any[]> = {}
  
  if (backendTags.value.length > 0) {
    // 按description字段分组
    backendTags.value.forEach(tag => {
      const category = tag.description || 'other'
      if (!groupedTags[category]) {
        groupedTags[category] = []
      }
      groupedTags[category].push(tag)
    })
  }
  
  return groupedTags
})

// 所有标签
const allTags = computed(() => {
  return Object.values(tagsByCategory.value).flat()
})

// 获取标签名称
const getTagName = (tagId: number) => {
  const tag = backendTags.value.find(t => t.id === tagId)
  return tag ? tag.name : `标签${tagId}`
}

// 标签名称数组
const tagNames = computed(() => {
  return fileData.tags.map(tagId => getTagName(tagId))
})

// 过滤后的标签
const filteredTags = computed(() => {
  let tags = allTags.value
  
  // 按分类过滤
  if (selectedCategory.value !== 'all') {
    tags = tagsByCategory.value[selectedCategory.value as keyof typeof tagsByCategory.value] || tags
  }
  
  // 按搜索关键词过滤
  if (tagSearch.value) {
    const searchLower = tagSearch.value.toLowerCase()
    tags = tags.filter(tag => tag.name.toLowerCase().includes(searchLower))
  }
  
  return tags
})

// 提交状态
const isSubmitting = ref(false)

// 触发文件选择
const triggerFileInput = () => {
  fileInputRef.value?.click()
}

// 触发图片选择
const triggerImageInput = () => {
  imageInputRef.value?.click()
}

// 处理文件上传
const handleFileUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files.length > 0) {
    const files = Array.from(target.files)
    for (const file of files) {
      const fileWithType = file as File & { typeName?: string }
      fileWithType.typeName = await simplifyFileType(file.name)
      selectedFiles.value.push(fileWithType)
    }
  }
}

// 处理拖拽上传
const handleDrop = async (event: DragEvent) => {
  event.preventDefault()
  isDragover.value = false
  
  if (event.dataTransfer && event.dataTransfer.files.length > 0) {
    const files = Array.from(event.dataTransfer.files)
    for (const file of files) {
      const fileWithType = file as File & { typeName?: string }
      fileWithType.typeName = await simplifyFileType(file.name)
      selectedFiles.value.push(fileWithType)
    }
  }
}

// 移除文件
const removeFile = (index: number) => {
  selectedFiles.value.splice(index, 1)
}

// 将文件转换为 base64 格式
const fileToBase64 = (file: File): Promise<string> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      resolve(reader.result as string);
    };
    reader.onerror = error => {
      reject(error);
    };
    reader.readAsDataURL(file);
  });
}

// 处理图片上传
const handleImageUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    const file = target.files[0]
    const reader = new FileReader()
    reader.onload = (e) => {
      const result = e.target?.result as string
      fileData.fileImage = result
    }
    reader.readAsDataURL(file)
  }
}

// 移除图片
const removeImage = () => {
  fileData.fileImage = ''
}

// 切换标签选择
const toggleTag = (tag: any) => {
  const index = fileData.tags.indexOf(tag.id)
  if (index === -1) {
    if (fileData.tags.length < maxTags) {
      fileData.tags.push(tag.id)
    }
  } else {
    fileData.tags.splice(index, 1)
  }
}

// 切换标签分类
const changeCategory = (category: string) => {
  selectedCategory.value = category
}

// 移除标签
const removeTag = (index: number) => {
  fileData.tags.splice(index, 1)
}

// 选择分类
const selectCategory = (category: any) => {
  fileData.category = category.name
  showCategoryDialog.value = false
}

// 移除分类
const removeCategory = () => {
  fileData.category = ''
}

// 格式化文件大小
const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 通过后端接口获取文件类型
const getFileTypeFromBackend = async (fileName: string): Promise<string> => {
  try {
    // 获取文件扩展名
    const extension = fileName.split('.').pop()?.toLowerCase() || ''
    const response = await publicApi.get(`/api/file-extensions/type-name?extension=${extension}`)
    return response.data.typeName || '文件'
  } catch (error) {
    console.error('获取文件类型失败:', error)
    return '文件'
  }
}

// 简化文件类型显示（通过后端接口）
const simplifyFileType = async (fileName: string): Promise<string> => {
  if (!fileName) return '文件'
  
  // 获取文件扩展名
  const ext = fileName.split('.').pop()?.toLowerCase()
  if (!ext) return '文件'
  
  // 检查缓存
  if (fileTypeCache.value[ext]) {
    return fileTypeCache.value[ext]
  }
  
  // 调用后端接口获取文件类型
  const fileType = await getFileTypeFromBackend(fileName)
  
  // 缓存结果
  fileTypeCache.value[ext] = fileType
  
  return fileType
}

// 提交文件
const submitFile = async () => {
  try {
    // 验证必填字段
    if (!fileData.title || selectedFiles.value.length === 0 || !fileData.category) {
      showNotification('请填写所有必填字段并上传文件！', 'warning')
      return
    }
    
    // 设置提交状态
    isSubmitting.value = true
    
    // 从localStorage获取当前用户信息
    const token = localStorage.getItem('token');
    
    // 如果没有用户信息，则提示用户先登录
    if (!token) {
      showNotification('请先登录后再上传文件！', 'warning')
      router.push('/login');
      return;
    }

    let categoryId: number | null = null;
    if (fileData.category) {
      categoryId = categoryMap.value[fileData.category] || null;
      // 如果无法找到分类ID且分类不为空，可能需要先创建分类或提示错误
      if (!categoryId) {
      }
    }
    
    
    // 准备文件数据，使用 JSON 格式发送
    // 获取第一个文件（验证时已经确保至少有一个文件）
    const firstFile = selectedFiles.value[0];
    
    // 将文件转换为 base64 格式
    let fileBase64 = '';
    if (firstFile) {
      try {
        fileBase64 = await fileToBase64(firstFile);
      } catch (error) {
        console.error('文件转换为 base64 失败:', error);
        showNotification('文件处理失败，请重试！', 'error')
        return;
      }
    }
    
    const formData = {
      title: fileData.title,
      description: fileData.summary,
      categoryId: categoryId,
      tags: fileData.tags.map(tagId => ({ id: tagId })), // 转换为Tag对象列表
      coverImage: fileData.fileImage,
      isOriginal: fileData.isOriginal,
      isPublic: fileData.isPublic,
      filename: firstFile?.name || '',
      filesize: firstFile?.size || 0,
      filetype: firstFile?.typeName || '',
      base64File: fileBase64
    };

    // // 打印前端提交的数据
    // console.log('提交的文件数据:', formData);
    
    // 发送请求到后端
    const response = await authApi.post('/api/files/upload', formData, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
    
    // 打印响应数据
    
    // 显示成功信息
    showNotification('文件上传成功！', 'success')
    
    // 跳转到文件页面
    setTimeout(() => {
      router.push({ name: 'File' });
    }, 1500)
  } catch (error) {
    console.error('文件上传失败:', error);
    showNotification('文件上传失败，请稍后重试！', 'error')
  } finally {
    // 恢复提交状态
    isSubmitting.value = false;
  }
}

// 组件挂载时的初始化
onMounted(async () => {
  await fetchCategories()
  await loadTags()
});
</script>

<style scoped>
@import url('@/assets/style/PostFile.css');
@import url('@/assets/style/common.css');
</style>
