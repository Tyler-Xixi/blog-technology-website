<template>
  <PageHeader />
  <div class="post-blog-container">
    <div class="post-header">
      <div class="post-title-container">
        <h1 class="post-title">发布文章</h1>
        <span class="word-count">共 {{ wordCount }} 字</span>
      </div>
      <div class="post-actions">
        <button class="save-draft-btn" @click="saveDraft" :disabled="isSubmitting">
          {{ isSubmitting ? '保存中...' : '保存草稿' }}
        </button>
        <button class="publish-btn" @click="submitBlog" :disabled="isSubmitting">
          {{ isSubmitting ? '发布中...' : '发布博客' }}
        </button>
      </div>
    </div>
    <div class="tiptap-editor-toolbar" role="toolbar" aria-label="文章编辑工具栏">
      <div class="editor-toolbar">
        <div class="toolbar-group">
          <button @click="editor?.chain().focus().toggleBold().run()" :class="{ 'is-active': editor?.isActive('bold') }" class="toolbar-button" title="粗体" aria-label="粗体">
            <i class="fas fa-bold toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().toggleItalic().run()" :class="{ 'is-active': editor?.isActive('italic') }" class="toolbar-button" title="斜体" aria-label="斜体">
            <i class="fas fa-italic toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().toggleUnderline().run()" :class="{ 'is-active': editor?.isActive('underline') }" class="toolbar-button" title="下划线" aria-label="下划线">
            <i class="fas fa-underline toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().toggleStrike().run()" :class="{ 'is-active': editor?.isActive('strike') }" class="toolbar-button" title="删除线" aria-label="删除线">
            <i class="fas fa-strikethrough toolbar-icon"></i>
          </button>
        </div>

        <div class="toolbar-group">
          <button @click="setParagraph()" :class="{ 'is-active': editor?.isActive('paragraph') }" class="toolbar-button" title="正文" aria-label="正文">
            <i class="fas fa-paragraph toolbar-icon"></i>
          </button>
          <button @click="toggleHeading(1)" :class="{ 'is-active': editor?.isActive('heading', { level: 1 }) }" class="toolbar-button text-tool" title="标题 1" aria-label="标题 1">H1</button>
          <button @click="toggleHeading(2)" :class="{ 'is-active': editor?.isActive('heading', { level: 2 }) }" class="toolbar-button text-tool" title="标题 2" aria-label="标题 2">H2</button>
          <button @click="toggleHeading(3)" :class="{ 'is-active': editor?.isActive('heading', { level: 3 }) }" class="toolbar-button text-tool" title="标题 3" aria-label="标题 3">H3</button>
        </div>

        <div class="toolbar-group">
          <button @click="editor?.chain().focus().setTextAlign('left').run()" :class="{ 'is-active': editor?.isActive({ textAlign: 'left' }) }" class="toolbar-button" title="左对齐" aria-label="左对齐">
            <i class="fas fa-align-left toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().setTextAlign('center').run()" :class="{ 'is-active': editor?.isActive({ textAlign: 'center' }) }" class="toolbar-button" title="居中对齐" aria-label="居中对齐">
            <i class="fas fa-align-center toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().setTextAlign('right').run()" :class="{ 'is-active': editor?.isActive({ textAlign: 'right' }) }" class="toolbar-button" title="右对齐" aria-label="右对齐">
            <i class="fas fa-align-right toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().setTextAlign('justify').run()" :class="{ 'is-active': editor?.isActive({ textAlign: 'justify' }) }" class="toolbar-button" title="两端对齐" aria-label="两端对齐">
            <i class="fas fa-align-justify toolbar-icon"></i>
          </button>
        </div>

        <div class="toolbar-group">
          <button @click="editor?.chain().focus().toggleBulletList().run()" :class="{ 'is-active': editor?.isActive('bulletList') }" class="toolbar-button" title="无序列表" aria-label="无序列表">
            <i class="fas fa-list-ul toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().toggleOrderedList().run()" :class="{ 'is-active': editor?.isActive('orderedList') }" class="toolbar-button" title="有序列表" aria-label="有序列表">
            <i class="fas fa-list-ol toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().toggleCodeBlock().run()" :class="{ 'is-active': editor?.isActive('codeBlock') }" class="toolbar-button" title="代码块" aria-label="代码块">
            <i class="fas fa-code toolbar-icon"></i>
          </button>
        </div>

        <div class="toolbar-group">
          <button @click="editor?.chain().focus().undo().run()" class="toolbar-button" title="撤销" aria-label="撤销">
            <i class="fas fa-undo toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().redo().run()" class="toolbar-button" title="重做" aria-label="重做">
            <i class="fas fa-redo toolbar-icon"></i>
          </button>
        </div>

        <div class="toolbar-group">
          <button @click="insertImage" class="toolbar-button" title="插入图片" aria-label="插入图片">
            <i class="fas fa-image toolbar-icon"></i>
          </button>
          <button @click="toggleLink" class="toolbar-button" title="插入链接" aria-label="插入链接" :class="{ 'is-active': editor?.isActive('link') }">
            <i class="fas fa-link toolbar-icon"></i>
          </button>
          <button @click="editor?.chain().focus().setHorizontalRule().run()" class="toolbar-button" title="插入水平线" aria-label="插入水平线">
            <i class="fas fa-grip-lines toolbar-icon"></i>
          </button>
          <button @click="triggerMarkdownImport" class="toolbar-button markdown-import-btn" title="导入 Markdown 文件" aria-label="导入 Markdown 文件">
            <i class="fas fa-file-import toolbar-icon"></i>
            <span>MD</span>
          </button>
        </div>

        <div class="toolbar-group">
          <div class="color-picker-wrapper">
            <button @click="toggleColorPicker" class="toolbar-button" title="文字颜色" aria-label="文字颜色">
              <i class="fas fa-palette toolbar-icon"></i>
            </button>
            <div v-if="showColorPicker" class="color-picker-dropdown" @blur="closeColorPicker" tabindex="-1">
              <button
                type="button"
                class="color-option"
                v-for="color in colorOptions"
                :key="color.value"
                :style="{ backgroundColor: color.value }"
                :title="color.name"
                @click="setColor(color.value)"
              ></button>
            </div>
          </div>
        </div>

        <input
          type="file"
          ref="imageInputRef"
          @change="handleImageUpload"
          style="display: none"
          accept="image/*"
        >
        <input
          type="file"
          ref="markdownInputRef"
          @change="handleMarkdownImport"
          style="display: none"
          accept=".md,.markdown,text/markdown,text/plain"
        >
      </div>
    </div>
    
    
    
    <div class="post-content">
  <!-- 编辑区和目录区 -->
  <div class="editor-main-container left-toc">
    <!-- 左侧目录区 -->
    <aside class="table-of-contents left" aria-label="文章目录">
      <div class="toc-header">
        <div>
          <h3>文章目录</h3>
          <span class="toc-count">{{ tableOfContents.length }} 个标题</span>
        </div>
      </div>
      <div v-if="tableOfContents.length === 0" class="toc-placeholder">
        使用 H1、H2、H3 标题后会自动生成目录。
      </div>
      <ul v-else class="toc-list">
        <!-- 递归显示目录项 -->
        <template v-for="item in tableOfContents" :key="item.id">
          <li :class="['toc-item', 'level-' + item.level]">
            <div class="toc-item-header" @click.stop="toggleExpand(item)">
              <button v-if="item.children.length > 0" type="button" class="expand-icon">{{ item.expanded ? '▼' : '▶' }}</button>
              <span v-else class="expand-icon placeholder"></span>
              <span class="toc-item-title" @click.stop="scrollToHeading(item.id)">{{ item.text }}</span>
            </div>
            <div v-if="item.expanded && item.content" class="toc-item-content">
              <p>{{ item.content.substring(0, 100) }}{{ item.content.length > 100 ? '...' : '' }}</p>
            </div>
            <ul v-if="item.expanded && item.children.length > 0" class="toc-list">
              <template v-for="child in item.children" :key="child.id">
                <li :class="['toc-item', 'level-' + child.level]">
                  <div class="toc-item-header" @click.stop="toggleExpand(child)">
                    <button v-if="child.children.length > 0" type="button" class="expand-icon">{{ child.expanded ? '▼' : '▶' }}</button>
                    <span v-else class="expand-icon placeholder"></span>
                    <span class="toc-item-title" @click.stop="scrollToHeading(child.id)">{{ child.text }}</span>
                  </div>
                  <div v-if="child.expanded && child.content" class="toc-item-content">
                    <p>{{ child.content.substring(0, 100) }}{{ child.content.length > 100 ? '...' : '' }}</p>
                  </div>
                  <ul v-if="child.expanded && child.children.length > 0" class="toc-list">
                    <template v-for="grandchild in child.children" :key="grandchild.id">
                      <li :class="['toc-item', 'level-' + grandchild.level]">
                        <div class="toc-item-header" @click.stop="toggleExpand(grandchild)">
                          <button v-if="grandchild.children.length > 0" type="button" class="expand-icon">{{ grandchild.expanded ? '▼' : '▶' }}</button>
                          <span v-else class="expand-icon placeholder"></span>
                          <span class="toc-item-title" @click.stop="scrollToHeading(grandchild.id)">{{ grandchild.text }}</span>
                        </div>
                        <div v-if="grandchild.expanded && grandchild.content" class="toc-item-content">
                          <p>{{ grandchild.content.substring(0, 100) }}{{ grandchild.content.length > 100 ? '...' : '' }}</p>
                        </div>
                      </li>
                    </template>
                  </ul>
                </li>
              </template>
            </ul>
          </li>
        </template>
      </ul>
    </aside>
    
    <!-- 编辑区 -->
    <div class="editor-section">
      <!-- 编辑区域 -->
      <div class="editor-content">
         <!-- 标题输入区 -->
          <div class="title-section">
            <div class="title-input-container">
              <input 
                type="text" 
                v-model="blogData.title" 
                placeholder="请输入文章标题（5 ~ 100个字）" 
                class="title-input" 
                maxlength="100"
                required
              >
              <span class="title-counter">{{ blogData.title.length }}/100</span>
            </div>
          </div>
        <editor-content v-if="editor" :editor="editor as Editor" class="editor" />
      </div>
    </div>
  </div>
      
      <!-- 设置区（移到下方） -->
      <div class="settings-section settings-below-editor">


        <!-- 文章摘要 -->
        <div class="setting-group">
          <label class="setting-label">文章摘要 </label>
          <textarea 
            v-model="blogData.summary" 
            placeholder="摘要：会在推荐、列表等场景外露，帮助读者快速了解内容"
            class="summary-input"
            maxlength="256"
          ></textarea>
          <div class="summary-counter">{{ blogData.summary.length }}/256</div>
        </div>
        
        
            <!-- 分类专栏 -->
        <div class="setting-group">
          <label class="setting-label">文章分类</label>
          <div class="category-input-container">
            <div class="category-display" v-if="blogData.category">
              <span class="category-item">
                {{ blogData.category }}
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
              <h3>分类</h3>
              <button class="category-dialog-close" @click="showCategoryDialog = false">×</button>
            </div>
            <div class="category-dialog-content">
              <div class="category-list">
                <span 
                  v-for="category in categories" 
                  :key="category"
                  :class="['category-option', { selected: blogData.category === category }]"
                  @click="selectCategory(category)"
                >
                  {{ category }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 文章标签 -->
        <div class="setting-group">
          <label class="setting-label">文章标签</label>
          <div class="tag-input-container">
            <div class="tags-display">
              <span 
                v-for="(tag, index) in blogData.tags" 
                :key="index" 
                class="tag-item"
              >
                {{ tag }}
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
                    :key="tag"
                    class="tag-option"
                    :class="{ 'tag-selected': blogData.tags.includes(tag) }"
                    @click="toggleTag(tag)"
                  >
                    {{ tag }}
                  </span>
                </div>
               </div>
              </div>
            </div>
            <div class="tag-dialog-footer">
              <span class="tag-count">还可添加{{ maxTags - blogData.tags.length }}个标签</span>
            </div>
          </div>
        </div>
        
        <!-- 添加封面 -->
        <div class="setting-group">
          <label class="setting-label">添加封面</label>
          <div class="image-upload">
            <div class="upload-btn" @click="triggerFileInput">
              <input 
                type="file" 
                ref="fileInputRef" 
                @change="handleFileUpload" 
                style="display: none"
                accept="image/*"
              >
              <span class="upload-icon">+</span>
              <span class="upload-text">从本地上传</span>
            </div>
            <div class="image-preview" v-if="blogData.coverImage">
              <img :src="blogData.coverImage" alt="封面预览" class="preview-image">
              <button class="remove-image" @click="removeCover">×</button>
            </div>
          </div>
        </div>
        
     
        
  
        
        <!-- 文章设置 -->
        <div class="setting-group">
          <label class="setting-label">文章设置</label>
          <div class="file-settings">
            <div class="setting-item">
              <span class="setting-text">是否原创</span>
              <label class="switch">
                <input type="checkbox" v-model="blogData.isOriginal">
                <span class="slider"></span>
              </label>
            </div>
            <div class="setting-item">
              <span class="setting-text">是否公开</span>
              <label class="switch">
                <input type="checkbox" v-model="blogData.isPublic">
                <span class="slider"></span>
              </label>
            </div>
            <div class="setting-item">
              <span class="setting-text">允许评论</span>
              <label class="switch">
                <input type="checkbox" v-model="blogData.allowComment">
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
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { publicApi, authApi } from '@/config/api'

// Tiptap imports
import { Editor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import TextAlign from '@tiptap/extension-text-align'
import Image from '@tiptap/extension-image'
import Link from '@tiptap/extension-link'
import { TextStyle } from '@tiptap/extension-text-style'
import Color from '@tiptap/extension-color'
import HorizontalRule from '@tiptap/extension-horizontal-rule'
import PageHeader from '../components/PageHeader.vue'


const router = useRouter()

// 分类列表和分类映射
const categories = ref<string[]>([])
const categoryMap = ref<{[key: string]: number}>({})

// 目录相关
interface HeadingItem {
  id: string;
  text: string;
  level: number;
  content: string;
  expanded: boolean;
  children: HeadingItem[];
}

const tableOfContents = ref<HeadingItem[]>([]);

// 生成目录
const generateTableOfContents = () => {
  const headings: HeadingItem[] = [];
  let headingIndex = 0;
  let currentContent = '';
  const headingStack: HeadingItem[] = [];
  
  if (editor.value) {
    // 获取编辑器中的所有节点
    const doc = editor.value.state.doc;
    let currentHeading: HeadingItem | null = null;
    
    doc.descendants((node, pos) => {
      if (node.type.name.startsWith('heading')) {
        // 如果有当前标题，先保存它
        if (currentHeading) {
          currentHeading.content = currentContent.trim();
          
          // 处理层级关系
          const level = currentHeading.level;
          while (headingStack.length > 0) {
            const lastItem = headingStack[headingStack.length - 1] as HeadingItem;
            if (lastItem && lastItem.level >= level) {
              headingStack.pop();
            } else {
              break;
            }
          }
          
          if (headingStack.length > 0) {
            const lastItem = headingStack[headingStack.length - 1] as HeadingItem;
            if (lastItem) {
              // 添加到父级的children
              lastItem.children.push(currentHeading);
            }
          } else {
            // 顶级标题
            headings.push(currentHeading);
          }
          
          // 压入栈中
          headingStack.push(currentHeading);
          
          currentContent = '';
        }
        
        // 创建新标题
        const level = parseInt(node.type.name.replace('heading', ''));
        const text = node.textContent.trim();
        if (text) {
          currentHeading = {
            id: `heading-${headingIndex++}`,
            text,
            level,
            content: '',
            expanded: level === 1, // 一级标题默认展开
            children: []
          };
        }
      } else if (currentHeading && node.type.name === 'paragraph') {
        // 收集标题下的段落内容作为预览
        currentContent += node.textContent + ' ';
      }
    });
    
    // 保存最后一个标题
    if (currentHeading) {
      const heading = currentHeading as HeadingItem;
      heading.content = currentContent.trim();
      
      // 处理层级关系
      const level = heading.level;
      while (headingStack.length > 0) {
        const lastItem = headingStack[headingStack.length - 1] as HeadingItem;
        if (lastItem && lastItem.level >= level) {
          headingStack.pop();
        } else {
          break;
        }
      }
      
      if (headingStack.length > 0) {
        const lastItem = headingStack[headingStack.length - 1] as HeadingItem;
        if (lastItem) {
          // 添加到父级的children
          lastItem.children.push(heading);
        }
      } else {
        // 顶级标题
        headings.push(heading);
      }
    }
  }
  
  // 确保目录数据更新
  tableOfContents.value = [...headings];
};

// 滚动到指定标题
const scrollToHeading = (id: string) => {
  // 由于Tiptap编辑器的特殊性，我们使用编辑器的API来实现滚动
  if (editor.value) {
    let targetPos = 0;
    let headingFound = false;
    let currentIndex = 0;
    
    // 遍历文档节点找到对应的标题
    const doc = editor.value.state.doc;
    doc.descendants((node, pos) => {
      if (!headingFound && node.type.name.startsWith('heading') && node.textContent.trim()) {
        if (id === `heading-${currentIndex}`) {
          targetPos = pos;
          headingFound = true;
        }
        currentIndex++;
      }
    });
    
    // 如果找到了标题位置，滚动到该位置
    if (headingFound) {
      editor.value.commands.focus(targetPos);
    }
  }
};

// 加载分类列表
const loadCategories = async () => {
  try {
    const response = await publicApi.get('/api/categories')
    const categoryList = response.data
    
    // 更新分类列表
    categories.value = categoryList.map((cat: any) => cat.name)
    
    // 构建分类名称到ID的映射
    categoryList.forEach((cat: any) => {
      categoryMap.value[cat.name] = cat.id
    })
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const fileInputRef = ref<HTMLInputElement | null>(null)

// 编辑器数据
const editorData = ref('')

// 计算字数（去除HTML标签）
const wordCount = computed(() => {
  if (!editorData.value) return 0
  
  // 创建一个临时div来解析HTML并提取纯文本
  const tempDiv = document.createElement('div')
  tempDiv.innerHTML = editorData.value
  const plainText = tempDiv.textContent || tempDiv.innerText || ''
  return plainText.length
})

// 定义博客数据类型
interface BlogData {
  title: string;
  content: string;
  category: string;
  tags: string[];
  summary: string;
  coverImage: string;
  isOriginal: boolean;
  isPublic: boolean;
  allowComment: boolean;
  views: number;
  likes: number;
  comments: number;
  status: boolean;
}

// 博客数据
const blogData = reactive<BlogData>({
  title: '',
  content: '',
  category: '',
  tags: [] as string[],
  summary: '',
  coverImage: '',
  isOriginal: true,
  isPublic: true,
  allowComment: true,
  views: 0,
  likes: 0,
  comments: 0,
  status: false
})

// 标签管理
const newTag = ref('')
const showTagDialog = ref(false)
const tagSearch = ref('')
const maxTags = 10
const selectedCategory = ref('all')

// 分类管理
const showCategoryDialog = ref(false)

// 从后端获取的标签列表
const backendTags = ref<any[]>([])
// 标签分类（根据后端返回的description字段动态生成并汉化）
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
  const groupedTags: Record<string, string[]> = {}
  
  if (backendTags.value.length > 0) {
    // 按description字段分组
    backendTags.value.forEach(tag => {
      const category = tag.description || 'other'
      if (!groupedTags[category]) {
        groupedTags[category] = []
      }
      groupedTags[category].push(tag.name)
    })
  }
  
  return groupedTags
})

// 获取所有标签
const allTags = computed(() => {
  return Object.values(tagsByCategory.value).flat()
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
    tags = tags.filter(tag => tag.toLowerCase().includes(searchLower))
  }
  
  return tags
})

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
// Tiptap编辑器配置
const editor = ref<Editor | null>(null)

// 初始化编辑器
const initEditor = () => {
  editor.value = new Editor({
    content: editorData.value,
    extensions: [
      StarterKit,
      TextAlign.configure({
        types: ['heading', 'paragraph'],
      }),
      Image.configure({
        inline: true,
      }),
      Link.configure({
        openOnClick: false,
      }),
      TextStyle,
      Color,
      HorizontalRule,
    ],
    onUpdate: ({ editor }) => {
      // 更新editorData以保持与编辑器内容同步
      editorData.value = editor.getHTML()
      // 生成目录
      generateTableOfContents()
    }
  })
}

// 在组件挂载后初始化编辑器
onMounted(async () => {
  await loadCategories()
  await loadTags() // 新增：加载标签数据
  initEditor()
  // 初始生成目录
  generateTableOfContents()
})

// 在组件卸载时销毁编辑器
onUnmounted(() => {
  if (editor.value) {
    editor.value.destroy()
  }
})



// 提交状态
const isSubmitting = ref(false)

// 通知相关
const showNotificationMessage = ref('')
const showNotificationType = ref('success')
const showNotificationVisible = ref(false)

// 显示通知
const showNotification = (message: string, type: string = 'success') => {
  showNotificationMessage.value = message
  showNotificationType.value = type
  showNotificationVisible.value = true
  
  // 3秒后自动隐藏
  setTimeout(() => {
    showNotificationVisible.value = false
  }, 3000)
}

// 添加标签
const addTag = () => {
  if (newTag.value && !blogData.tags.includes(newTag.value)) {
    blogData.tags.push(newTag.value.trim())
    newTag.value = ''
  }
}

// 切换标签选择
const toggleTag = (tag: string) => {
  const index = blogData.tags.indexOf(tag)
  if (index === -1) {
    if (blogData.tags.length < maxTags) {
      blogData.tags.push(tag)
    }
  } else {
    blogData.tags.splice(index, 1)
  }
}

// 切换标签分类
const changeCategory = (category: string) => {
  selectedCategory.value = category
}

// 移除标签
const removeTag = (index: number) => {
  blogData.tags.splice(index, 1)
}

// 选择分类
const selectCategory = (category: string) => {
  blogData.category = category
  showCategoryDialog.value = false
}

// 移除分类
const removeCategory = () => {
  blogData.category = ''
}

// 触发文件选择
const triggerFileInput = () => {
  fileInputRef.value?.click()
}

// 处理文件上传
const handleFileUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    const file = target.files[0]
    const reader = new FileReader()
    reader.onload = (e) => {
      const result = e.target?.result as string
      blogData.coverImage = result
    }
    reader.readAsDataURL(file)
  }
}

