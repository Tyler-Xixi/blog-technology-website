<template>
  <div class="openclaw-container">
    <PageHeader />
    <main class="openclaw-main">
      <div class="openclaw-content">
        <div class="openclaw-header">
          <h1 class="openclaw-title">OpenClaw 控制中心</h1>
          <p class="openclaw-description">嵌入式访问您在云服务器上的 OpenClaw 实例</p>
        </div>
        
        <div class="openclaw-access-section">
          <div class="server-info">
            <h2 class="section-title">服务器信息</h2>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">服务器地址：</span>
                <span class="info-value">由 VITE_OPENCLAW_URL 配置</span>
              </div>
              <div class="info-item">
                <span class="info-label">访问端口：</span>
                <span class="info-value">由环境配置决定</span>
              </div>
              <div class="info-item">
                <span class="info-label">部署状态：</span>
                <span class="info-value">已部署到同一服务器</span>
              </div>
            </div>
          </div>
          
          <!-- 嵌入式访问 -->
          <div class="embedded-section">
            <h2 class="section-title">OpenClaw 控制台</h2>
            <div class="iframe-container">
              <div class="iframe-header">
                <h3>OpenClaw 嵌入式控制台</h3>
                <div class="header-actions">
                  <a 
                    :href="openclawUrl" 
                    target="_blank" 
                    rel="noopener noreferrer"
                    class="header-btn"
                    title="在新标签页中打开"
                  >
                    <i class="fas fa-external-link-alt"></i>
                  </a>
                </div>
              </div>
              <iframe 
                :src="openclawUrl" 
                width="100%" 
                height="700" 
                frameborder="0"
                class="openclaw-iframe"
                @load="handleIframeLoad"
                @error="handleIframeError"
              ></iframe>
              <div v-if="iframeError" class="iframe-error">
                <div class="error-content">
                  <div class="error-icon">⚠️</div>
                  <div class="error-message">
                    <h4>嵌入访问失败</h4>
                    <p>请检查 OpenClaw 配置是否正确，或使用直接访问方式。</p>
                    <div class="error-actions">
                      <a 
                        :href="openclawUrl" 
                        target="_blank" 
                        rel="noopener noreferrer"
                        class="access-btn"
                      >
                        <i class="fas fa-external-link-alt"></i>
                        直接访问 OpenClaw
                      </a>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 配置说明 -->
          <div class="configuration-info">
            <h2 class="section-title">配置说明</h2>
            <div class="info-card">
              <div class="info-icon">⚙️</div>
              <div class="info-text">
                <p>要启用嵌入式访问，您需要在 OpenClaw 配置中添加以下设置：</p>
                <div class="code-block">
                  <code>gateway.controlUi.allowedOrigins: ["当前站点域名"]</code>
                </div>
                <p>同时，确保 Content Security Policy 允许嵌入：</p>
                <div class="code-block">
                  <code>frame-ancestors 'self' 当前站点域名;</code>
                </div>
                <p>这样就可以在当前页面中直接嵌入显示 OpenClaw 控制台。</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
    <PageFoot />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';

// OpenClaw 访问 URL
const openclawUrl = ref('');
const defaultOpenclawUrl = '/openclaw/';

// 状态管理
const iframeError = ref(false);

// 检测当前环境并更新访问URL
const checkEnvironment = () => {
  openclawUrl.value = import.meta.env.VITE_OPENCLAW_URL || defaultOpenclawUrl;
};

// 处理 iframe 加载
const handleIframeLoad = () => {
  iframeError.value = false;
};

// 处理 iframe 错误
const handleIframeError = () => {
  iframeError.value = true;
};

// 初始化
onMounted(() => {
  checkEnvironment();
});
</script>

<style scoped>
@import '../assets/style/common.css';
.openclaw-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f8f9fa;
}

.openclaw-main {
  flex: 1;
  padding: 40px 20px;
}

.openclaw-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0;
}

.openclaw-header {
  text-align: center;
  margin-bottom: 40px;
  padding: 30px 20px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.openclaw-title {
  font-size: 2rem;
  color: #333;
  margin-bottom: 10px;
  font-weight: 600;
}

.openclaw-description {
  font-size: 1rem;
  color: #666;
  line-height: 1.5;
}

.openclaw-access-section {
  background: white;
  border-radius: 8px;
  padding: 30px;
  border: 1px solid #e9ecef;
}

.server-info {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e9ecef;
}

.section-title {
  font-size: 1.2rem;
  color: #333;
  margin-bottom: 15px;
  font-weight: 600;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 4px;
}

.info-label {
  font-weight: 500;
  color: #555;
  font-size: 14px;
  flex-shrink: 0;
}

.info-value {
  color: #333;
  font-size: 14px;
  flex: 1;
}

/* 嵌入式部分 */
.embedded-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e9ecef;
}

.iframe-container {
  border: 1px solid #e9ecef;
  border-radius: 8px;
  overflow: hidden;
  margin-top: 15px;
}

.iframe-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.iframe-header h3 {
  font-size: 1rem;
  color: #333;
  margin: 0;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-btn {
  background: none;
  border: 1px solid #ddd;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 4px;
  transition: all 0.3s ease;
  text-decoration: none;
}

.header-btn:hover {
  background: #e9ecef;
  color: #333;
}

.openclaw-iframe {
  width: 100%;
  height: 700px;
  border: none;
  transition: opacity 0.3s ease;
}

.iframe-error {
  background: #f8d7da;
  color: #721c24;
  border-top: 1px solid #f5c6cb;
}

.error-content {
  padding: 40px 20px;
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.error-icon {
  font-size: 48px;
  flex-shrink: 0;
}

.error-message {
  flex: 1;
}

.error-message h4 {
  font-size: 1.1rem;
  margin-bottom: 10px;
  font-weight: 600;
}

.error-message p {
  font-size: 0.9rem;
  margin-bottom: 20px;
  line-height: 1.4;
}

.error-actions {
  display: flex;
  gap: 10px;
}

.access-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background-color: #0d6efd;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s ease;
  text-decoration: none;
}

.access-btn:hover {
  background-color: #0b5ed7;
}

/* 配置说明 */
.configuration-info {
  margin-top: 30px;
}

.info-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  border: 1px solid #e9ecef;
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.info-icon {
  font-size: 32px;
  flex-shrink: 0;
  margin-top: 4px;
}

.info-text {
  flex: 1;
}

.info-text p {
  margin-bottom: 10px;
  color: #666;
  font-size: 0.95rem;
  line-height: 1.4;
}

.info-text p:last-child {
  margin-bottom: 0;
}

.code-block {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 4px;
  padding: 12px 16px;
  margin: 15px 0;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  color: #333;
  overflow-x: auto;
}

.code-block code {
  display: block;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .openclaw-main {
    padding: 20px 15px;
  }
  
  .openclaw-header {
    padding: 20px 15px;
    margin-bottom: 20px;
  }
  
  .openclaw-title {
    font-size: 1.6rem;
  }
  
  .openclaw-access-section {
    padding: 20px;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .info-card {
    flex-direction: column;
    text-align: center;
  }
  
  .info-icon {
    margin-top: 0;
  }
  
  .openclaw-iframe {
    height: 500px;
  }
}

@media (max-width: 480px) {
  .info-card {
    padding: 15px;
  }
  
  .info-icon {
    font-size: 24px;
  }
  
  .openclaw-iframe {
    height: 400px;
  }
}
</style>
