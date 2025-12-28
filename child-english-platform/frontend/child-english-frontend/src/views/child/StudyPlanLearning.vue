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
        
        <div v-else class="plans-content">
          <div v-if="tasks.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <div class="empty-text">暂无学习任务</div>
            <div class="empty-hint">家长还没有为您制定每日任务</div>
          </div>

          <div v-else class="plan-content-grid">
            <div class="tasks-section" style="grid-column: 1 / -1;">
              <div class="tasks-header" style="margin-bottom: 12px;">
                <h3 style="cursor: pointer;" @click="statsExpanded = !statsExpanded">📈 统计（点击{{ statsExpanded ? '收起' : '展开' }}）</h3>
                <button class="filter-btn" @click="statsExpanded = !statsExpanded">{{ statsExpanded ? '收起' : '展开' }}</button>
              </div>

              <div v-if="statsExpanded" class="settings-grid" style="margin-bottom: 12px;">
                <div class="setting-item">
                  <label>时间范围</label>
                  <input v-if="statsMode === 'day'" type="date" v-model="statsDay" class="time-input">
                  <input v-else-if="statsMode === 'week'" type="week" v-model="statsWeek" class="time-input">
                  <input v-else type="month" v-model="statsMonth" class="time-input">
                  <div class="setting-value">{{ statsRangeLabel }}</div>
                </div>
                <div class="setting-item">
                  <label>统计周期</label>
                  <div class="tasks-filter" style="justify-content: flex-start;">
                    <button class="filter-btn" :class="{ active: statsMode === 'day' }" @click="statsMode = 'day'">今日</button>
                    <button class="filter-btn" :class="{ active: statsMode === 'week' }" @click="statsMode = 'week'">按周</button>
                    <button class="filter-btn" :class="{ active: statsMode === 'month' }" @click="statsMode = 'month'">按月</button>
                  </div>
                </div>
              </div>

              <div v-if="statsExpanded" class="overview-stats" style="margin-bottom: 0;">
                <div class="overview-stat">
                  <div class="stat-icon">🧾</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ statsSummary.total }}</div>
                    <div class="stat-label">任务总数</div>
                  </div>
                </div>
                <div class="overview-stat">
                  <div class="stat-icon">⏳</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ statsSummary.pending }}</div>
                    <div class="stat-label">待完成</div>
                  </div>
                </div>
                <div class="overview-stat">
                  <div class="stat-icon">✅</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ statsSummary.completed }}</div>
                    <div class="stat-label">已完成</div>
                  </div>
                </div>
                <div class="overview-stat">
                  <div class="stat-icon">📊</div>
                  <div class="stat-info">
                    <div class="stat-value">{{ statsSummary.completionRate }}%</div>
                    <div class="stat-label">完成率</div>
                  </div>
                </div>
              </div>
            </div>

            <div class="calendar-section">
              <div class="calendar-header">
                <button class="calendar-nav-btn" @click="previousMonth">←</button>
                <h3>{{ currentMonthYear }}</h3>
                <button class="calendar-nav-btn" @click="nextMonth">→</button>
              </div>
              <div class="calendar-grid">
                <div class="calendar-weekday" v-for="day in weekdays" :key="day">{{ day }}</div>
                <div
                  v-for="(date, index) in calendarDays"
                  :key="index"
                  class="calendar-day"
                  :class="{
                    'other-month': date.otherMonth,
                    'today': date.isToday,
                    'selected': date.dateStr === selectedDate,
                    'has-task': date.hasTask,
                    'completed': date.completed
                  }"
                  @click="selectDate(date)"
                >
                  <span class="day-number">{{ date.day }}</span>
                  <div v-if="date.hasTask" class="day-indicator">
                    <span v-if="date.completed" class="completed-dot">✓</span>
                    <span v-else class="task-dot">•</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="tasks-section">
              <div class="tasks-header">
                <h3>📝 {{ selectedDateLabel }}任务</h3>
                <div class="tasks-filter">
                  <button
                    v-for="filter in taskFilters"
                    :key="filter.value"
                    class="filter-btn"
                    :class="{ active: selectedFilter === filter.value }"
                    @click="selectedFilter = filter.value"
                  >
                    {{ filter.label }}
                  </button>
                </div>
              </div>

              <div class="tasks-list">
                <div
                  v-for="task in filteredTasks"
                  :key="task.planId"
                  class="task-item"
                  :class="{ completed: task.status === '1' }"
                  @click="openPlanDetail(task)"
                >
                  <div class="task-checkbox">
                    <span v-if="task.status === '1'" class="check-icon">✓</span>
                  </div>
                  <div class="task-content">
                    <div class="task-title">{{ task.planName }}</div>
                    <div class="task-meta">
                      <span class="task-module">{{ formatModule(task.module) }}</span>
                      <span class="task-time">{{ (task.duration || 15) }}分钟</span>
                    </div>
                  </div>
                  <div class="task-actions">
                    <span class="view-detail">完成/上传证明 →</span>
                  </div>
                </div>

                <div v-if="filteredTasks.length === 0" class="empty-tasks">
                  <div class="empty-icon">📭</div>
                  <p>暂无任务</p>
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
              ></div>
              <div v-if="parseResources(item.resources).length > 0" class="recommendation-resources">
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
                <button
                  v-if="item.status === '0'"
                  class="mark-read-btn"
                  @click.stop="markAsRead(item.id)"
                >
                  确认已读
                </button>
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
import { showAlert, showConfirm } from '@/services/dialogService';

