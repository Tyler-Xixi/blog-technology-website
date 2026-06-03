<template>
  <div class="messages">
    <PageHeader />
    <main class="main-content">
      <div class="messages-page">
        <div class="messages-header">
          <h1 class="page-title">消息中心</h1>
          <div class="messages-actions">
            <button 
              v-if="unreadCount > 0" 
              class="mark-all-read-btn"
              @click="markAllAsRead"
            >
              全部标记为已读
            </button>
            <button 
              v-if="messages.length > 0" 
              class="delete-all-btn"
              @click="confirmDeleteAll"
            >
              清空消息
            </button>
          </div>
        </div>

        <div class="messages-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'all' }"
            @click="activeTab = 'all'"
          >
            全部消息
            <span v-if="messages.length > 0" class="tab-badge">{{ messages.length }}</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'unread' }"
            @click="activeTab = 'unread'"
          >
            未读消息
            <span v-if="unreadCount > 0" class="tab-badge unread">{{ unreadCount }}</span>
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'read' }"
            @click="activeTab = 'read'"
          >
            已读消息
          </button>
        </div>

        <div class="messages-content">
          <div v-if="filteredMessages.length > 0" class="messages-list">
            <div 
              v-for="message in filteredMessages" 
              :key="message.id" 
              class="message-item"
              :class="{ unread: !message.isRead }"
              @click="viewMessageDetail(message)"
            >
         
              <div class="message-body">
                <div class="message-header">
                  <h3 class="message-title">{{ getMessageTitle(message) }}</h3>
                  <span class="message-time">{{ formatTime(message.createdAt) }}</span>
                </div>
                <p class="message-content">{{ message.content }}</p>
                <div class="message-actions">
                  <button 
                    class="action-btn read-btn"
                    @click.stop="markAsRead(message.id)"
                  >
                    {{ message.isRead ? '已读' : '标记为已读' }}
                  </button>
                  <button 
                    class="action-btn delete-btn"
                    @click.stop="confirmDelete(message.id)"
                  >
                    删除
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-messages">
            <div class="empty-icon">📭</div>
            <p class="empty-text">
              {{ activeTab === 'unread' ? '暂无未读消息' : 
                 activeTab === 'read' ? '暂无已读消息' : '暂无消息' }}
            </p>
            <p class="empty-hint">当有新消息时，会显示在这里</p>
          </div>
        </div>

        <!-- 消息详情弹窗 -->
        <div v-if="selectedMessage" class="message-detail-modal" @click="closeDetail">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h2 class="modal-title">{{ getMessageTitle(selectedMessage) }}</h2>
              <button class="close-btn" @click="closeDetail">&times;</button>
            </div>
            <div class="modal-body">
              <div class="message-info">
                <span class="message-sender">{{ selectedMessage.sender || '管理员' }}</span>
                <span class="message-date">{{ formatFullTime(selectedMessage.createdAt) }}</span>
              </div>
              <div class="message-detail-content">{{ selectedMessage.content }}</div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-secondary" @click="closeDetail">关闭</button>
              <button 
                v-if="!selectedMessage.isRead" 
                class="btn btn-primary"
                @click="markAsRead(selectedMessage.id)"
              >
                标记为已读
              </button>
              <button class="btn btn-danger" @click="confirmDelete(selectedMessage.id)">
                删除
              </button>
            </div>
          </div>
        </div>

        <!-- 确认删除对话框 -->
        <div v-if="showDeleteConfirm" class="message-detail-modal" @click="cancelDelete">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h2 class="modal-title">确认删除</h2>
              <button class="close-btn" @click="cancelDelete">&times;</button>
            </div>
            <div class="modal-body">
              <p class="confirm-message">{{ deleteConfirmMessage }}</p>
            </div>
            <div class="modal-footer">
              <button class="btn btn-secondary" @click="cancelDelete">取消</button>
              <button class="btn btn-danger" @click="confirmDeleteAction">确认删除</button>
            </div>
          </div>
        </div>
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
import { authApi } from '@/config/api';
import SockJS from 'sockjs-client';
import { Stomp, type Client as StompClient } from 'stompjs/lib/stomp.js';
import { getWebSocketEndpoint } from '@/utils/websocket';

const router = useRouter();

// 消息类型定义，与后端 Message 实体对应
interface Message {
  id: number;
  userId: number;
  resourceId: number;
  resourceType: string;
  content: string;
  createdAt: string;
  isRead: boolean;
  // 以下字段为前端扩展
  title?: string;
  sender?: string;
  avatarUrl?: string;
  type?: string;
}

const messages = ref<Message[]>([]);
const activeTab = ref('all');
const selectedMessage = ref<Message | null>(null);
const isLoggedIn = ref(false);
const showDeleteConfirm = ref(false);
const deleteConfirmMessage = ref('');
const deleteAction = ref<{ type: 'single' | 'all'; messageId?: number }>({ type: 'single' });
let stompClient: StompClient | null = null;

// 计算未读消息数量
const unreadCount = computed(() => {
  const count = messages.value.filter(msg => !msg.isRead).length;
  // 发送未读消息数量更新事件
  window.dispatchEvent(new CustomEvent('unreadMessageCountUpdated', { detail: count }));
  return count;
});

// 根据当前标签过滤消息
const filteredMessages = computed(() => {
  if (activeTab.value === 'unread') {
    return messages.value.filter(msg => !msg.isRead);
  } else if (activeTab.value === 'read') {
    return messages.value.filter(msg => msg.isRead);
  }
  return messages.value;
});

