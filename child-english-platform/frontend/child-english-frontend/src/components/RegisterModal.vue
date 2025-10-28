<template>
  <div class="register-modal-overlay" @click="closeModal">
    <div class="register-modal" @click.stop>
      <button class="close-btn" @click="closeModal">×</button>

      <h2>用户注册</h2>

      <!-- 注册步骤指示器 -->
      <div class="step-indicator">
        <div :class="['step', { active: currentStep === 1 }]">1. 选择角色</div>
        <div :class="['step', { active: currentStep === 2 }]">2. 填写信息</div>
        <div v-if="formData.role === 'parent'" :class="['step', { active: currentStep === 3 }]">3. 儿童信息</div>
      </div>

      <form @submit.prevent="handleRegister">
        <!-- 步骤1: 选择角色 -->
        <div v-if="currentStep === 1" class="step-content">
          <h3>请选择您的角色</h3>
          <div class="role-options">
            <label class="role-option" @click="selectRole('teacher')">
              <input type="radio" v-model="formData.role" value="teacher" hidden>
              <div class="role-card" :class="{ selected: formData.role === 'teacher' }">
                <div class="role-icon">👩‍🏫</div>
                <div class="role-info">
                  <h4>教师</h4>
                  <p>管理班级教学，关注学生成长</p>
                </div>
              </div>
            </label>

            <label class="role-option" @click="selectRole('parent')">
              <input type="radio" v-model="formData.role" value="parent" hidden>
              <div class="role-card" :class="{ selected: formData.role === 'parent' }">
                <div class="role-icon">👨‍👩‍👧‍👦</div>
                <div class="role-info">
                  <h4>家长</h4>
                  <p>管理孩子学习，查看学习进度</p>
                </div>
              </div>
            </label>

            <label v-if="showAdminOption" class="role-option" @click="selectRole('admin')">
              <input type="radio" v-model="formData.role" value="admin" hidden>
              <div class="role-card" :class="{ selected: formData.role === 'admin' }">
                <div class="role-icon">🔐</div>
                <div class="role-info">
                  <h4>管理员</h4>
                  <p>系统管理，权限配置</p>
                </div>
              </div>
            </label>
          </div>

          <button type="button" class="btn-next" @click="nextStep" :disabled="!formData.role">
            下一步
          </button>
        </div>

        <!-- 步骤2: 基本信息 -->
        <div v-if="currentStep === 2" class="step-content">
          <h3>填写基本信息</h3>

          <div class="form-group">
            <label>用户名 *</label>
            <input v-model="formData.username" type="text" placeholder="请输入用户名" required
                   @blur="checkUsername">
            <div v-if="usernameStatus" class="status-message" :class="usernameStatus">
              {{ usernameMessage }}
            </div>
          </div>

          <div class="form-group">
            <label>密码 *</label>
            <input v-model="formData.password" type="password" placeholder="请输入密码" required>
          </div>

          <div class="form-group">
            <label>确认密码 *</label>
            <input v-model="formData.confirmPassword" type="password" placeholder="请再次输入密码" required>
            <div v-if="formData.password && formData.confirmPassword && formData.password !== formData.confirmPassword"
                 class="status-message error">
              两次密码输入不一致
            </div>
          </div>

          <div class="form-group">
            <label>昵称</label>
            <input v-model="formData.nickname" type="text" placeholder="请输入昵称">
          </div>

          <div class="form-group">
            <label>邮箱</label>
            <input v-model="formData.email" type="email" placeholder="请输入邮箱">
          </div>

          <div class="form-group">
            <label>手机号</label>
            <input v-model="formData.phone" type="tel" placeholder="请输入手机号">
          </div>

          <div class="form-actions">
            <button type="button" class="btn-prev" @click="prevStep">上一步</button>
            <button type="submit" class="btn-next" :disabled="loading || !isStep2Valid">
              {{ formData.role === 'parent' ? '下一步' : '注册' }}
            </button>
          </div>
        </div>

        <!-- 步骤3: 儿童信息 (仅家长) -->
        <div v-if="currentStep === 3 && formData.role === 'parent'" class="step-content">
          <h3>填写儿童信息</h3>
          <p class="step-description">请为您的孩子创建学习账户</p>

          <div class="form-group">
            <label>儿童用户名 *</label>
            <input v-model="childFormData.username" type="text" placeholder="请输入儿童用户名" required
                   @blur="checkChildUsername">
            <div v-if="childUsernameStatus" class="status-message" :class="childUsernameStatus">
              {{ childUsernameMessage }}
            </div>
          </div>

          <div class="form-group">
            <label>儿童密码 *</label>
            <input v-model="childFormData.password" type="password" placeholder="请输入儿童密码" required>
          </div>

          <div class="form-group">
            <label>确认密码 *</label>
            <input v-model="childFormData.confirmPassword" type="password" placeholder="请再次输入密码" required>
          </div>

          <div class="form-group">
            <label>儿童年龄 *</label>
            <select v-model="childFormData.age" required>
              <option value="">请选择年龄</option>
              <option v-for="age in 12" :key="age" :value="age + 2">{{ age + 2 }}岁</option>
            </select>
          </div>

          <div class="form-group">
            <label>英语基础 *</label>
            <select v-model="childFormData.englishLevel" required>
              <option value="">请选择英语水平</option>
              <option value="beginner">零基础</option>
              <option value="intermediate">有基础</option>
              <option value="advanced">熟练</option>
            </select>
          </div>

          <div class="form-group">
            <label>兴趣爱好</label>
            <input v-model="childFormData.interests" type="text" placeholder="如：动物、音乐、运动等">
          </div>

          <div v-if="assignedClass" class="class-assignment">
            <div class="assignment-card">
              <div class="assignment-icon">🎒</div>
              <div class="assignment-info">
                <h4>班级分配</h4>
                <p>根据儿童年龄，已分配到: <strong>{{ assignedClass }}</strong></p>
              </div>
            </div>
          </div>

          <div class="form-actions">
            <button type="button" class="btn-prev" @click="prevStep">上一步</button>
            <button type="submit" class="btn-register" :disabled="loading || !isStep3Valid">
              {{ loading ? '注册中...' : '完成注册' }}
            </button>
          </div>
        </div>
      </form>

      <!-- 注册成功提示 -->
      <div v-if="showSuccess" class="success-message">
        <div class="success-content">
          <div class="success-icon">✅</div>
          <div class="success-text">
            <h3>注册成功！</h3>
            <p>{{ successMessage }}</p>
            <button class="btn-login" @click="goToLogin">立即登录</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RegisterModal',
  emits: ['close', 'register-success', 'show-login'],
  data() {
    return {
      currentStep: 1,
      loading: false,
      showSuccess: false,
      successMessage: '',
      assignedClass: '',
      usernameStatus: '',
      usernameMessage: '',
      childUsernameStatus: '',
      childUsernameMessage: '',
      parentUser: null,
      formData: {
        role: '',
        username: '',
        password: '',
        confirmPassword: '',
        nickname: '',
        email: '',
        phone: ''
      },
      childFormData: {
        username: '',
        password: '',
        confirmPassword: '',
        age: '',
        englishLevel: '',
        interests: ''
      }
    }
  },
  computed: {
    showAdminOption() {
      return process.env.NODE_ENV === 'development'
    },
    isStep2Valid() {
      return (
        this.formData.username &&
        this.formData.password &&
        this.formData.confirmPassword &&
        this.formData.password === this.formData.confirmPassword
      )
    },
    isStep3Valid() {
      return (
        this.childFormData.username &&
        this.childFormData.password &&
        this.childFormData.confirmPassword &&
        this.childFormData.password === this.childFormData.confirmPassword &&
        this.childFormData.age &&
        this.childFormData.englishLevel
      )
    }
  },
  methods: {
    closeModal() {
      this.$emit('close')
    },
    selectRole(role) {
      this.formData.role = role
    },
    nextStep() {
      if (this.currentStep === 1 && this.formData.role) {
        this.currentStep = 2
      } else if (this.currentStep === 2 && this.formData.role === 'parent') {
        this.currentStep = 3
      }
    },
    prevStep() {
      if (this.currentStep > 1) this.currentStep--
    },
    /* 检查用户名 - 简化版本，直接返回成功 */
    async checkUsername() {
      if (!this.formData.username?.trim()) {
        this.usernameStatus = '';
        this.usernameMessage = '';
        return;
      }

      console.log('【调试】检查用户名：', this.formData.username);

      // 直接返回成功，不进行实际API调用
      this.usernameStatus = 'success';
      this.usernameMessage = '用户名可用';
    },
    /* 检查儿童用户名 - 简化版本，直接返回成功 */
    async checkChildUsername() {
      if (!this.childFormData.username.trim()) {
        this.childUsernameStatus = '';
        this.childUsernameMessage = '';
        return;
      }

      // 直接返回成功，不进行实际API调用
      this.childUsernameStatus = 'success';
      this.childUsernameMessage = '用户名可用';
    },
    /* 提交注册 - 模拟成功版本 */
    async handleRegister() {
      this.loading = true

      // 模拟API调用延迟
      await new Promise(resolve => setTimeout(resolve, 1000));

      try {
        if (this.formData.role === 'parent' && this.currentStep === 2) {
          // 家长第一步注册成功
          this.parentUser = {
            id: 'mock_parent_' + Date.now(),
            username: this.formData.username,
            role: 'parent'
          }

          // 根据儿童年龄分配班级
          if (this.childFormData.age) {
            if (this.childFormData.age >= 3 && this.childFormData.age <= 5) {
              this.assignedClass = '幼儿英语启蒙班';
            } else if (this.childFormData.age >= 6 && this.childFormData.age <= 8) {
              this.assignedClass = '少儿英语基础班';
            } else {
              this.assignedClass = '少儿英语进阶班';
            }
          } else {
            this.assignedClass = '少儿英语基础班';
          }

          this.currentStep = 3
          this.successMessage = '家长注册成功！请继续填写儿童信息'
        } else if (this.formData.role === 'parent' && this.currentStep === 3) {
          // 家长和儿童注册完成
          this.showSuccess = true
          this.successMessage = `家长和儿童注册成功！儿童已分配到 ${this.assignedClass}`

          // 模拟用户数据和token
          const mockUser = {
            id: 'mock_user_' + Date.now(),
            username: this.formData.username,
            role: 'parent',
            childInfo: {
              username: this.childFormData.username,
              age: this.childFormData.age,
              englishLevel: this.childFormData.englishLevel,
              interests: this.childFormData.interests,
              assignedClass: this.assignedClass
            }
          }

          const mockToken = 'mock_token_' + Date.now()
          localStorage.setItem('user', JSON.stringify(mockUser))
          localStorage.setItem('token', mockToken)
          this.$emit('register-success', mockUser)

          setTimeout(() => this.closeModal(), 3000)
        } else {
          // 其他角色注册完成
          this.showSuccess = true
          this.successMessage = '注册成功！'

          // 模拟用户数据和token
          const mockUser = {
            id: 'mock_user_' + Date.now(),
            username: this.formData.username,
            role: this.formData.role,
            nickname: this.formData.nickname,
            email: this.formData.email,
            phone: this.formData.phone
          }

          const mockToken = 'mock_token_' + Date.now()
          localStorage.setItem('user', JSON.stringify(mockUser))
          localStorage.setItem('token', mockToken)
          this.$emit('register-success', mockUser)

          setTimeout(() => this.closeModal(), 3000)
        }
      } catch (error) {
        console.error('注册失败:', error)
        alert('注册过程中出现错误，请重试')
      } finally {
        this.loading = false
      }
    },
    goToLogin() {
      this.closeModal()
      this.$emit('show-login')
    }
  }
}
</script>

