<template>
  <PageHeader />
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2 class="login-title">Recover Password</h2>
        <p class="login-subtitle">通过邮箱重置您的密码</p>
      </div>
      
      <!-- 步骤1：输入邮箱 -->
      <form v-if="step === 1" class="login-form" @submit.prevent="sendVerificationCode">
        <div class="input-group">
          <label for="email" class="input-label">邮箱</label>
          <input 
            id="email" 
            type="email" 
            class="input-field" 
            v-model="email" 
            placeholder="请输入注册时使用的邮箱"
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
                required
              />
            </div>
            <div style="align-self: flex-end; margin-bottom: 2px;">
              <button 
                type="button" 
                @click="requestVerificationCode" 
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
        
        <button type="submit" class="login-button" :disabled="isSubmitting">
          {{ isSubmitting ? '验证中...' : '下一步' }}
        </button>
      </form>
      
      <!-- 步骤2：设置新密码 -->
      <form v-if="step === 2" class="login-form" @submit.prevent="resetPassword">
        <div class="input-group">
          <label for="newPassword" class="input-label">新密码</label>
          <input 
            id="newPassword" 
            type="password" 
            class="input-field" 
            v-model="newPassword" 
            placeholder="请输入新密码"
            required
          />
          <div v-if="newPasswordError" class="error-message">{{ newPasswordError }}</div>
        </div>
        
        <div class="input-group">
          <label for="confirmNewPassword" class="input-label">确认新密码</label>
          <input 
            id="confirmNewPassword" 
            type="password" 
            class="input-field" 
            v-model="confirmNewPassword" 
            placeholder="请再次输入新密码"
            required
          />
          <div v-if="confirmPasswordError" class="error-message">{{ confirmPasswordError }}</div>
        </div>
        
        <button type="submit" class="login-button" :disabled="isSubmitting">
          {{ isSubmitting ? '重置中...' : '重置密码' }}
        </button>
      </form>
      
      <!-- 密码重置成功提示弹窗 -->
   <div v-if="successMessageVisible" class="success-popup">
     <div class="popup-content">
       <div class="popup-icon"></div>
       <div class="popup-text">密码重置成功</div>
       <div class="popup-subtext">请使用新密码登录</div>
     </div>
   </div>
      
      <div class="register-link">
        <p>记得密码了？ <a href="/login" class="register-link-text">立即登录</a></p>
      </div>
    </div>
  </div>
  <PageFoot />
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import PageHeader from '@/components/PageHeader.vue';
import PageFoot from '@/components/PageFoot.vue';
import axios from 'axios';
import { publicApi } from '@/config/api';

const router = useRouter();

// 步骤控制
const step = ref(1); // 1: 输入邮箱和验证码, 2: 设置新密码, 3: 成功

// 第一步数据
const email = ref('');
const verificationCode = ref('');
const verificationCooldown = ref(0);
const emailError = ref('');
const verificationError = ref('');
const verificationSuccess = ref('');
const isSubmitting = ref(false);

// 第二步数据
const newPassword = ref('');
const confirmNewPassword = ref('');
const newPasswordError = ref('');
const confirmPasswordError = ref('');

// 成功提示消息相关
const successMessageVisible = ref(false);

// 实时验证邮箱
watch(email, (newVal) => {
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

// 实时验证新密码
watch(newPassword, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    // 检查长度
    if (newVal.length < 8 || newVal.length > 20) {
      newPasswordError.value = '密码长度必须为8-20位';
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
      newPasswordError.value = '密码必须包含(字母+数字)或特殊字符组合的8-20位';
    } else {
      newPasswordError.value = '';
    }
  } else {
    newPasswordError.value = '';
  }
});

// 实时验证确认密码
watch(confirmNewPassword, (newVal) => {
  if (newVal && newVal.trim() !== '') {
    if (newVal !== newPassword.value) {
      confirmPasswordError.value = '两次输入的密码不一致';
    } else {
      confirmPasswordError.value = '';
    }
  } else {
    confirmPasswordError.value = '';
  }
});

