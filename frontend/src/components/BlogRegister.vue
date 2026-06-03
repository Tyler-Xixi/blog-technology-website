<template>
  <PageHeader />
  
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2 class="login-title">Create Account</h2>
        <p class="login-subtitle">请填写您的账户信息</p>
      </div>
      
      <!-- 注册表单 -->
      <form class="login-form" @submit.prevent="handleRegister">
        <div class="input-group">
          <label for="reg-username" class="input-label">用户名</label>
          <input 
            id="reg-username" 
            type="text" 
            class="input-field" 
            v-model="regUsername" 
            placeholder="请输入用户名"
            required
          />
          <div v-if="usernameError" class="error-message">{{ usernameError }}</div>
        </div>
        
        <div class="input-group">
          <label for="reg-email" class="input-label">邮箱</label>
          <input 
            id="reg-email" 
            type="email" 
            class="input-field" 
            v-model="regEmail" 
            placeholder="请输入邮箱"
            required
          />
          <div v-if="emailError" class="error-message">{{ emailError }}</div>
        </div>
        
        <div class="input-group">
          <div style="display: flex; gap: 10px;">
            <div style="flex: 1;">
              <label for="verificationCode" class="input-label">验证码</label>
              <input
                type="text"
                id="verificationCode"
                v-model="verificationCode"
                class="input-field"
                placeholder="请输入验证码"
                maxlength="6"
              />
            </div>
            <div style="align-self: flex-end; margin-bottom: 2px;">
              <button 
                type="button" 
                @click="getVerificationCode" 
                :disabled="verificationCooldown > 0"
                class="get-code-btn"
              >
                {{ verificationCooldown > 0 ? `${verificationCooldown}s后重试` : '获取验证码' }}
              </button>
            </div>
          </div>
          <div v-if="verificationSuccess" class="success-message">{{ verificationSuccess }}</div>
          <div v-if="verificationError" class="error-message">{{ verificationError }}</div>
        </div>
        
        <div class="input-group">
          <label for="reg-password" class="input-label">密码</label>
          <input 
            id="reg-password" 
            type="password" 
            class="input-field" 
            v-model="regPassword" 
            placeholder="请输入密码"
            required
          />
          <div v-if="passwordError" class="error-message">{{ passwordError }}</div>
        </div>
        
        <div class="input-group">
          <label for="reg-confirm-password" class="input-label">确认密码</label>
          <input 
            id="reg-confirm-password" 
            type="password" 
            class="input-field" 
            v-model="regConfirmPassword" 
            placeholder="请再次输入密码"
            required
          />
          <div v-if="confirmPasswordError" class="error-message">{{ confirmPasswordError }}</div>
        </div>
        <button type="submit" class="login-button">注册</button>
      </form>
      
      <div class="register-link">
        <p>已有账号? <a href="/login" class="register-link-text">立即登录</a></p>
      </div>
    </div>
  </div>
    <!-- 注册成功 -->
   <div v-if="successMessageVisible" class="success-popup">
     <div class="popup-content">
       <div class="popup-icon"></div>
       <div class="popup-text">注册成功</div>
       <div class="popup-subtext">欢迎新成员</div>
     </div>
   </div>
  <PageFoot />
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import axios from 'axios';
import { publicApi } from '@/config/api';




const router = useRouter();

// 注册相关数据
const regUsername = ref('');
const regEmail = ref('');
const regPassword = ref('');
const regConfirmPassword = ref('');
const verificationCode = ref(''); // 验证码
const verificationCooldown = ref(0); // 验证码倒计时
const usernameError = ref('');
const emailError = ref('');
const verificationError = ref('');
const verificationSuccess = ref(''); // 验证码成功信息
const passwordError = ref('');
const confirmPasswordError = ref('');
const successMessageVisible = ref(false);
const userimage = ref(''); // 存储生成的头像


// 在检查用户名
watch(regUsername, (newVal) => {
  if (newVal) {
    const initial = newVal.charAt(0).toUpperCase();
    userimage.value = generateAvatarImage(initial);
  } else {
    userimage.value = '';
  }
});
// 实时验证用户名
watch(regUsername, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    const usernameRegex = /^.{4,10}$/;
    if (!usernameRegex.test(newVal.trim())) {
      usernameError.value = '用户名必须是4-10位的任意字符';
    } else {
      usernameError.value = '';
    }
  } else {
    usernameError.value = '';
  }
});

