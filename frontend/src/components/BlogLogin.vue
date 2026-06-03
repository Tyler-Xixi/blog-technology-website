<template>
  <PageHeader />
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2 class="login-title">Login Account</h2>
        <p class="login-subtitle">欢迎回来，请输入您的账户信息</p>
      </div>
      
      <form class="login-form" @submit.prevent="handleLogin">
        <div class="input-group">
          <label for="username" class="input-label">用户名/邮箱</label>
          <input 
            id="username" 
            type="text" 
            class="input-field" 
            v-model="username" 
            placeholder="请输入用户名/邮箱"
            required
          />
          <div v-if="usernameError" class="error-message">{{ usernameError }}</div>
        </div>
        
        <div class="input-group">
          <label for="password" class="input-label">密码</label>
          <input 
            id="password" 
            type="password" 
            class="input-field" 
            v-model="password" 
            placeholder="请输入密码"
            required
          />
          <div v-if="passwordError" class="error-message">{{ passwordError }}</div>
        </div>
        
        <div class="input-group">
          <div style="display: flex; gap: 10px;">
            <div style="flex: 1;">
              <label for="captcha" class="input-label">验证码</label>
              <input
                type="text"
                id="captcha"
                v-model="captchaInput"
                class="input-field"
                placeholder="请输入验证码"
                maxlength="6"
                required
              />
            </div>
            <div style="align-self: flex-end; margin-bottom: 2px;">
              <img 
                :src="captchaUrl" 
                alt="验证码" 
                @click="refreshCaptcha"
                class="captcha-img"
              />
            </div>
          </div>
          <div v-if="captchaError" class="error-message">{{ captchaError }}</div>
        </div>
        
        <div class="form-options">
          <div class="remember-me">
            <input type="checkbox" id="remember" class="checkbox-input" v-model="rememberMe" />
            <label for="remember" class="checkbox-label">记住我</label>
          </div>
          <a href="/forgot-password" class="forgot-password">忘记密码?</a>
        </div>
        
        <button type="submit" class="login-button" :disabled="isLoggingIn">
          {{ isLoggingIn ? '登录中...' : '登录' }}
        </button>
      </form>
      
      <!-- 社交登录选项 -->
      <div class="divider">
        <span class="divider-text">或者</span>
      </div>
      
      <div class="social-login">
        <button class="social-btn qq-btn" @click="handleSocialLogin('qq')">
          <span class="social-icon">QQ</span>
          QQ登录
        </button>
        <button class="social-btn wechat-btn" @click="handleSocialLogin('wechat')">
          <span class="social-icon">微信</span>
          微信登录
        </button>
      </div>
      
      <div class="register-link">
        <p>还没有账号? <a href="/register" class="register-link-text">立即注册</a></p>
      </div>
    </div>
  </div>
  
  <!-- 登录成功提示弹窗 -->
   <div v-if="successMessageVisible" class="success-popup">
     <div class="popup-content">
       <div class="popup-icon"></div>
       <div class="popup-text">登录成功</div>
       <div class="popup-subtext">欢迎你回来</div>
     </div>
   </div>
  
  <PageFoot />
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import axios from 'axios';
import { publicApi } from '@/config/api'; 

const router = useRouter();

// 登录相关数据
const username = ref('');
const password = ref('');
const rememberMe = ref(false);
const isLoggingIn = ref(false);
const usernameError = ref('');
const passwordError = ref(''); // 添加密码错误信息变量

// 实时验证用户名或邮箱
watch(username, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    // 检查是否为邮箱格式
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    // 检查是否为用户名格式
    const usernameRegex = /^.{4,10}$/;
    
    if (!emailRegex.test(newVal.trim()) && !usernameRegex.test(newVal.trim())) {
      usernameError.value = '请输入有效的用户名或邮箱地址';
    } else {
      usernameError.value = '';
    }
  } else {
    usernameError.value = '';
  }
});

// 验证码相关数据
const captchaInput = ref(''); 
const captchaUrl = ref(''); 
const captchaId = ref(''); 
const captchaError = ref('');

// 清除验证码错误
const clearCaptchaError = () => {
  captchaError.value = '';
};

// 刷新验证码
const refreshCaptcha = async () => {
  try {
    const response = await publicApi.get('/api/captcha/generate');
    if (response.data.success) {
      captchaUrl.value = response.data.imageData; 
      captchaId.value = response.data.captchaId; 
      captchaInput.value = ''; 
    } else {
      console.error('获取验证码失败:', response.data.message);
      alert('获取验证码失败，请稍后再试');
    }
  } catch (error) {
    console.error('获取验证码失败:', error);
    alert('获取验证码失败，请稍后再试');
  }
};