<style scoped>
.register-modal-overlay {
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

.register-modal {
  background: white;
  padding: 30px;
  border-radius: 15px;
  width: 500px;
  max-width: 90%;
  max-height: 90vh;
  overflow-y: auto;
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

.step-indicator {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
  gap: 10px;
}

.step {
  padding: 8px 16px;
  background: #f8f9fa;
  border-radius: 20px;
  font-size: 14px;
  color: #6c757d;
  transition: all 0.3s ease;
}

.step.active {
  background: #3498db;
  color: white;
}

.step-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.role-options {
  display: grid;
  gap: 15px;
  margin-bottom: 20px;
}

.role-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.role-card:hover {
  border-color: #3498db;
  transform: translateY(-2px);
}

.role-card.selected {
  border-color: #3498db;
  background: #f0f8ff;
}

.role-icon {
  font-size: 2em;
  margin-right: 15px;
}

.role-info h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.role-info p {
  margin: 0;
  color: #6c757d;
  font-size: 14px;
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

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group select:focus {
  border-color: #3498db;
  outline: none;
}

.status-message {
  margin-top: 5px;
  font-size: 14px;
}

.status-message.success {
  color: #27ae60;
}

.status-message.error {
  color: #e74c3c;
}

.status-message.warning {
  color: #f39c12;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.btn-prev, .btn-next, .btn-register {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-prev {
  background: #95a5a6;
  color: white;
}

.btn-prev:hover:not(:disabled) {
  background: #7f8c8d;
}

.btn-next, .btn-register {
  background: #3498db;
  color: white;
}

.btn-next:hover:not(:disabled),
.btn-register:hover:not(:disabled) {
  background: #2980b9;
  transform: translateY(-2px);
}

.btn-next:disabled,
.btn-register:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
}

.step-description {
  color: #7f8c8d;
  text-align: center;
  margin-bottom: 20px;
}

.class-assignment {
  margin: 20px 0;
}

.assignment-card {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #e8f5e8;
  border-radius: 8px;
  border-left: 4px solid #27ae60;
}

.assignment-icon {
  font-size: 24px;
  margin-right: 15px;
}

.assignment-info h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.assignment-info p {
  margin: 0;
  color: #27ae60;
}

.success-message {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 15px;
}

.success-content {
  text-align: center;
  padding: 20px;
}

.success-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.success-text h3 {
  color: #27ae60;
  margin-bottom: 10px;
}

.success-text p {
  color: #7f8c8d;
  margin-bottom: 20px;
}

.btn-login {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.btn-login:hover {
  background: #2980b9;
}
</style>
