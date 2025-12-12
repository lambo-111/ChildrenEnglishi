<template>
  <div class="study-plan-learning">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📅 学习计划</h1>
    </div>

    <!-- 标签页导航 -->
    <div class="tabs-nav">
      <button
        :class="['tab-btn', { active: currentTab === 'plans' }]"
        @click="currentTab = 'plans'"
      >
        📋 我的计划
      </button>
      <button
        :class="['tab-btn', { active: currentTab === 'teacher' }]"
        @click="currentTab = 'teacher'"
      >
        👩‍🏫 教师推送
      </button>
    </div>

    <!-- 计划列表界面 -->
    <div v-if="currentTab === 'plans'" class="plans-container">
      <div class="plans-card">
        <!-- 加载提示 -->
        <div v-if="loadingPlans" class="loading-container">
          <div class="loading-text">正在加载学习计划...</div>
        </div>
        
        <!-- 计划列表 -->
        <div v-else class="plans-content">
          <!-- 按状态分组的计划列表 -->
          <div v-if="studyPlans.length > 0" class="plans-by-status">
            <!-- 进行中的计划 -->
            <div v-if="plansByStatus.inProgress.length > 0" class="status-section">
              <div class="status-header status-in-progress-header">
                <span class="status-icon">📅</span>
                <span class="status-title">进行中</span>
                <span class="status-count">({{ plansByStatus.inProgress.length }}个)</span>
              </div>
              <div class="plans-grid">
                <div
                  v-for="plan in plansByStatus.inProgress"
                  :key="plan.planId"
                  class="plan-item"
                  @click="openPlanDetail(plan)"
                >
                  <!-- 计划卡片 -->
                  <div class="plan-cover">
                    <div class="cover-image" :style="getPlanGradientStyle(plan)">
                      <div class="cover-icon">📚</div>
                    </div>
                    <!-- 状态角标 -->
                    <div class="status-badge status-in-progress">
                      进行中
                    </div>
                  </div>
                  <!-- 计划标题 -->
                  <div class="plan-title">{{ plan.planName }}</div>
                  <!-- 计划日期 -->
                  <div class="plan-dates">
                    {{ formatDate(plan.startDate) }} 至 {{ formatDate(plan.endDate) }}
                  </div>
                </div>
              </div>
            </div>

            <!-- 已完成的计划 -->
            <div v-if="plansByStatus.completed.length > 0" class="status-section">
              <div class="status-header status-completed-header">
                <span class="status-icon">✅</span>
                <span class="status-title">已完成</span>
                <span class="status-count">({{ plansByStatus.completed.length }}个)</span>
              </div>
              <div class="plans-grid">
                <div
                  v-for="plan in plansByStatus.completed"
                  :key="plan.planId"
                  class="plan-item completed"
                  @click="openPlanDetail(plan)"
                >
                  <!-- 计划卡片 -->
                  <div class="plan-cover">
                    <div class="cover-image" :style="getPlanGradientStyle(plan)">
                      <div class="cover-icon">🎉</div>
                    </div>
                    <!-- 状态角标 -->
                    <div class="status-badge status-completed">
                      已完成
                    </div>
                  </div>
                  <!-- 计划标题 -->
                  <div class="plan-title">{{ plan.planName }}</div>
                  <!-- 计划日期 -->
                  <div class="plan-dates">
                    {{ formatDate(plan.startDate) }} 至 {{ formatDate(plan.endDate) }}
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else class="empty-state">
            <div class="empty-icon">📭</div>
            <div class="empty-text">暂无学习计划</div>
            <div class="empty-hint">家长还没有为您制定学习计划</div>
          </div>
        </div>
        
        <!-- 历史记录部分 -->
        <div v-if="!loadingPlans && plansByStatus.completed.length > 0" class="history-section">
          <div class="history-header">
            <span class="history-icon">📊</span>
            <span class="history-title">历史记录</span>
            <span class="history-count">(共{{ plansByStatus.completed.length }}个已完成计划)</span>
          </div>
          <div class="history-content">
            <div class="history-stats">
              <div class="history-stat-item">
                <div class="stat-value">{{ plansByStatus.completed.length }}</div>
                <div class="stat-label">已完成计划</div>
              </div>
              <div class="history-stat-item">
                <div class="stat-value">{{ getTotalDays(plansByStatus.completed) }}</div>
                <div class="stat-label">累计学习天数</div>
              </div>
              <div class="history-stat-item">
                <div class="stat-value">{{ getCompletedWithProof(plansByStatus.completed) }}</div>
                <div class="stat-label">有完成证明</div>
              </div>
            </div>
            <div class="history-list">
              <div
                v-for="plan in plansByStatus.completed"
                :key="plan.planId"
                class="history-item"
                @click="openPlanDetail(plan)"
              >
                <div class="history-item-icon">📅</div>
                <div class="history-item-content">
                  <div class="history-item-title">{{ plan.planName }}</div>
                  <div class="history-item-dates">
                    {{ formatDate(plan.startDate) }} 至 {{ formatDate(plan.endDate) }}
                  </div>
                  <div v-if="plan.goals" class="history-item-goals">
                    {{ plan.goals }}
                  </div>
                </div>
                <div class="history-item-actions">
                  <span v-if="plan.completionImage" class="proof-badge">✅ 有证明</span>
                  <span class="view-detail">查看详情 →</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 教师推送界面 -->
    <div v-if="currentTab === 'teacher'" class="teacher-container">
      <div class="teacher-card">
        <!-- 教师推送内容 -->
        <div class="teacher-content">
          <div v-if="loadingRecommendations" class="loading-container">
            <div class="loading-text">正在加载教师推送...</div>
          </div>
          <div v-else-if="teacherRecommendations.length === 0" class="empty-state">
            <div class="empty-icon">👩‍🏫</div>
            <div class="empty-text">暂无教师推送</div>
            <div class="empty-hint">老师还没有给你发送推荐或指导内容</div>
          </div>
          <div v-else class="recommendations-list">
            <div 
              v-for="item in teacherRecommendations" 
              :key="item.id" 
              class="recommendation-item"
              :class="{ 'unread': item.status === '0' }"
            >
              <div class="recommendation-header">
                <div class="recommendation-type">
                  <span v-if="item.type === 'recommendation'" class="type-badge recommendation">⭐ 每日推荐</span>
                  <span v-else class="type-badge guidance">✍️ 个性化指导</span>
                </div>
                <div class="recommendation-time">{{ formatDateTime(item.createTime) }}</div>
              </div>
              <div 
                class="recommendation-content" 
                v-html="item.content"
                @click="markAsRead(item.id)"
              ></div>
              <div v-if="item.resources" class="recommendation-resources">
                <div 
                  v-for="(resource, index) in parseResources(item.resources)" 
                  :key="index"
                  class="resource-item"
                  @click="openResource(resource)"
                  :title="'点击打开: ' + (resource.displayName || resource.fileName)"
                >
                  <span class="resource-icon">
                    {{ resource.type === 'courseware' ? '📄' : resource.type === 'picturebook' ? '📚' : '🎵' }}
                  </span>
                  <span class="resource-name">{{ resource.displayName || resource.fileName }}</span>
                  <span class="resource-size" v-if="resource.size">{{ formatFileSize(resource.size) }}</span>
                </div>
              </div>
              <div class="recommendation-footer">
                <span v-if="item.status === '0'" class="unread-badge">未读</span>
                <span v-else class="read-badge">已读</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>


    <!-- 计划详情模态框 -->
    <div v-if="showPlanDetail && selectedPlan" class="plan-detail-modal-overlay" @click.self="closePlanDetail">
      <div class="plan-detail-modal" @click.stop>
        <div class="plan-detail-header">
          <h3>📅 {{ selectedPlan.planName }}</h3>
          <button class="modal-close" @click="closePlanDetail">×</button>
        </div>
        <div class="plan-detail-body">
          <div class="plan-detail-info">
            <div class="plan-status-badge" :class="'status-' + selectedPlan.status">
              {{ selectedPlan.status === '0' ? '进行中' : selectedPlan.status === '1' ? '已完成' : '已取消' }}
            </div>
            <div class="plan-detail-dates">
              <span>📆 {{ formatDate(selectedPlan.startDate) }} 至 {{ formatDate(selectedPlan.endDate) }}</span>
            </div>
            <div v-if="selectedPlan.goals" class="plan-detail-goals">
              <strong>学习目标：</strong>
              <p>{{ selectedPlan.goals }}</p>
            </div>
            <div class="plan-actions" v-if="selectedPlan.status === '0'">
              <div class="image-upload-section">
                <label class="upload-image-btn">
                  <input 
                    type="file" 
                    accept="image/*" 
                    @change="handleImageSelect($event, selectedPlan.planId)"
                    style="display: none;"
                    ref="imageInput"
                  >
                  📷 上传完成证明
                </label>
                <div v-if="planImages[selectedPlan.planId]" class="image-preview">
                  <img 
                    :src="planImages[selectedPlan.planId].preview" 
                    alt="预览" 
                    class="preview-img"
                    @click="openImagePreview(planImages[selectedPlan.planId].preview)"
                  >
                  <button @click.stop="removeImage(selectedPlan.planId)" class="remove-image-btn">×</button>
                </div>
              </div>
              <button 
                class="complete-btn" 
                @click="completePlan(selectedPlan.planId)"
                :disabled="completingPlanId === selectedPlan.planId"
              >
                {{ completingPlanId === selectedPlan.planId ? '完成中...' : '✅ 完成计划' }}
              </button>
            </div>
            <!-- 完成证明显示 -->
            <div v-if="selectedPlan.status === '1' && selectedPlan.completionImage" class="completion-proof-section">
              <strong>✅ 完成证明：</strong>
              <div class="completion-image-wrapper">
                <img 
                  :src="getImageUrl(selectedPlan.completionImage)" 
                  alt="完成证明" 
                  class="completion-image-thumb"
                  @click="openImagePreview(getImageUrl(selectedPlan.completionImage))"
                >
                <button class="view-proof-btn" @click="openImagePreview(getImageUrl(selectedPlan.completionImage))">
                  👁️ 查看大图
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <div v-if="previewImageUrl" class="image-preview-modal-overlay" @click="closeImagePreview">
      <div class="image-preview-modal" @click.stop>
        <div class="image-preview-header">
          <h3>图片预览</h3>
          <button class="image-preview-close" @click="closeImagePreview">×</button>
        </div>
        <div class="image-preview-body">
          <img :src="previewImageUrl" alt="预览图片" class="image-preview-large">
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'StudyPlanLearning',
  data() {
    return {
      currentTab: 'plans',
      studyPlans: [],
      loadingPlans: false,
      showPlanDetail: false,
      selectedPlan: null,
      planImages: {}, // 存储每个计划选择的图片 { planId: { file, preview } }
      completingPlanId: null, // 正在完成的计划ID
      previewImageUrl: null, // 预览图片URL
      teacherRecommendations: [], // 教师推送列表
      loadingRecommendations: false // 加载教师推送状态
    };
  },
  watch: {
    currentTab(newTab) {
      if (newTab === 'teacher') {
        this.loadTeacherRecommendations();
      }
    }
  },
  mounted() {
    this.loadStudyPlans();
    if (this.currentTab === 'teacher') {
      this.loadTeacherRecommendations();
    }
  },
  computed: {
    plansByStatus() {
      const inProgress = this.studyPlans.filter(plan => plan.status === '0');
      const completed = this.studyPlans.filter(plan => plan.status === '1');
      return {
        inProgress,
        completed
      };
    }
  },
  methods: {
    goBack() {
      this.$router.push('/');
    },
    
    async loadStudyPlans() {
      this.loadingPlans = true;
      try {
        const response = await childEnglishApi.getChildStudyPlans();
        if (response.code === 200 && response.data) {
          this.studyPlans = response.data;
        } else {
          this.studyPlans = [];
        }
      } catch (error) {
        console.error('获取学习计划失败:', error);
        this.studyPlans = [];
      } finally {
        this.loadingPlans = false;
      }
    },
    
    openPlanDetail(plan) {
      this.selectedPlan = plan;
      this.showPlanDetail = true;
    },
    
    closePlanDetail() {
      this.showPlanDetail = false;
      this.selectedPlan = null;
    },
    
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`;
    },
    
    // 获取计划渐变样式
    getPlanGradientStyle(plan) {
      const colors = [
        ['#667eea', '#764ba2'],
        ['#f093fb', '#f5576c'],
        ['#4facfe', '#00f2fe'],
        ['#43e97b', '#38f9d7'],
        ['#fa709a', '#fee140'],
        ['#30cfd0', '#330867']
      ];
      const index = plan.planId ? (plan.planId % colors.length) : 0;
      return {
        background: `linear-gradient(135deg, ${colors[index][0]} 0%, ${colors[index][1]} 100%)`
      };
    },
    
    // 处理图片选择
    handleImageSelect(event, planId) {
      const file = event.target.files[0];
      if (!file) return;
      
      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        alert('请选择图片文件');
        return;
      }
      
      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        alert('图片大小不能超过5MB');
        return;
      }
      
      // 创建预览
      const reader = new FileReader();
      reader.onload = (e) => {
        this.planImages = {
          ...this.planImages,
          [planId]: {
            file: file,
            preview: e.target.result
          }
        };
      };
      reader.readAsDataURL(file);
    },
    
    // 移除图片
    removeImage(planId) {
      delete this.planImages[planId];
      this.planImages = { ...this.planImages };
    },
    
    // 完成计划
    async completePlan(planId) {
      if (!confirm('确定要完成这个学习计划吗？')) {
        return;
      }
      
      this.completingPlanId = planId;
      const imageData = this.planImages[planId];
      
      try {
        const response = await childEnglishApi.completeStudyPlan(planId, imageData ? imageData.file : null);
        
        if (response.code === 200) {
          alert('学习计划已完成！');
          // 刷新计划列表
          await this.loadStudyPlans();
          // 关闭详情模态框
          this.closePlanDetail();
          // 清除图片
          delete this.planImages[planId];
          this.planImages = { ...this.planImages };
        } else {
          alert('完成计划失败：' + (response.message || '未知错误'));
        }
      } catch (error) {
        console.error('完成计划失败:', error);
        alert('完成计划失败：' + (error.response?.data?.message || error.message || '网络错误'));
      } finally {
        this.completingPlanId = null;
      }
    },
    
    // 获取图片URL
    getImageUrl(imagePath) {
      if (!imagePath) return '';
      // 如果是相对路径，添加API基础URL
      if (imagePath.startsWith('/')) {
        const apiBaseUrl = window.location.origin.replace(':5173', ':8080');
        return `${apiBaseUrl}${imagePath}`;
      }
      return imagePath;
    },
    
    // 打开图片预览
    openImagePreview(imageUrl) {
      this.previewImageUrl = imageUrl;
    },
    
    // 关闭图片预览
    closeImagePreview() {
      this.previewImageUrl = null;
    },

    // 加载教师推送内容
    async loadTeacherRecommendations() {
      this.loadingRecommendations = true;
      try {
        // 获取当前学生ID（从多个可能的来源获取）
        let studentId = null;
        
        // 方式1: 从sessionStorage获取
        const userStr = sessionStorage.getItem('user');
        if (userStr) {
          try {
            const user = JSON.parse(userStr);
            studentId = user.userId || user.id || user.user_id;
            console.log('从sessionStorage获取用户信息:', user);
          } catch (e) {
            console.warn('解析sessionStorage用户信息失败:', e);
          }
        }
        
        // 方式2: 如果还没有，尝试从localStorage获取
        if (!studentId) {
          const localUserStr = localStorage.getItem('user');
          if (localUserStr) {
            try {
              const localUser = JSON.parse(localUserStr);
              studentId = localUser.userId || localUser.id || localUser.user_id;
              console.log('从localStorage获取用户信息:', localUser);
            } catch (e) {
              console.warn('解析localStorage用户信息失败:', e);
            }
          }
        }
        
        // 方式3: 如果还没有，尝试从API获取当前用户信息
        if (!studentId) {
          try {
            const userInfoResponse = await childEnglishApi.getUserInfo();
            if (userInfoResponse && userInfoResponse.code === 200 && userInfoResponse.data) {
              const userInfo = userInfoResponse.data.user || userInfoResponse.data;
              studentId = userInfo.userId || userInfo.id || userInfo.user_id;
              console.log('从API获取用户信息:', userInfo);
            }
          } catch (e) {
            console.warn('从API获取用户信息失败:', e);
          }
        }
        
        console.log('最终获取的学生ID:', studentId);
        
        if (!studentId) {
          console.warn('无法获取学生ID，请检查登录状态');
          this.teacherRecommendations = [];
          return;
        }

        // 获取所有类型的推荐和指导（不传type参数）
        const response = await childEnglishApi.getStudentRecommendations(studentId);
        console.log('获取教师推送API响应:', response);
        
        if (response && response.code === 200 && response.data) {
          console.log('教师推送数据:', response.data);
          console.log('推送数量:', response.data.length);
          
          // 打印每个推送的类型，用于调试
          if (response.data && response.data.length > 0) {
            response.data.forEach((item, index) => {
              console.log(`推送 ${index + 1}: id=${item.id}, type=${item.type}, studentId=${item.studentId}`);
            });
          }
          
          // 确保所有类型都被包含（包括recommendation和guidance）
          this.teacherRecommendations = Array.isArray(response.data) ? response.data : [];
        } else {
          console.warn('获取教师推送失败，响应:', response);
          this.teacherRecommendations = [];
        }
      } catch (error) {
        console.error('获取教师推送失败:', error);
        console.error('错误详情:', error.response || error.message);
        this.teacherRecommendations = [];
      } finally {
        this.loadingRecommendations = false;
      }
    },

    // 标记为已读
    async markAsRead(id) {
      try {
        await childEnglishApi.markRecommendationAsRead(id);
        // 更新本地状态
        const item = this.teacherRecommendations.find(r => r.id === id);
        if (item) {
          item.status = '1';
          item.readTime = new Date().toISOString();
        }
      } catch (error) {
        console.error('标记已读失败:', error);
      }
    },

    // 解析资源JSON
    parseResources(resourcesJson) {
      if (!resourcesJson) return [];
      try {
        return JSON.parse(resourcesJson);
      } catch (e) {
        console.error('解析资源失败:', e);
        return [];
      }
    },

    // 格式化日期时间
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '';
      const date = new Date(dateTimeStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },

    // 打开资源（下载或预览）
    openResource(resource) {
      if (!resource || !resource.fileName) {
        console.warn('资源信息不完整:', resource);
        return;
      }

      // 构建文件URL
      const baseUrl = childEnglishApi.getCurrentServer() || 'http://localhost:8080';
      const fileUrl = `${baseUrl}/file/download/${encodeURIComponent(resource.fileName)}`;

      // 在新窗口打开或下载
      window.open(fileUrl, '_blank');
    },

    // 格式化文件大小
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return '';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
    },
    
    // 计算总学习天数
    getTotalDays(plans) {
      let totalDays = 0;
      plans.forEach(plan => {
        const startDate = new Date(plan.startDate);
        const endDate = new Date(plan.endDate);
        const days = Math.ceil((endDate - startDate) / (1000 * 60 * 60 * 24)) + 1;
        totalDays += days;
      });
      return totalDays;
    },
    
    // 获取有完成证明的计划数量
    getCompletedWithProof(plans) {
      return plans.filter(plan => plan.completionImage).length;
    }
  },
  async mounted() {
    await this.loadStudyPlans();
  }
};
</script>

<style scoped>
.study-plan-learning {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
}

.back-btn {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 10px;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateX(-5px);
}

.page-header h1 {
  margin: 0;
  color: white;
  font-size: 28px;
  font-weight: 600;
  flex: 1;
}

/* 标签页导航 */
.tabs-nav {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
}

.tab-btn {
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 10px;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.tab-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.tab-btn.active {
  background: white;
  color: #667eea;
  border-color: white;
}

/* 计划容器 */
.plans-container,
.teacher-container {
  max-width: 1400px;
  margin: 0 auto;
}

.plans-card,
.teacher-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  min-height: 500px;
}

/* 教师推送内容 */
.teacher-content {
  margin-bottom: 40px;
}

/* 历史记录部分 */
.history-section {
  margin-top: 40px;
  padding-top: 30px;
  border-top: 2px solid #e0e0e0;
}

.history-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding: 15px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.history-icon {
  font-size: 24px;
}

.history-title {
  flex: 1;
}

.history-content {
  min-height: 200px;
}

.history-empty {
  padding: 40px 20px;
}

.history-count {
  margin-left: auto;
  font-size: 14px;
  opacity: 0.9;
}

/* 历史记录统计 */
.history-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
}

.history-stat-item {
  text-align: center;
  padding: 15px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.history-stat-item .stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 8px;
}

.history-stat-item .stat-label {
  font-size: 14px;
  color: #7f8c8d;
}

/* 历史记录列表 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.history-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

.history-item-icon {
  font-size: 32px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f4ff;
  border-radius: 10px;
  flex-shrink: 0;
}

.history-item-content {
  flex: 1;
  min-width: 0;
}

.history-item-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.history-item-dates {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.history-item-goals {
  font-size: 13px;
  color: #5d6d7e;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-item-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  flex-shrink: 0;
}

.proof-badge {
  padding: 4px 10px;
  background: #d4edda;
  color: #155724;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.view-detail {
  font-size: 14px;
  color: #667eea;
  font-weight: 500;
}

/* 加载状态 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.loading-text {
  color: #7f8c8d;
  font-size: 16px;
}

/* 计划内容 */
.plans-content {
  padding: 20px 0;
}

/* 状态分组 */
.status-section {
  margin-bottom: 40px;
}

.status-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 20px;
  border-radius: 10px;
  margin-bottom: 20px;
  font-weight: 600;
  font-size: 18px;
}

.status-in-progress-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.status-completed-header {
  background: linear-gradient(135deg, #27ae60 0%, #229954 100%);
  color: white;
}

.status-icon {
  font-size: 24px;
}

.status-title {
  flex: 1;
}

.status-count {
  opacity: 0.9;
  font-size: 14px;
}

/* 计划网格 */
.plans-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.plan-item {
  cursor: pointer;
  transition: all 0.3s ease;
}

.plan-item:hover {
  transform: translateY(-5px);
}

.plan-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 3/4;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.cover-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.cover-icon {
  font-size: 48px;
  color: white;
  opacity: 0.9;
}

.status-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  color: white;
}

.status-in-progress {
  background: rgba(102, 126, 234, 0.9);
}

.status-completed {
  background: rgba(39, 174, 96, 0.9);
}

.plan-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.plan-dates {
  font-size: 12px;
  color: #7f8c8d;
}

.plan-item.completed .plan-title {
  opacity: 0.7;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #2c3e50;
}

.empty-hint {
  font-size: 14px;
  color: #7f8c8d;
}

/* 计划详情模态框 */
.plan-detail-modal-overlay {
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

.plan-detail-modal {
  background: white;
  border-radius: 15px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.plan-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #e0e0e0;
}

.plan-detail-header h3 {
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

.plan-detail-body {
  padding: 25px;
}

.plan-detail-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-status-badge {
  padding: 6px 14px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  display: inline-block;
  width: fit-content;
}

.plan-status-badge.status-0 {
  background: #d1ecf1;
  color: #0c5460;
}

.plan-status-badge.status-1 {
  background: #d4edda;
  color: #155724;
}

.plan-status-badge.status-2 {
  background: #f8d7da;
  color: #721c24;
}

.plan-detail-dates {
  color: #7f8c8d;
  font-size: 14px;
}

.plan-detail-goals {
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
}

.plan-detail-goals strong {
  color: #2c3e50;
  font-size: 14px;
}

.plan-detail-goals p {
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

.completion-proof-section {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px solid #27ae60;
}

.completion-proof-section strong {
  color: #27ae60;
  font-size: 14px;
  display: block;
  margin-bottom: 10px;
}

.completion-image-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-top: 10px;
}

.completion-image-thumb {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #27ae60;
  cursor: pointer;
  transition: all 0.3s ease;
}

.completion-image-thumb:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(39, 174, 96, 0.3);
}

.view-proof-btn {
  padding: 8px 16px;
  background: #27ae60;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.view-proof-btn:hover {
  background: #229954;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(39, 174, 96, 0.3);
}

/* 图片预览模态框 */
.image-preview-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  backdrop-filter: blur(5px);
  animation: fadeIn 0.3s ease;
}

.image-preview-modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 900px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: slideUp 0.3s ease;
}

.image-preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.image-preview-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
}

.image-preview-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.image-preview-close:hover {
  background: #e74c3c;
  color: white;
  transform: rotate(90deg);
}

.image-preview-body {
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: auto;
  flex: 1;
  background: #f8f9fa;
}

.image-preview-large {
  max-width: 100%;
  max-height: calc(90vh - 100px);
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  cursor: zoom-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(30px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

/* 教师推送样式 */
.teacher-container {
  padding: 20px;
}

.teacher-card {
  background: white;
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.recommendation-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  border-left: 4px solid #667eea;
  transition: all 0.3s ease;
}

.recommendation-item.unread {
  background: #fff5f5;
  border-left-color: #e74c3c;
  box-shadow: 0 2px 10px rgba(231, 76, 60, 0.1);
}

.recommendation-item:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.recommendation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.recommendation-type {
  display: flex;
  align-items: center;
}

.type-badge {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  color: white;
}

.type-badge.recommendation {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.type-badge.guidance {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.recommendation-time {
  font-size: 12px;
  color: #7f8c8d;
}

.recommendation-content {
  margin-bottom: 15px;
  line-height: 1.8;
  color: #2c3e50;
  word-break: break-word;
}

.recommendation-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 10px 0;
}

.recommendation-content :deep(a) {
  color: #667eea;
  text-decoration: none;
}

.recommendation-content :deep(a:hover) {
  text-decoration: underline;
}

.recommendation-resources {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: white;
  border-radius: 6px;
  font-size: 14px;
  color: #2c3e50;
  cursor: pointer;
  transition: all 0.3s ease;
}

.resource-item:hover {
  background: #e9ecef;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.resource-icon {
  font-size: 16px;
}

.resource-name {
  flex: 1;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #667eea;
  text-decoration: underline;
}

.resource-size {
  font-size: 12px;
  color: #7f8c8d;
  margin-left: auto;
}

.recommendation-footer {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}

.unread-badge {
  padding: 4px 10px;
  background: #e74c3c;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.read-badge {
  padding: 4px 10px;
  background: #27ae60;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.loading-container {
  text-align: center;
  padding: 60px 20px;
}

.loading-text {
  font-size: 16px;
  color: #7f8c8d;
}

@media (max-width: 768px) {
  .plans-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 15px;
  }
  
  .plan-detail-modal {
    width: 95%;
  }

  .recommendation-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .recommendation-resources {
    flex-direction: column;
  }
}
</style>