// 初始化验证码
onMounted(async () => {
  await refreshCaptcha();
});

// 处理登录
const handleLogin = async () => {
  // 清除之前的错误信息
  usernameError.value = '';
  clearCaptchaError();
  
  if (!username.value.trim()) {
    usernameError.value = '请输入用户名';
    return;
  }
  
  // 验证用户名格式（邮箱或用户名格式）
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const usernameRegex = /^.{4,10}$/;
  
  if (!emailRegex.test(username.value.trim()) && !usernameRegex.test(username.value.trim())) {
    usernameError.value = '请输入有效的用户名或邮箱地址';
    return;
  }
  
  if (!password.value) {
    passwordError.value = '请输入密码';
    return;
  }
  
  if (!captchaInput.value.trim()) {
    captchaError.value = '请输入验证码';
    return;
  }
  
  if (!captchaId.value) {
    captchaError.value = '验证码信息缺失，请刷新验证码';
    return;
  }
  
  isLoggingIn.value = true;
  
  try {
    // 首先验证验证码
    const verifyResponse = await publicApi.post('/api/captcha/verify', {
      captchaId: captchaId.value,
      captcha: captchaInput.value
    });
    
    
    if (!verifyResponse.data.success) {
      captchaError.value = verifyResponse.data.message || '验证码错误，请重新输入';
      await refreshCaptcha(); // 刷新验证码
      return;
    }
    
    // // 验证码正确，继续登录逻辑
    // console.log('登录信息:', { 
    //   username: username.value, 
    //   password: password.value, 
    //   captchaId: captchaId.value,
    //   captcha: captchaInput.value
    // });

    //登录功能
    const loginResponse = await publicApi.post('/api/users/login', {
      username: username.value,
      password: password.value,
    });

    const responseData = loginResponse.data as {
      token?: string;
      userId?: number;
      username?: string;
      email?: string;
      userType?: string;
      gender?: string;
      birthday?: string;
      createTime?: string;
      loginCount?: number;
      ip?: string;
      ipLocation?: string;
      personalProfile?: string;
      avatarUrl?: string;
      backUrl?: string;
      error?: string;
      message?: string;
    } | undefined;

    if (responseData?.token) {

      localStorage.setItem('token', responseData.token);
      localStorage.setItem('userId', responseData.userId!.toString());

      let existingUserInfo: any = null;
      try {
        const storedInfo = localStorage.getItem('userInfo');
        if (storedInfo) {
          existingUserInfo = JSON.parse(storedInfo);
        }
      } catch (e) {
      }

      const userInfo: any = {
        username: responseData.username || username.value,
        userId: responseData.userId,
        email: responseData.email || existingUserInfo?.email || '',
        userType: responseData.userType || existingUserInfo?.userType || '0',
        gender: responseData.gender || existingUserInfo?.gender || '',
        birthday: responseData.birthday || existingUserInfo?.birthday || '',
        createTime: responseData.createTime || existingUserInfo?.createTime || '',
        loginCount: parseInt(responseData.loginCount as any) || 0,
        ip: responseData.ip || existingUserInfo?.ip || '',
        ipLocation: responseData.ipLocation || existingUserInfo?.ipLocation || '未知地区',
        bio: responseData.personalProfile || existingUserInfo?.bio || '',
        avatarUrl: responseData.avatarUrl || existingUserInfo?.avatar || '',
        backUrL: responseData.backUrl || existingUserInfo?.backURL || '',
      };
      localStorage.setItem('userInfo', JSON.stringify(userInfo));
      showSuccessMessage();
    } else {
      alert(responseData?.error || responseData?.message || '登录失败，请重试');
    }
  } catch (error: any) {
    console.error('登录过程出错:', error);
    usernameError.value = '请输入正确的用户名或密码';
    await refreshCaptcha();
  } finally {
    isLoggingIn.value = false;
  }
};

// 成功提示消息相关
const successMessageVisible = ref(false);

//登录成功提示
const showSuccessMessage = () => {
  successMessageVisible.value = true;
  setTimeout(() => {
    router.push('/');
  }, 1000);
};

const handleSocialLogin = (provider: string) => {
  switch(provider) {
    case 'qq':
      alert('QQ登录功能还在开发中');
      break;
    case 'wechat':
      alert('微信登录功能还在开发中');
      break;
    default:
      alert('该社交登录功能还在开发中');
  }
};
</script>

<style scoped>
@import '../assets/style/BlogLogin.css';

/* 成功提示弹窗样式 */

</style>
