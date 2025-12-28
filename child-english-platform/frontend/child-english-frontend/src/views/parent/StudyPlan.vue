<template>
  <div class="study-plan">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📅 学习计划</h1>
      <div class="header-actions">
        <button class="action-btn create-btn" @click="openAddTaskModal">
          ➕ 创建任务
        </button>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <!-- 当前计划概览 -->
      <div class="plan-overview">
        <div class="overview-header">
          <div class="overview-title-section">
            <h2>📊 当前计划概览</h2>
            <div v-if="currentPlan.name && currentPlan.name !== '暂无计划' && currentPlan.name !== '加载失败'" class="current-plan-name">
              {{ currentPlan.name }}
            </div>
          </div>
          <div class="plan-selector">
            <label>选择孩子：</label>
            <select v-model="selectedChildId" class="child-select" :disabled="children.length === 0" @change="onChildChange">
              <option v-if="children.length === 0" value="">暂无孩子</option>
              <option v-for="child in children" :key="child.id" :value="child.id">
                {{ getChildDisplayName(child) }}
              </option>
            </select>
            <span v-if="children.length === 0" class="no-children-hint">（请先关联孩子）</span>
            <span v-else class="children-count">（共{{ children.length }}个孩子）</span>
          </div>
        </div>

        <div class="plan-statistics">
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

          <div v-if="statsExpanded" class="overview-stats">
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
        
        <div class="overview-stats">
          <div class="overview-stat">
            <div class="stat-icon">📅</div>
            <div class="stat-info">
              <div class="stat-value">{{ currentPlan.duration }}天</div>
              <div class="stat-label">计划周期</div>
            </div>
          </div>
          <div class="overview-stat">
            <div class="stat-icon">✅</div>
            <div class="stat-info">
              <div class="stat-value">{{ currentPlan.completedTasks }}/{{ currentPlan.totalTasks }}</div>
              <div class="stat-label">已完成任务</div>
            </div>
          </div>
          <div class="overview-stat">
            <div class="stat-icon">📈</div>
            <div class="stat-info">
              <div class="stat-value">{{ currentPlan.completionRate }}%</div>
              <div class="stat-label">完成率</div>
            </div>
          </div>
          <div class="overview-stat">
            <div class="stat-icon">🔥</div>
            <div class="stat-info">
              <div class="stat-value">{{ currentPlan.streakDays }}天</div>
              <div class="stat-label">连续学习</div>
            </div>
          </div>
        </div>

        <div class="plan-progress">
          <div class="progress-header">
            <span>整体进度</span>
            <span class="progress-percent">{{ currentPlan.completionRate }}%</span>
          </div>
          <div class="progress-bar-large">
            <div class="progress-fill-large" :style="{ width: `${currentPlan.completionRate}%` }"></div>
          </div>
        </div>
      </div>

      <!-- 日历视图和任务列表 -->
      <div class="plan-content-grid">
        <!-- 日历视图 -->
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

        <!-- 任务列表 -->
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
              :key="task.id"
              class="task-item"
              :class="{ completed: task.completed }"
            >
              <div class="task-checkbox" @click="toggleTask(task)">
                <span v-if="task.completed" class="check-icon">✓</span>
              </div>
              <div class="task-content">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span class="task-module">{{ task.module }}</span>
                  <span class="task-time">{{ task.time }}</span>
                </div>
              </div>
              <div class="task-actions">
                <button
                  v-if="selectedDate === todayStr && task.completionImage"
                  class="task-action-btn"
                  title="查看学生完成证明"
                  @click.stop="viewTaskFeedback(task)"
                >👁️</button>
                <button class="task-action-btn" @click="editTask(task)">✏️</button>
                <button class="task-action-btn" @click="deleteTask(task)">🗑️</button>
              </div>
            </div>
            
            <div v-if="filteredTasks.length === 0" class="empty-tasks">
              <div class="empty-icon">📭</div>
              <p>暂无任务</p>
            </div>
          </div>

          <button class="add-task-btn" @click="openAddTaskModal">
            ➕ 添加任务
          </button>
        </div>
      </div>

      <!-- 计划设置 -->
      <div class="plan-settings">
        <h2>⚙️ 计划设置</h2>
        <div class="settings-grid">
          <div class="setting-item">
            <label>每日学习时长</label>
            <div class="setting-value">{{ planSettings.dailyDuration }}分钟</div>
            <input 
              type="range" 
              v-model="planSettings.dailyDuration" 
              min="15" 
              max="120" 
              step="15"
              class="setting-slider"
            >
          </div>
          <div class="setting-item">
            <label>每周学习天数</label>
            <div class="setting-value">{{ planSettings.weeklyDays }}天</div>
            <input 
              type="range" 
              v-model="planSettings.weeklyDays" 
              min="3" 
              max="7" 
              step="1"
              class="setting-slider"
            >
          </div>
          <div class="setting-item">
            <label>学习提醒</label>
            <div class="setting-toggle">
              <label class="toggle-switch">
                <input type="checkbox" v-model="planSettings.reminderEnabled">
                <span class="toggle-slider"></span>
              </label>
              <span class="toggle-label">{{ planSettings.reminderEnabled ? '已开启' : '已关闭' }}</span>
            </div>
          </div>
          <div class="setting-item">
            <label>提醒时间</label>
            <input 
              type="time" 
              v-model="planSettings.reminderTime"
              class="time-input"
              :disabled="!planSettings.reminderEnabled"
            >
          </div>
        </div>
        <button class="save-settings-btn" @click="saveSettings">💾 保存设置</button>
      </div>
    </div>

    <!-- 创建计划弹窗 -->
    <div v-if="false && showCreatePlan" class="modal-overlay" @click="showCreatePlan = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>创建学习计划</h3>
          <button class="modal-close" @click="showCreatePlan = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>计划名称</label>
            <input type="text" v-model="newPlan.name" placeholder="例如：11月学习计划" class="form-input">
          </div>
          <div class="form-group">
            <label>计划周期</label>
            <div class="form-row">
              <input type="date" v-model="newPlan.startDate" class="form-input">
              <span>至</span>
              <input type="date" v-model="newPlan.endDate" class="form-input">
            </div>
          </div>
          <div class="form-group">
            <label>学习目标</label>
            <textarea v-model="newPlan.goals" placeholder="描述学习目标..." class="form-textarea" rows="3"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showCreatePlan = false">取消</button>
          <button class="btn-confirm" @click="createPlan">创建</button>
        </div>
      </div>
    </div>

    <!-- 添加任务弹窗 -->
    <div v-if="showAddTask" class="modal-overlay" @click="showAddTask = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>添加任务</h3>
          <button class="modal-close" @click="showAddTask = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>任务名称</label>
            <input type="text" v-model="newTask.title" placeholder="例如：完成单词游戏第3关" class="form-input">
          </div>
          <div class="form-group">
            <label>所属模块</label>
            <select v-model="newTask.module" class="form-input">
              <option value="listening">磨耳朵听力</option>
              <option value="reading">绘本阅读</option>
              <option value="game">单词游戏</option>
              <option value="other">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label>计划日期</label>
            <input type="date" v-model="newTask.date" class="form-input">
          </div>
          <div class="form-group">
            <label>持续时间</label>
            <select v-model="newTask.repeatType" class="form-input">
              <option value="single">1天</option>
              <option value="week">1周（每天）</option>
              <option value="month">1月（每天）</option>
              <option value="custom">自定义天数（每天）</option>
            </select>
          </div>
          <div v-if="newTask.repeatType === 'custom'" class="form-group">
            <label>自定义天数</label>
            <input type="number" v-model="newTask.customDays" min="1" max="365" step="1" class="form-input">
          </div>
          <div class="form-group">
            <label>预计时长（分钟）</label>
            <input type="number" v-model="newTask.duration" min="5" max="60" step="5" class="form-input">
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="showAddTask = false">取消</button>
          <button class="btn-confirm" :disabled="creatingTask" @click="addTask">{{ creatingTask ? '添加中…' : '添加' }}</button>
        </div>
      </div>
    </div>

    <!-- 编辑任务弹窗 -->
    <div v-if="showEditTask" class="modal-overlay" @click="closeEditTask">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑任务</h3>
          <button class="modal-close" @click="closeEditTask">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>任务名称</label>
            <input type="text" v-model="editTaskForm.title" placeholder="例如：完成单词游戏第3关" class="form-input">
          </div>
          <div class="form-group">
            <label>所属模块</label>
            <select v-model="editTaskForm.module" class="form-input">
              <option value="listening">磨耳朵听力</option>
              <option value="reading">绘本阅读</option>
              <option value="game">单词游戏</option>
              <option value="other">其他</option>
            </select>
          </div>
          <div class="form-group">
            <label>计划日期</label>
            <input type="date" v-model="editTaskForm.date" class="form-input">
          </div>
          <div class="form-group">
            <label>预计时长（分钟）</label>
            <input type="number" v-model="editTaskForm.duration" min="5" max="60" step="5" class="form-input">
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="closeEditTask">取消</button>
          <button class="btn-confirm" @click="saveEditTask">保存</button>
        </div>
      </div>
    </div>

    <!-- 图片预览模态框 -->
    <div v-if="previewImageUrl" class="image-preview-modal-overlay" @click="closeImagePreview">
      <div class="image-preview-modal" @click.stop>
        <div class="image-preview-header">
          <h3>完成证明预览</h3>
          <button class="image-preview-close" @click="closeImagePreview">×</button>
        </div>
        <div class="image-preview-body">
          <img :src="previewImageUrl" alt="完成证明" class="image-preview-large">
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { showAlert, showConfirm } from '@/services/dialogService';