// 实时验证邮箱
watch(regEmail, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(newVal.trim())) {
      emailError.value = '请输入有效的邮箱地址';
    } else {
      emailError.value = '';
    }
  } else {
    emailError.value = '';
  }
});

// 实时验证密码
watch(regPassword, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    // 检查长度
    if (newVal.length < 8 || newVal.length > 20) {
      passwordError.value = '密码长度必须为8-20位';
      return;
    }
    
    // 密码表达式规则
    const hasLetter = /[A-Za-z]/.test(newVal);
    const hasDigit = /\d/.test(newVal);
    const hasSpecialChar = /[$!%*#?&]/.test(newVal);
    
    const validCombinations = 
      (hasLetter && hasDigit) ||          
      (hasLetter && hasSpecialChar) ||  
      (hasDigit && hasSpecialChar);       
    
    if (!validCombinations) {
      passwordError.value = '密码必须包含(字母+数字)或特殊字符组合的8-20位';
    } else {
      passwordError.value = '';
    }
  } else {
    passwordError.value = '';
  }
});

// 实时验证确认密码
watch(regConfirmPassword, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    if (newVal !== regPassword.value) {
      confirmPasswordError.value = '两次输入的密码不一致';
    } else {
      confirmPasswordError.value = '';
    }
  } else {
    confirmPasswordError.value = '';
  }
});