// 移除封面
const removeCover = () => {
  blogData.coverImage = ''
}

// 图片上传输入框
const imageInputRef = ref<HTMLInputElement | null>(null)
const markdownInputRef = ref<HTMLInputElement | null>(null)

// 触发图片选择
const triggerImageSelect = () => {
  imageInputRef.value?.click()
}

// 处理图片上传
const handleImageUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    const file = target.files[0]
    const reader = new FileReader()
    reader.onload = (e) => {
      const result = e.target?.result as string
      if (editor.value) {
        editor.value.chain().focus().setImage({ 
          src: result,
          alt: '图片',
          title: '图片'
        }).run()
      }
    }
    reader.readAsDataURL(file)
  }
}

// 插入图片
const insertImage = () => {
  triggerImageSelect()
}

const triggerMarkdownImport = () => {
  markdownInputRef.value?.click()
}

const escapeHtml = (value: string) => {
  const escapeMap: Record<string, string> = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }

  return value.replace(/[&<>"']/g, char => escapeMap[char] || char)
}

const sanitizeMarkdownUrl = (value: string) => {
  const url = value.trim()
  if (/^(javascript|vbscript):/i.test(url)) return '#'
  if (/^data:/i.test(url) && !/^data:image\//i.test(url)) return '#'
  return url
}

const parseMarkdownInline = (value: string) => {
  const inlineCodeBlocks: string[] = []
  let html = escapeHtml(value)

  html = html.replace(/`([^`]+)`/g, (_, code) => {
    const token = `@@INLINE_CODE_${inlineCodeBlocks.length}@@`
    inlineCodeBlocks.push(`<code>${code}</code>`)
    return token
  })

  html = html.replace(/!\[([^\]]*)\]\(([^)]+)\)/g, (_, alt, src) => {
    return `<img src="${sanitizeMarkdownUrl(src)}" alt="${alt}">`
  })
  html = html.replace(/\[([^\]]+)\]\(([^)]+)\)/g, (_, text, href) => {
    return `<a href="${sanitizeMarkdownUrl(href)}" target="_blank" rel="noopener noreferrer">${text}</a>`
  })
  html = html.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/__([^_]+)__/g, '<strong>$1</strong>')
  html = html.replace(/~~([^~]+)~~/g, '<s>$1</s>')
  html = html.replace(/\*([^*]+)\*/g, '<em>$1</em>')
  html = html.replace(/_([^_]+)_/g, '<em>$1</em>')

  inlineCodeBlocks.forEach((code, index) => {
    html = html.replace(`@@INLINE_CODE_${index}@@`, code)
  })

  return html
}

const markdownToHtml = (markdown: string) => {
  const lines = markdown.replace(/\r\n/g, '\n').split('\n')
  const html: string[] = []
  let paragraphLines: string[] = []
  let inCodeBlock = false
  let codeLines: string[] = []
  let openList: 'ul' | 'ol' | null = null

  const closeParagraph = () => {
    if (paragraphLines.length === 0) return
    html.push(`<p>${paragraphLines.map(parseMarkdownInline).join('<br>')}</p>`)
    paragraphLines = []
  }

  const closeList = () => {
    if (!openList) return
    html.push(`</${openList}>`)
    openList = null
  }

  const openTargetList = (type: 'ul' | 'ol') => {
    if (openList === type) return
    closeList()
    html.push(`<${type}>`)
    openList = type
  }

  lines.forEach(line => {
    const trimmed = line.trim()

    if (/^```/.test(trimmed)) {
      if (inCodeBlock) {
        html.push(`<pre><code>${escapeHtml(codeLines.join('\n'))}</code></pre>`)
        codeLines = []
        inCodeBlock = false
      } else {
        closeParagraph()
        closeList()
        inCodeBlock = true
      }
      return
    }

    if (inCodeBlock) {
      codeLines.push(line)
      return
    }

    if (!trimmed) {
      closeParagraph()
      closeList()
      return
    }

    const headingMatch = trimmed.match(/^(#{1,3})\s+(.+)$/)
    if (headingMatch) {
      closeParagraph()
      closeList()
      const level = (headingMatch[1] || '#').length
      html.push(`<h${level}>${parseMarkdownInline(headingMatch[2] || '')}</h${level}>`)
      return
    }

    if (/^(-{3,}|\*{3,}|_{3,})$/.test(trimmed)) {
      closeParagraph()
      closeList()
      html.push('<hr>')
      return
    }

    const quoteMatch = trimmed.match(/^>\s?(.+)$/)
    if (quoteMatch) {
      closeParagraph()
      closeList()
      html.push(`<blockquote><p>${parseMarkdownInline(quoteMatch[1] || '')}</p></blockquote>`)
      return
    }

    const unorderedMatch = trimmed.match(/^[-*+]\s+(.+)$/)
    if (unorderedMatch) {
      closeParagraph()
      openTargetList('ul')
      html.push(`<li>${parseMarkdownInline(unorderedMatch[1] || '')}</li>`)
      return
    }

    const orderedMatch = trimmed.match(/^\d+\.\s+(.+)$/)
    if (orderedMatch) {
      closeParagraph()
      openTargetList('ol')
      html.push(`<li>${parseMarkdownInline(orderedMatch[1] || '')}</li>`)
      return
    }

    closeList()
    paragraphLines.push(trimmed)
  })

  if (inCodeBlock) {
    html.push(`<pre><code>${escapeHtml(codeLines.join('\n'))}</code></pre>`)
  }
  closeParagraph()
  closeList()

  return html.join('')
}

