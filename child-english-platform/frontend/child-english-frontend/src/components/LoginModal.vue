<template>
  <div class="login-modal-overlay" @click="closeModal">
    <div class="login-modal" @click.stop>
      <button class="close-btn" @click="closeModal">×</button>

      <h2>用户登录</h2>

      <form @submit.prevent="handleLogin" method="post">
        <div class="form-group">
          <label>用户名:</label>
          <input
            v-model="credentials.username"
            type="text"
            placeholder="请输入用户名"
            required
          >
        </div>

        <div class="form-group">
          <label>密码:</label>
          <input
            v-model="credentials.password"
            type="password"
            placeholder="请输入密码"
            required
          >
        </div>

        <div class="form-group">
          <label>验证码:</label>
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
          alert('获取验证码失败，请刷新页面重试');
        }
      } catch (error) {
        console.error('获取验证码错误:', error);
        alert('获取验证码失败: ' + (error.response?.data?.message || error.message));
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
        alert('请输入验证码');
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
          // 保存用户信息和token（同时保存到sessionStorage和localStorage）
          const userData = JSON.stringify(response.data.user);
          sessionStorage.setItem('user', userData); // 当前标签页专用
          localStorage.setItem('user', userData);    // 全局备份
          sessionStorage.setItem('token', response.data.token);
          localStorage.setItem('token', response.data.token);

          this.$emit('login-success', response.data.user);
          this.closeModal();
        } else {
          alert('登录失败: ' + response.message);
          // 登录失败后刷新验证码
          this.refreshCaptcha();
        }
      } catch (error) {
        const errorMessage = error.response?.data?.message || error.message;
        alert('登录失败: ' + errorMessage);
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
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.login-modal {
  background: white;
  padding: 30px;
  border-radius: 15px;
  width: 400px;
  max-width: 90%;
  position: relative;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.close-btn {
  position: absolute;
  top: 15px;
  right: 15px;
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #333;
}

h2 {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #2c3e50;
  font-weight: bold;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  border-color: #3498db;
  outline: none;
}

.login-btn {
  width: 100%;
  padding: 12px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.login-btn:hover:not(:disabled) {
  background: #2980b9;
}

.login-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
}

.demo-accounts {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.demo-accounts h4 {
  color: #7f8c8d;
  margin-bottom: 10px;
  font-size: 14px;
}

.account-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.account-item {
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.3s;
}

.account-item:hover {
  background: #e9ecef;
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
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
}

.captcha-image-wrapper:hover {
  border-color: #3498db;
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
  margin-bottom: 15px;
}

.forgot-password-link a {
  color: #3498db;
  text-decoration: none;
  font-size: 14px;
}

.forgot-password-link a:hover {
  text-decoration: underline;
}
</style>