export default {
  name: 'StudyPlanLearning',
  data() {
    return {
      currentTab: 'plans',
      tasks: [],
      loadingPlans: false,
      showPlanDetail: false,
      selectedPlan: null,
      planImages: {}, // 存储每个计划选择的图片 { planId: { file, preview } }
      completingPlanId: null, // 正在完成的计划ID
      previewImageUrl: null, // 预览图片URL
      teacherRecommendations: [], // 教师推送列表
      loadingRecommendations: false, // 加载教师推送状态
      statsExpanded: false,
      statsMode: 'day',
      statsDay: new Date().toISOString().split('T')[0],
      statsWeek: '',
      statsMonth: '',
      currentDate: new Date(),
      selectedDate: new Date().toISOString().split('T')[0],
      weekdays: ['日', '一', '二', '三', '四', '五', '六'],
      selectedFilter: 'all',
      taskFilters: [
        { label: '全部', value: 'all' },
        { label: '待完成', value: 'pending' },
        { label: '已完成', value: 'completed' }
      ]
    };
  },
  watch: {
    currentTab(newTab) {
      if (newTab === 'teacher') {
        this.loadTeacherRecommendations();
      }
    },
    statsMode(newVal) {
      if (newVal === 'week' && !this.statsWeek) {
        this.statsWeek = this.getIsoWeekString(this.todayStr);
      }
      if (newVal === 'month' && !this.statsMonth) {
        this.statsMonth = this.todayStr.slice(0, 7);
      }
      if (newVal === 'day' && !this.statsDay) {
        this.statsDay = this.todayStr;
      }
    }
  },
  computed: {
    todayStr() {
      return new Date().toISOString().split('T')[0];
    },
    selectedDateLabel() {
      if (!this.selectedDate) return '';
      if (this.selectedDate === this.todayStr) return '今日';
      const [y, m, d] = this.selectedDate.split('-');
      return `${y}年${m}月${d}日`;
    },
    currentMonthYear() {
      return `${this.currentDate.getFullYear()}年${this.currentDate.getMonth() + 1}月`;
    },
    calendarDays() {
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth();
      const firstDay = new Date(year, month, 1);
      const lastDay = new Date(year, month + 1, 0);
      const days = [];

      const prevMonthLastDay = new Date(year, month, 0).getDate();
      const firstDayWeekday = firstDay.getDay();
      for (let i = firstDayWeekday - 1; i >= 0; i--) {
        const day = prevMonthLastDay - i;
        const fullDate = new Date(year, month - 1, day);
        const dateStr = `${fullDate.getFullYear()}-${String(fullDate.getMonth() + 1).padStart(2, '0')}-${String(fullDate.getDate()).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.startDate === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: true,
          isToday: false,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.status === '1') : false
        });
      }

      const today = new Date();
      for (let day = 1; day <= lastDay.getDate(); day++) {
        const fullDate = new Date(year, month, day);
        const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.startDate === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: false,
          isToday: today.getFullYear() === year && today.getMonth() === month && today.getDate() === day,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.status === '1') : false
        });
      }

      const remainingDays = 42 - days.length;
      for (let day = 1; day <= remainingDays; day++) {
        const fullDate = new Date(year, month + 1, day);
        const dateStr = `${fullDate.getFullYear()}-${String(fullDate.getMonth() + 1).padStart(2, '0')}-${String(fullDate.getDate()).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.startDate === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: true,
          isToday: false,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.status === '1') : false
        });
      }

      return days;
    },
    filteredTasks() {
      let filtered = this.tasks.filter(t => t.startDate === this.selectedDate);
      if (this.selectedFilter === 'completed') {
        filtered = filtered.filter(t => t.status === '1');
      } else if (this.selectedFilter === 'pending') {
        filtered = filtered.filter(t => t.status !== '1');
      }
      return filtered;
    },
    statsRange() {
      if (this.statsMode === 'day') {
        const d = this.statsDay || this.todayStr;
        return { start: d, end: d };
      }
      if (this.statsMode === 'week') {
        const weekStr = this.statsWeek || this.getIsoWeekString(this.todayStr);
        const start = this.getWeekStartDateFromIsoWeek(weekStr);
        const end = this.addDays(start, 6);
        return { start, end };
      }
      const monthStr = this.statsMonth || this.todayStr.slice(0, 7);
      const start = `${monthStr}-01`;
      const end = this.getMonthEndDate(monthStr);
      return { start, end };
    },
    statsRangeLabel() {
      const { start, end } = this.statsRange;
      if (start === end) return start;
      return `${start} 至 ${end}`;
    },
    statsSummary() {
      const { start, end } = this.statsRange;
      const totalTasks = this.tasks.filter(t => t.startDate && t.startDate >= start && t.startDate <= end);
      const total = totalTasks.length;
      const completed = totalTasks.filter(t => t.status === '1').length;
      const pending = total - completed;
      const completionRate = total > 0 ? Math.round((completed / total) * 100) : 0;
      return { total, pending, completed, completionRate };
    }
  },
  methods: {
    getIsoWeekString(dateStr) {
      const d = new Date(dateStr);
      const tmp = new Date(Date.UTC(d.getFullYear(), d.getMonth(), d.getDate()));
      const dayNum = tmp.getUTCDay() || 7;
      tmp.setUTCDate(tmp.getUTCDate() + 4 - dayNum);
      const yearStart = new Date(Date.UTC(tmp.getUTCFullYear(), 0, 1));
      const weekNo = Math.ceil((((tmp - yearStart) / 86400000) + 1) / 7);
      return `${tmp.getUTCFullYear()}-W${String(weekNo).padStart(2, '0')}`;
    },
    getWeekStartDateFromIsoWeek(isoWeekStr) {
      const match = String(isoWeekStr || '').match(/^(\d{4})-W(\d{2})$/);
      if (!match) {
        return this.todayStr;
      }
      const year = Number(match[1]);
      const week = Number(match[2]);
      const simple = new Date(Date.UTC(year, 0, 1 + (week - 1) * 7));
      const dow = simple.getUTCDay();
      const isoWeekStart = new Date(simple);
      if (dow <= 4) {
        isoWeekStart.setUTCDate(simple.getUTCDate() - (dow === 0 ? 6 : dow - 1));
      } else {
        isoWeekStart.setUTCDate(simple.getUTCDate() + (8 - dow));
      }
      return `${isoWeekStart.getUTCFullYear()}-${String(isoWeekStart.getUTCMonth() + 1).padStart(2, '0')}-${String(isoWeekStart.getUTCDate()).padStart(2, '0')}`;
    },
    addDays(dateStr, days) {
      const d = new Date(dateStr);
      if (Number.isNaN(d.getTime())) return dateStr;
      d.setDate(d.getDate() + Number(days || 0));
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    },
    getMonthEndDate(monthStr) {
      const match = String(monthStr || '').match(/^(\d{4})-(\d{2})$/);
      if (!match) return this.todayStr;
      const year = Number(match[1]);
      const month = Number(match[2]);
      const lastDay = new Date(year, month, 0);
      return `${lastDay.getFullYear()}-${String(lastDay.getMonth() + 1).padStart(2, '0')}-${String(lastDay.getDate()).padStart(2, '0')}`;
    },
    goBack() {
      this.$router.push('/');
    },
    
    async loadStudyPlans() {
      this.loadingPlans = true;
      try {
        const response = await childEnglishApi.getChildStudyPlans();
        if (response.code === 200 && response.data) {
          this.tasks = Array.isArray(response.data) ? response.data : [];
        } else {
          this.tasks = [];
        }
      } catch (error) {
        console.error('获取学习计划失败:', error);
        this.tasks = [];
      } finally {
        this.loadingPlans = false;
      }
    },

    previousMonth() {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() - 1, 1);
    },
    nextMonth() {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() + 1, 1);
    },
    selectDate(date) {
      if (!date || !date.fullDate || !date.dateStr) return;
      this.selectedDate = date.dateStr;
      this.currentDate = new Date(date.fullDate.getFullYear(), date.fullDate.getMonth(), 1);
    },

    formatModule(module) {
      const map = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏',
        other: '其他'
      };
      return map[module] || module || '其他';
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
        showAlert({ title: '提示', message: '请选择图片文件', variant: 'warning' });
        return;
      }
      
      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        showAlert({ title: '提示', message: '图片大小不能超过5MB', variant: 'warning' });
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
      const ok = await showConfirm({
        title: '完成学习计划',
        message: '确定要完成这个学习计划吗？',
        confirmText: '完成',
        cancelText: '取消',
        variant: 'warning'
      });
      if (!ok) return;
      
      this.completingPlanId = planId;
      const imageData = this.planImages[planId];
      
      try {
        const response = await childEnglishApi.completeStudyPlan(planId, imageData ? imageData.file : null);
        
        if (response.code === 200) {
          await showAlert({ title: '成功', message: '学习计划已完成！', variant: 'success' });
          // 刷新计划列表
          await this.loadStudyPlans();
          // 关闭详情模态框
          this.closePlanDetail();
          // 清除图片
          delete this.planImages[planId];
          this.planImages = { ...this.planImages };
        } else {
          await showAlert({
            title: '操作失败',
            message: '完成计划失败：' + (response.message || '未知错误'),
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('完成计划失败:', error);
        await showAlert({
          title: '操作失败',
          message: '完成计划失败：' + (error.response?.data?.message || error.message || '网络错误'),
          variant: 'error'
        });
      } finally {
        this.completingPlanId = null;
      }
    },
    
    // 获取图片URL
    getImageUrl(imagePath) {
      if (!imagePath) return '';
      // 如果是相对路径，添加API基础URL
      if (imagePath.startsWith('/')) {
        const apiBaseUrl = childEnglishApi?.getCurrentServer?.() || window.location.origin;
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
        const item = this.teacherRecommendations.find(r => r.id === id);
        if (item && item.status !== '0') {
          return;
        }
        await childEnglishApi.markRecommendationAsRead(id);
        // 更新本地状态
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
        if (Array.isArray(resourcesJson)) {
          return resourcesJson;
        }
        if (typeof resourcesJson === 'object') {
          return [resourcesJson];
        }
        if (typeof resourcesJson === 'string') {
          const trimmed = resourcesJson.trim();
          if (!trimmed || trimmed === '[]') return [];
          const parsed = JSON.parse(trimmed);
          return Array.isArray(parsed) ? parsed : (parsed ? [parsed] : []);
        }
        return [];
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
    this.statsWeek = this.getIsoWeekString(this.todayStr);
    this.statsMonth = this.todayStr.slice(0, 7);

    await this.loadStudyPlans();
    if (this.currentTab === 'teacher') {
      await this.loadTeacherRecommendations();
    }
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

/* 日历与任务（我的计划） */
.plan-content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 25px;
  margin-top: 10px;
}

.calendar-section,
.tasks-section {
  background: white;
  border-radius: 15px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
}

.calendar-nav-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f0f4ff;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 700;
  color: #667eea;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.calendar-weekday {
  text-align: center;
  font-size: 12px;
  color: #7f8c8d;
  padding: 6px 0;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.calendar-day:hover {
  border-color: #667eea;
  background: #f8f9fa;
}

.calendar-day.other-month {
  opacity: 0.3;
}

.calendar-day.today {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.12);
  font-weight: 600;
}

.calendar-day.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.18);
  box-shadow: 0 2px 10px rgba(102, 126, 234, 0.18);
}