const handleMarkdownImport = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  const isMarkdownFile = /\.(md|markdown|txt)$/i.test(file.name) || ['text/markdown', 'text/plain'].includes(file.type)
  if (!isMarkdownFile) {
    showNotification('请选择 Markdown 文件', 'error')
    target.value = ''
    return
  }

  const reader = new FileReader()
  reader.onload = () => {
    const markdown = String(reader.result || '')
    const html = markdownToHtml(markdown)
    if (!editor.value || !html) return

    if (editor.value.getText().trim()) {
      editor.value.chain().focus().insertContent(html).run()
    } else {
      editor.value.commands.setContent(html)
    }

    editorData.value = editor.value.getHTML()
    generateTableOfContents()
    showNotification('Markdown 文件已导入')
  }
  reader.onerror = () => {
    showNotification('Markdown 文件读取失败', 'error')
  }
  reader.readAsText(file, 'UTF-8')
  target.value = ''
}

// 切换链接
const toggleLink = () => {
  const previousUrl = editor.value?.getAttributes('link').href
  const url = window.prompt('请输入链接地址', previousUrl || '')
  
  // 如果没有提供URL，则取消链接
  if (url === null) {
    editor.value?.chain().focus().extendMarkRange('link').unsetLink().run()
    return
  }
  
  // 更新链接
  editor.value?.chain().focus().extendMarkRange('link').setLink({ href: url, target: '_blank', rel: 'noopener noreferrer' }).run()
}

