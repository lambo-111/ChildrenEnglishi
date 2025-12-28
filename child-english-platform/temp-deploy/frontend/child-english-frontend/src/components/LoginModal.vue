<template>
  <div class="login-modal-overlay" @click="closeModal">
    <div class="login-modal" @click.stop>
      <button class="close-btn" @click="closeModal" aria-label="关闭">×</button>

      <div class="modal-header">
        <h2 class="modal-title">用户登录</h2>
        <p class="modal-subtitle">欢迎回来，请先完成登录</p>
      </div>

      <form @submit.prevent="handleLogin" method="post">
        <div class="form-group">
          <label>用户名</label>
          <input
            v-model="credentials.username"
            type="text"
            placeholder="请输入用户名"
            required
          >
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
            v-model="credentials.password"
            type="password"
            placeholder="请输入密码"
            required
          >
        </div>

        <div class="form-group">
          <label>验证码</label>
          <div class="captcha-container">
            <input
              v-model="credentials.captcha"
              type="text"
              placeholder="请输入验证码"
              required
              class="captcha-input"
              maxlength="4"
            >
            <div class="captcha-image-wrapper">
              <img
                v-if="captchaImage"
                :src="captchaImage"
                alt="验证码"
                class="captcha-image"
                @click="refreshCaptcha"
                title="点击刷新验证码"
              >
              <div v-else class="captcha-loading">加载中...</div>
            </div>
          </div>
        </div>

        <button type="submit" :disabled="loading" class="login-btn">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <div class="forgot-password-link">
        <a href="#" @click.prevent="showForgotPassword">忘记密码？</a>
      </div>

      <div class="demo-accounts">
        <h4>测试账户：</h4>
        <div class="account-list">
          <div v-for="account in demoAccounts" :key="account.username"
               class="account-item" @click="fillDemoAccount(account)">
            {{ account.role }}: {{ account.username }} / {{ account.password }}
          </div>
        </div>
      </div>
    </div>

    <!-- 找回密码弹窗 -->
    <ForgotPasswordModal
      v-if="showForgotPasswordModal"
      @close="closeForgotPasswordModal"
    />
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { encryptPassword } from '@/utils/encryption';
import ForgotPasswordModal from './ForgotPasswordModal.vue';
import { showAlert } from '@/services/dialogService';

