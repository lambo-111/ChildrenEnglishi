<template>
  <div class="home">
    <!-- 头部导航 -->
    <header class="header">
      <div class="header-content">
        <h1>🎓 少儿英语辅助学习平台</h1>
        <div class="user-section">
          <div v-if="user" class="user-info">
            <span class="welcome">欢迎，{{ user.nickname || user.username }} ({{ getRoleName(user.role) }}) <span v-if="user.role === 'parent' && user.isVip" class="vip-badge">VIP</span><span v-if="user.role === 'child' && user.isVipChild" class="vip-child-badge">VIP</span></span>
            <!-- 添加组件测试按钮 -->
            <button v-if="user.role === 'admin'" @click="showComponentTest = true" class="test-btn">
              🔧 组件测试
            </button>
            <button @click="logout" class="logout-btn">退出</button>
          </div>
          <div v-else class="auth-buttons">
            <button @click="showLogin = true" class="login-btn">登录</button>
            <button @click="showRegister = true" class="register-btn">注册</button>
          </div>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <!-- 轮播图：只有未登录时才显示 -->
      <div v-if="!user" class="hero-section">
        <Carousel />
      </div>

      <!-- 根据用户角色显示不同内容 -->
      <div class="role-content">
        <!-- 未登录状态 -->
        <div v-if="!user" class="guest-content">
          <!-- 名师推荐区域 -->
          <div class="teachers-section">
            <h2 class="section-title">👩‍🏫 优秀教师推荐</h2>
            <div class="teachers-grid">
              <div 
                v-for="(teacher, index) in featuredTeachers" 
                :key="index"
                class="teacher-card" 
                @click="showLogin = true"
              >
                <div class="teacher-avatar-wrapper">
                  <img 
                    :src="teacher.photo" 
                    :alt="teacher.name"
                    class="teacher-photo"
                    @error="handleImageError"
                  />
                </div>
                <h3>{{ teacher.name }}</h3>
                <p class="teacher-subject">{{ teacher.subject }}</p>
                <p class="teacher-desc">{{ teacher.description }}</p>
                <div class="teacher-stats">
                  <span class="stat-item">⭐ {{ teacher.rating }}</span>
                  <span class="stat-item">👥 {{ teacher.students }}+</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 合作机构/名校介绍 -->
          <div class="partners-section">
            <h2 class="section-title">🏫 合作机构</h2>
            <div class="partners-grid">
              <div class="partner-card" @click="showLogin = true">
                <div class="partner-logo">📚</div>
                <h3>阳光英语教育</h3>
                <p>专业少儿英语培训机构</p>
              </div>
              
              <div class="partner-card" @click="showLogin = true">
                <div class="partner-logo">🎓</div>
                <h3>智慧树教育</h3>
                <p>领先的在线教育平台</p>
              </div>
              
              <div class="partner-card" @click="showLogin = true">
                <div class="partner-logo">🌟</div>
                <h3>启航英语</h3>
                <p>专注于3-12岁英语启蒙</p>
              </div>
              
              <div class="partner-card" @click="showLogin = true">
                <div class="partner-logo">✨</div>
                <h3>未来之星教育</h3>
                <p>培养孩子英语学习兴趣</p>
              </div>
              
              <div class="partner-card" @click="showLogin = true">
                <div class="partner-logo">🎯</div>
                <h3>优学英语</h3>
                <p>个性化英语学习方案</p>
              </div>
            </div>
          </div>

          <!-- 学习资料区域 -->
          <div class="materials-section">
            <h2 class="section-title">📚 学习资料</h2>
            <div class="materials-categories">
              <div 
                v-for="(category, index) in studyMaterials" 
                :key="index"
                class="material-category"
              >
                <h3 class="category-title">{{ category.ageRange }}</h3>
                <div class="materials-grid">
                  <div 
                    v-for="(material, matIndex) in category.materials" 
                    :key="matIndex"
                    class="material-card" 
                    @click="showLogin = true"
                  >
                    <div class="material-icon-wrapper">
                      <img 
                        v-if="material.image && !material.imageError"
                        :src="material.image" 
                        :alt="material.title"
                        class="material-image"
                        @error="handleMaterialImageError($event, material)"
                      />
                      <span 
                        v-if="!material.image || material.imageError" 
                        class="material-icon"
                      >{{ material.icon }}</span>
                    </div>
                    <h4>{{ material.title }}</h4>
                    <p>{{ material.description }}</p>
                    <div class="material-badge">{{ material.type }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 管理员界面 -->
        <div v-else-if="user.role === 'admin'" class="admin-content">
          <AdminManagement />
        </div>

        <!-- 家长界面 -->
        <div v-else-if="user.role === 'parent'" class="parent-content">
          <h2>👨‍👩‍👧‍👦 家长监控中心</h2>
          <p class="role-description">实时了解孩子学习情况，陪伴孩子快乐成长</p>
          <div class="parent-features">
            <div v-if="hasPermission('parent:child:view')" class="feature-card" @click="viewChildProgress">
              <div class="feature-icon">📈</div>
              <h3>学习进度</h3>
              <p>查看孩子的学习情况和进步</p>
              <div class="action-btn">查看详情</div>
            </div>

            <div v-if="hasPermission('parent:plan:edit')" class="feature-card" @click="setStudyPlan">
              <div class="feature-icon">📅</div>
              <h3>学习计划</h3>
              <p>为孩子制定个性化学习计划</p>
              <div class="action-btn">制定计划</div>
            </div>

            <div class="feature-card" @click="contactTeacher">
              <div class="feature-icon">💬</div>
              <h3>联系老师</h3>
              <p>与老师沟通孩子学习情况</p>
              <div class="action-btn">立即联系</div>
            </div>

            <div class="feature-card" @click="openHelpCenter">
              <div class="feature-icon">❓</div>
              <h3>帮助中心</h3>
              <p>查看常见问题与使用指南</p>
              <div class="action-btn">查看帮助</div>
            </div>

            <div class="feature-card" @click="openVip">
              <div class="feature-icon">👑</div>
              <h3>VIP</h3>
              <p>查看VIP套餐与专属权益</p>
              <div class="action-btn">查看权益</div>
            </div>
          </div>
        </div>

        <!-- 幼儿界面 -->
        <div v-else-if="user.role === 'child'" class="child-content">
          <h2>🎒 幼儿学习中心</h2>
          <p class="role-description">快乐学习英语，在游戏中成长！</p>
          <div class="child-features">
            <div v-if="hasPermission('learning:listening:view')" class="feature-card" @click="startLearning('listening')">
              <div class="feature-icon">👂</div>
              <h3>磨耳朵听力</h3>
              <p>听儿歌、故事，提升英语语感</p>
              <div class="progress">{{ listeningProgressText }}</div>
            </div>

            <div v-if="hasPermission('learning:reading:view')" class="feature-card" @click="startLearning('reading')">
              <div class="feature-icon">📚</div>
              <h3>绘本阅读</h3>
              <p>阅读有趣的英文绘本故事</p>
              <div class="progress">{{ readingProgressText }}</div>
            </div>

            <div v-if="hasPermission('learning:game:view')" class="feature-card" @click="startLearning('game')">
              <div class="feature-icon">🎮</div>
              <h3>单词游戏</h3>
              <p>玩游戏学单词，快乐记忆</p>
              <div class="progress">{{ gameProgressText }}</div>
            </div>

            <!-- 学习计划卡片 -->
            <div class="feature-card study-plan-card" @click="viewStudyPlans">
              <div class="feature-icon">📅</div>
              <h3>学习计划</h3>
              <p>查看家长为我制定的学习计划</p>
              <div class="progress" v-if="studyPlans.length > 0">
                有 {{ studyPlans.length }} 个计划
              </div>
              <div class="progress" v-else>
                暂无计划
              </div>
            </div>

            <!-- 个人学习统计卡片 -->
            <div class="feature-card statistics-card" @click="viewPersonalStatistics">
              <div class="feature-icon">📊</div>
              <h3>个人学习统计</h3>
              <p>查看我的学习数据和成就</p>
              <div class="progress">查看详情</div>
            </div>

            <!-- 如果没有权限时显示提示 -->
            <div v-if="!hasAnyLearningPermission" class="no-permission-message">
              <div class="empty-state">
                <div class="empty-icon">🔒</div>
                <h3>暂无学习权限</h3>
                <p>请联系家长或老师为您开通学习功能</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 教师界面 -->
        <div v-else-if="user.role === 'teacher'" class="teacher-content">
          <h2>👩‍🏫 教师管理中心</h2>
          <p class="role-description">管理班级教学，关注每个孩子的成长</p>
          <div class="teacher-features">
            <div v-if="hasPermission('teaching:class:view')" class="feature-card" @click="manageStudents">
              <div class="feature-icon">👨‍🎓</div>
              <h3>学生管理</h3>
              <p>管理班级学生信息和学习情况</p>
              <div class="action-btn">管理学生</div>
            </div>

            <div v-if="hasPermission('teaching:content:edit')" class="feature-card" @click="createContent">
              <div class="feature-icon">📝</div>
              <h3>教学内容</h3>
              <p>创建和编辑学习材料和课件</p>
              <div class="action-btn">创建内容</div>
            </div>

            <div v-if="hasPermission('teaching:report:view')" class="feature-card" @click="viewReports">
              <div class="feature-icon">📊</div>
              <h3>学习报告</h3>
              <p>查看班级学习情况统计分析</p>
              <div class="action-btn">查看报告</div>
            </div>

            <div class="feature-card" @click="contactParent">
              <div class="feature-icon">💬</div>
              <h3>联系家长</h3>
              <p>与家长沟通孩子学习情况</p>
              <div class="action-btn">立即联系</div>
            </div>
          </div>
        </div>

        <!-- 未知角色或角色为空 -->
        <div v-else class="unknown-role">
          <h2>欢迎使用少儿英语学习平台</h2>
          <div class="error-message">
            <p>⚠️ 用户角色配置异常</p>
            <p>当前角色: <strong>{{ user.role || '未分配' }}</strong></p>
            <p>请联系系统管理员配置正确的角色权限</p>
          </div>
          <div class="debug-info" v-if="user">
            <h4>调试信息：</h4>
            <p>用户名: {{ user.username }}</p>
            <p>昵称: {{ user.nickname }}</p>
            <p>角色: {{ user.role }}</p>
            <p>权限: {{ userPermissions.join(', ') }}</p>
          </div>
        </div>
      </div>

      <!-- 组件测试面板 -->
      <ComponentTest
        v-if="showComponentTest && user && user.role === 'admin'"
        @close="showComponentTest = false"
      />

      <!-- 系统信息 -->
      <div class="app-info">
        <h3>🏢 系统信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">版本:</span>
            <span class="value">{{ appInfo?.data?.version || '1.0.0' }}</span>
          </div>
          <div class="info-item">
            <span class="label">状态:</span>
            <span class="value status-active">{{ appInfo?.data?.status || '服务运行正常' }}</span>
          </div>
          <div class="info-item">
            <span class="label">时间:</span>
            <span class="value">{{ formatTime(appInfo?.data?.timestamp) }}</span>
          </div>
        </div>
      </div>
    </main>

    <!-- 登录弹窗 -->
    <LoginModal
      v-if="showLogin"
      @close="showLogin = false"
      @login-success="handleLoginSuccess"
    />

    <!-- 注册弹窗 -->
    <RegisterModal
      v-if="showRegister"
      @close="showRegister = false"
      @register-success="handleRegisterSuccess"
      @show-login="showLoginModal"
    />


    <!-- 成功提示消息 -->
    <div v-if="showSuccessMessage" class="success-message" :class="messageType">
      <div class="success-content">
        <span class="success-icon">{{ messageIcon }}</span>
        <span>{{ successMessage }}</span>
        <button class="close-success" @click="showSuccessMessage = false">×</button>
      </div>
    </div>

  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { userService } from '@/services/userService';
import LoginModal from '@/components/LoginModal.vue';
import ComponentTest from '@/components/ComponentTest.vue';
import AdminManagement from '@/components/AdminManagement.vue';
import RegisterModal from '@/components/RegisterModal.vue';
import Carousel from '@/components/Carousel.vue';

export default {
  name: 'HomePage',
  components: {
    LoginModal,
    ComponentTest,
    AdminManagement,
    RegisterModal,
    Carousel
  },
  data() {
    return {
      appInfo: null,
      user: null,
      showLogin: false,
      showRegister: false,
      showComponentTest: false,
      userPermissions: [], // 存储用户权限列表
      // 成功提示消息相关
      showSuccessMessage: false,
      successMessage: '',
      messageType: 'success',
      gameProgress: {
        completed: 0,
        total: 75,
        percentage: 0
      },
      studyPlans: [], // 学习计划列表（用于显示计划数量）
      readingProgress: {
        completedBooks: 0,
        progressPercentage: 0
      },
      listeningProgress: {
        progressPercentage: 0
      },
      // 优秀教师推荐数据
      // 注意：请将教师照片放在 public/images/teachers/ 目录下
      // 图片命名：linyan.jpg, jiangchen.jpg, suwan.jpg, luxiao.jpg
      featuredTeachers: [
        {
          name: '林砚',
          subject: '英语口语教学专家',
          description: '北师大英语教育博士，深耕课堂 12 年，以情境教学点燃学生英语学习热情。',
          photo: '/images/teachers/linyan.jpg',
          rating: '4.9',
          students: '500'
        },
        {
          name: '江辰',
          subject: '英语语法教学专家',
          description: '清华英语语言学硕士，擅用趣味游戏拆解语法难点，获评市级优秀青年教师。',
          photo: '/images/teachers/jiangchen.jpg',
          rating: '4.8',
          students: '450'
        },
        {
          name: '苏晚',
          subject: '英语启蒙教育专家',
          description: '华东师大英语教育博士，温柔引导幼儿英语启蒙，获家长广泛认可。',
          photo: '/images/teachers/suwan.jpg',
          rating: '4.9',
          students: '380'
        },
        {
          name: '陆骁',
          subject: '英语阅读教学专家',
          description: '浙大英语文学博士，融合绘本阅读与教学，带领学生屡获英语竞赛奖项。',
          photo: '/images/teachers/luxiao.jpg',
          rating: '4.8',
          students: '420'
        }
      ],
      // 学习资料数据（按年龄/年级分类）
      // 注意：请将学习资料图片放在 public/images/materials/ 目录下
      // 图片命名建议：按年龄阶段和资料名称命名，如：3-5-english-songs.jpg
      studyMaterials: [
        {
          ageRange: '3-5岁 幼儿启蒙',
          materials: [
            {
              icon: '🎵',
              title: '英语儿歌集',
              description: '精选50首经典英文儿歌，培养语感',
              type: '音频资料',
              image: '/images/materials/3-5-english-songs.jpg' // 可选：如果提供图片路径，将显示图片；否则显示emoji
            },
            {
              icon: '📖',
              title: '字母认知卡片',
              description: '26个字母趣味学习卡片',
              type: '图片资料',
              image: '/images/materials/3-5-alphabet-cards.jpg'
            },
            {
              icon: '🎨',
              title: '涂色练习册',
              description: '英语单词涂色学习',
              type: '练习册',
              image: '/images/materials/3-5-coloring-book.jpg'
            },
            {
              icon: '🎬',
              title: '动画故事视频',
              description: '简单有趣的英文动画故事',
              type: '视频资料',
              image: '/images/materials/3-5-animation-video.jpg'
            }
          ]
        },
        {
          ageRange: '6-8岁 小学低年级',
          materials: [
            {
              icon: '📚',
              title: '基础词汇手册',
              description: '300个常用英语单词',
              type: '词汇书',
              image: '/images/materials/6-8-vocabulary-handbook.jpg'
            },
            {
              icon: '📝',
              title: '自然拼读练习',
              description: 'Phonics自然拼读法学习',
              type: '练习册',
              image: '/images/materials/6-8-phonics-practice.jpg'
            },
            {
              icon: '🎮',
              title: '互动学习游戏',
              description: '单词记忆互动游戏',
              type: '互动资料',
              image: '/images/materials/6-8-interactive-game.jpg'
            },
            {
              icon: '📖',
              title: '分级阅读绘本',
              description: 'Level 1-2分级阅读材料',
              type: '阅读资料',
              image: '/images/materials/6-8-graded-reading.jpg'
            }
          ]
        },
        {
          ageRange: '9-12岁 小学高年级',
          materials: [
            {
              icon: '📖',
              title: '进阶阅读材料',
              description: 'Level 3-5分级阅读',
              type: '阅读资料',
              image: '/images/materials/9-12-advanced-reading.jpg'
            },
            {
              icon: '✍️',
              title: '语法练习册',
              description: '基础语法规则与练习',
              type: '练习册',
              image: '/images/materials/9-12-grammar-workbook.jpg'
            },
            {
              icon: '🎧',
              title: '听力训练材料',
              description: '日常对话听力练习',
              type: '音频资料',
              image: '/images/materials/9-12-listening-training.jpg'
            },
            {
              icon: '📝',
              title: '写作入门指导',
              description: '简单句子写作练习',
              type: '写作资料',
              image: '/images/materials/9-12-writing-guide.jpg'
            }
          ]
        }
      ]
    };
  },
  computed: {
    // 检查是否有任何学习权限
    hasAnyLearningPermission() {
      const learningPermissions = [
        'learning:listening:view',
        'learning:reading:view',
        'learning:game:view'
      ];
      return learningPermissions.some(perm => this.userPermissions.includes(perm));
    },
    gameProgressText() {
      return `已通关: ${this.gameProgress.completed}/${this.gameProgress.total}关 (${this.gameProgress.percentage}%)`;
    },
    readingProgressText() {
      return `已阅读: ${this.readingProgress.completedBooks}本（${this.readingProgress.progressPercentage}%）`;
    },
    listeningProgressText() {
      return `今日进度: ${this.listeningProgress.progressPercentage}%`;
    }
  },
  async mounted() {
    this.loadAppInfo();
    await this.checkLoginStatus();
    this.loadGameProgress();
    this.loadReadingProgress();
    this.loadListeningProgress();
    // 如果是学生，加载学习计划
    if (this.user && this.user.role === 'child') {
      await this.loadStudyPlans();
    }
    
    // 不再监听storage事件，因为现在使用sessionStorage，每个标签页独立会话
    // 移除storage事件监听器，确保标签页之间不会相互影响
    
    // 监听标签页关闭事件，清理在线用户记录
    window.addEventListener('beforeunload', this.handleBeforeUnload);
    // 监听页面隐藏事件（切换标签页、最小化窗口等）
    document.addEventListener('visibilitychange', this.handleVisibilityChange);
    
    // 监听localStorage变化，更新游戏进度和阅读进度
    window.addEventListener('storage', this.handleStorageChange);
    // 定期更新游戏进度和阅读进度（因为localStorage变化事件可能不会在同一标签页触发）
    this.gameProgressInterval = setInterval(() => {
      this.loadGameProgress();
      this.loadReadingProgress();
      this.loadListeningProgress();
    }, 2000);
    
    // 监听路由变化，从游戏页面或阅读页面返回时更新进度
    this.$watch('$route', () => {
      this.loadGameProgress();
      this.loadReadingProgress();
      this.loadListeningProgress();
    });
  },
  
  beforeUnmount() {
    // 不再需要移除storage事件监听器
    // 清理事件监听器
    window.removeEventListener('beforeunload', this.handleBeforeUnload);
    document.removeEventListener('visibilitychange', this.handleVisibilityChange);
    window.removeEventListener('storage', this.handleStorageChange);
    
    // 清理定时器
    if (this.gameProgressInterval) {
      clearInterval(this.gameProgressInterval);
    }
    
    // 组件卸载时也尝试清理在线用户记录
    this.cleanupOnlineUser();
  },
  methods: {
    applyVipFlag(user) {
      if (!user) return user;
      const next = { ...user };

      if (next.role === 'parent') {
        const key = 'vip_parents';
        let vipList = [];
        try {
          vipList = JSON.parse(localStorage.getItem(key) || '[]');
        } catch (e) {
          vipList = [];
        }
        next.isVip = !!(next.username && vipList.includes(next.username));
      }

      if (next.role === 'child') {
        const key = 'vip_children';
        let list = [];
        try {
          list = JSON.parse(localStorage.getItem(key) || '[]');
        } catch (e) {
          list = [];
        }
        next.isVipChild = !!(next.username && list.includes(next.username));
      }

      return next;
    },
    async loadAppInfo() {
      try {
        const response = await childEnglishApi.getAppInfo();
        this.appInfo = response;
      } catch (error) {
        console.error('获取应用信息失败:', error);
        // 提供默认应用信息
        this.appInfo = {
          code: 200,
          data: {
            version: '1.0.0',
            status: '服务运行正常',
            timestamp: new Date()
          }
        };
      }
    },

    async checkLoginStatus() {
      const userData = userService.getCurrentUser();
      console.log('从sessionStorage获取的用户数据:', userData);

      if (userData) {
        // 检查当前页面期望的角色（如果有的话）
        const currentPath = this.$route.path;
        const expectedRole = this.getExpectedRoleForPath(currentPath);
        
        // 如果当前路径需要特定角色，但用户角色不匹配，提示用户
        if (expectedRole && userData.role !== expectedRole) {
          console.warn(`当前路径需要${expectedRole}角色，但用户是${userData.role}角色`);
          // 不清除用户信息，但提示用户可能需要切换账号
        }
        
        this.user = this.applyVipFlag(userData);
        try {
          userService.setUser(this.user);
        } catch (e) {
          // ignore
        }
        console.log('当前用户角色:', userData.role);

        // 登录后获取用户权限
        await this.loadUserPermissions();
        // 加载游戏进度和阅读进度
        this.loadGameProgress();
        this.loadReadingProgress();
      } else {
        this.user = null;
        this.userPermissions = [];
        this.gameProgress = { completed: 0, total: 75, percentage: 0 };
      }
    },
    
    loadGameProgress() {
      // 计算所有难度的总完成关卡数
      let totalCompleted = 0;
      const difficulties = ['easy', 'medium', 'hard'];
      
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');
        totalCompleted += progress.completedCount || 0;
      });
      
      const totalLevels = 75; // 所有模式关卡总和：20+25+30=75
      const percentage = totalLevels > 0 ? Math.round((totalCompleted / totalLevels) * 100) : 0;
      
      this.gameProgress = {
        completed: totalCompleted,
        total: totalLevels,
        percentage: percentage
      };
    },
    
    loadReadingProgress() {
      try {
        // 从localStorage读取阅读记录
        const storageKey = 'reading_records';
        const allRecords = JSON.parse(localStorage.getItem(storageKey) || '[]');
        
        // 计算已阅读的绘本数量（去重）
        const completedBookIds = new Set();
        allRecords.forEach(record => {
          if (record.bookId) {
            completedBookIds.add(record.bookId);
          }
        });
        
        // 计算总进度百分比（基于今天的学习时间，30分钟为100%）
        const progressStorageKey = 'reading_stars_progress';
        const progressData = JSON.parse(localStorage.getItem(progressStorageKey) || '{}');
        const today = new Date().toDateString();
        
        let progressPercentage = 0;
        if (progressData.date === today && progressData.todayReadingTime) {
          const targetMinutes = 30;
          const currentMinutes = progressData.todayReadingTime / 60;
          progressPercentage = Math.min(100, Math.round((currentMinutes / targetMinutes) * 100));
        }
        
        this.readingProgress = {
          completedBooks: completedBookIds.size,
          progressPercentage: progressPercentage
        };
      } catch (error) {
        console.error('加载阅读进度失败:', error);
        this.readingProgress = {
          completedBooks: 0,
          progressPercentage: 0
        };
      }
    },
    
    loadListeningProgress() {
      try {
        // 从localStorage读取磨耳朵听力的进度数据
        const storageKey = 'listening_stars_progress';
        const data = JSON.parse(localStorage.getItem(storageKey) || '{}');
        
        // 检查是否是今天的数据
        const today = new Date().toDateString();
        let todayListeningTime = 0;
        
        if (data.date === today) {
          // 是今天的数据，使用今天的学习时间
          todayListeningTime = data.todayListeningTime || 0;
        }
        
        // 计算进度百分比（基于今天的学习时间，30分钟为100%）
        const targetMinutes = 30;
        const currentMinutes = todayListeningTime / 60;
        this.listeningProgress.progressPercentage = Math.min(100, Math.round((currentMinutes / targetMinutes) * 100));
      } catch (error) {
        console.error('加载磨耳朵听力进度失败:', error);
        this.listeningProgress.progressPercentage = 0;
      }
    },
    
    handleStorageChange(event) {
      // 如果localStorage中的游戏进度发生变化，更新显示
      if (event.key && event.key.startsWith('game_progress_')) {
        this.loadGameProgress();
      }
      // 如果localStorage中的磨耳朵听力进度发生变化，更新显示
      if (event.key === 'listening_stars_progress') {
        this.loadListeningProgress();
      }
      // 如果localStorage中的阅读记录或进度发生变化，更新显示
      if (event.key === 'reading_records' || event.key === 'reading_stars_progress') {
        this.loadReadingProgress();
      }
    },

    // 已移除handleStorageChange方法
    // 现在使用sessionStorage，每个标签页独立会话，不需要跨标签页同步用户数据

    // 根据路径获取期望的角色
    getExpectedRoleForPath(path) {
      if (path.includes('/admin') || path.includes('/management')) {
        return 'admin';
      } else if (path.includes('/teacher')) {
        return 'teacher';
      } else if (path.includes('/parent')) {
        return 'parent';
      } else if (path.includes('/child')) {
        return 'child';
      }
      return null;
    },

    async loadUserPermissions() {
      try {
        // 如果用户已登录，使用用户ID获取权限
        let response;
        if (this.user && this.user.id) {
          response = await childEnglishApi.getUserPermissions(this.user.id);
        } else {
          response = await childEnglishApi.getUserPermissions();
        }

        if (response.code === 200) {
          this.userPermissions = response.data.permissions || [];
          console.log('用户权限列表:', this.userPermissions);
          try {
            userService.setPermissions(this.userPermissions);
          } catch (e) {
            // ignore
          }
        } else {
          console.error('获取用户权限失败:', response.message);
          // 使用默认权限作为后备
          this.setDefaultPermissions();
        }
      } catch (error) {
        console.error('获取用户权限异常:', error);
        // 使用默认权限作为后备
        this.setDefaultPermissions();
      }
    },

    setDefaultPermissions() {
      // 根据用户角色设置默认权限
      const defaultPermissions = {
        'admin': [
          'system:user:view', 'system:user:edit', 'system:user:delete',
          'system:role:view', 'system:role:edit', 'system:role:delete',
          'system:permission:view', 'system:permission:edit',
          'learning:listening:view', 'learning:reading:view', 'learning:game:view',
          'parent:child:view', 'parent:progress:view', 'parent:plan:edit',
          'teaching:class:view', 'teaching:content:edit', 'teaching:report:view'
        ],
        'parent': [
          'parent:child:view', 'parent:progress:view', 'parent:plan:edit'
        ],
        'child': [
          'learning:listening:view', 'learning:reading:view', 'learning:game:view'
        ],
        'teacher': [
          'teaching:class:view', 'teaching:content:edit', 'teaching:report:view'
        ]
      };

      this.userPermissions = defaultPermissions[this.user.role] || [];
      console.log('使用默认权限:', this.userPermissions);
      try {
        userService.setPermissions(this.userPermissions);
      } catch (e) {
        // ignore
      }
    },

    // 检查用户是否有特定权限
    hasPermission(permissionCode) {
      return this.userPermissions.includes(permissionCode);
    },

    async handleLoginSuccess(user) {
      console.log('登录成功，用户信息:', user);
      this.user = this.applyVipFlag(user);
      try {
        userService.setUser(this.user);
      } catch (e) {
        // ignore
      }
      this.showLogin = false;

      // 重新加载应用信息和用户权限
      await this.loadAppInfo();
      await this.loadUserPermissions();

      console.log('最终用户权限:', this.userPermissions);
      console.log('是否有游戏权限:', this.hasPermission('learning:game:view'));
      console.log('是否有听力权限:', this.hasPermission('learning:listening:view'));
      console.log('是否有阅读权限:', this.hasPermission('learning:reading:view'));
    },

    // 处理注册成功
    async handleRegisterSuccess(user) {
      console.log('注册成功，用户信息:', user);
      this.user = this.applyVipFlag(user);
      try {
        userService.setUser(this.user);
      } catch (e) {
        // ignore
      }
      this.showRegister = false;

      // 重新加载应用信息和用户权限
      await this.loadAppInfo();
      await this.loadUserPermissions();

      console.log('最终用户权限:', this.userPermissions);
      this.showSuccess('注册成功！欢迎使用少儿英语学习平台', 'success');
    },

    // 显示登录模态框
    showLoginModal() {
      this.showRegister = false;
      this.showLogin = true;
    },

    async logout() {
      try {
        // 调用后端登出接口，清理在线用户记录和会话
        await childEnglishApi.logout();
        console.log("用户主动退出登录，已清理会话和在线状态");
      } catch (error) {
        console.error('登出请求失败:', error);
        // 即使失败也继续清理本地数据
      } finally {
        // 清理本地用户数据
        userService.clearUser();
        this.user = null;
        this.userPermissions = [];
        this.showComponentTest = false;
        this.showSuccess('已退出登录', 'success');
      }
    },

    // 处理标签页关闭事件
    handleBeforeUnload(event) {
      // 清理在线用户记录（使用同步方式确保请求能够发送）
      this.cleanupOnlineUser();
    },

    // 处理页面可见性变化
    handleVisibilityChange() {
      // 当页面变为隐藏时，不清理（因为可能只是切换标签页）
      // 只在页面卸载时清理
      if (document.visibilityState === 'hidden') {
        // 页面隐藏时，使用 sendBeacon 发送登出请求（作为备用方案）
        // 但主要清理还是在 beforeunload 中完成
      }
    },

    // 清理在线用户记录（页面关闭时调用）
    cleanupOnlineUser() {
      if (this.user) {
        // 使用 sendBeacon 或 fetch keepalive 确保请求能够发送
        const csrfToken = localStorage.getItem('csrfToken');
        const apiBaseUrl = window.location.origin.replace(':3000', ':8080');
        
        try {
          // 优先使用 fetch with keepalive（支持自定义请求头）
          if (fetch && typeof fetch === 'function') {
            fetch(`${apiBaseUrl}/logout`, {
              method: 'POST',
              credentials: 'include',
              keepalive: true, // 确保在页面卸载时也能完成请求
              headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': csrfToken || ''
              },
              body: JSON.stringify({})
            }).catch(() => {
              // 如果 fetch 失败，降级到 sendBeacon
              if (navigator.sendBeacon) {
                const formData = new FormData();
                if (csrfToken) {
                  formData.append('X-CSRF-TOKEN', csrfToken);
                }
                navigator.sendBeacon(`${apiBaseUrl}/logout`, formData);
              }
            });
          } else if (navigator.sendBeacon) {
            // 降级方案：使用 sendBeacon
            const formData = new FormData();
            if (csrfToken) {
              formData.append('X-CSRF-TOKEN', csrfToken);
            }
            navigator.sendBeacon(`${apiBaseUrl}/logout`, formData);
          }
        } catch (error) {
          console.error('清理在线用户记录失败:', error);
        }
      }
    },

    // 显示成功提示消息
    showSuccess(message, type = 'success') {
      this.successMessage = message;
      this.messageType = type;
      this.showSuccessMessage = true;

      setTimeout(() => {
        this.showSuccessMessage = false;
      }, 3000);
    },

    getRoleName(role) {
      const roleMap = {
        'admin': '管理员',
        'parent': '家长',
        'child': '幼儿',
        'teacher': '教师'
      };
      return roleMap[role] || (role ? role : '用户');
    },

    formatTime(timestamp) {
      if (!timestamp) return '--';
      if (typeof timestamp === 'string') {
        return timestamp;
      }
      return new Date(timestamp).toLocaleString('zh-CN');
    },

    // 幼儿功能
    startLearning(type) {
      const routeMap = {
        'listening': '/child/listening',
        'reading': '/child/reading',
        'game': '/child/game'
      };
      const route = routeMap[type];
      if (route) {
        this.$router.push(route);
      }
    },

    // 家长功能
    viewChildProgress() {
      this.$router.push('/parent/progress');
    },

    setStudyPlan() {
      this.$router.push('/parent/plan');
    },

    contactTeacher() {
      this.$router.push('/parent/contact');
    },

    openHelpCenter() {
      this.$router.push('/parent/help');
    },

    openVip() {
      this.$router.push('/parent/vip');
    },

    // 老师功能
    manageStudents() {
      this.$router.push('/teacher/students');
    },

    createContent() {
      this.$router.push('/teacher/content');
    },

    viewReports() {
      this.$router.push('/teacher/reports');
    },

    contactParent() {
      this.$router.push('/teacher/contact');
    },
    
    // 学生功能 - 查看学习计划
    viewStudyPlans() {
      this.$router.push('/child/study-plan');
    },
    
    // 学生功能 - 查看个人学习统计
    viewPersonalStatistics() {
      this.$router.push('/child/statistics');
    },
    
    // 加载学习计划（仅用于显示计划数量）
    async loadStudyPlans() {
      if (!this.user || this.user.role !== 'child') return;
      
      try {
        const response = await childEnglishApi.getChildStudyPlans();
        if (response.code === 200 && response.data) {
          this.studyPlans = response.data;
        }
      } catch (error) {
        console.error('获取学习计划失败:', error);
        this.studyPlans = [];
      }
    },
    
    // 处理图片加载错误
    handleImageError(event) {
      // 如果图片加载失败，使用默认占位符
      const defaultAvatar = `https://via.placeholder.com/150/667eea/FFFFFF?text=${event.target.alt ? event.target.alt.substring(0, 1) : 'T'}`;
      event.target.src = defaultAvatar;
    },
    
    // 处理学习资料图片加载错误
    handleMaterialImageError(event, material) {
      // 如果图片加载失败，标记为错误，显示emoji图标
      material.imageError = true;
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

.vip-badge {
  display: inline-block;
  margin-left: 8px;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 900;
  color: #fff;
  background: linear-gradient(135deg, #f6b93b, #e58e26);
}

.vip-child-badge {
  display: inline-block;
  margin-left: 8px;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 900;
  color: #6c5ce7;
  background: rgba(108, 92, 231, 0.12);
  border: 1px solid rgba(108, 92, 231, 0.25);
}

/* 认证按钮样式 */
.auth-buttons {
  display: flex;
  gap: 10px;
}

.login-btn, .logout-btn, .test-btn, .register-btn {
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

.register-btn {
  background: #27ae60;
  color: white;
}

.register-btn:hover {
  background: #219a52;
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

.test-btn {
  background: #9b59b6;
  color: white;
}

.test-btn:hover {
  background: #8e44ad;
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
  height: 300px;
  border-radius: 12px;
  overflow: visible;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  position: relative;
}


/* 角色描述 */
.role-description {
  text-align: center;
  color: #7f8c8d;
  margin-bottom: 30px;
  font-size: 1.1em;
}

/* 功能网格 */
.parent-features, .child-features, .teacher-features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 25px;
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
  margin-bottom: 15px;
}

.progress {
  margin-top: 10px;
  padding: 8px;
  background: #ecf0f1;
  border-radius: 8px;
  font-size: 12px;
  color: #2c3e50;
  font-weight: bold;
}

.action-btn {
  margin-top: 10px;
  padding: 8px 16px;
  background: #3498db;
  color: white;
  border-radius: 6px;
  font-size: 12px;
  font-weight: bold;
  display: inline-block;
}

/* 无权限提示 */
.no-permission-message {
  grid-column: 1 / -1;
  text-align: center;
  padding: 40px;
}

.empty-state {
  background: white;
  padding: 40px;
  border-radius: 15px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.empty-icon {
  font-size: 4em;
  margin-bottom: 20px;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.empty-state p {
  color: #7f8c8d;
}

/* 角色特定内容 */
.role-content h2 {
  text-align: center;
  color: white;
  margin-bottom: 15px;
  font-size: 2em;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

/* 未登录用户内容区域 */
.guest-content {
  padding: 40px 0;
}

.section-title {
  font-size: 1.8em;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 30px;
  text-align: center;
  position: relative;
  padding-bottom: 15px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

/* 名师推荐区域 */
.teachers-section {
  margin-bottom: 60px;
}

.teachers-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 25px;
}

.teacher-card {
  background: white;
  border-radius: 15px;
  padding: 25px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.teacher-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  border-color: #667eea;
}

.teacher-avatar-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto 15px;
  position: relative;
}

.teacher-photo {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #fff;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  transition: transform 0.3s ease;
}

.teacher-card:hover .teacher-photo {
  transform: scale(1.05);
}

.teacher-card h3 {
  color: #2c3e50;
  margin-bottom: 8px;
  font-size: 1.3em;
  font-weight: 600;
}

.teacher-subject {
  color: #667eea;
  font-size: 0.9em;
  font-weight: 500;
  margin-bottom: 10px;
}

.teacher-desc {
  color: #7f8c8d;
  font-size: 0.9em;
  line-height: 1.5;
  margin-bottom: 15px;
  min-height: 40px;
}

.teacher-stats {
  display: flex;
  justify-content: center;
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid #ecf0f1;
}

.stat-item {
  color: #5d6d7e;
  font-size: 0.85em;
  font-weight: 500;
}

/* 合作机构区域 */
.partners-section {
  margin-bottom: 60px;
}

.partners-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.partner-card {
  background: white;
  border-radius: 12px;
  padding: 30px 20px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.partner-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.12);
  border-color: #42a5f5;
}

.partner-logo {
  font-size: 3.5em;
  margin-bottom: 15px;
  display: block;
}

.partner-card h3 {
  color: #2c3e50;
  margin-bottom: 8px;
  font-size: 1.1em;
  font-weight: 600;
}

.partner-card p {
  color: #7f8c8d;
  font-size: 0.85em;
  line-height: 1.4;
}

/* 学习资料区域 */
.materials-section {
  margin-bottom: 60px;
}

.materials-categories {
  display: flex;
  flex-direction: column;
  gap: 40px;
}

.material-category {
  background: white;
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.category-title {
  font-size: 1.5em;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ecf0f1;
  position: relative;
}

.category-title::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 60px;
  height: 2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.materials-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.material-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 12px;
  padding: 25px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.material-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.3s ease;
}

.material-card:hover::before {
  transform: scaleX(1);
}

.material-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
  border-color: #667eea;
}

.material-icon-wrapper {
  width: 100%;
  height: 120px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 8px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
}

.material-icon {
  font-size: 3em;
  display: block;
  transition: transform 0.3s ease;
}

.material-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
  transition: transform 0.3s ease;
}

.material-card:hover .material-icon,
.material-card:hover .material-image {
  transform: scale(1.1) rotate(2deg);
}

.material-card h4 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 1.2em;
  font-weight: 600;
}

.material-card p {
  color: #7f8c8d;
  font-size: 0.9em;
  line-height: 1.5;
  margin-bottom: 15px;
  min-height: 40px;
}

.material-badge {
  display: inline-block;
  padding: 6px 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 15px;
  font-size: 0.8em;
  font-weight: 500;
  margin-top: 5px;
}


/* 错误消息 */
.error-message {
  background: rgba(255, 255, 255, 0.9);
  padding: 20px;
  border-radius: 10px;
  text-align: center;
  margin-bottom: 20px;
}

.error-message p {
  margin: 5px 0;
  color: #e74c3c;
}

.debug-info {
  background: rgba(255, 255, 255, 0.8);
  padding: 15px;
  border-radius: 8px;
  margin-top: 20px;
}

.debug-info h4 {
  margin-bottom: 10px;
  color: #2c3e50;
}

.debug-info p {
  margin: 3px 0;
  color: #7f8c8d;
  font-size: 14px;
}

/* 系统信息 */
.app-info {
  background: rgba(255, 255, 255, 0.9);
  padding: 25px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
  margin-top: 40px;
}

.app-info h3 {
  color: #2c3e50;
  margin-bottom: 15px;
  text-align: center;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 6px;
}

.label {
  font-weight: bold;
  color: #2c3e50;
}

.value {
  color: #5d6d7e;
}

.status-active {
  color: #27ae60;
  font-weight: bold;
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

  .section-title {
    font-size: 1.5em;
  }

  .teachers-grid {
    grid-template-columns: 1fr;
  }

  .partners-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }

  .materials-categories {
    gap: 25px;
  }

  .material-category {
    padding: 20px;
  }

  .category-title {
    font-size: 1.3em;
  }

  .materials-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .material-card {
    padding: 20px;
  }

  .parent-features, .child-features, .teacher-features {
    grid-template-columns: 1fr;
  }

  .feature-card {
    padding: 20px;
  }

  .hero-section h1 {
    font-size: 2em;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .user-info {
    flex-direction: column;
    gap: 8px;
  }

  .auth-buttons {
    flex-direction: column;
    gap: 8px;
  }

  .test-btn, .logout-btn, .login-btn, .register-btn {
    width: 100%;
    margin: 2px 0;
  }

  .teachers-section,
  .partners-section {
    margin-bottom: 40px;
  }
}

/* 成功提示消息样式 - 与对话框统一风格 */
.success-message {
  position: fixed;
  top: 24px;
  right: 24px;
  padding: 0;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15), 0 0 0 1px rgba(255, 255, 255, 0.1);
  z-index: 5000;
  animation: slideInRight 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 320px;
  max-width: 480px;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.success-message.success {
  background: linear-gradient(135deg, #d4edda 0%, #c3e6cb 100%);
  border: 1px solid rgba(40, 167, 69, 0.2);
  color: #155724;
}

.success-message.error {
  background: linear-gradient(135deg, #f8d7da 0%, #f5c6cb 100%);
  border: 1px solid rgba(220, 53, 69, 0.2);
  color: #721c24;
}

.success-message.info {
  background: linear-gradient(135deg, #d1ecf1 0%, #bee5eb 100%);
  border: 1px solid rgba(23, 162, 184, 0.2);
  color: #0c5460;
}

.success-message.warning {
  background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%);
  border: 1px solid rgba(255, 193, 7, 0.2);
  color: #856404;
}

.success-content {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 22px;
  position: relative;
}

.success-icon {
  font-size: 22px;
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  backdrop-filter: blur(10px);
}

.close-success {
  background: rgba(0, 0, 0, 0.08);
  border: none;
  font-size: 20px;
  cursor: pointer;
  margin-left: auto;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  color: inherit;
  opacity: 0.7;
  flex-shrink: 0;
  font-weight: 300;
  line-height: 1;
}

.close-success:hover {
  opacity: 1;
  background: rgba(0, 0, 0, 0.15);
  transform: scale(1.1) rotate(90deg);
}

.close-success:active {
  transform: scale(0.95) rotate(90deg);
}

@keyframes slideInRight {
  from {
    transform: translateX(400px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* 学习计划相关样式 */
.study-plan-card {
  border: 2px dashed #667eea;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.study-plan-modal {
  background: white;
  border-radius: 15px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 20px;
}

.modal-close {
  width: 30px;
  height: 30px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
}

.modal-close:hover {
  background: #e74c3c;
  color: white;
}

.modal-body {
  padding: 25px;
}

.loading-state {
  text-align: center;
  padding: 40px;
  color: #7f8c8d;
}

.plans-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-item {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.plan-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.plan-header h4 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
}

.plan-status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.plan-status.status-0 {
  background: #d1ecf1;
  color: #0c5460;
}

.plan-status.status-1 {
  background: #d4edda;
  color: #155724;
}

.plan-status.status-2 {
  background: #f8d7da;
  color: #721c24;
}

.plan-dates {
  margin-bottom: 10px;
  color: #7f8c8d;
  font-size: 14px;
}

.plan-goals {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #e0e0e0;
}

.plan-goals strong {
  color: #2c3e50;
  font-size: 14px;
}

.plan-goals p {
  margin: 5px 0 0 0;
  color: #5d6d7e;
  line-height: 1.6;
}

.plan-actions {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.image-upload-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.upload-image-btn {
  padding: 8px 16px;
  background: #f8f9fa;
  border: 2px dashed #667eea;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #667eea;
  transition: all 0.3s ease;
  display: inline-block;
  text-align: center;
}

.upload-image-btn:hover {
  background: #f0f4ff;
  border-color: #764ba2;
}

.image-preview {
  position: relative;
  display: inline-block;
}

.preview-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.preview-img:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  border-color: #667eea;
}

.remove-image-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e74c3c;
  color: white;
  border: none;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  transition: all 0.3s ease;
}

.remove-image-btn:hover {
  background: #c0392b;
  transform: scale(1.1);
}

.complete-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #27ae60 0%, #229954 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
}

.complete-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(39, 174, 96, 0.3);
}

.complete-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

</style>