// 颜色选项
const colorOptions = [
  { name: '黑色', value: '#000000' },
  { name: '红色', value: '#ff0000' },
  { name: '蓝色', value: '#0000ff' },
  { name: '绿色', value: '#00ff00' },
  { name: '紫色', value: '#800080' },
  { name: '橙色', value: '#ffa500' },
  { name: '粉色', value: '#ff69b4' },
  { name: '灰色', value: '#808080' }
]

// 响应式数据用于控制颜色选择器的显示
const showColorPicker = ref(false)

// 切换颜色选择器的显示状态
const toggleColorPicker = () => {
  showColorPicker.value = !showColorPicker.value
}

// 关闭颜色选择器
const closeColorPicker = () => {
  showColorPicker.value = false
}

// 设置文字颜色
const setColor = (color: string) => {
  editor.value?.chain().focus().setColor(color).run()
  closeColorPicker() // 选择颜色后关闭下拉框
}

// 设置为正文格式
const setParagraph = () => {
  if (editor.value) {
    editor.value.chain().focus().setParagraph().run()
  }
}

// 切换标题格式
const toggleHeading = (level: number) => {
  if (editor.value) {
    // 检查是否有选中文本
    const { state } = editor.value
    const { selection } = state
    
    if (selection.empty) {
      // 如果没有选中，先创建一个新的段落，然后应用标题格式
      editor.value.chain().focus().setParagraph().run()
      editor.value.chain().focus().setHeading({ level: level as any }).run()
    } else {
      // 如果有选中，只对选中的文本应用标题格式
      editor.value.chain().focus().setHeading({ level: level as any }).run()
    }
  }
}

