<template>
  <div class="openclaw-container">
    <PageHeader />
    <main class="openclaw-main">
      <div class="openclaw-content">
        <div class="openclaw-card">
        
          <h1 class="openclaw-title">OpenClaw 控制中心</h1>
          <p class="openclaw-description">
            网关管理与设备控制平台
          </p>
          
          <a 
            :href="openclawUrl" 
            target="_blank" 
            rel="noopener noreferrer"
            class="openclaw-btn"
          >
            <i class="fas fa-external-link-alt"></i>
            打开 OpenClaw 控制台
          </a>
          
          <div class="config-hint">
            <details>
              <summary>📋 配置嵌入式访问指南</summary>
              <div class="hint-content">
                <p>如需 HTTPS 嵌入式访问，请在 Nginx 中添加反向代理配置：</p>
                <div class="code-block">
<pre>location /openclaw/ {
    proxy_pass http://127.0.0.1:18789/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_hide_header X-Frame-Options;
    proxy_hide_header Content-Security-Policy;
    add_header X-Frame-Options SAMEORIGIN always;
}</pre>
                </div>
                <p class="hint-note">配置完成后通过 /openclaw/ 路径访问即可嵌入式使用</p>
              </div>
            </details>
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

const openclawUrl = ref('');
const defaultOpenclawUrl = '/openclaw/';

const initOpenClawUrl = () => {
  openclawUrl.value = import.meta.env.VITE_OPENCLAW_URL || defaultOpenclawUrl;
};

onMounted(() => {
  initOpenClawUrl();
});
</script>

<style scoped>
.openclaw-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
}

.openclaw-main {
  flex: 1;
  padding: 40px 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.openclaw-content {
  max-width: 500px;
  width: 100%;
}

.openclaw-card {
  background: white;
  border-radius: 16px;
  padding: 50px 40px;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.openclaw-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.openclaw-title {
  font-size: 1.8rem;
  color: #333;
  margin-bottom: 12px;
  font-weight: 600;
}

.openclaw-description {
  font-size: 1rem;
  color: #666;
  line-height: 1.5;
  margin-bottom: 30px;
}

.openclaw-btn {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 16px 40px;
  background: linear-gradient(135deg, #667eea 0%, #0d6efd 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  box-shadow: 0 4px 15px rgba(13, 110, 253, 0.3);
  margin-bottom: 30px;
}

.openclaw-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(13, 110, 253, 0.4);
  color: white;
}

.config-hint {
  border-top: 1px solid #e9ecef;
  padding-top: 20px;
  text-align: left;
}

.config-hint details {
  cursor: pointer;
}

.config-hint summary {
  color: #0d6efd;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 0;
}

.hint-content {
  padding: 10px 0;
}

.hint-content p {
  color: #666;
  font-size: 13px;
  margin-bottom: 12px;
}

.code-block {
  background: #f8f9fa;
  border-radius: 6px;
  padding: 15px;
  margin-bottom: 12px;
  border: 1px solid #e9ecef;
}

.code-block pre {
  margin: 0;
  font-family: 'Courier New', Courier, monospace;
  font-size: 11px;
  color: #495057;
  white-space: pre;
  line-height: 1.6;
}

.hint-note {
  font-style: italic;
  color: #868e96 !important;
}

@media (max-width: 768px) {
  .openclaw-main {
    padding: 20px 15px;
  }
  
  .openclaw-card {
    padding: 40px 25px;
  }
  
  .openclaw-icon {
    font-size: 52px;
  }
  
  .openclaw-title {
    font-size: 1.5rem;
  }
  
  .openclaw-btn {
    width: 100%;
    justify-content: center;
    padding: 14px 24px;
  }
  
  .code-block pre {
    font-size: 10px;
  }
}
</style>