.calendar-day.has-task {
  border-color: #27ae60;
}

.calendar-day.completed {
  background: #d4edda;
}

.day-number {
  font-size: 14px;
  color: #2c3e50;
}

.day-indicator {
  position: absolute;
  bottom: 6px;
  font-size: 12px;
  color: #667eea;
}

.tasks-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
}

.tasks-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
}

.tasks-filter {
  display: flex;
  gap: 8px;
}

.filter-btn {
  padding: 6px 12px;
  border: 2px solid #e0e0e0;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
}

.filter-btn.active {
  border-color: #667eea;
  background: #667eea;
  color: white;
}

 .settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
 }

 .setting-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
 }

 .setting-item label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 13px;
 }

 .setting-value {
  color: #667eea;
  font-size: 12px;
  font-weight: 600;
 }

 .time-input {
  padding: 10px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 14px;
  color: #2c3e50;
  background: white;
 }

 .overview-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 25px;
 }

 .overview-stat {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
 }

 .stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #f0f4ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
 }

 .stat-info {
  flex: 1;
 }

 .stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1.1;
 }

 .stat-label {
  font-size: 12px;
  color: #7f8c8d;
  margin-top: 4px;
 }

.tasks-list {
  min-height: 240px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #f8f9fa;
}

.task-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 10px rgba(102, 126, 234, 0.12);
}

.task-item.completed {
  background: #e8f5e9;
  opacity: 0.9;
}

.task-checkbox {
  width: 22px;
  height: 22px;
  border: 2px solid #667eea;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.check-icon {
  color: #27ae60;
  font-weight: 800;
}

.task-content {
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: 15px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #7f8c8d;
}

.task-actions {
  font-size: 12px;
  color: #667eea;
  font-weight: 600;
  flex-shrink: 0;
}

.empty-tasks {
  text-align: center;
  padding: 30px 10px;
  color: #7f8c8d;
}

@media (max-width: 900px) {
  .plan-content-grid {
    grid-template-columns: 1fr;
  }
}

/* 教师推送内容 */
.teacher-content {
  margin-bottom: 40px;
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

