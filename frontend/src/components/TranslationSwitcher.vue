<template>
  <div class="translation-switcher">
    <!-- 地球图标 -->
    <button @click="toggleDropdown" class="globe-icon" :class="{ 'active': showDropdown }">
      <svg t="1769081599417" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="6037" width="24" height="24"><path d="M512 1024C229.6832 1024 0 794.3168 0 512S229.6832 0 512 0s512 229.6832 512 512-229.6832 512-512 512z m0-960C265.0112 64 64 265.0112 64 512S265.0112 960 512 960 960 758.9888 960 512 758.9888 64 512 64z" p-id="6038" fill="#3E8CFD"></path><path d="M200.0896 129.024c-6.656 50.2784 27.648 98.5088 81.1008 95.1296 29.0816-1.8432 52.8384-16.1792 79.6672-25.6 28.4672-10.0352 49.7664-1.7408 72.2944 16.9984 3.2768 2.7648 11.4688 7.68 13.1072 11.6736 1.3312 3.3792 0.7168 1.9456-2.6624 6.5536-8.3968 11.1616-17.6128 20.3776-22.528 33.792-8.6016 23.2448-5.4272 50.5856 8.6016 70.9632 33.4848 48.8448 94.3104 36.0448 144.2816 34.5088 54.4768-1.7408 99.7376 44.8512 70.7584 98.2016-24.1664 44.3392-70.656 77.5168-121.1392 83.7632-31.0272 3.8912-48.9472-7.68-69.5296-29.0816-19.5584-20.3776-40.7552-33.9968-69.12-37.7856-42.496-5.632-116.8384-2.1504-133.632 46.3872-10.0352 29.0816-3.072 66.3552-2.1504 96.5632 0.4096 13.0048 6.656 37.1712-7.0656 44.1344-11.264 5.7344-27.5456 3.584-38.8096-1.024-26.7264-11.0592-39.2192-39.5264-69.9392-44.544-29.184-4.7104-55.296 8.6016-72.0896 31.9488-18.1248 25.088 23.552 49.0496 41.472 24.2688 17.92-24.8832 41.7792 4.9152 56.1152 16.5888 20.6848 16.7936 47.4112 25.8048 74.1376 23.4496 24.1664-2.1504 49.0496-13.2096 59.6992-36.352 12.0832-26.112 4.4032-63.7952 3.584-91.648-0.4096-13.4144-2.9696-28.7744-0.8192-41.984 2.2528-13.9264 15.6672-15.872 27.9552-17.92 24.1664-4.096 56.6272-8.4992 78.4384 5.2224 23.04 14.4384 35.84 39.5264 61.5424 51.0976 23.9616 10.752 50.3808 10.9568 75.8784 6.656 92.16-15.5648 213.0944-128 143.0528-224.9728a123.67872 123.67872 0 0 0-59.6992-44.7488c-28.3648-9.9328-58.5728-5.12-87.7568-2.9696-21.4016 1.536-54.3744 3.2768-66.6624-18.7392-14.336-25.6 14.6432-42.1888 23.7568-62.8736 13.0048-29.4912-7.7824-51.4048-29.4912-68.9152-23.552-18.944-50.7904-34.304-82.0224-32.1536-32.6656 2.2528-58.88 22.2208-90.112 29.184-32.8704 7.3728-45.9776-15.872-41.984-45.568 1.7408-13.0048-12.288-23.8592-23.9616-23.9616-14.6432-0.4096-22.6304 10.9568-24.2688 23.7568zM629.4528 975.6672c-10.8544-29.0816-32.4608-45.8752-54.0672-66.7648-24.8832-24.1664-28.16-54.4768-19.3536-87.1424 8.3968-31.4368 25.7024-60.2112 49.152-82.7392 19.7632-18.8416 50.176-36.2496 70.656-9.8304 16.2816 20.992 26.9312 46.592 53.8624 56.1152 31.3344 11.1616 64.8192-4.608 89.7024-23.3472 48.5376-36.5568 85.6064-119.7056 153.8048-120.4224 30.8224-0.3072 30.9248-48.3328 0-48.0256-61.5424 0.6144-103.0144 45.6704-140.6976 88.6784-18.0224 20.5824-37.6832 43.7248-63.488 54.4768-28.5696 11.8784-36.2496-9.728-50.3808-29.7984-14.336-20.3776-32.0512-36.352-57.6512-39.3216-27.7504-3.2768-54.4768 9.0112-75.9808 25.6-44.6464 34.7136-75.1616 90.5216-80.896 146.7392-3.072 30.9248 3.584 62.1568 22.9376 86.8352 16.384 20.992 46.592 36.1472 56.1152 61.6448 10.752 28.672 57.2416 16.2816 46.2848-12.6976z" p-id="6039" fill="#3E8CFD"></path></svg>
    </button>
    
    <!-- 下拉菜单 -->
    <div v-if="showDropdown" class="dropdown-menu">
      <ul class="language-list">
        <li @click="selectLanguage('zh')" :class="{ 'active': selectedLanguage === 'zh' }">中文</li>
        <li @click="selectLanguage('en')" :class="{ 'active': selectedLanguage === 'en' }">English</li>
        <li @click="selectLanguage('ja')" :class="{ 'active': selectedLanguage === 'ja' }">日本語</li>
        <li @click="selectLanguage('ko')" :class="{ 'active': selectedLanguage === 'ko' }">한국어</li>
        <li @click="selectLanguage('fr')" :class="{ 'active': selectedLanguage === 'fr' }">Français</li>
        <li @click="selectLanguage('es')" :class="{ 'active': selectedLanguage === 'es' }">Español</li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

const selectedLanguage = ref('zh');
const showDropdown = ref(false);

// 切换下拉菜单显示/隐藏
const toggleDropdown = () => {
  showDropdown.value = !showDropdown.value;
};

// 选择语言
const selectLanguage = (lang: string) => {
  selectedLanguage.value = lang;
  showDropdown.value = false; // 关闭下拉菜单
  // 触发语言更改事件，但不执行实际翻译
};

// 点击外部区域关闭下拉菜单
const handleClickOutside = (event: Event) => {
  const target = event.target as HTMLElement;
  const dropdownElement = document.querySelector('.translation-switcher');
  if (showDropdown.value && dropdownElement && !dropdownElement.contains(target)) {
    showDropdown.value = false;
  }
};

// 添加点击外部区域关闭下拉菜单的监听器
document.addEventListener('click', (event) => {
  if (showDropdown.value) {
    handleClickOutside(event);
  }
});

// 显式导出组件属性，以满足TypeScript类型检查
defineExpose({
  selectedLanguage,
  showDropdown,
  toggleDropdown,
  selectLanguage
});
</script>

<style scoped>
.translation-switcher {
  position: relative;
  display: inline-block;
}

.globe-icon {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 50%;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.globe-icon:hover {
  background-color: #f0f0f0;
}

.globe-icon.active {
  background-color: #e0e0e0;
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  min-width: 150px;
}

.language-list {
  list-style: none;
  margin: 0;
  padding: 8px 0;
}

.language-list li {
  padding: 10px 16px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.language-list li:hover {
  background-color: #f5f5f5;
}

.language-list li.active {
  background-color: #e6f0ff;
  color: #0d6efd;
  font-weight: 500;
}
</style>