export default {
  name: 'LoginModal',
  components: {
    ForgotPasswordModal
  },
  emits: ['close', 'login-success'],
  data() {
    return {
      credentials: {
        username: '',
        password: '',
        captcha: ''
      },
      loading: false,
      captchaImage: '',
      showForgotPasswordModal: false,
      demoAccounts: [
        { username: 'admin', password: '123456', role: '管理员' },
        { username: 'parent_zhang', password: '123456', role: '家长' },
        { username: 'child_xiaoming', password: '123456', role: '幼儿' },
        { username: 'teacher_li', password: '123456', role: '教师' }
      ]
    };
  },
  mounted() {
    // 组件挂载时获取验证码
    this.refreshCaptcha();
  },
  methods: {
    closeModal() {
      this.$emit('close');
    },

    showForgotPassword() {
      this.showForgotPasswordModal = true;
    },

    closeForgotPasswordModal() {
      this.showForgotPasswordModal = false;
    },

    fillDemoAccount(account) {
      this.credentials.username = account.username;
      this.credentials.password = account.password;
    },

    // 获取验证码
    async refreshCaptcha() {
      try {
        const response = await childEnglishApi.getCaptcha();
        if (response.code === 200 && response.data) {
          this.captchaImage = response.data.image;
          // 清空验证码输入框
          this.credentials.captcha = '';
        } else {
          console.error('获取验证码失败:', response.message);
          showAlert({ title: '提示', message: '获取验证码失败，请刷新页面重试', variant: 'error' });
        }
      } catch (error) {
        console.error('获取验证码错误:', error);
        showAlert({
          title: '提示',
          message: '获取验证码失败: ' + (error.response?.data?.message || error.message),
          variant: 'error'
        });
      }
    },

    async handleLogin(event) {
      // 确保阻止默认表单提交行为
      if (event) {
        event.preventDefault();
        event.stopPropagation();
      }

      // 验证码校验
      if (!this.credentials.captcha || this.credentials.captcha.trim() === '') {
        showAlert({ title: '提示', message: '请输入验证码', variant: 'warning' });
        return;
      }
      
      this.loading = true;
      try {
        // 加密密码
        const encryptedPassword = encryptPassword(this.credentials.password);
        
        // 构建加密后的登录凭据
        const encryptedCredentials = {
          username: this.credentials.username,
          password: encryptedPassword,
          captcha: this.credentials.captcha
        };
        
        const response = await childEnglishApi.login(encryptedCredentials);
        if (response.code === 200) {
          // 清除旧的用户数据和token（避免会话冲突）
          sessionStorage.removeItem('user');
          sessionStorage.removeItem('token');
          
          // 只保存到sessionStorage，确保每个标签页独立会话
          const userData = JSON.stringify(response.data.user);
          sessionStorage.setItem('user', userData);
          sessionStorage.setItem('token', response.data.token);

          this.$emit('login-success', response.data.user);
          this.closeModal();
        } else {
          showAlert({ title: '登录失败', message: '登录失败: ' + response.message, variant: 'error' });
          // 登录失败后刷新验证码
          this.refreshCaptcha();
        }
      } catch (error) {
        const errorMessage = error.response?.data?.message || error.message;
        showAlert({ title: '登录失败', message: '登录失败: ' + errorMessage, variant: 'error' });
        // 登录失败后刷新验证码
        this.refreshCaptcha();
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.login-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(15, 23, 42, 0.55);
  backdrop-filter: blur(10px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.login-modal {
  width: 420px;
  max-width: 90%;
  position: relative;
  padding: 28px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(255, 255, 255, 0.7);
  box-shadow:
    0 24px 60px rgba(0, 0, 0, 0.25),
    0 8px 18px rgba(0, 0, 0, 0.12);
  transform: translateY(6px);
  animation: modalIn 180ms ease-out forwards;
}

@keyframes modalIn {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.99);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.close-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: rgba(2, 6, 23, 0.04);
  border: 1px solid rgba(2, 6, 23, 0.06);
  font-size: 22px;
  cursor: pointer;
  color: rgba(2, 6, 23, 0.7);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: rgba(2, 6, 23, 0.07);
  border-color: rgba(2, 6, 23, 0.09);
  color: rgba(2, 6, 23, 0.85);
}

.modal-header {
  text-align: left;
  margin-bottom: 18px;
  padding-right: 44px;
}

.modal-title {
  color: #0f172a;
  font-size: 20px;
  line-height: 1.2;
  margin: 0;
}

.modal-subtitle {
  margin-top: 6px;
  color: rgba(15, 23, 42, 0.68);
  font-size: 13px;
}

.form-group {
  margin-bottom: 14px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: rgba(15, 23, 42, 0.8);
  font-weight: 600;
  font-size: 13px;
}

.form-group input {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid rgba(2, 6, 23, 0.12);
  border-radius: 12px;
  font-size: 14px;
  transition: border-color 0.18s, box-shadow 0.18s, background 0.18s;
  background: rgba(255, 255, 255, 0.9);
}

.form-group input:focus {
  border-color: rgba(79, 70, 229, 0.6);
  box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.18);
  outline: none;
}

.login-btn {
  width: 100%;
  padding: 11px 12px;
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.18s, filter 0.18s, box-shadow 0.18s;
  box-shadow: 0 10px 22px rgba(79, 70, 229, 0.22);
}

.login-btn:hover:not(:disabled) {
  filter: brightness(1.02);
  transform: translateY(-1px);
}

.login-btn:disabled {
  background: rgba(148, 163, 184, 0.8);
  box-shadow: none;
  cursor: not-allowed;
}

.demo-accounts {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(2, 6, 23, 0.08);
}

.demo-accounts h4 {
  color: rgba(15, 23, 42, 0.62);
  margin-bottom: 10px;
  font-size: 12px;
  font-weight: 600;
}

.account-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.account-item {
  padding: 8px 10px;
  background: rgba(2, 6, 23, 0.04);
  border: 1px solid rgba(2, 6, 23, 0.06);
  border-radius: 10px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.18s, border-color 0.18s;
  color: rgba(15, 23, 42, 0.82);
}

.account-item:hover {
  background: rgba(2, 6, 23, 0.06);
  border-color: rgba(2, 6, 23, 0.09);
}

.captcha-container {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-input {
  flex: 1;
  width: auto;
}

.captcha-image-wrapper {
  width: 120px;
  height: 40px;
  border: 1px solid rgba(2, 6, 23, 0.12);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.18s, box-shadow 0.18s;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(2, 6, 23, 0.04);
}

.captcha-image-wrapper:hover {
  border-color: rgba(79, 70, 229, 0.55);
  box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.14);
}

.captcha-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  user-select: none;
}

.captcha-loading {
  color: #999;
  font-size: 12px;
}

.forgot-password-link {
  text-align: right;
  margin-top: 10px;
  margin-bottom: 6px;
}

.forgot-password-link a {
  color: rgba(79, 70, 229, 0.95);
  text-decoration: none;
  font-size: 13px;
  font-weight: 500;
}

.forgot-password-link a:hover {
  text-decoration: underline;
}
</style>
