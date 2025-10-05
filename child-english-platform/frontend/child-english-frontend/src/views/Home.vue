<template>
  <div class="home">
    <!-- 头部导航 -->
    <header class="header">
      <div class="header-content">
        <h1>🎓 少儿英语辅助学习平台</h1>
        <div class="user-section">
          <div v-if="user" class="user-info">
            <span class="welcome">欢迎，{{ user.username }} ({{ getRoleName(user.role) }})</span>
            <button @click="logout" class="logout-btn">退出</button>
          </div>
          <button v-else @click="showLogin = true" class="login-btn">登录</button>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <div class="hero-section">
        <p>让英语学习变得有趣而高效</p>
      </div>

      <!-- 根据用户角色显示不同内容 -->
      <div class="role-content">
        <!-- 未登录状态 -->
        <div v-if="!user" class="guest-content">
          <div class="features-grid">
            <div class="feature-card" @click="showLogin = true">
              <div class="feature-icon">👂</div>
              <h3>磨耳朵听力</h3>
              <p>通过听力训练提升英语语感</p>
            </div>

            <div class="feature-card" @click="showLogin = true">
              <div class="feature-icon">🎮</div>
              <h3>游戏关卡</h3>
              <p>在游戏中学习英语单词和语法</p>
            </div>

            <div class="feature-card" @click="showLogin = true">
              <div class="feature-icon">👨‍👩‍👧‍👦</div>
              <h3>家长监控</h3>
              <p>实时查看孩子学习进度</p>
            </div>
          </div>
        </div>

        <!-- 学生界面 -->
        <div v-else-if="user.role === 'student'" class="student-content">
          <h2>学生学习中心</h2>
          <div class="student-features">
            <div class="feature-card" @click="startLearning('listening')">
              <div class="feature-icon">👂</div>
              <h3>听力训练</h3>
              <p>提升英语听力理解能力</p>
              <div class="progress">今日进度: 60%</div>
            </div>

            <div class="feature-card" @click="startLearning('game')">
              <div class="feature-icon">🎮</div>
              <h3>单词游戏</h3>
              <p>通过游戏记忆英语单词</p>
              <div class="progress">已通关: 3/10关</div>
            </div>

            <div class="feature-card" @click="viewProgress">
              <div class="feature-icon">📊</div>
              <h3>学习报告</h3>
              <p>查看个人学习进度和成绩</p>
            </div>
          </div>
        </div>

        <!-- 家长界面 -->
        <div v-else-if="user.role === 'parent'" class="parent-content">
          <h2>家长监控中心</h2>
          <div class="parent-features">
            <div class="feature-card" @click="viewChildProgress">
              <div class="feature-icon">📈</div>
              <h3>学习进度</h3>
              <p>查看孩子的学习情况和进步</p>
            </div>

            <div class="feature-card" @click="setStudyPlan">
              <div class="feature-icon">📅</div>
              <h3>学习计划</h3>
              <p>为孩子制定学习计划</p>
            </div>

            <div class="feature-card" @click="contactTeacher">
              <div class="feature-icon">💬</div>
              <h3>联系老师</h3>
              <p>与老师沟通孩子学习情况</p>
            </div>
          </div>
        </div>

        <!-- 老师界面 -->
        <div v-else-if="user.role === 'teacher'" class="teacher-content">
          <h2>教师管理中心</h2>
          <div class="teacher-features">
            <div class="feature-card" @click="manageStudents">
              <div class="feature-icon">👨‍🎓</div>
              <h3>学生管理</h3>
              <p>管理班级学生信息</p>
            </div>

            <div class="feature-card" @click="createContent">
              <div class="feature-icon">📝</div>
              <h3>教学内容</h3>
              <p>创建和编辑学习材料</p>
            </div>

            <div class="feature-card" @click="viewReports">
              <div class="feature-icon">📊</div>
              <h3>学习报告</h3>
              <p>查看班级学习情况统计</p>
            </div>
          </div>
        </div>

        <!-- 管理员界面 -->
        <div v-else-if="user.role === 'admin'" class="admin-content">
          <h2>系统管理</h2>
          <div class="admin-features">
            <div class="feature-card" @click="userManagement">
              <div class="feature-icon">👥</div>
              <h3>用户管理</h3>
              <p>管理系统所有用户账户</p>
            </div>

            <div class="feature-card" @click="systemSettings">
              <div class="feature-icon">⚙️</div>
              <h3>系统设置</h3>
              <p>配置平台参数和功能</p>
            </div>

            <div class="feature-card" @click="dataAnalysis">
              <div class="feature-icon">📈</div>
              <h3>数据统计</h3>
              <p>查看平台使用情况分析</p>
            </div>
          </div>
        </div>
      </div>

      <div class="app-info" v-if="appInfo">
        <h3>系统信息</h3>
        <p>版本: {{ appInfo.data.version }}</p>
        <p>状态: {{ appInfo.data.status }}</p>
        <p>时间: {{ formatTime(appInfo.data.timestamp) }}</p>
      </div>
    </main>

    <!-- 登录弹窗 -->
    <LoginModal
      v-if="showLogin"
      @close="showLogin = false"
      @login-success="handleLoginSuccess"
    />
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { userService } from '@/services/userService';
import LoginModal from '@/components/LoginModal.vue';

