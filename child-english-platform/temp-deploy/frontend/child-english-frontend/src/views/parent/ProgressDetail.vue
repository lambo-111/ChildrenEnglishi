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

    <!-- 模块详情弹窗 -->
    <ModuleDetail
      v-if="showModuleModal"
      :module-type-prop="modalModuleType"
      :child-id-prop="selectedChildId"
      :year-prop="modalYear"
      :month-prop="modalMonth"
      :inline-mode="true"
      @close="showModuleModal = false"
    />

  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import ModuleDetail from './ModuleDetail.vue';

export default {
  name: 'ProgressDetail',
  components: { ModuleDetail },
  data() {
    return {
      detailType: '', // learningDays, completedCourses, learningTime, starsEarned, allRecords
      selectedChildId: null,
      children: [],
      learningRecords: [],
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
      allRecordsList: [], // 所有学习记录列表
      learningRecordsCache: {}, // 缓存学习记录数据 { date: [{ moduleType, studyTimeMinutes, ... }] }
      showModuleModal: false,
      modalModuleType: 'listening',
      modalYear: new Date().getFullYear(),
      modalMonth: new Date().getMonth() + 1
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
    this.selectedChildId = this.$route.query.childId ? parseInt(this.$route.query.childId) : null;
    
    // 从路由参数或sessionStorage恢复月份信息
    if (this.$route.query.year && this.$route.query.month) {
      const year = parseInt(this.$route.query.year);
      const month = parseInt(this.$route.query.month);
      this.currentDate = new Date(year, month - 1, 1);
    } else if (sessionStorage.getItem('progressDetailMonth')) {
      const savedMonth = JSON.parse(sessionStorage.getItem('progressDetailMonth'));
      this.currentDate = new Date(savedMonth.year, savedMonth.month - 1, 1);
    }
    
    await this.loadChildren();
    await this.loadLearningRecords();
    await this.loadDetailData();
  },
  methods: {
    async loadChildren() {
      try {
        const response = await childEnglishApi.getParentChildren();
        if (response && response.code === 200 && Array.isArray(response.data)) {
          this.children = response.data.map(child => ({
            id: child.id,
            name: child.name || child.nickname || '',
            age: child.age || 0,
            username: child.username || '',
            nickname: child.nickname || child.name || ''
          }));

          if (!this.selectedChildId && this.children.length > 0) {
            this.selectedChildId = this.children[0].id;
          }
        } else {
          this.children = [];
          this.selectedChildId = null;
        }
      } catch (error) {
        console.error('获取孩子列表异常:', error);
        this.children = [];
        this.selectedChildId = null;
      }
    },

    async loadLearningRecords() {
      if (!this.selectedChildId) {
        this.learningRecords = [];
        this.learningRecordsCache = {};
        return;
      }

      try {
        const startDate = new Date(2000, 0, 1);
        const endDate = new Date();
        const response = await childEnglishApi.getStudentLearningRecords(
          this.selectedChildId,
          startDate,
          endDate
        );

        if (response && response.code === 200 && Array.isArray(response.data)) {
          this.learningRecords = response.data;
        } else {
          this.learningRecords = [];
        }

        this.learningRecordsCache = {};
        this.learningRecords.forEach(r => {
          const dateStr = r && r.studyDate;
          if (!dateStr) return;
          if (!this.learningRecordsCache[dateStr]) {
            this.learningRecordsCache[dateStr] = [];
          }
          this.learningRecordsCache[dateStr].push(r);
        });
      } catch (error) {
        console.error('加载学习记录失败:', error);
        this.learningRecords = [];
        this.learningRecordsCache = {};
      }
    },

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
      if (!this.selectedChildId) {
        this.learningRecordsCache = {};
      }
      if (!this.learningRecordsCache) {
        this.learningRecordsCache = {};
      }
      
      // 生成日历数据
      this.generateCalendarData();
      // 根据当前月份计算各模块学习天数
      this.updateModuleLearningDays();
    },
    
    updateModuleLearningDays() {
      // 使用全部记录计算各模块学习天数（不再按月份截断，展示实际累计天数）
      const learningDates = Object.keys(this.learningRecordsCache || {});
      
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

      // 计算本周学习天数（周一到周日）
      const today = new Date();
      const dayOfWeek = today.getDay();
      const daysToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      const weekStart = new Date(today);
      weekStart.setDate(today.getDate() - daysToMonday);
      weekStart.setHours(0, 0, 0, 0);
      const weekEnd = new Date(weekStart);
      weekEnd.setDate(weekStart.getDate() + 6);
      weekEnd.setHours(23, 59, 59, 999);
      const weekDays = new Set();
      learningDates.forEach(dateStr => {
        try {
          const d = new Date(`${dateStr}T00:00:00`);
          if (!isNaN(d.getTime()) && d >= weekStart && d <= weekEnd) {
            const moduleRecords = this.getModuleRecordsForDate(dateStr);
            if (moduleRecords.length > 0) {
              weekDays.add(dateStr);
            }
          }
        } catch (e) {
          // ignore
        }
      });
      
      this.detailData = {
        totalDays: uniqueDays.size,
        daysThisWeek: weekDays.size,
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
      // 从缓存的学习记录中获取指定月份的所有学习日期
      const monthStr = String(month + 1).padStart(2, '0');
      const yearMonth = `${year}-${monthStr}`;
      
      // 从缓存中筛选出当前月份的日期
      const learningDates = Object.keys(this.learningRecordsCache || {}).filter(date => {
        return date.startsWith(yearMonth);
      });
      
      return learningDates.sort();
    },
    
    getModuleRecordsForDate(dateStr) {
      const records = this.learningRecordsCache[dateStr] || [];
      const moduleNameMap = {
        'listening': '磨耳朵听力',
        'Listening': '磨耳朵听力',
        'reading': '绘本阅读',
        'Reading': '绘本阅读',
        'game': '单词游戏',
        'Game': '单词游戏',
        'games': '单词游戏',
        'Games': '单词游戏'
      };
      
      return records.map(record => {
        const moduleTypeRaw = record && record.moduleType ? record.moduleType : '';
        const moduleType = moduleTypeRaw.toString().toLowerCase();
        const moduleName = moduleNameMap[moduleType] || moduleNameMap[moduleTypeRaw] || moduleTypeRaw || '';
        return {
          module: moduleName,
          moduleType: moduleTypeRaw,
          studyTimeMinutes: typeof record.studyTimeMinutes === 'number' ? record.studyTimeMinutes : 0,
          completedCount: typeof record.completedCount === 'number' ? record.completedCount : 0,
          starsEarned: typeof record.starsEarned === 'number' ? record.starsEarned : 0,
          progressPercent: typeof record.progressPercent === 'number' ? record.progressPercent : undefined,
          progressDetail: record.progressDetail
        };
      });
    },

    async loadCompletedCoursesData() {
      const records = this.getAllRecords();
      const thisWeekRecords = this.getThisWeekRecords(records);

      const listeningCourses = records.filter(r => r.module === 'listening').length;
      const readingCourses = records.filter(r => r.module === 'reading').length;
      const gameLevels = records.filter(r => r.module === 'game').length;
      const totalCourses = records.length;

      const coursesThisWeek = thisWeekRecords.length;

      const listeningProgress = listeningCourses > 0 ? 100 : 0;
      const readingProgress = readingCourses > 0 ? 100 : 0;
      const gameProgress = gameLevels > 0 ? 100 : 0;

      this.detailData = {
        totalCourses,
        coursesThisWeek,
        listeningCourses,
        readingCourses,
        gameLevels,
        listeningProgress,
        readingProgress,
        gameProgress
      };

      this.recentCourses = records.slice(0, 6).map((r, idx) => {
        const moduleMap = { listening: '磨耳朵听力', reading: '绘本阅读', game: '单词游戏' };
        const iconMap = { listening: '👂', reading: '📚', game: '🎮' };
        return {
          id: r.id || idx,
          icon: iconMap[r.module] || '📚',
          name: r.title,
          module: moduleMap[r.module] || '',
          date: r.date
        };
      });
    },

    async loadLearningTimeData() {
      const records = this.getAllRecords();
      const thisWeekRecords = this.getThisWeekRecords(records);

      const sumByModule = (module) => records
        .filter(r => r.module === module)
        .reduce((sum, r) => sum + (r.duration || 0), 0);

      const totalTime = records.reduce((sum, r) => sum + (r.duration || 0), 0);
      const listeningTime = sumByModule('listening');
      const readingTime = sumByModule('reading');
      const gameTime = sumByModule('game');

      const timeThisWeek = thisWeekRecords.reduce((sum, r) => sum + (r.duration || 0), 0);

      const uniqueDays = (module) => {
        const days = new Set(records.filter(r => r.module === module).map(r => r.date));
        days.delete(undefined);
        return days.size;
      };

      this.detailData = {
        totalTime,
        timeThisWeek,
        listeningTime,
        readingTime,
        gameTime,
        listeningDays: uniqueDays('listening'),
        readingDays: uniqueDays('reading'),
        gameDays: uniqueDays('game'),
        listeningPercentage: totalTime > 0 ? Math.round((listeningTime / totalTime) * 100) : 0,
        readingPercentage: totalTime > 0 ? Math.round((readingTime / totalTime) * 100) : 0,
        gamePercentage: totalTime > 0 ? Math.round((gameTime / totalTime) * 100) : 0
      };

      const today = new Date();
      this.selectedChartDate = this.formatDateForInput(today);
      this.updateTimeChartData();
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },

    // 从localStorage读取星星数据（与学生端一致）
    getStarsFromLocalStorage() {
      // 听力星星
      const listeningData = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      const listeningStars = listeningData.totalStars || 0;
      
      // 阅读星星
      const readingData = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
      const readingStars = readingData.totalStars || 0;
      
      // 游戏星星：从三个难度的进度中累加
      let gameStars = 0;
      const difficulties = ['easy', 'medium', 'hard'];
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');
        Object.keys(progress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = progress[levelKey];
            if (typeof levelData.totalStars === 'number') {
              gameStars += levelData.totalStars;
            }
          }
        });
      });
      
      return {
        listening: listeningStars,
        reading: readingStars,
        game: gameStars,
        total: listeningStars + readingStars + gameStars
      };
    },

    getThisWeekRecords(records) {
      if (!Array.isArray(records) || records.length === 0) return [];

      const today = new Date();
      const dayOfWeek = today.getDay();
      const daysToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      const startOfWeek = new Date(today);
      startOfWeek.setDate(today.getDate() - daysToMonday);
      startOfWeek.setHours(0, 0, 0, 0);

      const endOfWeek = new Date(startOfWeek);
      endOfWeek.setDate(startOfWeek.getDate() + 6);
      endOfWeek.setHours(23, 59, 59, 999);

      return records.filter(record => {
        if (!record || !record.date) return false;
        try {
          const recordDate = new Date(`${record.date}T00:00:00`);
          if (isNaN(recordDate.getTime())) return false;
          return recordDate >= startOfWeek && recordDate <= endOfWeek;
        } catch (e) {
          return false;
        }
      });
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
      const records = this.getAllRecords();
      const dayTotals = [];

      for (let i = 0; i < 7; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        const dateStr = this.formatDateForInput(date);
        const total = records
          .filter(r => r.date === dateStr)
          .reduce((sum, r) => sum + (r.duration || 0), 0);
        dayTotals.push(total);
      }

      const maxValue = Math.max(0, ...dayTotals);
      const data = [];

      for (let i = 0; i < 7; i++) {
        const date = new Date(startDate);
        date.setDate(startDate.getDate() + i);
        const dayOfWeek = weekdays[date.getDay()];
        const value = dayTotals[i];
        data.push({
          date: `${date.getMonth() + 1}/${date.getDate()} ${dayOfWeek}`,
          value,
          percentage: maxValue > 0 ? Math.round((value / maxValue) * 100) : 0
        });
      }
      return data;
    },
    

    async loadStarsEarnedData() {
      const records = this.getAllRecords();
      const thisWeekRecords = this.getThisWeekRecords(records);

      // 从localStorage读取星星（与学生端一致）
      const starsData = this.getStarsFromLocalStorage();

      const starsThisWeek = thisWeekRecords.reduce((sum, r) => sum + (r.stars || 0), 0);

      this.detailData = {
        totalStars: starsData.total,
        starsThisWeek,
        listeningStars: starsData.listening,
        readingStars: starsData.reading,
        gameStars: starsData.game
      };

      const iconMap = { listening: '👂', reading: '📚', game: '🎮' };
      const moduleMap = { listening: '磨耳朵听力', reading: '绘本阅读', game: '单词游戏' };
      this.starsHistory = records
        .filter(r => (r.stars || 0) > 0)
        .slice(0, 5)
        .map((r, idx) => ({
          id: r.id || idx,
          icon: iconMap[r.module] || '⭐',
          action: r.title,
          module: moduleMap[r.module] || '',
          date: r.date,
          count: r.stars || 0
        }));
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
    
    async previousMonth() {
      const newDate = new Date(this.currentDate);
      newDate.setMonth(newDate.getMonth() - 1);
      this.currentDate = newDate;
      // 保存月份信息
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      
      // 如果是学习天数详情，重新加载数据
      if (this.detailType === 'learningDays') {
        await this.loadLearningDaysData();
      } else {
        this.generateCalendarData();
      }
    },
    
    async nextMonth() {
      const newDate = new Date(this.currentDate);
      newDate.setMonth(newDate.getMonth() + 1);
      this.currentDate = newDate;
      // 保存月份信息
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
      
      // 如果是学习天数详情，重新加载数据
      if (this.detailType === 'learningDays') {
        await this.loadLearningDaysData();
      } else {
        this.generateCalendarData();
      }
    },
    
    async viewDayDetail(day) {
      if (day.isOtherMonth) {
        // 如果点击的是其他月份的日期，切换到那个月份
        this.currentDate = new Date(day.date);
        // 保存月份信息
        const year = this.currentDate.getFullYear();
        const month = this.currentDate.getMonth() + 1;
        sessionStorage.setItem('progressDetailMonth', JSON.stringify({ year, month }));
        
        // 如果是学习天数详情，重新加载数据
        if (this.detailType === 'learningDays') {
          await this.loadLearningDaysData();
        } else {
          this.generateCalendarData();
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
      const records = this.learningRecordsCache[dateStr] || [];
      const moduleNameMap = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏'
      };
      
      return records.map((record, idx) => {
        const moduleType = (record && record.moduleType ? record.moduleType : '').toString().toLowerCase();
        const module = moduleNameMap[moduleType] || '学习';
        const progress = typeof record.progressPercent === 'number' ? record.progressPercent : 0;
        return {
          id: record.id || `${moduleType}_${idx}`,
          module,
          title: record.progressDetail || '学习记录',
          time: '',
          duration: typeof record.studyTimeMinutes === 'number' ? record.studyTimeMinutes : 0,
          progress,
          score: undefined,
          stars: typeof record.starsEarned === 'number' ? record.starsEarned : 0,
          effect: progress >= 90 ? '优秀' : progress >= 75 ? '良好' : '一般'
        };
      });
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
      // 弹窗展示模块详情，不跳转路由
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      this.modalModuleType = module;
      this.modalYear = year;
      this.modalMonth = month;
      this.showModuleModal = true;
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

      const records = this.getAllRecords().filter(r => r.module === module);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      const yesterday = new Date(today);
      yesterday.setDate(today.getDate() - 1);

      const formatRelative = (dateStr) => {
        try {
          const d = new Date(`${dateStr}T00:00:00`);
          if (isNaN(d.getTime())) return dateStr;
          if (d >= today) return '今天';
          if (d >= yesterday) return '昨天';
          return `${d.getMonth() + 1}-${d.getDate()}`;
        } catch (e) {
          return dateStr;
        }
      };

      this.moduleCourses = records.map((r, idx) => ({
        id: r.id || idx,
        name: r.title,
        date: formatRelative(r.date),
        time: r.time || '',
        progress: typeof r.progress === 'number' ? r.progress : 0
      }));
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

      const records = this.getAllRecords().filter(r => r.module === module);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      const yesterday = new Date(today);
      yesterday.setDate(today.getDate() - 1);

      const formatRelative = (dateStr) => {
        try {
          const d = new Date(`${dateStr}T00:00:00`);
          if (isNaN(d.getTime())) return dateStr;
          if (d >= today) return '今天';
          if (d >= yesterday) return '昨天';
          return `${d.getMonth() + 1}-${d.getDate()}`;
        } catch (e) {
          return dateStr;
        }
      };

      this.moduleTimeRecords = records.map((r, idx) => ({
        id: r.id || idx,
        title: r.title,
        date: formatRelative(r.date),
        time: r.time || '',
        duration: r.duration || 0
      }));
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
          const recordDate = new Date(`${record.date}T00:00:00`);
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
      if (!this.selectedChildId || !Array.isArray(this.learningRecords)) {
        return [];
      }

      const moduleNameMap = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏'
      };

      const normalizeModule = (moduleType) => {
        const t = (moduleType || '').toString().toLowerCase();
        if (t.includes('listen')) return 'listening';
        if (t.includes('read')) return 'reading';
        if (t.includes('game')) return 'game';
        return t === 'listening' || t === 'reading' || t === 'game' ? t : 'listening';
      };

      const records = this.learningRecords
        .filter(r => r && typeof r.studyDate === 'string')
        .map((r, index) => {
          const module = normalizeModule(r.moduleType);
          const dateStr = r.studyDate;
          const ts = new Date(`${dateStr}T00:00:00`).getTime();
          return {
            id: r.id || `${module}_${index}`,
            title: r.progressDetail || moduleNameMap[module] || '学习记录',
            date: dateStr,
            time: '',
            duration: typeof r.studyTimeMinutes === 'number' ? r.studyTimeMinutes : 0,
            stars: typeof r.starsEarned === 'number' ? r.starsEarned : 0,
            module,
            progress: typeof r.progressPercent === 'number' ? r.progressPercent : 0,
            timestamp: isNaN(ts) ? 0 : ts
          };
        });

      records.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));
      return records;
    },

    // 读取本地游戏记录（与学生端一致）
    buildGameRecordsFromStorage() {
      return [];
    },

    // 获取单词游戏关卡名称（与学生端保持一致）
    getGameLevelName(difficulty, level) {
      const levelConfigs = this.getLevelConfigsByDifficultyStatic(difficulty);
      if (levelConfigs && levelConfigs[level - 1]) {
        return `单词游戏 - ${levelConfigs[level - 1].name}`;
      }
      return `单词游戏 - 第${level}关`;
    },

    // 关卡配置静态表（从学生端复用）
    getLevelConfigsByDifficultyStatic(difficulty) {
      if (difficulty === 'easy') {
        const levels = [];
        const letterGroups = [
          { name: '字母A-D' }, { name: '字母E-H' }, { name: '字母I-L' },
          { name: '字母M-P' }, { name: '字母Q-T' }, { name: '字母U-X' }
        ];
        letterGroups.forEach(group => levels.push(group));
        const commonObjects = [
          { name: '水果乐园' }, { name: '日常用品' }, { name: '动物朋友' },
          { name: '交通工具' }, { name: '身体部位' }, { name: '颜色世界' },
          { name: '数字王国' }, { name: '食物天地' }, { name: '学校用品' },
          { name: '家庭成员' }, { name: '自然景观' }, { name: '天气变化' },
          { name: '动作词汇' }, { name: '综合练习' }
        ];
        commonObjects.forEach(obj => levels.push(obj));
        return levels;
      } else if (difficulty === 'medium') {
        return [
          { name: '基础单词1' }, { name: '基础单词2' }, { name: '基础单词3' },
          { name: '动物世界' }, { name: '动物朋友' }, { name: '颜色认知' },
          { name: '多彩世界' }, { name: '数字学习' }, { name: '数字应用' },
          { name: '身体部位' }, { name: '身体认知' }, { name: '家庭成员' },
          { name: '家庭关系' }, { name: '学校用品' }, { name: '校园生活' },
          { name: '食物单词' }, { name: '美味食物' }, { name: '动作单词' },
          { name: '日常动作' }, { name: '时间表达' }, { name: '星期月份' },
          { name: '天气词汇' }, { name: '季节变化' }, { name: '形状认知' },
          { name: '综合测试' }
        ];
      }

      return [
        { name: '初中基础1' }, { name: '初中基础2' }, { name: '初中基础3' },
        { name: '学科词汇' }, { name: '数学词汇' }, { name: '科学词汇' },
        { name: '情感表达' }, { name: '情绪词汇' }, { name: '时间表达' },
        { name: '时间管理' }, { name: '天气词汇' }, { name: '气候环境' },
        { name: '运动项目' }, { name: '体育运动' }, { name: '交通工具' },
        { name: '出行方式' }, { name: '职业词汇' }, { name: '工作职业' },
        { name: '形容词1' }, { name: '形容词2' }, { name: '动词短语1' },
        { name: '动词短语2' }, { name: '名词词汇' }, { name: '副词应用' },
        { name: '介词用法' }, { name: '连词连接' }, { name: '日常对话' },
        { name: '情景交际' }, { name: '阅读理解' }, { name: '综合测试' }
      ];
    },

    // HH:mm
    formatClockTime(dateObj) {
      const hours = String(dateObj.getHours()).padStart(2, '0');
      const mins = String(dateObj.getMinutes()).padStart(2, '0');
      return `${hours}:${mins}`;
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