// 切换目录项展开/折叠
const toggleExpand = (item: HeadingItem) => {
  item.expanded = !item.expanded;
};


// 准备博客请求数据的公共函数
const prepareBlogData = async (isDraft: boolean) => {
  // 设置博客状态
  blogData.status = !isDraft; // false为草稿，true为发布
  
  // 获取分类ID，通过映射查找
  let categoryId: number | null = null;
  if (blogData.category) {
    categoryId = categoryMap.value[blogData.category] || null;
    // 如果无法找到分类ID且分类不为空，可能需要先创建分类或提示错误
    if (!categoryId) {
    }
  }
  
  // 生成唯一slug（基于标题+时间戳，确保唯一性）
  const generateSlug = (title: string) => {
    const baseSlug = title
      .toLowerCase()
      .trim()
      .replace(/[^\w\s-]/g, '') // 移除特殊字符
      .replace(/\s+/g, '-') // 空格替换为连字符
      .replace(/-+/g, '-'); // 多个连字符替换为单个连字符
    
    // 添加时间戳确保唯一性
    return `${baseSlug}-${Date.now()}`;
  };
  
  const slug = generateSlug(blogData.title);

  // 转换标签格式为后端期望的格式
  const formattedTags = blogData.tags.map(tag => ({ name: tag }));

  // 准备请求数据，按照后端API文档要求
  return {
    title: blogData.title, // 必须字段：文章标题
    content: editorData.value || '', // 必须字段：文章内容（HTML格式）
    excerpt: blogData.summary || (editorData.value ? editorData.value.substring(0, 256) : ''), // 可选字段：文章摘要
    slug: slug, // 必须字段：唯一标识
    categoryId: categoryId || null, // 可选字段：分类ID（可以为null）
    coverImage: blogData.coverImage || null, // 可选字段：封面图片（可以为null）
    isOriginal: blogData.isOriginal, // 可选字段：是否原创（默认为false）
    isPublic: blogData.isPublic, // 可选字段：是否公开（默认为false）
    status: blogData.status, // 可选字段：状态（false=草稿，true=发布，默认为false）
    allowComment: blogData.allowComment, // 可选字段：是否允许评论（默认为true）
    isPassed: false, // 是否通过审核（保持布尔类型，默认为false）
    tags: formattedTags // 标签列表，转换为后端期望的格式
  };

};