// 获取消息标题
const getMessageTitle = (message: Message) => {
  if (message.content.includes('被拒绝')) {
    return message.resourceType === 'ARTICLE' ? '文章被拒绝' : '文件被拒绝';
  }
  if (message.content.includes('通过审核')) {
    return message.resourceType === 'ARTICLE' ? '文章审核通过' : '文件审核通过';
  }
  return '系统通知';
};

// 格式化时间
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

// 格式化完整时间
const formatFullTime = (time: string) => {
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  });
};

// 获取消息列表
const fetchMessages = async () => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      isLoggedIn.value = false;
      return;
    }
    
    isLoggedIn.value = true;
    const response = await authApi.get('/api/messages');
    if (response.data && Array.isArray(response.data)) {
      messages.value = response.data.map((msg: any) => ({
        id: msg.id,
        userId: msg.userId,
        resourceId: msg.resourceId,
        resourceType: msg.resourceType,
        content: msg.content,
        createdAt: msg.createdAt,
        isRead: msg.isRead || false
      }));
    }
  } catch (error) {
    console.error('获取消息失败:', error);
  }
};

// 标记消息为已读
const markAsRead = async (messageId: number) => {
  try {
    await authApi.put(`/api/messages/${messageId}/read`);
    const message = messages.value.find(msg => msg.id === messageId);
    if (message) {
      message.isRead = true;
    }
    if (selectedMessage.value && selectedMessage.value.id === messageId) {
      selectedMessage.value.isRead = true;
    }
  } catch (error) {
    console.error('标记已读失败:', error);
  }
};

// 标记所有消息为已读
const markAllAsRead = async () => {
  try {
    // 遍历所有未读消息，逐个标记为已读
    const unreadMessages = messages.value.filter(msg => !msg.isRead);
    for (const msg of unreadMessages) {
      await markAsRead(msg.id);
    }
  } catch (error) {
    console.error('标记全部已读失败:', error);
  }
};

// 删除消息
const deleteMessage = async (messageId: number) => {
  try {
    await authApi.delete(`/api/messages/${messageId}`);
    messages.value = messages.value.filter(msg => msg.id !== messageId);
    if (selectedMessage.value && selectedMessage.value.id === messageId) {
      selectedMessage.value = null;
    }
  } catch (error) {
    console.error('删除消息失败:', error);
  }
};

// 显示确认删除对话框
const showDeleteDialog = (action: 'single' | 'all', messageId?: number) => {
  deleteAction.value = { type: action, messageId };
  if (action === 'single') {
    deleteConfirmMessage.value = '确定要删除这条消息吗？';
  } else {
    deleteConfirmMessage.value = '确定要清空所有消息吗？';
  }
  showDeleteConfirm.value = true;
};

// 取消删除
const cancelDelete = () => {
  showDeleteConfirm.value = false;
};

// 确认删除操作
const confirmDeleteAction = async () => {
  showDeleteConfirm.value = false;
  if (deleteAction.value.type === 'single' && deleteAction.value.messageId) {
    await deleteMessage(deleteAction.value.messageId);
  } else if (deleteAction.value.type === 'all') {
    await deleteAllMessages();
  }
};

// 确认删除
const confirmDelete = (messageId: number) => {
  showDeleteDialog('single', messageId);
};

// 确认清空所有消息
const confirmDeleteAll = () => {
  showDeleteDialog('all');
};

// 删除所有消息
const deleteAllMessages = async () => {
  try {
    // 遍历所有消息，逐个删除
    for (const msg of messages.value) {
      await deleteMessage(msg.id);
    }
  } catch (error) {
    console.error('清空消息失败:', error);
  }
};

// 查看消息详情
const viewMessageDetail = (message: Message) => {
  selectedMessage.value = message;
  if (!message.isRead) {
    markAsRead(message.id);
  }
};

// 关闭详情弹窗
const closeDetail = () => {
  selectedMessage.value = null;
};

// 处理新消息
const handleNewMessage = (message: Message) => {
  messages.value.unshift(message);
};

// 建立 WebSocket 连接
const connectWebSocket = () => {
  try {
    const socket = new SockJS(getWebSocketEndpoint());
    stompClient = Stomp.over(socket);
    stompClient.debug = () => {};
    
    stompClient.connect({}, (frame: any) => {
      
      // 获取当前用户 ID
      const userId = localStorage.getItem('userId');
      if (userId) {
        // 订阅消息主题
        stompClient?.subscribe(`/user/${userId}/queue/messages`, (message: any) => {
          const newMessage = JSON.parse(message.body);
          handleNewMessage(newMessage);
        });
      }
    }, (error: any) => {
      console.error('WebSocket 连接失败:', error);
    });
  } catch (error: any) {
    console.error('WebSocket 连接错误:', error);
  }
};

// 断开 WebSocket 连接
const disconnectWebSocket = () => {
  if (stompClient) {
    stompClient.disconnect();
  }
};

// 组件挂载时
onMounted(async () => {
  const token = localStorage.getItem('token');
  if (token) {
    await fetchMessages();
    // 连接WebSocket接收实时消息
    connectWebSocket();
  }
});

// 组件激活时（用于keep-alive缓存）
onActivated(() => {
  const token = localStorage.getItem('token');
  if (token) {
    fetchMessages();
  }
});

// 组件卸载时
onUnmounted(() => {
  disconnectWebSocket();
});
</script>

<style scoped>
@import '@/assets/style/Messages.css';
@import '@/assets/style/common.css';
</style>