export default {
  name: 'HomePage',
  components: {
    LoginModal
  },
  data() {
    return {
      appInfo: null,
      user: null,
      showLogin: false
    };
  },
  mounted() {
    this.loadAppInfo();
    this.checkLoginStatus();
  },
  methods: {
    async loadAppInfo() {
      try {
        this.appInfo = await childEnglishApi.getAppInfo();
      } catch (error) {
        console.error('获取应用信息失败:', error);
      }
    },

    checkLoginStatus() {
      this.user = userService.getCurrentUser();
    },

    handleLoginSuccess(user) {
      this.user = user;
    },

    logout() {
      userService.clearUser();
      this.user = null;
    },

    getRoleName(role) {
      return userService.getRoleName(role);
    },

    formatTime(timestamp) {
      return new Date(timestamp).toLocaleString('zh-CN');
    },

    // 学生功能
    startLearning(type) {
      alert(`开始${type === 'listening' ? '听力' : '游戏'}学习`);
    },

    viewProgress() {
      alert('查看学习进度');
    },

    // 家长功能
    viewChildProgress() {
      alert('查看孩子学习进度');
    },

    setStudyPlan() {
      alert('设置学习计划');
    },

    contactTeacher() {
      alert('联系老师');
    },

    // 老师功能
    manageStudents() {
      alert('管理学生');
    },

    createContent() {
      alert('创建教学内容');
    },

    viewReports() {
      alert('查看学习报告');
    },

    // 管理员功能
    userManagement() {
      alert('用户管理');
    },

    systemSettings() {
      alert('系统设置');
    },

    dataAnalysis() {
      alert('数据统计');
    }
  }
};
</script>

<style scoped>
/* 头部样式 */
.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 15px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header h1 {
  color: #2c3e50;
  font-size: 1.8em;
  margin: 0;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.welcome {
  color: #2c3e50;
  font-weight: bold;
}

.login-btn, .logout-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.login-btn {
  background: #3498db;
  color: white;
}

.login-btn:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

.logout-btn {
  background: #e74c3c;
  color: white;
}

.logout-btn:hover {
  background: #c0392b;
  transform: translateY(-2px);
}

/* 主要内容 */
.main-content {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: calc(100vh - 80px);
}

.hero-section {
  text-align: center;
  margin-bottom: 50px;
  padding: 40px 0;
}

.hero-section h1 {
  color: white;
  font-size: 2.5em;
  margin-bottom: 10px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.hero-section p {
  color: #e0e0e0;
  font-size: 1.2em;
}

/* 功能网格 */
.features-grid, .student-features, .parent-features, .teacher-features, .admin-features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.feature-card {
  background: white;
  border-radius: 15px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
  border-color: #667eea;
}

.feature-icon {
  font-size: 3em;
  margin-bottom: 15px;
}

.feature-card h3 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 1.3em;
}

.feature-card p {
  color: #7f8c8d;
  line-height: 1.5;
  margin-bottom: 10px;
}

.progress {
  margin-top: 10px;
  padding: 5px;
  background: #ecf0f1;
  border-radius: 5px;
  font-size: 12px;
  color: #2c3e50;
  font-weight: bold;
}

/* 角色特定内容 */
.role-content h2 {
  text-align: center;
  color: white;
  margin-bottom: 30px;
  font-size: 2em;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.app-info {
  background: rgba(255, 255, 255, 0.9);
  padding: 20px;
  border-radius: 10px;
  text-align: center;
  backdrop-filter: blur(10px);
  margin-top: 40px;
}

.app-info h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.app-info p {
  color: #5d6d7e;
  margin: 5px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 10px;
  }

  .header h1 {
    font-size: 1.5em;
  }

  .features-grid, .student-features, .parent-features, .teacher-features, .admin-features {
    grid-template-columns: 1fr;
  }

  .feature-card {
    padding: 20px;
  }
}
</style>