// 请求验证码
const requestVerificationCode = async () => {
  if (!email.value) {
    emailError.value = '请先输入邮箱地址';
    return;
  }

  // 验证邮箱格式
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email.value.trim())) {
    emailError.value = '请输入有效的邮箱地址';
    return;
  }

  // 清空之前的消息
  emailError.value = '';
  verificationError.value = '';
  verificationSuccess.value = '';

  try {
    // 发送请求获取验证码
    const response = await publicApi.post('/api/users/verification-code', {
      email: email.value
    });
    
    verificationSuccess.value = `验证码已发送至 ${email.value}`;
    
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

// 验证邮箱和验证码
const sendVerificationCode = async () => {
  // 清除之前的错误信息
  emailError.value = '';
  verificationError.value = '';

  // 验证邮箱
  if (!email.value.trim()) {
    emailError.value = '请输入邮箱地址';
    return;
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email.value.trim())) {
    emailError.value = '请输入有效的邮箱地址';
    return;
  }

  // 验证验证码
  if (!verificationCode.value.trim()) {
    verificationError.value = '请输入验证码';
    return;
  }

  isSubmitting.value = true;

  try {
    // 验证验证码
    const response = await publicApi.post('/api/users/verification-code/verify', {
      email: email.value,
      verificationCode: verificationCode.value
    });

    if (response.data.message.includes('验证码验证成功')) {
      // 验证成功，进入下一步
      step.value = 2;
      verificationSuccess.value = '验证码验证成功，请设置新密码';
      setTimeout(() => {
        verificationSuccess.value = '';
      }, 2000);
    } else {
      verificationError.value = response.data.message || '验证码验证失败，请重试';
    }
  } catch (error) {
    console.error('验证验证码失败:', error);
    
    if (axios.isAxiosError(error)) {
      verificationError.value = `验证失败: ${error.response?.data?.error || error.response?.data?.message || error.message || '未知错误'}`;
    } else if (error instanceof Error) {
      verificationError.value = `验证失败: ${error.message}`;
    } else {
      verificationError.value = '验证失败，请稍后再试';
    }
  } finally {
    isSubmitting.value = false;
  }
};

// 重置密码
const resetPassword = async () => {
  // 清除之前的错误信息
  newPasswordError.value = '';
  confirmPasswordError.value = '';

  // 验证新密码
  if (!newPassword.value) {
    newPasswordError.value = '请输入新密码';
    return;
  }

  // 检查密码长度
  if (newPassword.value.length < 8 || newPassword.value.length > 20) {
    newPasswordError.value = '密码长度必须为8-20位';
    return;
  }

  // 检查密码复杂度
  const hasLetter = /[A-Za-z]/.test(newPassword.value);
  const hasDigit = /\d/.test(newPassword.value);
  const hasSpecialChar = /[$!%*#?&]/.test(newPassword.value);

  const validCombinations = 
    (hasLetter && hasDigit) ||          
    (hasLetter && hasSpecialChar) ||  
    (hasDigit && hasSpecialChar);       

  if (!validCombinations) {
    newPasswordError.value = '密码必须包含(字母+数字)或特殊字符组合的8-20位';
    return;
  }

  // 验证确认密码
  if (!confirmNewPassword.value) {
    confirmPasswordError.value = '请再次输入新密码';
    return;
  }

  if (newPassword.value !== confirmNewPassword.value) {
    confirmPasswordError.value = '两次输入的密码不一致';
    return;
  }

  isSubmitting.value = true;

  try {
    // 提交密码重置请求
    const response = await publicApi.post('/api/users/password/reset', {
      email: email.value,
      newPassword: newPassword.value,
      verificationCode: verificationCode.value
    });

    if (response.data.message && response.data.message.includes('密码重置成功')) {
      // 重置成功，显示成功消息
      successMessageVisible.value = true;
      // 1秒后跳转到登录页面
      setTimeout(() => {
        router.push('/login');
      }, 1000);
    } else if (response.data.error) {
      // 根据后端返回的错误信息进行处理
      if (response.data.error.includes('验证码错误') || response.data.error.includes('已过期')) {
        verificationError.value = response.data.error;
      } else if (response.data.error.includes('密码重置失败')) {
        newPasswordError.value = response.data.error;
      } else {
        newPasswordError.value = response.data.error;
      }
    }
  } catch (error) {
    if (axios.isAxiosError(error)) {
      const errorMsg = error.response?.data?.error || error.response?.data?.message || error.message || '未知错误';
      
      // 根据后端返回的错误信息进行处理
      if (errorMsg.includes('验证码错误') || errorMsg.includes('已过期')) {
        verificationError.value = '验证码错误或已过期';
      } else if (errorMsg.includes('密码重置失败')) {
        newPasswordError.value = '密码重置失败';
      } else {
        newPasswordError.value = `重置失败: ${errorMsg}`;
      }
    } else if (error instanceof Error) {
      newPasswordError.value = `重置失败: ${error.message}`;
    } else {
      newPasswordError.value = '重置失败，请稍后再试';
    }
  } finally {
    isSubmitting.value = false;
  }
};

// 跳转到登录页
const goToLogin = () => {
  router.push('/login');
};
</script>

<style scoped>
@import '../assets/style/BlogLogin.css';

/* 特定于找回密码页面的样式 */
.login-header {
  text-align: center;
  margin-bottom: 2rem;
}

.login-subtitle {
  color: var(--text-secondary);
  margin: 0;
  font-size: 0.9rem;
}

.success-content {
  text-align: center;
  padding: 2rem 0;
}

.success-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #28a745, #2ecc71);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1rem;
  font-size: 24px;
  color: white;
}

.success-title {
  font-size: 1.25rem;
  color: var(--text-primary);
  margin: 0 0 0.5rem 0;
}

.success-desc {
  color: var(--text-secondary);
  margin: 0 0 1.5rem 0;
}
</style>