export default {
  name: 'StudyPlan',
  data() {
    return {
      selectedChildId: null,
      children: [],
      currentPlan: {
        name: '每日任务',
        duration: 0,
        completedTasks: 0,
        totalTasks: 0,
        completionRate: 0,
        streakDays: 0
      },
      currentDate: new Date(),
      selectedDate: new Date().toISOString().split('T')[0],
      weekdays: ['日', '一', '二', '三', '四', '五', '六'],
      selectedFilter: 'all',
      taskFilters: [
        { label: '全部', value: 'all' },
        { label: '待完成', value: 'pending' },
        { label: '已完成', value: 'completed' }
      ],
      tasks: [],
      planSettings: {
        dailyDuration: 30,
        weeklyDays: 5,
        reminderEnabled: true,
        reminderTime: '19:00'
      },
      showCreatePlan: false,
      showAddTask: false,
      showEditTask: false,
      creatingTask: false,
      statsExpanded: false,
      statsMode: 'day',
      statsDay: new Date().toISOString().split('T')[0],
      statsWeek: '',
      statsMonth: '',
      previewImageUrl: null, // 预览图片URL
      newPlan: {
        name: '',
        startDate: '',
        endDate: '',
        goals: ''
      },
      newTask: {
        title: '',
        module: 'game',
        date: new Date().toISOString().split('T')[0],
        duration: 15,
        repeatType: 'single',
        customDays: 7
      },
      editTaskForm: {
        id: null,
        title: '',
        module: 'game',
        date: '',
        duration: 15
      }
    };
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
      
      // 上个月的日期
      const prevMonthLastDay = new Date(year, month, 0).getDate();
      const firstDayWeekday = firstDay.getDay();
      for (let i = firstDayWeekday - 1; i >= 0; i--) {
        const day = prevMonthLastDay - i;
        const fullDate = new Date(year, month - 1, day);
        const dateStr = `${fullDate.getFullYear()}-${String(fullDate.getMonth() + 1).padStart(2, '0')}-${String(fullDate.getDate()).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.date === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: true,
          isToday: false,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.completed) : false
        });
      }
      
      // 当前月的日期
      const today = new Date();
      for (let day = 1; day <= lastDay.getDate(); day++) {
        const fullDate = new Date(year, month, day);
        const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.date === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: false,
          isToday: today.getFullYear() === year && today.getMonth() === month && today.getDate() === day,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.completed) : false
        });
      }
      
      // 下个月的日期（补齐到42天）
      const remainingDays = 42 - days.length;
      for (let day = 1; day <= remainingDays; day++) {
        const fullDate = new Date(year, month + 1, day);
        const dateStr = `${fullDate.getFullYear()}-${String(fullDate.getMonth() + 1).padStart(2, '0')}-${String(fullDate.getDate()).padStart(2, '0')}`;
        const dayTasks = this.tasks.filter(t => t.date === dateStr);
        days.push({
          day,
          fullDate,
          dateStr,
          otherMonth: true,
          isToday: false,
          hasTask: dayTasks.length > 0,
          completed: dayTasks.length > 0 ? dayTasks.every(t => t.completed) : false
        });
      }
      
      return days;
    },
    filteredTasks() {
      let filtered = this.tasks.filter(t => t.date === this.selectedDate);
      
      if (this.selectedFilter === 'completed') {
        filtered = filtered.filter(t => t.completed);
      } else if (this.selectedFilter === 'pending') {
        filtered = filtered.filter(t => !t.completed);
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
      const totalTasks = this.tasks.filter(t => t.date && t.date >= start && t.date <= end);
      const total = totalTasks.length;
      const completed = totalTasks.filter(t => t.completed).length;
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
    toggleTask(task) {
      showAlert({
        title: '提示',
        message: '任务完成由学生端操作，家长端仅查看',
        confirmText: '我知道了',
        variant: 'info'
      });
    },
    openAddTaskModal() {
      this.newTask = {
        title: '',
        module: 'game',
        date: this.selectedDate || new Date().toISOString().split('T')[0],
        duration: 15,
        repeatType: 'single',
        customDays: 7
      };
      this.showAddTask = true;
    },
    editTask(task) {
      if (!task) return;
      const duration = Number(String(task.time || '').replace('分钟', ''));
      this.editTaskForm = {
        id: task.id,
        title: task.title || '',
        module: task.module || 'game',
        date: task.date || (this.selectedDate || new Date().toISOString().split('T')[0]),
        duration: Number.isFinite(duration) ? duration : (task.duration || 15)
      };
      this.showEditTask = true;
    },
    closeEditTask() {
      this.showEditTask = false;
      this.editTaskForm = {
        id: null,
        title: '',
        module: 'game',
        date: '',
        duration: 15
      };
    },
    async saveEditTask() {
      if (!this.editTaskForm.title) {
        await showAlert({ title: '提示', message: '请输入任务名称', variant: 'warning' });
        return;
      }
      if (!this.editTaskForm.date) {
        await showAlert({ title: '提示', message: '请选择计划日期', variant: 'warning' });
        return;
      }
      const idx = this.tasks.findIndex(t => t.id === this.editTaskForm.id);
      if (idx === -1) {
        await showAlert({ title: '提示', message: '任务不存在或已被删除', variant: 'warning' });
        this.closeEditTask();
        return;
      }
      try {
        const response = await childEnglishApi.updateStudyPlan(this.editTaskForm.id, {
          name: this.editTaskForm.title,
          startDate: this.editTaskForm.date,
          endDate: this.editTaskForm.date,
          module: this.editTaskForm.module,
          duration: this.editTaskForm.duration,
          goals: ''
        });
        if (response.code === 200) {
          this.closeEditTask();
          await this.loadPlans();
        } else {
          await showAlert({
            title: '操作失败',
            message: '编辑任务失败：' + (response.message || '未知错误'),
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('编辑任务失败:', error);
        await showAlert({
          title: '操作失败',
          message: '编辑任务失败：' + (error.response?.data?.message || error.message || '网络错误'),
          variant: 'error'
        });
      }
    },
    deleteTask(task) {
      if (!task) return;
      showConfirm({
        title: '删除任务',
        message: '确定要删除这个任务吗？',
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      }).then((ok) => {
        if (!ok) return;
        this.deletePlan(task.id, task.title);
      });
    },

    viewTaskFeedback(task) {
      if (!task || !task.completionImage) {
        showAlert({ title: '提示', message: '该任务暂无学生完成反馈', variant: 'info' });
        return;
      }
      this.openImagePreview(this.getImageUrl(task.completionImage));
    },
    addTask() {
      if (!this.newTask.title) {
        showAlert({ title: '提示', message: '请输入任务名称', variant: 'warning' });
        return;
      }
      if (!this.newTask.date) {
        showAlert({ title: '提示', message: '请选择计划日期', variant: 'warning' });
        return;
      }
      if (this.newTask.repeatType === 'custom') {
        const days = Number(this.newTask.customDays);
        if (!Number.isFinite(days) || days <= 0) {
          showAlert({ title: '提示', message: '请输入有效的自定义天数', variant: 'warning' });
          return;
        }
      }
      if (!this.selectedChildId) {
        showAlert({ title: '提示', message: '请先选择孩子', variant: 'warning' });
        return;
      }
      if (this.creatingTask) {
        return;
      }
      this.createTask();
    },

    async createTask() {
      try {
        this.creatingTask = true;
        const dates = this.expandTaskDates(this.newTask.date, this.newTask.repeatType, this.newTask.customDays);

        if (dates.length <= 1) {
          const dateStr = dates[0] || this.newTask.date;
          await childEnglishApi.createStudyPlan({
            childId: this.selectedChildId,
            name: this.newTask.title,
            startDate: dateStr,
            endDate: dateStr,
            module: this.newTask.module,
            duration: this.newTask.duration,
            goals: ''
          });
        } else if (typeof childEnglishApi.createStudyPlansBatch === 'function') {
          await childEnglishApi.createStudyPlansBatch({
            childId: this.selectedChildId,
            name: this.newTask.title,
            dates,
            module: this.newTask.module,
            duration: this.newTask.duration,
            goals: ''
          });
        } else {
          for (const dateStr of dates) {
            await childEnglishApi.createStudyPlan({
              childId: this.selectedChildId,
              name: this.newTask.title,
              startDate: dateStr,
              endDate: dateStr,
              module: this.newTask.module,
              duration: this.newTask.duration,
              goals: ''
            });
            await new Promise(resolve => setTimeout(resolve, 120));
          }
        }

        this.showAddTask = false;
        this.newTask = {
          title: '',
          module: 'game',
          date: this.selectedDate || new Date().toISOString().split('T')[0],
          duration: 15,
          repeatType: 'single',
          customDays: 7
        };
        await this.loadPlans();
      } catch (error) {
        console.error('创建任务失败:', error);
        const status = error?.response?.status;
        const code = error?.response?.data?.code;
        const isRateLimited = status === 429 || code === 429;
        const fallbackMsg = isRateLimited ? '请求过于频繁，请稍后再试（如为批量创建，请等待几秒后重试）' : (error.response?.data?.message || error.message || '网络错误');
        await showAlert({
          title: '操作失败',
          message: '创建任务失败：' + fallbackMsg,
          variant: 'error'
        });
      } finally {
        this.creatingTask = false;
      }
    },

    expandTaskDates(startDateStr, repeatType, customDays) {
      const start = new Date(startDateStr);
      if (Number.isNaN(start.getTime())) {
        return [startDateStr];
      }

      let totalDays = 1;
      if (repeatType === 'week') {
        totalDays = 7;
      } else if (repeatType === 'month') {
        const startYear = start.getFullYear();
        const startMonth = start.getMonth();
        const startDay = start.getDate();
        const nextMonthLastDay = new Date(startYear, startMonth + 2, 0).getDate();
        const endDay = Math.min(startDay, nextMonthLastDay);
        const end = new Date(startYear, startMonth + 1, endDay);
        totalDays = Math.floor((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24)) + 1;
      } else if (repeatType === 'custom') {
        const days = Number(customDays);
        totalDays = Number.isFinite(days) && days > 0 ? days : 1;
      }

      const dates = [];
      for (let i = 0; i < totalDays; i++) {
        const d = new Date(start);
        d.setDate(d.getDate() + i);
        const dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
        dates.push(dateStr);
      }
      return dates;
    },
    async createPlan() {
      if (!this.newPlan.name || !this.newPlan.startDate || !this.newPlan.endDate) {
        await showAlert({ title: '提示', message: '请填写完整信息', variant: 'warning' });
        return;
      }
      
      if (!this.selectedChildId) {
        await showAlert({ title: '提示', message: '请选择孩子', variant: 'warning' });
        return;
      }
      
      try {
        const planData = {
          childId: this.selectedChildId,
          name: this.newPlan.name,
          startDate: this.newPlan.startDate,
          endDate: this.newPlan.endDate,
          goals: this.newPlan.goals || ''
        };
        
        const response = await childEnglishApi.createStudyPlan(planData);
        
        if (response.code === 200) {
          await showAlert({ title: '成功', message: '学习计划创建成功！', variant: 'success' });
          this.showCreatePlan = false;
          // 重置表单
          this.newPlan = {
            name: '',
            startDate: '',
            endDate: '',
            goals: ''
          };
          // 刷新计划列表和当前计划概览
          await this.loadPlans();
        } else {
          await showAlert({
            title: '操作失败',
            message: '创建计划失败：' + (response.message || '未知错误'),
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('创建计划失败:', error);
        await showAlert({
          title: '操作失败',
          message: '创建计划失败：' + (error.response?.data?.message || error.message || '网络错误'),
          variant: 'error'
        });
      }
    },
    
    async loadChildren() {
      try {
        console.log('开始加载孩子列表...');
        const response = await childEnglishApi.getParentChildren();
        console.log('获取孩子列表响应:', response);
        
        if (response && response.code === 200) {
          if (response.data && Array.isArray(response.data)) {
            // 确保数据格式正确，包含id字段
            this.children = response.data.map(child => ({
              id: child.id,
              name: child.name || child.nickname || '',
              username: child.username || '',
              nickname: child.nickname || child.name || ''
            }));
            console.log('孩子列表加载成功，共', this.children.length, '个孩子:', this.children);
            
            // 如果有孩子，默认选择第一个
            if (this.children.length > 0 && !this.selectedChildId) {
              this.selectedChildId = this.children[0].id;
              console.log('默认选择第一个孩子:', this.selectedChildId);
            } else if (this.children.length === 0) {
              console.warn('没有找到关联的孩子，请先关联孩子');
              this.selectedChildId = null;
            }
          } else {
            console.warn('响应数据格式不正确:', response.data);
            this.children = [];
            this.selectedChildId = null;
          }
        } else {
          console.error('获取孩子列表失败:', response?.message || '未知错误');
          this.children = [];
          this.selectedChildId = null;
          // 如果是认证错误，不显示alert（可能token过期，会由全局错误处理）
          if (response && response.message && !response.message.includes('登录')) {
            await showAlert({
              title: '加载失败',
              message: '获取孩子列表失败：' + response.message,
              variant: 'error'
            });
          }
        }
      } catch (error) {
        console.error('获取孩子列表异常:', error);
        this.children = [];
        this.selectedChildId = null;
        // 检查是否是认证错误（401或403）
        if (error.response?.status === 401 || error.response?.status === 403) {
          console.warn('认证失败，可能需要重新登录');
          // 不显示alert，让全局错误处理来处理
        } else {
          // 显示其他错误
          const errorMessage = error.response?.data?.message || error.message || '网络错误';
          // 如果是登录相关的错误，不显示（可能是token过期）
          if (!errorMessage.includes('登录') && !errorMessage.includes('POST方法')) {
            await showAlert({
              title: '加载失败',
              message: '获取孩子列表失败：' + errorMessage,
              variant: 'error'
            });
          }
        }
      }
    },
    
    // 获取孩子显示名称
    getChildDisplayName(child) {
      if (child.name) {
        return child.name;
      } else if (child.nickname) {
        return child.nickname;
      } else if (child.username) {
        return child.username;
      }
      return `孩子${child.id}`;
    },
    
    // 孩子切换事件
    async onChildChange() {
      if (this.selectedChildId) {
        // 切换孩子时重新加载计划
        await this.loadPlans();
      }
    },
    
    async loadPlans() {
      if (!this.selectedChildId) return;
      
      try {
        const response = await childEnglishApi.getParentStudyPlans(this.selectedChildId);
        if (response.code === 200 && Array.isArray(response.data)) {
          const plans = response.data;
          this.tasks = plans.map(p => ({
            id: p.planId,
            title: p.planName,
            module: p.module || 'other',
            time: `${p.duration || 15}分钟`,
            date: p.startDate,
            completed: p.status === '1',
            completionImage: p.completionImage || null
          }));
          this.updatePlanStatsFromTasks();
        } else {
          this.tasks = [];
          this.updatePlanStatsFromTasks();
        }
      } catch (error) {
        console.error('获取学习计划失败:', error);
        this.tasks = [];
        this.updatePlanStatsFromTasks();
      }
    },

    updatePlanStatsFromTasks() {
      const total = this.tasks.length;
      const completed = this.tasks.filter(t => t.completed).length;
      const streakDays = this.calculateStreakDaysFromTasks();

      let duration = 0;
      if (total > 0) {
        const dates = this.tasks
          .map(t => t.date)
          .filter(Boolean)
          .map(d => new Date(d).getTime())
          .sort((a, b) => a - b);
        if (dates.length > 0) {
          duration = Math.ceil((dates[dates.length - 1] - dates[0]) / (1000 * 60 * 60 * 24)) + 1;
        }
      }

      this.currentPlan = {
        ...this.currentPlan,
        name: '每日任务',
        duration,
        completedTasks: completed,
        totalTasks: total,
        completionRate: total > 0 ? Math.round((completed / total) * 100) : 0,
        streakDays
      };
    },

    calculateStreakDaysFromTasks() {
      const completedDates = new Set(
        this.tasks
          .filter(t => t && t.completed && t.date)
          .map(t => t.date)
      );

      const today = new Date();
      const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;

      if (!completedDates.has(todayStr)) {
        return 0;
      }

      let streak = 0;
      let cursor = new Date(today.getFullYear(), today.getMonth(), today.getDate());
      while (true) {
        const cursorStr = `${cursor.getFullYear()}-${String(cursor.getMonth() + 1).padStart(2, '0')}-${String(cursor.getDate()).padStart(2, '0')}`;
        if (!completedDates.has(cursorStr)) {
          break;
        }
        streak += 1;
        cursor.setDate(cursor.getDate() - 1);
      }
      return streak;
    },
    
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`;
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
    
    // 删除计划
    async deletePlan(planId, planName) {
      const ok = await showConfirm({
        title: '删除学习计划',
        message: `确定要删除学习计划"${planName}"吗？\n\n删除后无法恢复！`,
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      });
      if (!ok) {
        return;
      }
      
      try {
        const response = await childEnglishApi.deleteStudyPlan(planId);
        
        if (response.code === 200) {
          await showAlert({ title: '成功', message: '学习计划删除成功！', variant: 'success' });
          // 如果删除的是当前计划，刷新计划概览
          await this.loadPlans();
        } else {
          await showAlert({
            title: '操作失败',
            message: '删除计划失败：' + (response.message || '未知错误'),
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('删除计划失败:', error);
        await showAlert({
          title: '操作失败',
          message: '删除计划失败：' + (error.response?.data?.message || error.message || '网络错误'),
          variant: 'error'
        });
      }
    },
    saveSettings() {
      // 后续实现保存设置
      showAlert({ title: '成功', message: '设置已保存！', variant: 'success' });
    },
    updatePlanStats() {
      this.updatePlanStatsFromTasks();
    },
    goBack() {
      this.$router.push('/');
    }
  },
  async mounted() {
    this.statsWeek = this.getIsoWeekString(this.todayStr);
    this.statsMonth = this.todayStr.slice(0, 7);

    this.updatePlanStats();
    await this.loadChildren();
    if (this.selectedChildId) {
      await this.loadPlans();
    }
  },
  watch: {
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
    },
    async selectedChildId(newVal) {
      if (newVal) {
        await this.loadPlans();
      }
    },
    
  }
};
</script>

<style scoped>
.study-plan {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
  flex-wrap: wrap;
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

.header-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 10px;
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.content-container {
  max-width: 1400px;
  margin: 0 auto;
}

.plan-overview {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
}

.overview-title-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.overview-header h2 {
  color: #2c3e50;
  font-size: 24px;
  margin: 0;
}

.current-plan-name {
  color: #667eea;
  font-size: 16px;
  font-weight: 600;
  padding: 4px 12px;
  background: #f0f4ff;
  border-radius: 6px;
  display: inline-block;
}

.plan-selector {
  display: flex;
  align-items: center;
  gap: 10px;
}

.plan-selector label {
  font-weight: 600;
  color: #2c3e50;
}

.child-select {
  padding: 8px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  min-width: 150px;
}

.child-select:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
  color: #999;
}

.no-children-hint {
  margin-left: 10px;
  color: #e74c3c;
  font-size: 12px;
}

.children-count {
  margin-left: 10px;
  color: #667eea;
  font-size: 12px;
  font-weight: 500;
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
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
}

.stat-icon {
  font-size: 32px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
}

.plan-progress {
  margin-top: 25px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-weight: 600;
  color: #2c3e50;
}

.progress-percent {
  color: #667eea;
}

.progress-bar-large {
  width: 100%;
  height: 12px;
  background: #e0e0e0;
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill-large {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 6px;
  transition: width 0.3s ease;
}

.plan-content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 30px;
}

.calendar-section,
.tasks-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.calendar-header h3 {
  color: #2c3e50;
  font-size: 20px;
  margin: 0;
}

.calendar-nav-btn {
  width: 35px;
  height: 35px;
  border: 2px solid #e0e0e0;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #2c3e50;
  font-size: 18px;
}

.calendar-nav-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.calendar-weekday {
  text-align: center;
  font-weight: 600;
  color: #7f8c8d;
  font-size: 14px;
  padding: 10px 0;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  background: white;
}

.calendar-day:hover {
  border-color: #667eea;
  background: #f8f9fa;
}

.calendar-day.other-month {
  opacity: 0.3;
  cursor: pointer;
}

.calendar-day.today {
  border-color: #667eea;
  background: #f0f4ff;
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
  bottom: 2px;
  font-size: 10px;
}

.completed-dot {
  color: #27ae60;
}

.task-dot {
  color: #f39c12;
}

.tasks-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.tasks-header h3 {
  color: #2c3e50;
  font-size: 20px;
  margin: 0;
}

.tasks-filter {
  display: flex;
  gap: 8px;
}

.filter-btn {
  padding: 6px 12px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
}

.filter-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.filter-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
}

.tasks-list {
  margin-bottom: 20px;
  max-height: 400px;
  overflow-y: auto;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  margin-bottom: 10px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.task-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

.task-item.completed {
  opacity: 0.7;
  background: #e8f5e9;
}

.task-checkbox {
  width: 24px;
  height: 24px;
  border: 2px solid #667eea;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.task-item.completed .task-checkbox {
  background: #27ae60;
  border-color: #27ae60;
}

.check-icon {
  color: white;
  font-size: 14px;
  font-weight: bold;
}

.task-content {
  flex: 1;
}

.task-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.task-item.completed .task-title {
  text-decoration: line-through;
  color: #7f8c8d;
}

.task-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #7f8c8d;
}

.task-actions {
  display: flex;
  gap: 5px;
}

.task-action-btn {
  width: 30px;
  height: 30px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
  border-radius: 6px;
}

.task-action-btn:hover {
  background: #e0e0e0;
}

.empty-tasks {
  text-align: center;
  padding: 40px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.add-task-btn {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-task-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.plan-settings {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.plan-settings h2 {
  color: #2c3e50;
  font-size: 24px;
  margin-bottom: 25px;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 25px;
  margin-bottom: 25px;
}

.setting-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.setting-item label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.setting-value {
  font-size: 18px;
  font-weight: 700;
  color: #667eea;
}

.setting-slider {
  width: 100%;
  height: 8px;
  border-radius: 4px;
  background: #e0e0e0;
  outline: none;
  -webkit-appearance: none;
}

.setting-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
}

.setting-toggle {
  display: flex;
  align-items: center;
  gap: 10px;
}

.toggle-switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 26px;
}

.toggle-switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle-slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: 0.4s;
  border-radius: 26px;
}

.toggle-slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 4px;
  bottom: 4px;
  background-color: white;
  transition: 0.4s;
  border-radius: 50%;
}

input:checked + .toggle-slider {
  background-color: #667eea;
}

input:checked + .toggle-slider:before {
  transform: translateX(24px);
}

.time-input {
  padding: 10px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  color: #2c3e50;
}

.time-input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.save-settings-btn {
  padding: 12px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.save-settings-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

/* 弹窗样式 */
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

.modal-content {
  background: white;
  border-radius: 15px;
  width: 90%;
  max-width: 500px;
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

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #2c3e50;
  transition: all 0.3s ease;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.form-row span {
  color: #7f8c8d;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 20px 25px;
  border-top: 1px solid #e0e0e0;
}

.btn-cancel,
.btn-confirm {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel {
  background: #f5f5f5;
  color: #7f8c8d;
}

.btn-cancel:hover {
  background: #e0e0e0;
}

.btn-confirm {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-confirm:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

/* 计划列表模态框样式 */
.plan-list-modal {
  max-width: 800px;
  max-height: 90vh;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 40px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-state h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.plans-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  max-height: 60vh;
  overflow-y: auto;
}

.plan-list-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.plan-list-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

.plan-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.plan-header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.plan-list-header h4 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
}

.plan-status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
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

.plan-list-dates {
  margin-bottom: 10px;
  color: #7f8c8d;
  font-size: 14px;
}

.plan-list-goals {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #e0e0e0;
}

.plan-list-goals strong {
  color: #2c3e50;
  font-size: 14px;
}

.plan-list-goals p {
  margin: 5px 0 0 0;
  color: #5d6d7e;
  line-height: 1.6;
}

.completion-proof {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px solid #27ae60;
}

.completion-proof strong {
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

.delete-plan-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f5f5f5;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.delete-plan-btn:hover {
  background: #e74c3c;
  color: white;
  transform: scale(1.1);
  box-shadow: 0 2px 8px rgba(231, 76, 60, 0.3);
}

/* 图片预览模态框样式 */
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

@media (max-width: 768px) {
  .plan-content-grid {
    grid-template-columns: 1fr;
  }

  .overview-stats {
    grid-template-columns: 1fr;
  }

  .settings-grid {
    grid-template-columns: 1fr;
  }
  
  .plan-list-modal {
    width: 95%;
  }
  
  .completion-image-wrapper {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
