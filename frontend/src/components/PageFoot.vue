<template>
  <footer class="page-foot">
    <div class="footer-bottom">
      <p>Copyright © 2026 - 2028 TylerXixi</p>
      <p>
        <a 
          href="https://beian.miit.gov.cn/" 
          target="_blank" 
          rel="noopener noreferrer"
          class="icp-link"
        >
          <span class="icp-icon">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
              <path d="M10 2a8 8 0 100 16 8 8 0 000-16zm0 14a6 6 0 110-12 6 6 0 010 12zm-.7-9.5a.7.7 0 011.4 0v5a.7.7 0 01-1.4 0v-5zm.7 7.2a.9.9 0 110-1.8.9.9 0 010 1.8z"/>
            </svg>
          </span>
          渝ICP备2026007939号
        </a>
      </p>
    </div>
  </footer>
</template>

<script setup lang="ts">
// 页脚组件逻辑
</script>

<style scoped>
.page-foot {
  background-color: #1a1a1a;
  color: #ffffff;
  padding: 20px 0;
  font-size: 12px;
}

.footer-bottom {
  text-align: center;
  color: #666;
}

.footer-bottom p {
  margin: 5px 0;
}

.icp-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #888;
  text-decoration: none;
  transition: color 0.3s ease;
}

.icp-link:hover {
  color: #0d6efd;
  text-decoration: underline;
}

.icp-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
}

.icp-icon svg {
  width: 100%;
  height: 100%;
}
</style>
