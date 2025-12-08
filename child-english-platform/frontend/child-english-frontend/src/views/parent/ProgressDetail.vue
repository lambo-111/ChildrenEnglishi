<template>
  <div class="progress-detail">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>{{ pageTitle }}</h1>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">

      <!-- 学习天数详情 -->
      <div v-if="detailType === 'learningDays'" class="detail-section">
        <div class="modules-breakdown">
          <h2>各模块学习天数</h2>
          <div class="modules-grid">
            <div class="module-item" @click="goToModuleDetail('listening')">
              <div class="module-icon">👂</div>
              <div class="module-info">
                <div class="module-name">磨耳朵听力</div>
                <div class="module-value">{{ detailData.listeningDays }} 天</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleDetail('reading')">
              <div class="module-icon">📚</div>
              <div class="module-info">
                <div class="module-name">绘本阅读</div>
                <div class="module-value">{{ detailData.readingDays }} 天</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleDetail('game')">
              <div class="module-icon">🎮</div>
              <div class="module-info">
                <div class="module-name">单词游戏</div>
                <div class="module-value">{{ detailData.gameDays }} 天</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
          </div>
        </div>

        <div class="calendar-wrapper">
          <div class="calendar-section">
            <h2>学习日历</h2>
            <div class="calendar-header">
              <button class="calendar-nav-btn" @click="previousMonth">←</button>
              <div class="calendar-month">{{ currentMonthText }}</div>
              <button class="calendar-nav-btn" @click="nextMonth">→</button>
            </div>
            <div class="calendar-weekdays">
              <div class="weekday" v-for="day in weekdays" :key="day">{{ day }}</div>
            </div>
            <div class="calendar-grid">
              <div 
                v-for="(day, index) in calendarDays" 
                :key="index"
                class="calendar-day"
                :class="{ 
                  'has-learning': day.hasLearning,
                  'is-today': day.isToday,
                  'is-other-month': day.isOtherMonth,
                  'is-selected': selectedDay && day.date && selectedDay.date.toDateString() === day.date.toDateString()
                }"
                @click="viewDayDetail(day)"
              >
                <div class="day-number">{{ day.day }}</div>
              </div>
            </div>
          </div>

          <!-- 日期学习记录区域 -->
          <div class="day-records-section">
            <h2 v-if="selectedDay">{{ formatSelectedDate(selectedDay.date) }} 学习记录</h2>
            <h2 v-else>点击日期查看学习记录</h2>
            <div v-if="selectedDay" class="day-records-content">
              <div v-if="dayLearningRecords.length > 0" class="day-records-list">
                <div 
                  v-for="record in dayLearningRecords" 
                  :key="record.id"
                  class="day-record-card"
                >
                  <div class="day-record-header">
                    <div class="day-record-module">{{ record.module }}</div>
                    <div class="day-record-title">{{ record.title }}</div>
                  </div>
                  <div class="day-record-details">
                    <div class="detail-item">
                      <span class="detail-label">学习时间：</span>
                      <span class="detail-value">{{ record.time }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">学习时长：</span>
                      <span class="detail-value">{{ formatTime(record.duration) }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="detail-label">完成进度：</span>
                      <span class="detail-value">{{ record.progress }}%</span>
                    </div>
                    <div v-if="record.score !== undefined" class="detail-item">
                      <span class="detail-label">得分：</span>
                      <span class="detail-value">{{ record.score }} 分</span>
                    </div>
                    <div v-if="record.stars !== undefined" class="detail-item">
                      <span class="detail-label">获得星星：</span>
                      <span class="detail-value">{{ record.stars }} ⭐</span>
                    </div>
                    <div v-if="record.effect" class="detail-item">
                      <span class="detail-label">学习效果：</span>
                      <span class="detail-value effect-badge" :class="getEffectClass(record.effect)">{{ record.effect }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="empty-records">
                <div class="empty-icon">📭</div>
                <div class="empty-text">该日期没有学习记录</div>
              </div>
            </div>
            <div v-else class="empty-records">
              <div class="empty-icon">📅</div>
              <div class="empty-text">请点击日历中的日期查看学习记录</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 完成课程详情 -->
      <div v-if="detailType === 'completedCourses'" class="detail-section">
        <div class="modules-breakdown">
          <h2>各模块完成情况</h2>
          <div class="modules-grid">
            <div class="module-item" @click="showModuleCourses('listening')">
              <div class="module-icon">👂</div>
              <div class="module-info">
                <div class="module-name">磨耳朵听力</div>
                <div class="module-value">{{ detailData.listeningCourses }} 门</div>
                <div class="module-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: `${detailData.listeningProgress}%` }"></div>
                  </div>
                  <span>{{ detailData.listeningProgress }}%</span>
                </div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="showModuleCourses('reading')">
              <div class="module-icon">📚</div>
              <div class="module-info">
                <div class="module-name">绘本阅读</div>
                <div class="module-value">{{ detailData.readingCourses }} 本</div>
                <div class="module-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: `${detailData.readingProgress}%` }"></div>
                  </div>
                  <span>{{ detailData.readingProgress }}%</span>
                </div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="showModuleCourses('game')">
              <div class="module-icon">🎮</div>
              <div class="module-info">
                <div class="module-name">单词游戏</div>
                <div class="module-value">{{ detailData.gameLevels }} 关</div>
                <div class="module-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: `${detailData.gameProgress}%` }"></div>
                  </div>
                  <span>{{ detailData.gameProgress }}%</span>
                </div>
              </div>
              <div class="module-arrow">→</div>
            </div>
          </div>
        </div>

        <!-- 模块课程列表 -->
        <div v-if="selectedModule" class="module-courses-section">
          <h2>{{ getModuleTitle(selectedModule) }} - 完成课程</h2>
          <div v-if="moduleCourses.length > 0" class="courses-list-grid">
            <div 
              v-for="course in moduleCourses" 
              :key="course.id"
              class="course-card"
            >
              <div class="course-icon">{{ getModuleIcon(selectedModule) }}</div>
              <div class="course-info">
                <div class="course-name">{{ course.name }}</div>
                <div class="course-meta">
                  <span class="course-date">{{ course.date }}</span>
                  <span class="course-time">{{ course.time }}</span>
                </div>
                <div class="course-progress">
                  <div class="progress-bar-small">
                    <div class="progress-fill-small" :style="{ width: `${course.progress}%` }"></div>
                  </div>
                  <span class="progress-text">{{ course.progress }}%</span>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-records">
            <div class="empty-icon">📭</div>
            <div class="empty-text">该模块暂无完成课程</div>
          </div>
        </div>

        <div class="courses-list">
          <h2>最近完成的课程</h2>
          <div class="courses-grid">
            <div 
              v-for="course in recentCourses" 
              :key="course.id"
              class="course-item"
            >
              <div class="course-icon">{{ course.icon }}</div>
              <div class="course-info">
                <div class="course-name">{{ course.name }}</div>
                <div class="course-module">{{ course.module }}</div>
                <div class="course-date">{{ course.date }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 总学习时长详情 -->
      <div v-if="detailType === 'learningTime'" class="detail-section">

        <div class="modules-breakdown">
          <h2>各模块学习时长</h2>
          <div class="modules-grid">
            <div class="module-item" @click="goToModuleTimeDetail('listening')">
              <div class="module-icon">👂</div>
              <div class="module-info">
                <div class="module-name">磨耳朵听力</div>
                <div class="module-stats">
                  <div class="module-stat-item">
                    <span class="stat-label">学习天数：</span>
                    <span class="stat-value">{{ detailData.listeningDays }} 天</span>
                  </div>
                  <div class="module-stat-item">
                    <span class="stat-label">总时长：</span>
                    <span class="stat-value">{{ formatTime(detailData.listeningTime) }}</span>
                  </div>
                </div>
                <div class="module-percentage">{{ detailData.listeningPercentage }}%</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleTimeDetail('reading')">
              <div class="module-icon">📚</div>
              <div class="module-info">
                <div class="module-name">绘本阅读</div>
                <div class="module-stats">
                  <div class="module-stat-item">
                    <span class="stat-label">学习天数：</span>
                    <span class="stat-value">{{ detailData.readingDays }} 天</span>
                  </div>
                  <div class="module-stat-item">
                    <span class="stat-label">总时长：</span>
                    <span class="stat-value">{{ formatTime(detailData.readingTime) }}</span>
                  </div>
                </div>
                <div class="module-percentage">{{ detailData.readingPercentage }}%</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleTimeDetail('game')">
              <div class="module-icon">🎮</div>
              <div class="module-info">
                <div class="module-name">单词游戏</div>
                <div class="module-stats">
                  <div class="module-stat-item">
                    <span class="stat-label">学习天数：</span>
                    <span class="stat-value">{{ detailData.gameDays }} 天</span>
                  </div>
                  <div class="module-stat-item">
                    <span class="stat-label">总时长：</span>
                    <span class="stat-value">{{ formatTime(detailData.gameTime) }}</span>
                  </div>
                </div>
                <div class="module-percentage">{{ detailData.gamePercentage }}%</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
          </div>
        </div>

        <div class="time-chart-section">
          <div class="chart-header">
            <h2>学习时长趋势</h2>
            <div class="chart-controls">
              <div class="date-selector">
                <label>选择日期：</label>
                <input 
                  type="date" 
                  v-model="selectedChartDate" 
                  @change="updateTimeChartData"
                  class="date-input"
                />
                <span class="week-range-display" v-if="selectedChartDate">
                  ({{ formatWeekRange(selectedChartDate) }})
                </span>
              </div>
            </div>
          </div>
          <div class="chart-container">
            <div class="chart-bars">
              <div 
                v-for="(day, index) in timeChartData" 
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

      <!-- 所有学习记录 -->
      <div v-if="detailType === 'allRecords'" class="detail-section">
        <div class="all-records-section">
          <h2>所有学习记录</h2>
          <div v-if="allRecordsList.length > 0" class="records-list">
            <div 
              v-for="record in allRecordsList" 
              :key="record.id"
              class="record-item"
            >
              <div class="record-icon">{{ getModuleIcon(record.module) }}</div>
              <div class="record-content">
                <div class="record-title">{{ record.title }}</div>
                <div class="record-desc">{{ record.description || record.title }}</div>
                <div class="record-meta">
                  <span class="record-time">{{ record.date }} {{ record.time || '' }}</span>
                  <span class="record-duration">时长: {{ formatTime(record.duration) }}</span>
                </div>
              </div>
              <div class="record-status completed">
                ✓ 已完成
              </div>
            </div>
          </div>
          <div v-else class="empty-records">
            <div class="empty-icon">📝</div>
            <div class="empty-text">暂无学习记录</div>
          </div>
        </div>
      </div>

      <!-- 获得星星详情 -->
      <div v-if="detailType === 'starsEarned'" class="detail-section">

        <div class="modules-breakdown">
          <h2>各模块获得星星</h2>
          <div class="modules-grid">
            <div class="module-item" @click="goToModuleStarDetail('listening')">
              <div class="module-icon">👂</div>
              <div class="module-info">
                <div class="module-name">磨耳朵听力</div>
                <div class="module-value">{{ detailData.listeningStars }} ⭐</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleStarDetail('reading')">
              <div class="module-icon">📚</div>
              <div class="module-info">
                <div class="module-name">绘本阅读</div>
                <div class="module-value">{{ detailData.readingStars }} ⭐</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
            <div class="module-item" @click="goToModuleStarDetail('game')">
              <div class="module-icon">🎮</div>
              <div class="module-info">
                <div class="module-name">单词游戏</div>
                <div class="module-value">{{ detailData.gameStars }} ⭐</div>
              </div>
              <div class="module-arrow">→</div>
            </div>
          </div>
        </div>

        <div class="stars-history">
          <h2>星星获得记录</h2>
          <div class="stars-list">
            <div 
              v-for="record in starsHistory" 
              :key="record.id"
              class="star-record"
            >
              <div class="star-icon">{{ record.icon }}</div>
              <div class="star-info">
                <div class="star-action">{{ record.action }}</div>
                <div class="star-module">{{ record.module }}</div>
                <div class="star-date">{{ record.date }}</div>
              </div>
              <div class="star-count">+{{ record.count }} ⭐</div>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'ProgressDetail',
  data() {
    return {
      detailType: '', // learningDays, completedCourses, learningTime, starsEarned, allRecords
      selectedChildId: 1,
      children: [
        { id: 1, name: '小明', age: 6 },
        { id: 2, name: '小红', age: 5 }
      ],
      detailData: {},
      calendarDays: [],
      recentCourses: [],
      timeChartData: [],
      starsHistory: [],
      currentDate: new Date(),
      weekdays: ['日', '一', '二', '三', '四', '五', '六'],
      selectedDay: null,
      dayLearningRecords: [],
      selectedModule: null, // listening, reading, game
      moduleCourses: [],
      selectedChartDate: '', // 选择的日期，用于显示该日期所在周的数据
      selectedTimeModule: null, // listening, reading, game (for learning time detail)
      moduleTimeRecords: [],
      allRecordsList: [] // 所有学习记录列表
    };
  },
  computed: {
    pageTitle() {
      const titles = {
        learningDays: '学习天数详情',
        completedCourses: '完成课程详情',
        learningTime: '学习时长详情',
        starsEarned: '获得星星详情',
        allRecords: '所有学习记录'
      };
      return titles[this.detailType] || '学习进度详情';
    },
    currentMonthText() {
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      return `${year}年${month}月`;
    }
  },
  async mounted() {
    // 从路由参数获取详情类型和孩子ID
    this.detailType = this.$route.params.type || 'learningDays';
    this.selectedChildId = parseInt(this.$route.query.childId) || 1;
    
    // 从路由参数或sessionStorage恢复月份信息
    if (this.$route.query.year && this.$route.query.month) {
      const year = parseInt(this.$route.query.year);
      const month = parseInt(this.$route.query.month);
      this.currentDate = new Date(year, month - 1, 1);
    } else if (sessionStorage.getItem('progressDetailMonth')) {
      const savedMonth = JSON.parse(sessionStorage.getItem('progressDetailMonth'));
      this.currentDate = new Date(savedMonth.year, savedMonth.month - 1, 1);
    }
    
    await this.loadDetailData();
  },
  methods: {
    async loadDetailData() {
      try {
        // 根据不同类型加载不同的数据
        switch (this.detailType) {
          case 'learningDays':
            await this.loadLearningDaysData();
            break;
          case 'completedCourses':
            await this.loadCompletedCoursesData();
            break;
          case 'learningTime':
            await this.loadLearningTimeData();
            break;
          case 'starsEarned':
            await this.loadStarsEarnedData();
            break;
          case 'allRecords':
            await this.loadAllRecordsData();
            break;
        }
      } catch (error) {
        console.error('加载详情数据失败:', error);
      }
    },

    async loadLearningDaysData() {
      // 生成日历数据
      this.generateCalendarData();
      // 根据当前月份计算各模块学习天数
      this.updateModuleLearningDays();
    },
    
    updateModuleLearningDays() {
      // 根据当前月份计算各模块的学习天数
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth();
      
      // 获取当前月份的所有学习日期
      const learningDates = this.getLearningDatesForMonth(year, month);
      
      // 统计各模块的学习天数
      let listeningDays = 0;
      let readingDays = 0;
      let gameDays = 0;
      const allDays = new Set();
      
      learningDates.forEach(dateStr => {
        const moduleRecords = this.getModuleRecordsForDate(dateStr);
        allDays.add(dateStr);
        
        moduleRecords.forEach(record => {
          if (record.module === '磨耳朵听力') {
            listeningDays++;
          } else if (record.module === '绘本阅读') {
            readingDays++;
          } else if (record.module === '单词游戏') {
            gameDays++;
          }
        });
      });
      
      // 去重：同一天可能有多个模块的学习记录，但只算一天
      const uniqueDays = new Set();
      learningDates.forEach(dateStr => {
        const moduleRecords = this.getModuleRecordsForDate(dateStr);
        if (moduleRecords.length > 0) {
          uniqueDays.add(dateStr);
        }
      });
      
      this.detailData = {
        totalDays: uniqueDays.size,
        daysThisWeek: 5, // TODO: 计算本周天数
        listeningDays: this.countUniqueDays(learningDates, '磨耳朵听力'),
        readingDays: this.countUniqueDays(learningDates, '绘本阅读'),
        gameDays: this.countUniqueDays(learningDates, '单词游戏')
      };
    },
    
    countUniqueDays(learningDates, module) {
      const days = new Set();
      learningDates.forEach(dateStr => {
        const records = this.getModuleRecordsForDate(dateStr);
        if (records.some(r => r.module === module)) {
          days.add(dateStr);
        }
      });
      return days.size;
    },
    
    getLearningDatesForMonth(year, month) {
      // 获取指定月份的所有学习日期
      // TODO: 对接真实API
      const allLearningDates = [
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
      
      // 筛选出当前月份的日期
      // month是0-11，需要+1
      const monthStr = String(month + 1).padStart(2, '0');
      const yearMonth = `${year}-${monthStr}`;
      return allLearningDates.filter(date => date.startsWith(yearMonth));
    },
    
    getModuleRecordsForDate(dateStr) {
      // 根据日期获取该日期的所有模块学习记录
      // TODO: 对接真实API
      const recordsMap = {
        // 2024年11月
        '2024-11-01': [{ module: '磨耳朵听力' }],
        '2024-11-02': [{ module: '绘本阅读' }],
        '2024-11-03': [{ module: '单词游戏' }],
        '2024-11-04': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-11-05': [{ module: '单词游戏' }],
        '2024-11-06': [{ module: '磨耳朵听力' }],
        '2024-11-07': [{ module: '绘本阅读' }, { module: '单词游戏' }],
        '2024-11-08': [{ module: '磨耳朵听力' }],
        '2024-11-09': [{ module: '绘本阅读' }],
        '2024-11-10': [{ module: '单词游戏' }],
        '2024-11-11': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-11-12': [{ module: '单词游戏' }],
        '2024-11-13': [{ module: '磨耳朵听力' }],
        '2024-11-14': [{ module: '绘本阅读' }],
        '2024-11-15': [{ module: '单词游戏' }],
        '2024-11-16': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-11-17': [{ module: '单词游戏' }],
        '2024-11-18': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }, { module: '单词游戏' }],
        '2024-11-19': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-11-20': [{ module: '磨耳朵听力' }],
        '2024-11-21': [{ module: '绘本阅读' }, { module: '单词游戏' }],
        '2024-11-22': [{ module: '单词游戏' }],
        '2024-11-23': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-11-24': [{ module: '磨耳朵听力' }],
        // 2024年12月
        '2024-12-01': [{ module: '磨耳朵听力' }],
        '2024-12-02': [{ module: '绘本阅读' }],
        '2024-12-03': [{ module: '单词游戏' }],
        '2024-12-04': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-12-05': [{ module: '单词游戏' }],
        '2024-12-06': [{ module: '磨耳朵听力' }],
        '2024-12-07': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }, { module: '单词游戏' }],
        '2024-12-08': [{ module: '绘本阅读' }],
        '2024-12-09': [{ module: '单词游戏' }],
        '2024-12-10': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-12-11': [{ module: '单词游戏' }],
        '2024-12-12': [{ module: '磨耳朵听力' }],
        '2024-12-13': [{ module: '绘本阅读' }],
        '2024-12-14': [{ module: '单词游戏' }],
        '2024-12-15': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2024-12-16': [{ module: '单词游戏' }],
        '2024-12-17': [{ module: '磨耳朵听力' }],
        '2024-12-18': [{ module: '绘本阅读' }],
        '2024-12-19': [{ module: '单词游戏' }],
        '2024-12-20': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        // 2025年11月
        '2025-11-01': [{ module: '磨耳朵听力' }],
        '2025-11-02': [{ module: '绘本阅读' }],
        '2025-11-03': [{ module: '单词游戏' }],
        '2025-11-04': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-11-05': [{ module: '单词游戏' }],
        '2025-11-06': [{ module: '磨耳朵听力' }],
        '2025-11-07': [{ module: '绘本阅读' }],
        '2025-11-08': [{ module: '单词游戏' }],
        '2025-11-09': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-11-10': [{ module: '单词游戏' }],
        // 2025年12月
        '2025-12-01': [{ module: '磨耳朵听力' }],
        '2025-12-02': [{ module: '绘本阅读' }],
        '2025-12-03': [{ module: '单词游戏' }],
        '2025-12-04': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-12-05': [{ module: '单词游戏' }],
        '2025-12-06': [{ module: '磨耳朵听力' }],
        '2025-12-07': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-12-08': [{ module: '单词游戏' }],
        '2025-12-09': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-12-10': [{ module: '单词游戏' }],
        '2025-12-11': [{ module: '磨耳朵听力' }],
        '2025-12-12': [{ module: '绘本阅读' }],
        '2025-12-13': [{ module: '单词游戏' }],
        '2025-12-14': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-12-15': [{ module: '单词游戏' }],
        '2025-12-16': [{ module: '磨耳朵听力' }],
        '2025-12-17': [{ module: '绘本阅读' }],
        '2025-12-18': [{ module: '单词游戏' }],
        '2025-12-19': [{ module: '磨耳朵听力' }, { module: '绘本阅读' }],
        '2025-12-20': [{ module: '单词游戏' }]
      };
      
      return recordsMap[dateStr] || [];
    },

    async loadCompletedCoursesData() {
      // 从各模块获取完成课程数据
      // TODO: 对接真实API
      this.detailData = {
        totalCourses: 28,
        coursesThisWeek: 3,
        listeningCourses: 12,
        readingCourses: 8,
        gameLevels: 8,
        listeningProgress: 60,
        readingProgress: 53,
        gameProgress: 50
      };

      // 最近完成的课程
      this.recentCourses = [
        { id: 1, icon: '👂', name: '儿童英语儿歌合集', module: '磨耳朵听力', date: '今天 14:30' },
        { id: 2, icon: '📚', name: '小王子', module: '绘本阅读', date: '今天 10:20' },
        { id: 3, icon: '🎮', name: '单词游戏 - 第3关', module: '单词游戏', date: '昨天 16:45' },
        { id: 4, icon: '👂', name: '基础单词发音练习', module: '磨耳朵听力', date: '昨天 15:00' },
        { id: 5, icon: '📚', name: '三只小猪', module: '绘本阅读', date: '11-18' },
        { id: 6, icon: '🎮', name: '单词游戏 - 第4关', module: '单词游戏', date: '11-17' }
      ];
    },

    async loadLearningTimeData() {
      // 从各模块获取学习时长数据
      // TODO: 对接真实API
      const totalTime = 3600; // 总分钟数
      const listeningTime = 1500;
      const readingTime = 1200;
      const gameTime = 900;

      this.detailData = {
        totalTime: totalTime,
        timeThisWeek: 180,
        listeningTime: listeningTime,
        readingTime: readingTime,
        gameTime: gameTime,
        listeningDays: 19, // 学习天数
        readingDays: 15,
        gameDays: 12,
        listeningPercentage: Math.round((listeningTime / totalTime) * 100),
        readingPercentage: Math.round((readingTime / totalTime) * 100),
        gamePercentage: Math.round((gameTime / totalTime) * 100)
      };

      // 初始化日期（默认今天，显示本周数据）
      const today = new Date();
      this.selectedChartDate = this.formatDateForInput(today);

      // 根据选择的日期生成图表数据
      this.updateTimeChartData();
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    // 获取指定日期开始的一周（7天）的开始日期和结束日期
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
    
    updateTimeChartData() {
      if (!this.selectedChartDate) {
        // 如果没有选择日期，使用今天
        const today = new Date();
        this.selectedChartDate = this.formatDateForInput(today);
      }
      
      // 根据选择的日期，获取从该日期开始的一周（7天）的数据
      const { startDate, endDate } = this.getWeekRange(this.selectedChartDate);
      
      // 生成这7天的数据
      this.timeChartData = this.generateWeeklyData(startDate, endDate);
    },
    
    generateWeeklyData(startDate, endDate) {
      // 生成从开始日期到结束日期的7天数据
      const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
      const data = [];
      
      for (let i = 0; i < 7; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        const dayOfWeek = weekdays[date.getDay()];
        
        // TODO: 对接真实API，根据日期获取实际学习时长数据
        // 这里使用模拟数据，但为了显示不同日期有不同数据，使用日期作为随机种子
        const dateStr = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
        // 使用日期字符串的哈希值来生成相对稳定的随机数，这样同一日期总是显示相同的数据
        let hash = 0;
        for (let j = 0; j < dateStr.length; j++) {
          hash = ((hash << 5) - hash) + dateStr.charCodeAt(j);
          hash = hash & hash; // Convert to 32bit integer
        }
        const seed = Math.abs(hash) % 100;
        const dayValue = 30 + (seed * 0.6); // 30-90分钟范围
        
        data.push({
          date: `${date.getMonth() + 1}/${date.getDate()} ${dayOfWeek}`,
          value: Math.round(dayValue),
          percentage: Math.round((dayValue / 90) * 100)
        });
      }
      return data;
    },
    

    async loadStarsEarnedData() {
      // 从各模块获取星星数据
      // TODO: 对接真实API
      this.detailData = {
        totalStars: 156,
        starsThisWeek: 12,
        listeningStars: 45,
        readingStars: 38,
        gameStars: 73
      };

      // 星星获得记录（只显示最近的5条）
      const allHistory = [
        { id: 1, icon: '🎮', action: '完成单词游戏第3关', module: '单词游戏', date: '今天 14:30', count: 5 },
        { id: 2, icon: '📚', action: '完成绘本《小王子》', module: '绘本阅读', date: '今天 10:20', count: 3 },
        { id: 3, icon: '👂', action: '完成听力练习', module: '磨耳朵听力', date: '昨天 16:45', count: 2 },
        { id: 4, icon: '🎮', action: '完成单词游戏第4关', module: '单词游戏', date: '昨天 15:00', count: 5 },
        { id: 5, icon: '📚', action: '完成绘本《三只小猪》', module: '绘本阅读', date: '11-18', count: 3 },
        { id: 6, icon: '👂', action: '完成听力练习', module: '磨耳朵听力', date: '11-17', count: 2 }
      ];
      this.starsHistory = allHistory.slice(0, 5); // 只显示最近的5条
    },

    generateCalendarData() {
      // 生成当前月份的日历数据
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth();
      const today = new Date();
      
      // 获取当月第一天是星期几
      const firstDay = new Date(year, month, 1);
      const firstDayWeek = firstDay.getDay();
      
      // 获取当月有多少天
      const lastDay = new Date(year, month + 1, 0);
      const daysInMonth = lastDay.getDate();
      
      // 获取上个月最后几天
      const prevMonthLastDay = new Date(year, month, 0).getDate();
      
      const days = [];
      
      // 添加上个月的日期（用于填充第一周）
      for (let i = firstDayWeek - 1; i >= 0; i--) {
        const day = prevMonthLastDay - i;
        const date = new Date(year, month - 1, day);
        days.push({
          day: day,
          date: date,
          hasLearning: this.checkHasLearning(date),
          isToday: false,
          isOtherMonth: true
        });
      }
      
      // 添加当月的日期
      for (let day = 1; day <= daysInMonth; day++) {
        const date = new Date(year, month, day);
        const isToday = date.toDateString() === today.toDateString();
        days.push({
          day: day,
          date: date,
          hasLearning: this.checkHasLearning(date),
          isToday: isToday,
          isOtherMonth: false
        });
      }
      
      // 添加下个月的日期（用于填充最后一周）
      const remainingDays = 42 - days.length; // 6行 * 7天 = 42
      for (let day = 1; day <= remainingDays; day++) {
        const date = new Date(year, month + 1, day);
        days.push({
          day: day,
          date: date,
          hasLearning: this.checkHasLearning(date),
          isToday: false,
          isOtherMonth: true
        });
      }
      
      this.calendarDays = days;
    },
    
    checkHasLearning(date) {
      // 检查该日期是否有学习记录
      const dateStr = this.formatDateString(date);
      const records = this.getModuleRecordsForDate(dateStr);
      return records.length > 0;
    },
    
    formatDateString(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    previousMonth() {
      const newDate = new Date(this.currentDate);
      newDate.setMonth(newDate.getMonth() - 1);
      this.currentDate = newDate;
      // 保存月份信息
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      this.generateCalendarData();
      // 更新模块学习天数
      if (this.detailType === 'learningDays') {
        this.updateModuleLearningDays();
      }
    },
    
    nextMonth() {
      const newDate = new Date(this.currentDate);
      newDate.setMonth(newDate.getMonth() + 1);
      this.currentDate = newDate;
      // 保存月份信息
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      this.generateCalendarData();
      // 更新模块学习天数
      if (this.detailType === 'learningDays') {
        this.updateModuleLearningDays();
      }
    },
    
    async viewDayDetail(day) {
      if (day.isOtherMonth) {
        // 如果点击的是其他月份的日期，切换到那个月份
        this.currentDate = new Date(day.date);
        this.generateCalendarData();
        // 更新模块学习天数
        if (this.detailType === 'learningDays') {
          this.updateModuleLearningDays();
        }
        // 切换月份后，如果该日期有学习记录，自动显示
        if (day.hasLearning) {
          this.selectedDay = day;
          const dateStr = this.formatDateString(day.date);
          this.dayLearningRecords = this.getDayLearningRecords(dateStr);
        } else {
          this.selectedDay = day;
          this.dayLearningRecords = [];
        }
        return;
      }
      
      // 设置选中的日期
      this.selectedDay = day;
      
      if (!day.hasLearning) {
        // 没有学习记录
        this.dayLearningRecords = [];
      } else {
        // TODO: 对接真实API获取该日期的学习记录
        const dateStr = this.formatDateString(day.date);
        // 根据日期生成不同的学习记录
        this.dayLearningRecords = this.getDayLearningRecords(dateStr);
      }
    },
    
    formatSelectedDate(date) {
      const year = date.getFullYear();
      const month = date.getMonth() + 1;
      const day = date.getDate();
      return `${year}年${month}月${day}日`;
    },
    
    getEffectClass(effect) {
      const classMap = {
        '优秀': 'effect-excellent',
        '良好': 'effect-good',
        '一般': 'effect-normal',
        '需改进': 'effect-need-improve'
      };
      return classMap[effect] || '';
    },
    
    getDayLearningRecords(dateStr) {
      // 模拟不同日期的学习记录
      const recordsMap = {
        '2024-11-19': [
          {
            id: 1,
            module: '磨耳朵听力',
            title: '儿童英语儿歌合集',
            time: '14:30 - 15:15',
            duration: 45,
            progress: 100,
            score: 95,
            effect: '优秀'
          },
          {
            id: 2,
            module: '绘本阅读',
            title: '小王子',
            time: '10:20 - 10:50',
            duration: 30,
            progress: 100,
            stars: 3,
            effect: '优秀'
          }
        ],
        '2024-11-18': [
          {
            id: 1,
            module: '磨耳朵听力',
            title: '基础单词发音练习',
            time: '16:00 - 16:30',
            duration: 30,
            progress: 100,
            score: 88,
            effect: '良好'
          },
          {
            id: 2,
            module: '绘本阅读',
            title: '三只小猪',
            time: '14:00 - 14:35',
            duration: 35,
            progress: 100,
            stars: 3,
            effect: '优秀'
          },
          {
            id: 3,
            module: '单词游戏',
            title: '单词游戏 - 第4关',
            time: '15:00 - 15:20',
            duration: 20,
            progress: 100,
            score: 88,
            stars: 4,
            effect: '良好'
          }
        ]
      };
      
      // 如果没有特定日期的记录，生成通用记录
      if (recordsMap[dateStr]) {
        return recordsMap[dateStr];
      }
      
      // 默认返回一些通用记录
      return [
        {
          id: 1,
          module: '磨耳朵听力',
          title: '日常对话听力训练',
          time: '10:00 - 10:40',
          duration: 40,
          progress: 80,
          score: 85,
          effect: '良好'
        }
      ];
    },

    formatTime(minutes) {
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours > 0) {
        return `${hours}小时${mins}分钟`;
      }
      return `${mins}分钟`;
    },

    goBack() {
      this.$router.push({
        name: 'ChildProgress',
        query: { childId: this.selectedChildId }
      });
    },

    goToModuleDetail(module) {
      // 保存当前月份信息到sessionStorage
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      
      // 跳转到模块详情页面，传递当前月份信息
      this.$router.push({
        name: 'ModuleDetail',
        params: { module: module },
        query: { 
          childId: this.selectedChildId,
          year: year,
          month: month
        }
      });
    },
    
    goToModuleTimeDetail(module) {
      // 学习时长详情页面点击卡片，跳转到学习时长详情页面
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      
      // 跳转到模块学习时长详情页面
      this.$router.push({
        name: 'ModuleTimeDetail',
        params: { module: module },
        query: { 
          childId: this.selectedChildId,
          year: year,
          month: month
        }
      });
    },
    
    goToModuleStarDetail(module) {
      // 获得星星详情页面点击卡片，跳转到模块星星获得详情页面
      this.$router.push({
        name: 'ModuleStarDetail',
        params: { module: module },
        query: { 
          childId: this.selectedChildId
        }
      });
    },
    
    showModuleCourses(module) {
      // 显示模块的完成课程列表
      this.selectedModule = module;
      this.loadModuleCourses(module);
    },
    
    loadModuleCourses(module) {
      // 根据模块类型加载完成课程数据
      // TODO: 对接真实API
      const allCourses = {
        listening: [
          { id: 1, name: '儿童英语儿歌合集', date: '今天 14:30', time: '14:30', progress: 100 },
          { id: 2, name: '基础单词发音练习', date: '昨天 15:00', time: '15:00', progress: 100 },
          { id: 3, name: '日常对话听力训练', date: '11-18', time: '10:20', progress: 100 },
          { id: 4, name: '英文故事 - 小红帽', date: '11-17', time: '15:30', progress: 100 },
          { id: 5, name: '英文儿歌 - ABC Song', date: '11-16', time: '09:00', progress: 100 },
          { id: 6, name: '基础单词发音练习', date: '11-15', time: '16:00', progress: 100 },
          { id: 7, name: '日常对话听力训练', date: '11-14', time: '10:20', progress: 100 },
          { id: 8, name: '英文故事 - 灰姑娘', date: '11-13', time: '15:30', progress: 100 },
          { id: 9, name: '英文儿歌 - Twinkle Twinkle', date: '11-12', time: '09:00', progress: 100 },
          { id: 10, name: '基础单词发音练习', date: '11-11', time: '16:00', progress: 100 },
          { id: 11, name: '日常对话听力训练', date: '11-10', time: '10:20', progress: 100 },
          { id: 12, name: '英文故事 - 三只小猪', date: '11-09', time: '15:30', progress: 100 }
        ],
        reading: [
          { id: 1, name: '小王子', date: '今天 10:20', time: '10:20', progress: 100 },
          { id: 2, name: '三只小猪', date: '11-18', time: '14:00', progress: 100 },
          { id: 3, name: '白雪公主', date: '11-17', time: '16:00', progress: 100 },
          { id: 4, name: '灰姑娘', date: '11-16', time: '11:00', progress: 100 },
          { id: 5, name: '小红帽', date: '11-15', time: '15:00', progress: 100 },
          { id: 6, name: '小王子', date: '11-14', time: '10:20', progress: 100 },
          { id: 7, name: '三只小猪', date: '11-13', time: '14:00', progress: 100 },
          { id: 8, name: '白雪公主', date: '11-12', time: '16:00', progress: 100 }
        ],
        game: [
          { id: 1, name: '单词游戏 - 第3关', date: '昨天 16:45', time: '16:45', progress: 100 },
          { id: 2, name: '单词游戏 - 第4关', date: '11-17', time: '15:00', progress: 100 },
          { id: 3, name: '单词游戏 - 第5关', date: '11-16', time: '16:45', progress: 100 },
          { id: 4, name: '单词游戏 - 第2关', date: '11-15', time: '10:00', progress: 100 },
          { id: 5, name: '单词游戏 - 第1关', date: '11-14', time: '09:30', progress: 100 },
          { id: 6, name: '单词游戏 - 第3关', date: '11-13', time: '14:30', progress: 100 },
          { id: 7, name: '单词游戏 - 第4关', date: '11-12', time: '15:00', progress: 100 },
          { id: 8, name: '单词游戏 - 第5关', date: '11-11', time: '16:45', progress: 100 }
        ]
      };
      
      this.moduleCourses = allCourses[module] || [];
    },
    
    getModuleTitle(module) {
      const titles = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏'
      };
      return titles[module] || '';
    },
    
    getModuleIcon(module) {
      const icons = {
        listening: '👂',
        reading: '📚',
        game: '🎮'
      };
      return icons[module] || '';
    },
    
    showModuleTimeDetail(module) {
      // 显示模块的学习时长详情
      this.selectedTimeModule = module;
      this.loadModuleTimeRecords(module);
    },
    
    loadModuleTimeRecords(module) {
      // 根据模块类型加载学习时长记录
      // TODO: 对接真实API
      const allRecords = {
        listening: [
          { id: 1, title: '儿童英语儿歌合集', date: '今天 14:30', time: '14:30 - 15:15', duration: 45 },
          { id: 2, title: '基础单词发音练习', date: '昨天 15:00', time: '16:00 - 16:30', duration: 30 },
          { id: 3, title: '日常对话听力训练', date: '11-18', time: '10:20 - 11:00', duration: 40 },
          { id: 4, title: '英文故事 - 小红帽', date: '11-17', time: '15:30 - 16:20', duration: 50 },
          { id: 5, title: '英文儿歌 - ABC Song', date: '11-16', time: '09:00 - 09:25', duration: 25 }
        ],
        reading: [
          { id: 1, title: '小王子', date: '今天 10:20', time: '10:20 - 10:50', duration: 30 },
          { id: 2, title: '三只小猪', date: '11-18', time: '14:00 - 14:35', duration: 35 },
          { id: 3, title: '白雪公主', date: '11-17', time: '16:00 - 16:45', duration: 45 },
          { id: 4, title: '灰姑娘', date: '11-16', time: '11:00 - 11:40', duration: 40 }
        ],
        game: [
          { id: 1, title: '单词游戏 - 第3关', date: '昨天 16:45', time: '14:30 - 14:45', duration: 15 },
          { id: 2, title: '单词游戏 - 第4关', date: '11-17', time: '15:00 - 15:20', duration: 20 },
          { id: 3, title: '单词游戏 - 第5关', date: '11-16', time: '16:45 - 17:10', duration: 25 },
          { id: 4, title: '单词游戏 - 第2关', date: '11-15', time: '10:00 - 10:15', duration: 15 }
        ]
      };
      
      this.moduleTimeRecords = allRecords[module] || [];
    },
    
    async loadAllRecordsData() {
      // 加载所有学习记录
      // TODO: 对接真实API
      const allRecords = this.getAllRecords();
      
      // 转换为显示格式，按日期倒序排序（最新的在前）
      this.allRecordsList = allRecords
        .sort((a, b) => {
          const dateA = new Date(a.date);
          const dateB = new Date(b.date);
          return dateB - dateA; // 最新的在前
        })
        .map(record => {
          // 确定模块类型
          let module = record.module;
          if (!module) {
            if (record.title.includes('听力') || record.title.includes('儿歌') || record.title.includes('故事')) {
              module = 'listening';
            } else if (record.title.includes('绘本') || record.title.includes('小王子') || record.title.includes('三只小猪') || 
                       record.title.includes('白雪公主') || record.title.includes('灰姑娘') || record.title.includes('小红帽')) {
              module = 'reading';
            } else if (record.title.includes('单词游戏') || record.title.includes('第')) {
              module = 'game';
            }
          }
          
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
          
          return {
            id: record.id,
            title: record.title,
            description: record.title,
            date: dateStr,
            time: record.time || '',
            duration: record.duration || 0,
            module: module || 'listening'
          };
        });
    },
    
    getAllRecords() {
      // 获取所有学习记录，与 ChildProgress.vue 保持一致
      const listeningRecords = [
        { id: 1, title: '儿童英语儿歌合集', date: '2025-11-01', duration: 45, stars: 2, module: 'listening', time: '14:30' },
        { id: 2, title: '基础单词发音练习', date: '2025-11-04', duration: 30, stars: 2, module: 'listening', time: '16:00' },
        { id: 3, title: '日常对话听力训练', date: '2025-11-06', duration: 40, stars: 2, module: 'listening', time: '10:20' },
        { id: 4, title: '英文故事 - 小红帽', date: '2025-11-09', duration: 50, stars: 3, module: 'listening', time: '15:30' },
        { id: 5, title: '英文儿歌 - ABC Song', date: '2025-11-12', duration: 25, stars: 2, module: 'listening', time: '09:00' },
        { id: 6, title: '儿童英语儿歌合集', date: '2025-12-01', duration: 45, stars: 2, module: 'listening', time: '14:30' },
        { id: 7, title: '基础单词发音练习', date: '2025-12-04', duration: 30, stars: 2, module: 'listening', time: '16:00' },
        { id: 8, title: '日常对话听力训练', date: '2025-12-06', duration: 40, stars: 2, module: 'listening', time: '10:20' },
        { id: 9, title: '英文故事 - 小红帽', date: '2025-12-09', duration: 50, stars: 3, module: 'listening', time: '15:30' }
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
    }
  }
};
</script>

<style scoped>
.progress-detail {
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

.child-selector {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  padding: 6px 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.child-selector label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 12px;
  white-space: nowrap;
}

.child-select {
  padding: 4px 8px;
  border: 1.5px solid #e0e0e0;
  border-radius: 6px;
  font-size: 12px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 100px;
}

.child-select:hover {
  border-color: #667eea;
}

.child-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.content-container {
  max-width: 1400px;
  margin: 0 auto;
}

.detail-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.summary-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 15px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 25px;
  margin-bottom: 30px;
  color: white;
}

.summary-icon {
  font-size: 64px;
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  flex-shrink: 0;
}

.summary-content {
  flex: 1;
}

.summary-label {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.summary-value {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 8px;
}

.summary-change {
  font-size: 14px;
  font-weight: 600;
}

.summary-change.positive {
  color: #4ade80;
}

.modules-breakdown {
  margin-bottom: 30px;
}

.modules-breakdown h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.module-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}

.module-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
  transform: translateY(-2px);
}