// 通用的保存/发布博客函数
const saveOrPublishBlog = async (requestData: any, successMessage: string, errorMessage: string) => {
  try {
    // 发送请求到后端articles接口
    const response = await authApi.post('/api/articles', requestData)
    // 操作成功
    showNotification(successMessage)
    // 跳转到文章列表页面
    setTimeout(() => {
      router.push({ name: 'Articles' })
    }, 1500)
    return response; // 返回响应数据，以便调用者使用
  } catch (error: any) {
    // 处理错误
    console.error(`${errorMessage.split('失败')[0]}失败:`, error)
    console.error(`${errorMessage.split('失败')[0]}失败详情:`, error.response?.data || error.message)
    showNotification(errorMessage, 'error')
    throw error; // 抛出错误，以便调用者处理
  }
}

// 保存草稿
const saveDraft = async () => {
  try {
    // 验证必填字段（标题至少需要填写）
    if (!blogData.title) {
      alert('请填写文章标题！')
      return
    }
    
    // 设置提交状态
    isSubmitting.value = true
    
    // 准备博客数据
    const requestData = await prepareBlogData(true);
    if (!requestData) return;
    
    // 调用通用的保存/发布函数
    await saveOrPublishBlog(requestData, '草稿保存成功！', '草稿保存失败，请稍后重试！')
  } catch (error) {
    // 这里的错误已经在通用函数中处理过了，不需要重复处理
  } finally {
    // 恢复提交状态
    isSubmitting.value = false
  }
}

// 提交博客
const submitBlog = async () => {
  try {
    // 验证必填字段
    if (!blogData.title || !editorData.value || !blogData.category) {
      alert('请填写所有必填字段！')
      return
    }
    
    // 验证标签数量
    if (blogData.tags.length > 10) {
      alert('标签数量不能超过10个！')
      return
    }
    
    // 设置提交状态
    isSubmitting.value = true
    
    // 准备博客数据
    const requestData = await prepareBlogData(false);
    if (!requestData) return;
    
    // 调用通用的保存/发布函数
    await saveOrPublishBlog(requestData, '博客发布成功！', '博客发布失败，请稍后重试！')
  } catch (error) {
    // 这里的错误已经在通用函数中处理过了，不需要重复处理
  } finally {
    // 恢复提交状态
    isSubmitting.value = false
  }
}
</script>

<style scoped>
@import '../assets/style/PostBlog.css';
@import '../assets/style/common.css';
</style>