const handleRegister = async () => {
  // 清除之前的错误信息
  usernameError.value = '';
  emailError.value = '';
  
  // 验证密码是否匹配
  if (regPassword.value !== regConfirmPassword.value) {
    confirmPasswordError.value = '两次输入的密码不一致';
    return;
  }
  
  // 验证用户名是否为空
  if (!regUsername.value.trim()) {
    usernameError.value = '请输入用户名';
    return;
  }
  
  // 验证用户名格式（4-10位的任意字符）
  const usernameRegex = /^.{4,10}$/;
  if (!usernameRegex.test(regUsername.value.trim())) {
    usernameError.value = '用户名必须是4-10位的任意字符';
    return;
  }
  
  // 验证邮箱是否为空
  if (!regEmail.value.trim()) {
    emailError.value = '请输入邮箱';
    return;
  }
  
  // 验证密码是否为空
  if (!regPassword.value) {
    passwordError.value = '请输入密码';
    return;
  }
  
  // 验证密码格式
  if (regPassword.value.length < 8 || regPassword.value.length > 20) {
    passwordError.value = '密码长度必须为8-20位';
    return;
  }
  
  // 检查是否包含至少两种类型的字符
  const hasLetter = /[A-Za-z]/.test(regPassword.value);
  const hasDigit = /\d/.test(regPassword.value);
  const hasSpecialChar = /[$!%*#?&]/.test(regPassword.value);
  
  const validCombinations = 
    (hasLetter && hasDigit) ||           // 字母加数字
    (hasLetter && hasSpecialChar) ||     // 字母加特殊字符
    (hasDigit && hasSpecialChar);        // 数字加特殊字符
  
  if (!validCombinations) {
    passwordError.value = '密码必须包含(字母+数字)、特殊字符组合8-20位';
    return;
  }
  
  // 验证验证码是否为空
  if (!verificationCode.value.trim()) {
    verificationError.value = '请输入验证码';
    return;
  }

   if (!userimage.value) {
    const initial = regUsername.value.charAt(0).toUpperCase();
    userimage.value = generateAvatarImage(initial);
  }
  
  try {
    // 创建FormData对象
    const formData = new FormData();
    formData.append('username', regUsername.value);
    formData.append('email', regEmail.value);
    formData.append('password', regPassword.value);
    formData.append('verificationCode', verificationCode.value);
    
    // 将base64字符串转换为Blob对象
    if (userimage.value) {
      const blob = base64ToBlob(userimage.value);
      formData.append('userimage', blob, 'avatar.png');
    }
    
    // 发送请求
    const response = await publicApi.post('/api/users/register', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    
    // 显示成功消息
    successMessageVisible.value = true;
    // 1秒后跳转到登录页面
    setTimeout(() => {
      router.push('/login');
    }, 1000);
  } catch (error) {
    // 处理注册失败
    console.error('注册失败:', error);
    if (axios.isAxiosError(error)) {
      console.error('错误响应:', error.response?.data);
      console.error('错误状态:', error.response?.status);
      console.error('错误头信息:', error.response?.headers);
      // 检查是否是用户名已存在错误
      if (error.response?.status === 400 && (error.response?.data?.error?.includes('用户名已存在') || error.response?.data?.message?.includes('用户名已存在'))) {
        usernameError.value = '该用户名已被注册';
      } 
      // 检查是否是邮箱已存在错误
      else if (error.response?.status === 400 && (error.response?.data?.error?.includes('邮箱已存在') || error.response?.data?.message?.includes('邮箱已存在'))) {
        emailError.value = '该邮箱地址已被注册';
      } 
      // 检查是否是其他邮箱相关错误
      else if (error.response?.status === 400 && (error.response?.data?.message?.includes('邮箱') || error.response?.data?.error?.includes('邮箱'))) {
        emailError.value = '邮箱格式错误或已被注册';
      }
      // 检查是否是验证码错误
      else if (error.response?.status === 400 && (error.response?.data?.error?.includes('验证码') || error.response?.data?.message?.includes('验证码'))) {
        verificationError.value = '验证码错误或已过期';
      } else {
        alert(`注册失败: ${error.response?.data?.error || error.response?.data?.message || error.message || '未知错误'}`);
      }
    } else if (error instanceof Error) {
      console.error('非Axios错误:', error.message);
      alert(`注册失败: ${error.message}`);
    } else {
      alert('注册失败，请稍后再试');
    }
  }
};

// 将base64字符串转换为Blob对象
const base64ToBlob = (base64String: string): Blob => {
  // 移除base64前缀
  const base64 = base64String.replace(/^data:image\/(png|jpg|jpeg);base64,/, '');
  // 将base64字符串转换为二进制数据
  const binary = atob(base64);
  // 创建一个长度为binary.length的Uint8Array
  const array = new Uint8Array(binary.length);
  // 填充Uint8Array
  for (let i = 0; i < binary.length; i++) {
    array[i] = binary.charCodeAt(i);
  }
  // 创建Blob对象
  return new Blob([array], { type: 'image/png' });
};

// 获取验证码
const getVerificationCode = async () => {
  if (!regEmail.value) {
    verificationError.value = '请先输入邮箱地址';
    return;
  }

  // 清空之前的消息
  verificationError.value = '';
  verificationSuccess.value = '';

  try {
    // 发送请求获取验证码
    const response = await publicApi.post('/api/users/verification-code', {
      email: regEmail.value
    });
    
    verificationSuccess.value = `验证码已发送至 ${regEmail.value}`;
    
    // 设置定时器，20秒后自动清除成功消息
    setTimeout(() => {
      verificationSuccess.value = '';
    }, 20000);
    
    // 启动倒计时
    verificationCooldown.value = 60;
    const timer = setInterval(() => {
      verificationCooldown.value--;
      if (verificationCooldown.value <= 0) {
        clearInterval(timer);
      }
    }, 1000);
  } catch (error) {
    console.error('发送验证码失败:', error);
    
    if (axios.isAxiosError(error)) {
      console.error('错误响应:', error.response?.data);
      console.error('错误状态:', error.response?.status);
      verificationError.value = `发送验证码失败: ${error.response?.data?.error || error.response?.data?.message || error.message || '未知错误'}`;
    } else if (error instanceof Error) {
      console.error('非Axios错误:', error.message);
      verificationError.value = `发送验证码失败: ${error.message}`;
    } else {
      verificationError.value = '发送验证码失败，请稍后再试';
    }
  }
};

// 生成头像图像
const generateAvatarImage = (initial: string, bgColor = '#0d6efd', textColor = 'white', size = 64) => {
  const canvas = document.createElement('canvas');
  const ctx = canvas.getContext('2d');
  if (!ctx) {
    throw new Error('无法获取canvas上下文');
  }
  
  canvas.width = size;
  canvas.height = size;

  // 绘制背景圆
  ctx.fillStyle = bgColor;
  ctx.beginPath();
  ctx.arc(size / 2, size / 2, size / 2, 0, Math.PI * 2);
  ctx.fill();

  // 设置文字样式
  ctx.fillStyle = textColor;
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.font = `bold ${size / 2}px Arial`;

  // 绘制首字母
  ctx.fillText(initial, size / 2, size / 2);

  // 返回base64格式的图像
  return canvas.toDataURL('image/png');
};
</script>

<style scoped>
@import '../assets/style/BlogLogin.css';
</style>