.module-arrow {
  font-size: 20px;
  color: #7f8c8d;
  transition: all 0.3s ease;
  opacity: 0.5;
  margin-left: auto;
}

.module-item:hover .module-arrow {
  opacity: 1;
  transform: translateX(5px);
  color: #667eea;
}

.module-icon {
  font-size: 40px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 12px;
  flex-shrink: 0;
}

.module-info {
  flex: 1;
}

.module-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.module-value {
  font-size: 24px;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 8px;
}

.module-stats {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 8px;
}

.module-stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.module-stat-item .stat-label {
  color: #7f8c8d;
  font-weight: 500;
}

.module-stat-item .stat-value {
  color: #2c3e50;
  font-weight: 600;
}

.module-percentage {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 600;
  margin-top: 4px;
}

.module-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.module-progress span {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
  min-width: 45px;
}

.calendar-wrapper {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-top: 30px;
}

.calendar-section {
  max-width: 100%;
}

.calendar-section h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding: 8px 0;
}

.calendar-month {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.calendar-nav-btn {
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  padding: 6px 12px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #2c3e50;
}

.calendar-nav-btn:hover {
  border-color: #667eea;
  color: #667eea;
  background: white;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  margin-bottom: 8px;
}

.weekday {
  text-align: center;
  font-size: 12px;
  font-weight: 600;
  color: #7f8c8d;
  padding: 6px 0;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
}

.calendar-day {
  aspect-ratio: 1;
  background: #f8f9fa;
  border: 1.5px solid #e0e0e0;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  min-height: 40px;
}

.calendar-day:hover {
  border-color: #667eea;
  transform: scale(1.05);
  z-index: 1;
}

.calendar-day.has-learning {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.calendar-day.has-learning:hover {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  transform: scale(1.08);
}

.calendar-day.is-today {
  border: 2px solid #f39c12;
  box-shadow: 0 0 0 2px rgba(243, 156, 18, 0.2);
}

.calendar-day.is-today.has-learning {
  border: 2px solid #f39c12;
  box-shadow: 0 0 0 2px rgba(243, 156, 18, 0.3), 0 2px 8px rgba(102, 126, 234, 0.3);
}

.calendar-day.is-selected {
  border: 2px solid #27ae60;
  box-shadow: 0 0 0 2px rgba(39, 174, 96, 0.3);
}

.calendar-day.is-selected.has-learning {
  border: 2px solid #27ae60;
  box-shadow: 0 0 0 2px rgba(39, 174, 96, 0.3), 0 2px 8px rgba(102, 126, 234, 0.3);
}

/* 日期学习记录区域 */
.day-records-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  max-height: 600px;
  overflow-y: auto;
}

.day-records-section h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e0e0e0;
  font-weight: 600;
}

