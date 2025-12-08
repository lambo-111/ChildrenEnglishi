<template>
  <div class="child-progress">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📈 学习进度</h1>
      <div class="header-actions">
        <button class="action-btn export-btn" @click="exportReport">
          📥 导出报告
        </button>
        <button class="action-btn refresh-btn" @click="refreshData">
          🔄 刷新
        </button>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <!-- 孩子选择器 -->
      <div class="child-selector">
        <label>选择孩子：</label>
        <select v-model="selectedChildId" @change="loadChildProgress" class="child-select">
          <option v-for="child in children" :key="child.id" :value="child.id">
            {{ child.name }} ({{ child.age }}岁)
          </option>
        </select>
      </div>

      <!-- 总体统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card primary" @click="viewDetail('learningDays')">
          <div class="stat-icon">📚</div>
          <div class="stat-content">
            <div class="stat-label">学习天数</div>
            <div class="stat-value">{{ statistics.totalDays }}</div>
            <div class="stat-change positive">+{{ statistics.daysThisWeek }} 本周</div>
          </div>
          <div class="stat-arrow">→</div>
        </div>

        <div class="stat-card success" @click="viewDetail('completedCourses')">
          <div class="stat-icon">✅</div>
          <div class="stat-content">
            <div class="stat-label">完成课程</div>
            <div class="stat-value">{{ statistics.completedCourses }}</div>
            <div class="stat-change positive">+{{ statistics.coursesThisWeek }} 本周</div>
          </div>
          <div class="stat-arrow">→</div>
        </div>

        <div class="stat-card info" @click="viewDetail('learningTime')">
          <div class="stat-icon">⏱️</div>
          <div class="stat-content">
            <div class="stat-label">总学习时长</div>
            <div class="stat-value">{{ formatTime(statistics.totalTime) }}</div>
            <div class="stat-change positive">+{{ formatTime(statistics.timeThisWeek) }} 本周</div>
          </div>
          <div class="stat-arrow">→</div>
        </div>

        <div class="stat-card warning" @click="viewDetail('starsEarned')">
          <div class="stat-icon">⭐</div>
          <div class="stat-content">
            <div class="stat-label">获得星星</div>
            <div class="stat-value">{{ statistics.totalStars }}</div>
            <div class="stat-change positive">+{{ statistics.starsThisWeek }} 本周</div>
          </div>
          <div class="stat-arrow">→</div>
        </div>
      </div>

      <!-- 学习趋势图表 -->
      <div class="chart-section">
        <div class="section-header">
          <h2>📊 学习趋势</h2>
          <div class="chart-controls">
            <div class="date-selector">
              <label>选择日期：</label>
              <input 
                type="date" 
                v-model="selectedChartDate" 
                @change="updateChartData"
                class="date-input"
              />
              <span class="week-range-display" v-if="selectedChartDate">
                ({{ formatWeekRange(selectedChartDate) }})
              </span>
            </div>
          </div>
        </div>
        <div class="chart-container">
          <div class="chart-placeholder">
            <div class="chart-bars">
              <div 
                v-for="(day, index) in chartData" 
                :key="index"
                class="chart-bar"
                :style="{ height: `${day.percentage}%` }"
              >
                <div class="bar-value">{{ formatTime(day.value) }}</div>
                <div class="bar-label">{{ day.date }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 模块进度 -->
      <div class="modules-section">
        <h2>🎯 各模块进度</h2>
        <div class="modules-grid">
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon">👂</div>
              <div class="module-info">
                <h3>磨耳朵听力</h3>
                <p>提升英语语感</p>
              </div>
            </div>
            <div class="module-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${moduleProgress.listening}%` }"></div>
              </div>
              <div class="progress-text">{{ moduleProgress.listening }}%</div>
            </div>
            <div class="module-stats">
              <div class="module-stat">
                <span class="stat-label">完成课程</span>
                <span class="stat-value">{{ moduleStats?.listening ? `${moduleStats.listening.completed}/${moduleStats.listening.total}` : '0/20' }}</span>
              </div>
              <div class="module-stat">
                <span class="stat-label">本周学习</span>
                <span class="stat-value">{{ moduleStats?.listening ? `${moduleStats.listening.thisWeek}次` : '0次' }}</span>
              </div>
            </div>
          </div>

          <div class="module-card">
            <div class="module-header">
              <div class="module-icon">📚</div>
              <div class="module-info">
                <h3>绘本阅读</h3>
                <p>阅读英文绘本故事</p>
              </div>
            </div>
            <div class="module-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${moduleProgress.reading}%` }"></div>
              </div>
              <div class="progress-text">{{ moduleProgress.reading }}%</div>
            </div>
            <div class="module-stats">
              <div class="module-stat">
                <span class="stat-label">已读绘本</span>
                <span class="stat-value">{{ moduleStats?.reading ? `${moduleStats.reading.completed}/${moduleStats.reading.total}` : '0/15' }}</span>
              </div>
              <div class="module-stat">
                <span class="stat-label">本周阅读</span>
                <span class="stat-value">{{ moduleStats?.reading ? `${moduleStats.reading.thisWeek}本` : '0本' }}</span>
              </div>
            </div>
          </div>

          <div class="module-card">
            <div class="module-header">
              <div class="module-icon">🎮</div>
              <div class="module-info">
                <h3>单词游戏</h3>
                <p>玩游戏学单词</p>
              </div>
            </div>
            <div class="module-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${moduleProgress.game}%` }"></div>
              </div>
              <div class="progress-text">{{ moduleProgress.game }}%</div>
            </div>
            <div class="module-stats">
              <div class="module-stat">
                <span class="stat-label">通关关卡</span>
                <span class="stat-value">{{ moduleStats?.game ? `${moduleStats.game.completed}/${moduleStats.game.total}` : '0/10' }}</span>
              </div>
              <div class="module-stat">
                <span class="stat-label">获得星星</span>
                <span class="stat-value">{{ moduleStats?.game ? `${moduleStats.game.stars}⭐` : '0⭐' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 最近学习记录 -->
      <div class="recent-section">
        <div class="section-header">
          <h2>📝 最近学习记录</h2>
          <button class="view-all-btn" @click="viewAllRecords">查看全部 →</button>
        </div>
        <div class="records-list">
          <div 
            v-for="record in recentRecords" 
            :key="record.id"
            class="record-item"
          >
            <div class="record-icon">{{ record.icon }}</div>
            <div class="record-content">
              <div class="record-title">{{ record.title }}</div>
              <div class="record-desc">{{ record.description }}</div>
              <div class="record-meta">
                <span class="record-time">{{ record.time }}</span>
                <span class="record-duration">时长: {{ record.duration }}</span>
              </div>
            </div>
            <div class="record-status" :class="record.status">
              {{ record.status === 'completed' ? '✓ 已完成' : '进行中' }}
            </div>
          </div>
        </div>
      </div>

      <!-- 成就展示 -->
      <div class="achievements-section">
        <h2>🏆 最近获得的成就</h2>
        <div class="achievements-list">
          <div 
            v-for="achievement in recentAchievements" 
            :key="achievement.id"
            class="achievement-item"
          >
            <div class="achievement-icon">{{ achievement.icon }}</div>
            <div class="achievement-info">
              <div class="achievement-name">{{ achievement.name }}</div>
              <div class="achievement-date">{{ achievement.date }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import * as XLSX from 'xlsx';

export default {
  name: 'ChildProgress',
  data() {
    return {
      selectedChildId: 1,
      children: [
        { id: 1, name: '小明', age: 6 },
        { id: 2, name: '小红', age: 5 }
      ],
      statistics: {
        totalDays: 45,
        daysThisWeek: 5,
        completedCourses: 28,
        coursesThisWeek: 3,
        totalTime: 3600, // 分钟
        timeThisWeek: 180,
        totalStars: 156,
        starsThisWeek: 12
      },
      selectedChartDate: '', // 选择的日期，用于显示该日期所在周的数据
      chartData: [],
      moduleProgress: {
        listening: 0,
        reading: 0,
        game: 0
      },
      moduleStats: {
        listening: { completed: 0, total: 20, thisWeek: 0 },
        reading: { completed: 0, total: 15, thisWeek: 0 },
        game: { completed: 0, total: 10, stars: 0 }
      },
      recentRecords: [],
      recentAchievements: []
    };
  },
  async mounted() {
    // 设置默认日期为今天
    const today = new Date();
    this.selectedChartDate = this.formatDateForInput(today);
    await this.loadChildProgress();
    this.updateChartData();
  },
  methods: {
    async loadChildProgress() {
      try {
        // TODO: 对接真实API
        // 计算统计数据，与 ProgressDetail.vue 保持一致
        this.calculateStatistics();
        // 计算各模块进度
        this.calculateModuleProgress();
        // 加载最近学习记录
        this.loadRecentRecords();
        // 加载最近获得成就
        this.loadRecentAchievements();
      } catch (error) {
        console.error('加载学习进度失败:', error);
      }
    },
    
    calculateStatistics() {
      // 计算总学习天数（所有月份）
      const allLearningDates = this.getAllLearningDates();
      const uniqueDays = new Set(allLearningDates);
      this.statistics.totalDays = uniqueDays.size;
      
      // 计算本周学习天数
      const thisWeekDays = this.getThisWeekLearningDays();
      this.statistics.daysThisWeek = thisWeekDays;
      
      // 计算完成课程数（所有模块的记录数）
      const allRecords = this.getAllRecords();
      this.statistics.completedCourses = allRecords.length;
      
      // 计算本周完成课程数
      const thisWeekRecords = this.getThisWeekRecords();
      this.statistics.coursesThisWeek = thisWeekRecords.length;
      
      // 计算总学习时长（所有记录的时长总和）
      let totalTime = 0;
      allRecords.forEach(record => {
        if (record.duration) {
          totalTime += record.duration;
        }
      });
      this.statistics.totalTime = totalTime;
      
      // 计算本周学习时长
      let timeThisWeek = 0;
      thisWeekRecords.forEach(record => {
        if (record.duration) {
          timeThisWeek += record.duration;
        }
      });
      this.statistics.timeThisWeek = timeThisWeek;
      
      // 计算总星星数
      let totalStars = 0;
      allRecords.forEach(record => {
        if (record.stars) {
          totalStars += record.stars;
        }
      });
      this.statistics.totalStars = totalStars;
      
      // 计算本周获得星星数
      let starsThisWeek = 0;
      thisWeekRecords.forEach(record => {
        if (record.stars) {
          starsThisWeek += record.stars;
        }
      });
      this.statistics.starsThisWeek = starsThisWeek;
    },
    
    getAllLearningDates() {
      // 获取所有学习日期，与 ProgressDetail.vue 保持一致
      return [
        '2024-11-01', '2024-11-02', '2024-11-03', '2024-11-04', '2024-11-05',
        '2024-11-06', '2024-11-07', '2024-11-08', '2024-11-09', '2024-11-10',
        '2024-11-11', '2024-11-12', '2024-11-13', '2024-11-14', '2024-11-15',
        '2024-11-16', '2024-11-17', '2024-11-18', '2024-11-19', '2024-11-20',
        '2024-11-21', '2024-11-22', '2024-11-23', '2024-11-24',
        '2024-12-01', '2024-12-02', '2024-12-03', '2024-12-04', '2024-12-05',
        '2024-12-06', '2024-12-07', '2024-12-08', '2024-12-09', '2024-12-10',
        '2024-12-11', '2024-12-12', '2024-12-13', '2024-12-14', '2024-12-15',
        '2024-12-16', '2024-12-17', '2024-12-18', '2024-12-19', '2024-12-20',
        '2025-11-01', '2025-11-02', '2025-11-03', '2025-11-04', '2025-11-05',
        '2025-11-06', '2025-11-07', '2025-11-08', '2025-11-09', '2025-11-10',
        '2025-12-01', '2025-12-02', '2025-12-03', '2025-12-04', '2025-12-05',
        '2025-12-06', '2025-12-07', '2025-12-08', '2025-12-09', '2025-12-10',
        '2025-12-11', '2025-12-12', '2025-12-13', '2025-12-14', '2025-12-15',
        '2025-12-16', '2025-12-17', '2025-12-18', '2025-12-19', '2025-12-20'
      ];
    },
    
    getAllRecords() {
      // 获取所有学习记录，与 ProgressDetail.vue 和 ModuleDetail.vue 保持一致
      // 这里需要整合所有模块的记录
      const listeningRecords = [
        { id: 1, title: '儿童英语儿歌合集', date: '2025-11-01', duration: 45, stars: 2 },
        { id: 2, title: '基础单词发音练习', date: '2025-11-04', duration: 30, stars: 2 },
        { id: 3, title: '日常对话听力训练', date: '2025-11-06', duration: 40, stars: 2 },
        { id: 4, title: '英文故事 - 小红帽', date: '2025-11-09', duration: 50, stars: 3 },
        { id: 5, title: '英文儿歌 - ABC Song', date: '2025-11-12', duration: 25, stars: 2 },
        { id: 6, title: '儿童英语儿歌合集', date: '2025-12-01', duration: 45, stars: 2 },
        { id: 7, title: '基础单词发音练习', date: '2025-12-04', duration: 30, stars: 2 },
        { id: 8, title: '日常对话听力训练', date: '2025-12-06', duration: 40, stars: 2 },
        { id: 9, title: '英文故事 - 小红帽', date: '2025-12-09', duration: 50, stars: 3 }
      ];
      const readingRecords = [
        { id: 1, title: '绘本 - 小王子', date: '2025-11-02', time: '10:20', duration: 30, stars: 3, module: 'reading' },
        { id: 2, title: '绘本 - 三只小猪', date: '2025-11-05', time: '14:00', duration: 35, stars: 3, module: 'reading' },
        { id: 3, title: '绘本 - 白雪公主', date: '2025-11-07', time: '16:00', duration: 45, stars: 2, module: 'reading' },
        { id: 4, title: '绘本 - 灰姑娘', date: '2025-11-10', time: '11:00', duration: 40, stars: 3, module: 'reading' },
        { id: 5, title: '绘本 - 小王子', date: '2025-12-02', time: '10:20', duration: 30, stars: 3, module: 'reading' },
        { id: 6, title: '绘本 - 三只小猪', date: '2025-12-05', time: '14:00', duration: 35, stars: 3, module: 'reading' },
        { id: 7, title: '绘本 - 白雪公主', date: '2025-12-07', time: '16:00', duration: 45, stars: 2, module: 'reading' },
        { id: 8, title: '绘本 - 灰姑娘', date: '2025-12-10', time: '11:00', duration: 40, stars: 3, module: 'reading' }
      ];
      const gameRecords = [
        { id: 1, title: '单词游戏 - 第1关', date: '2025-11-03', time: '09:30', duration: 20, stars: 5, module: 'game' },
        { id: 2, title: '单词游戏 - 第2关', date: '2025-11-08', time: '10:00', duration: 25, stars: 5, module: 'game' },
        { id: 3, title: '单词游戏 - 第3关', date: '2025-11-11', time: '14:30', duration: 30, stars: 5, module: 'game' },
        { id: 4, title: '单词游戏 - 第4关', date: '2025-11-13', time: '15:00', duration: 20, stars: 5, module: 'game' },
        { id: 5, title: '单词游戏 - 第1关', date: '2025-12-03', time: '09:30', duration: 20, stars: 5, module: 'game' },
        { id: 6, title: '单词游戏 - 第2关', date: '2025-12-08', time: '10:00', duration: 25, stars: 5, module: 'game' },
        { id: 7, title: '单词游戏 - 第3关', date: '2025-12-11', time: '14:30', duration: 30, stars: 5, module: 'game' },
        { id: 8, title: '单词游戏 - 第4关', date: '2025-12-13', time: '15:00', duration: 20, stars: 5, module: 'game' }
      ];
      return [...listeningRecords, ...readingRecords, ...gameRecords];
    },
    
    getThisWeekLearningDays() {
      // 计算本周学习天数，基于实际学习记录
      const today = new Date();
      const startOfWeek = new Date(today);
      startOfWeek.setDate(today.getDate() - today.getDay() + 1); // 周一
      startOfWeek.setHours(0, 0, 0, 0);
      
      const endOfWeek = new Date(startOfWeek);
      endOfWeek.setDate(startOfWeek.getDate() + 6); // 周日
      endOfWeek.setHours(23, 59, 59, 999);
      
      // 从实际学习记录中获取本周的日期
      const allRecords = this.getAllRecords();
      const weekDates = new Set();
      
      allRecords.forEach(record => {
        if (record.date) {
          const recordDate = new Date(record.date);
          if (recordDate >= startOfWeek && recordDate <= endOfWeek) {
            weekDates.add(record.date);
          }
        }
      });
      
      return weekDates.size;
    },
    
    getThisWeekRecords() {
      // 获取本周的学习记录
      const today = new Date();
      const startOfWeek = new Date(today);
      startOfWeek.setDate(today.getDate() - today.getDay() + 1); // 周一
      startOfWeek.setHours(0, 0, 0, 0);
      
      const endOfWeek = new Date(startOfWeek);
      endOfWeek.setDate(startOfWeek.getDate() + 6); // 周日
      endOfWeek.setHours(23, 59, 59, 999);
      
      const allRecords = this.getAllRecords();
      return allRecords.filter(record => {
        const recordDate = new Date(record.date);
        return recordDate >= startOfWeek && recordDate <= endOfWeek;
      });
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    // 获取指定日期所在周的开始日期（周一）和结束日期（周日）
    getWeekRange(selectedDate) {
      const startDate = new Date(selectedDate);
      // 从选择的日期开始，往后推6天，共7天
      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + 6);
      
      return { startDate, endDate };
    },
    
    // 格式化周范围显示
    formatWeekRange(selectedDate) {
      const { startDate, endDate } = this.getWeekRange(selectedDate);
      const startStr = `${startDate.getMonth() + 1}/${startDate.getDate()}`;
      const endStr = `${endDate.getMonth() + 1}/${endDate.getDate()}`;
      return `${startStr} 至 ${endStr}`;
    },
    
    updateChartData() {
      if (!this.selectedChartDate) {
        const today = new Date();
        this.selectedChartDate = this.formatDateForInput(today);
      }
      
      // 根据选择的日期，获取从该日期开始的一周（7天）的数据
      const { startDate, endDate } = this.getWeekRange(this.selectedChartDate);
      
      // 生成这7天的数据
      this.chartData = this.generateWeeklyData(startDate, endDate);
    },
    
    generateWeeklyData(startDate, endDate) {
      // 生成从开始日期到结束日期的7天数据
      const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
      const allRecords = this.getAllRecords();
      const data = [];
      let maxValue = 0;
      
      // 先计算每天的总时长，找出最大值
      for (let i = 0; i < 7; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        const dateStr = this.formatDateForInput(date);
        
        // 计算该日期的总学习时长
        const dayRecords = allRecords.filter(record => record.date === dateStr);
        let dayTotalTime = 0;
        dayRecords.forEach(record => {
          if (record.duration) {
            dayTotalTime += record.duration;
          }
        });
        
        if (dayTotalTime > maxValue) {
          maxValue = dayTotalTime;
        }
      }
      
      // 生成图表数据
      for (let i = 0; i < 7; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        const dayOfWeek = weekdays[date.getDay()];
        const dateStr = this.formatDateForInput(date);
        
        // 计算该日期的总学习时长
        const dayRecords = allRecords.filter(record => record.date === dateStr);
        let dayTotalTime = 0;
        dayRecords.forEach(record => {
          if (record.duration) {
            dayTotalTime += record.duration;
          }
        });
        
        data.push({
          date: `${date.getMonth() + 1}/${date.getDate()} ${dayOfWeek}`,
          value: dayTotalTime,
          percentage: maxValue > 0 ? Math.round((dayTotalTime / maxValue) * 100) : 0
        });
      }
      return data;
    },
    
    formatTime(minutes) {
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours > 0) {
        return `${hours}小时${mins}分钟`;
      }
      return `${mins}分钟`;
    },
    
    refreshData() {
      this.loadChildProgress();
      // 显示刷新提示
      alert('数据已刷新！');
    },
    
    exportReport() {
      try {
        // 创建工作簿
        const workbook = XLSX.utils.book_new();
        
        // 获取选中的孩子信息
        const selectedChild = this.children.find(c => c.id === this.selectedChildId);
        const childName = selectedChild ? selectedChild.name : '未知';
        
        // 1. 总体统计数据
        const statsData = [
          ['学习进度报告'],
          ['孩子姓名', childName],
          ['生成时间', new Date().toLocaleString('zh-CN')],
          [],
          ['总体统计'],
          ['指标', '总计', '本周'],
          ['学习天数', this.statistics.totalDays, this.statistics.daysThisWeek],
          ['完成课程', this.statistics.completedCourses, this.statistics.coursesThisWeek],
          ['总学习时长', this.formatTime(this.statistics.totalTime), this.formatTime(this.statistics.timeThisWeek)],
          ['获得星星', this.statistics.totalStars, this.statistics.starsThisWeek]
        ];
        const statsSheet = XLSX.utils.aoa_to_sheet(statsData);
        XLSX.utils.book_append_sheet(workbook, statsSheet, '总体统计');
        
        // 2. 各模块进度
        const moduleData = [
          ['各模块进度'],
          [],
          ['模块', '完成数', '总数', '进度', '本周完成', '备注'],
          [
            '磨耳朵听力',
            this.moduleStats.listening.completed,
            this.moduleStats.listening.total,
            `${this.moduleProgress.listening}%`,
            this.moduleStats.listening.thisWeek,
            '提升英语语感'
          ],
          [
            '绘本阅读',
            this.moduleStats.reading.completed,
            this.moduleStats.reading.total,
            `${this.moduleProgress.reading}%`,
            this.moduleStats.reading.thisWeek,
            '阅读英文绘本故事'
          ],
          [
            '单词游戏',
            this.moduleStats.game.completed,
            this.moduleStats.game.total,
            `${this.moduleProgress.game}%`,
            '-',
            `获得${this.moduleStats.game.stars}颗星星`
          ]
        ];
        const moduleSheet = XLSX.utils.aoa_to_sheet(moduleData);
        XLSX.utils.book_append_sheet(workbook, moduleSheet, '各模块进度');
        
        // 3. 所有学习记录
        const allRecords = this.getAllRecords();
        const recordsData = [
          ['所有学习记录'],
          [],
          ['日期', '时间', '模块', '学习内容', '时长(分钟)', '获得星星']
        ];
        
        // 按日期排序（最新的在前）
        const sortedRecords = allRecords.sort((a, b) => {
          const dateA = new Date(a.date);
          const dateB = new Date(b.date);
          return dateB - dateA;
        });
        
        sortedRecords.forEach(record => {
          // 确定模块名称
          let moduleName = '';
          if (record.module === 'listening' || !record.module) {
            if (record.title.includes('听力') || record.title.includes('儿歌') || record.title.includes('故事')) {
              moduleName = '磨耳朵听力';
            } else {
              moduleName = '磨耳朵听力';
            }
          } else if (record.module === 'reading') {
            moduleName = '绘本阅读';
          } else if (record.module === 'game') {
            moduleName = '单词游戏';
          }
          
          recordsData.push([
            record.date,
            record.time || '',
            moduleName,
            record.title,
            record.duration || 0,
            record.stars || 0
          ]);
        });
        
        const recordsSheet = XLSX.utils.aoa_to_sheet(recordsData);
        XLSX.utils.book_append_sheet(workbook, recordsSheet, '学习记录');
        
        // 4. 最近获得的成就
        if (this.recentAchievements && this.recentAchievements.length > 0) {
          const achievementsData = [
            ['最近获得的成就'],
            [],
            ['成就名称', '获得日期']
          ];
          
          this.recentAchievements.forEach(achievement => {
            achievementsData.push([
              achievement.name,
              achievement.date
            ]);
          });
          
          const achievementsSheet = XLSX.utils.aoa_to_sheet(achievementsData);
          XLSX.utils.book_append_sheet(workbook, achievementsSheet, '获得成就');
        }
        
        // 5. 学习趋势（最近7天）
        if (this.chartData && this.chartData.length > 0) {
          const trendData = [
            ['学习趋势（最近7天）'],
            [],
            ['日期', '学习时长(分钟)']
          ];
          
          this.chartData.forEach(day => {
            trendData.push([
              day.date,
              day.value
            ]);
          });
          
          const trendSheet = XLSX.utils.aoa_to_sheet(trendData);
          XLSX.utils.book_append_sheet(workbook, trendSheet, '学习趋势');
        }
        
        // 生成文件名
        const fileName = `${childName}_学习进度报告_${new Date().toISOString().split('T')[0]}.xlsx`;
        
        // 导出Excel文件
        XLSX.writeFile(workbook, fileName);
        
        // 提示用户
        alert('报告导出成功！');
      } catch (error) {
        console.error('导出报告失败:', error);
        alert('导出报告失败，请稍后重试。');
      }
    },
    
    calculateModuleProgress() {
      // 计算各模块的进度，基于实际学习数据
      const allRecords = this.getAllRecords();
      
      // 磨耳朵听力
      const listeningRecords = allRecords.filter(r => r.module === 'listening' || r.title.includes('听力') || r.title.includes('儿歌') || r.title.includes('故事'));
      const listeningTotal = 20; // 假设总课程数为20
      const listeningCompleted = listeningRecords.length;
      const listeningProgress = Math.round((listeningCompleted / listeningTotal) * 100);
      
      // 绘本阅读
      const readingRecords = allRecords.filter(r => r.module === 'reading' || r.title.includes('绘本') || r.title.includes('小王子') || r.title.includes('三只小猪'));
      const readingTotal = 15; // 假设总绘本数为15
      const readingCompleted = readingRecords.length;
      const readingProgress = Math.round((readingCompleted / readingTotal) * 100);
      
      // 单词游戏
      const gameRecords = allRecords.filter(r => r.module === 'game' || r.title.includes('单词游戏') || r.title.includes('第'));
      const gameTotal = 10; // 假设总关卡数为10
      const gameCompleted = gameRecords.length;
      const gameProgress = Math.round((gameCompleted / gameTotal) * 100);
      
      // 计算本周数据
      const thisWeekRecords = this.getThisWeekRecords();
      const thisWeekListening = thisWeekRecords.filter(r => r.module === 'listening' || r.title.includes('听力') || r.title.includes('儿歌') || r.title.includes('故事')).length;
      const thisWeekReading = thisWeekRecords.filter(r => r.module === 'reading' || r.title.includes('绘本') || r.title.includes('小王子') || r.title.includes('三只小猪')).length;
      const thisWeekGame = thisWeekRecords.filter(r => r.module === 'game' || r.title.includes('单词游戏') || r.title.includes('第')).length;
      
      // 计算单词游戏的星星数
      let gameStars = 0;
      gameRecords.forEach(record => {
        if (record.stars) {
          gameStars += record.stars;
        }
      });
      
      this.moduleProgress = {
        listening: listeningProgress,
        reading: readingProgress,
        game: gameProgress
      };
      
      // 更新模块统计信息
      this.moduleStats = {
        listening: {
          completed: listeningCompleted,
          total: listeningTotal,
          thisWeek: thisWeekListening
        },
        reading: {
          completed: readingCompleted,
          total: readingTotal,
          thisWeek: thisWeekReading
        },
        game: {
          completed: gameCompleted,
          total: gameTotal,
          stars: gameStars
        }
      };
    },
    
    loadRecentRecords() {
      // 加载最近的学习记录（最近5条）
      const allRecords = this.getAllRecords();
      
      // 按日期排序，最新的在前
      const sortedRecords = allRecords.sort((a, b) => {
        const dateA = new Date(a.date);
        const dateB = new Date(b.date);
        return dateB - dateA;
      });
      
      // 只取最近5条
      const recent = sortedRecords.slice(0, 5).map(record => {
        // 格式化日期显示
        const recordDate = new Date(record.date);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        const yesterday = new Date(today);
        yesterday.setDate(today.getDate() - 1);
        
        let dateStr = '';
        if (recordDate >= today) {
          dateStr = '今天';
        } else if (recordDate >= yesterday) {
          dateStr = '昨天';
        } else {
          dateStr = `${recordDate.getMonth() + 1}-${recordDate.getDate()}`;
        }
        
        // 确定模块图标和描述
        let icon = '📚';
        let description = record.title;
        if (record.module === 'listening' || record.title.includes('听力') || record.title.includes('儿歌') || record.title.includes('故事')) {
          icon = '👂';
          description = record.title;
        } else if (record.module === 'reading' || record.title.includes('绘本')) {
          icon = '📚';
          description = record.title;
        } else if (record.module === 'game' || record.title.includes('单词游戏') || record.title.includes('第')) {
          icon = '🎮';
          description = record.title;
        }
        
        return {
          id: record.id,
          icon: icon,
          title: record.title,
          description: description,
          time: `${dateStr} ${record.time || '10:00'}`,
          duration: record.duration ? `${record.duration}分钟` : '0分钟',
          status: 'completed'
        };
      });
      
      this.recentRecords = recent;
    },
    
    loadRecentAchievements() {
      // 基于实际学习数据生成成就
      const allRecords = this.getAllRecords();
      const achievements = [];
      
      // 检查连续学习天数
      const allDates = this.getAllLearningDates();
      const sortedDates = [...allDates].sort().reverse();
      let consecutiveDays = 1;
      for (let i = 0; i < sortedDates.length - 1; i++) {
        const date1 = new Date(sortedDates[i]);
        const date2 = new Date(sortedDates[i + 1]);
        const diffDays = Math.floor((date1 - date2) / (1000 * 60 * 60 * 24));
        if (diffDays === 1) {
          consecutiveDays++;
        } else {
          break;
        }
      }
      
      if (consecutiveDays >= 7) {
        achievements.push({
          id: 1,
          icon: '🎯',
          name: `连续学习${consecutiveDays}天`,
          date: sortedDates[0]
        });
      }
      
      // 检查单词游戏成就
      const gameRecords = allRecords.filter(r => r.module === 'game' || r.title.includes('单词游戏') || r.title.includes('第'));
      if (gameRecords.length >= 5) {
        achievements.push({
          id: 2,
          icon: '⭐',
          name: '单词小达人',
          date: gameRecords[gameRecords.length - 1].date
        });
      }
      
      // 检查绘本阅读成就
      const readingRecords = allRecords.filter(r => r.module === 'reading' || r.title.includes('绘本'));
      if (readingRecords.length >= 5) {
        achievements.push({
          id: 3,
          icon: '📚',
          name: '阅读小能手',
          date: readingRecords[readingRecords.length - 1].date
        });
      }
      
      // 只显示最近3个成就
      this.recentAchievements = achievements.slice(0, 3);
    },
    
    viewAllRecords() {
      // 跳转到所有学习记录页面
      this.$router.push({
        name: 'ProgressDetail',
        params: { type: 'allRecords' },
        query: { childId: this.selectedChildId }
      });
    },
    
    goBack() {
      this.$router.push('/');
    },
    
    viewDetail(type) {
      // 跳转到对应的详情页面，传递 childId
      this.$router.push({
        name: 'ProgressDetail',
        params: { type: type },
        query: { childId: this.selectedChildId }
      });
    }
  }
};
</script>

<style scoped>
.child-progress {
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

.child-selector {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.child-selector label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 16px;
}

.child-select {
  flex: 1;
  max-width: 300px;
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.child-select:hover {
  border-color: #667eea;
}

.child-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border-left: 4px solid;
  cursor: pointer;
  position: relative;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-arrow {
  font-size: 24px;
  color: #7f8c8d;
  transition: all 0.3s ease;
  opacity: 0.5;
}

.stat-card:hover .stat-arrow {
  opacity: 1;
  transform: translateX(5px);
  color: #667eea;
}

.stat-card.primary {
  border-left-color: #667eea;
}

.stat-card.success {
  border-left-color: #27ae60;
}

.stat-card.info {
  border-left-color: #3498db;
}

.stat-card.warning {
  border-left-color: #f39c12;
}

.stat-icon {
  font-size: 48px;
  width: 70px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 15px;
  flex-shrink: 0;
}

.stat-card.success .stat-icon {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
}

.stat-card.info .stat-icon {
  background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
}

.stat-card.warning .stat-icon {
  background: linear-gradient(135deg, #f39c12 0%, #f4d03f 100%);
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 5px;
}

.stat-change {
  font-size: 12px;
  font-weight: 600;
}

.stat-change.positive {
  color: #27ae60;
}

.chart-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.modules-section,
.recent-section,
.achievements-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 15px;
}

.section-header h2 {
  color: #2c3e50;
  font-size: 18px;
  margin: 0;
  font-weight: 600;
}

.chart-controls {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.date-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.date-selector label {
  font-size: 13px;
  color: #2c3e50;
  font-weight: 500;
  white-space: nowrap;
}

.date-input {
  padding: 6px 10px;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  font-size: 13px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.date-input:hover {
  border-color: #667eea;
}

.date-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.week-range-display {
  font-size: 12px;
  color: #7f8c8d;
  font-style: italic;
}

.chart-container {
  height: 200px;
  margin-top: 15px;
}

.chart-placeholder {
  height: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  width: 100%;
  height: 100%;
  gap: 15px;
}

.chart-bar {
  flex: 0 0 60px;
  max-width: 60px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px 8px 0 0;
  position: relative;
  min-height: 40px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.chart-bar:hover {
  opacity: 0.8;
  transform: scaleY(1.05);
}

.bar-value {
  position: absolute;
  top: -22px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 11px;
  font-weight: 600;
  color: #2c3e50;
  white-space: nowrap;
}

.bar-label {
  position: absolute;
  bottom: -25px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  color: #7f8c8d;
  white-space: nowrap;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.module-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.module-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.module-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.module-icon {
  font-size: 36px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.module-info h3 {
  margin: 0 0 5px 0;
  color: #2c3e50;
  font-size: 18px;
}

.module-info p {
  margin: 0;
  color: #7f8c8d;
  font-size: 14px;
}

.module-progress {
  margin-bottom: 15px;
}

.progress-bar {
  width: 100%;
  height: 10px;
  background: #e0e0e0;
  border-radius: 5px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 5px;
  transition: width 0.3s ease;
}

.progress-text {
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
}

.module-stats {
  display: flex;
  justify-content: space-between;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
}

.module-stat {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.module-stat .stat-label {
  font-size: 12px;
  color: #7f8c8d;
}

.module-stat .stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.view-all-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.view-all-btn:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.record-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.1);
}

.record-icon {
  font-size: 32px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 10px;
  flex-shrink: 0;
}

.record-content {
  flex: 1;
}

.record-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.record-desc {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 8px;
}

.record-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #95a5a6;
}

.record-status {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.record-status.completed {
  background: #d4edda;
  color: #155724;
}

.record-status.progress {
  background: #fff3cd;
  color: #856404;
}

.achievements-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.achievement-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  border-radius: 12px;
  border: 2px solid #FFD700;
  box-shadow: 0 4px 15px rgba(255, 215, 0, 0.2);
}

.achievement-icon {
  font-size: 36px;
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 10px;
  flex-shrink: 0;
}

.achievement-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.achievement-date {
  font-size: 12px;
  color: #7f8c8d;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .modules-grid {
    grid-template-columns: 1fr;
  }

  .chart-bars {
    gap: 5px;
  }

  .bar-value,
  .bar-label {
    font-size: 10px;
  }
}
</style>