.day-records-content {
  min-height: 200px;
}

.day-records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.day-record-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.day-record-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.day-record-header {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.day-record-module {
  font-size: 14px;
  color: #667eea;
  font-weight: 600;
  margin-bottom: 5px;
}

.day-record-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.day-record-details {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-label {
  font-size: 14px;
  color: #7f8c8d;
  min-width: 100px;
}

.detail-value {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 600;
}

.effect-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
}

.effect-excellent {
  background: #d4edda;
  color: #155724;
}

.effect-good {
  background: #d1ecf1;
  color: #0c5460;
}

.effect-normal {
  background: #fff3cd;
  color: #856404;
}

.effect-need-improve {
  background: #f8d7da;
  color: #721c24;
}

.calendar-day.is-other-month {
  opacity: 0.3;
  background: #f0f0f0;
}

.calendar-day.is-other-month.has-learning {
  opacity: 0.6;
}

.day-number {
  font-size: 14px;
  font-weight: 600;
}

.courses-list {
  margin-top: 30px;
}

.courses-list h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.course-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.course-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.course-icon {
  font-size: 36px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 12px;
  flex-shrink: 0;
}

.course-info {
  flex: 1;
}

.course-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.course-module {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.course-date {
  font-size: 12px;
  color: #95a5a6;
}

/* 模块课程列表样式 */
.module-courses-section {
  margin-top: 30px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.module-courses-section h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e0e0e0;
  font-weight: 600;
}

.courses-list-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.course-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 15px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.course-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
  transform: translateY(-2px);
}

.course-card .course-icon {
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

.course-card .course-info {
  flex: 1;
}

.course-card .course-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.course-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #7f8c8d;
}

.course-progress {
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-bar-small {
  flex: 1;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill-small {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 12px;
  font-weight: 600;
  color: #667eea;
  min-width: 40px;
}

/* 模块学习时长详情样式 */
.module-time-detail-section {
  margin-top: 30px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.module-time-detail-section h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e0e0e0;
  font-weight: 600;
}

.time-records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.time-record-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 15px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.time-record-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
  transform: translateY(-2px);
}

.time-record-icon {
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

.time-record-info {
  flex: 1;
}

.time-record-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.time-record-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #7f8c8d;
}

.time-record-duration {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.duration-label {
  color: #7f8c8d;
  font-weight: 500;
}

.duration-value {
  color: #667eea;
  font-weight: 600;
}

.time-chart-section {
  margin-top: 30px;
}

.time-chart-section h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.time-chart-section {
  margin-top: 30px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.chart-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
  font-weight: 600;
}

.chart-controls {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.date-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.date-selector label {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 500;
  white-space: nowrap;
}

.week-range-display {
  font-size: 13px;
  color: #7f8c8d;
  font-style: italic;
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

.date-separator {
  font-size: 14px;
  color: #7f8c8d;
  margin: 0 4px;
}

.chart-container {
  height: 300px;
  margin-top: 20px;
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  width: 100%;
  height: 100%;
  gap: 8px;
}

.chart-bar {
  flex: 0 0 70px;
  max-width: 70px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 6px 6px 0 0;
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
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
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

.stars-history {
  margin-top: 20px;
}

.stars-history h2 {
  color: #2c3e50;
  font-size: 16px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.stars-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.star-record {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 12px 15px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.star-record:hover {
  border-color: #f39c12;
  box-shadow: 0 2px 8px rgba(243, 156, 18, 0.2);
}

.star-icon {
  font-size: 28px;
  width: 45px;
  height: 45px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 10px;
  flex-shrink: 0;
}

.star-info {
  flex: 1;
  min-width: 0;
}

.star-action {
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.star-module {
  font-size: 12px;
  color: #7f8c8d;
  margin-bottom: 3px;
}

.star-date {
  font-size: 11px;
  color: #95a5a6;
}

.star-count {
  font-size: 16px;
  font-weight: 700;
  color: #f39c12;
  flex-shrink: 0;
}

/* 所有学习记录样式 */
.all-records-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.all-records-section h2 {
  color: #2c3e50;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e0e0e0;
}

.all-records-section .records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.all-records-section .record-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.all-records-section .record-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.all-records-section .record-icon {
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

.all-records-section .record-content {
  flex: 1;
  min-width: 0;
}

.all-records-section .record-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.all-records-section .record-desc {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 8px;
}

.all-records-section .record-meta {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #95a5a6;
}

.all-records-section .record-time {
  color: #7f8c8d;
}

.all-records-section .record-duration {
  color: #667eea;
  font-weight: 500;
}

.all-records-section .record-status {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.all-records-section .record-status.completed {
  background: #d4edda;
  color: #155724;
}

.all-records-section .empty-records {
  text-align: center;
  padding: 60px 20px;
  color: #95a5a6;
}

.all-records-section .empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.all-records-section .empty-text {
  font-size: 16px;
  color: #7f8c8d;
}

@media (max-width: 768px) {
  .page-header {
    flex-wrap: wrap;
    gap: 15px;
  }

  .page-header h1 {
    font-size: 22px;
  }

  .child-selector {
    margin-left: auto;
    order: 3;
    width: 100%;
    justify-content: space-between;
  }

  .child-select {
    min-width: 150px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .modules-grid {
    grid-template-columns: 1fr;
  }

  .calendar-wrapper {
    grid-template-columns: 1fr;
  }

  .calendar-grid {
    grid-template-columns: repeat(7, 1fr);
    gap: 5px;
  }

  .day-records-section {
    max-height: none;
  }

  .courses-grid {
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


@media (max-width: 768px) {
  .calendar-wrapper {
    grid-template-columns: 1fr;
  }

  .day-records-section {
    max-height: none;
  }
}
</style>