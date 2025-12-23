<template>
  <div class="personal-statistics">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📊 个人学习统计</h1>
      <div class="header-actions">
        <button class="action-btn achievement-btn" @click="goToAchievements">
          🏆 最近成就
        </button>
        <button class="action-btn refresh-btn" @click="refreshData">
          🔄 刷新
        </button>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <!-- 今日统计卡片（第一行） -->
      <div class="stats-section">
        <h2 class="section-title">📅 今日学习</h2>
        <div class="stats-grid">
          <div class="stat-card success">
            <div class="stat-icon">⏱️</div>
            <div class="stat-content">
              <div class="stat-label">今日学习时长</div>
              <div class="stat-value">{{ formatTime(statistics.todayTime) }}</div>
            </div>
          </div>

          <div class="stat-card info">
            <div class="stat-icon">✅</div>
            <div class="stat-content">
              <div class="stat-label">今日完成内容</div>
              <div class="stat-value">{{ statistics.todayCompleted }}</div>
            </div>
          </div>

          <div class="stat-card warning">
            <div class="stat-icon">⭐</div>
            <div class="stat-content">
              <div class="stat-label">今日获得星星</div>
              <div class="stat-value">{{ statistics.todayStars }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 总体统计卡片（第二行） -->
      <div class="stats-section">
        <div class="section-header-with-filter">
          <h2 class="section-title">📊 学习统计</h2>
          <div class="time-range-selector">
            <label>统计范围：</label>
            <select v-model="timeRange" @change="updateStatistics" class="range-select">
              <option value="all">全部</option>
              <option value="day">日</option>
              <option value="week">周</option>
              <option value="month">月</option>
            </select>
            <input 
              v-if="timeRange !== 'all'"
              type="date" 
              v-model="selectedTimeRangeDate" 
              @change="updateStatistics"
              class="range-date-input"
            />
          </div>
        </div>
        <div class="stats-grid">
          <div class="stat-card primary">
            <div class="stat-icon">📚</div>
            <div class="stat-content">
              <div class="stat-label">总学习天数</div>
              <div class="stat-value">{{ statistics.totalDays }}</div>
              <div class="stat-change" v-if="timeRange === 'all'">连续学习 {{ statistics.currentStreak }} 天</div>
              <div class="stat-change" v-else>{{ getTimeRangeLabel() }}</div>
            </div>
          </div>

          <div class="stat-card success">
            <div class="stat-icon">⏱️</div>
            <div class="stat-content">
              <div class="stat-label">总学习时长</div>
              <div class="stat-value">{{ formatTime(statistics.totalTime) }}</div>
              <div class="stat-change">{{ getTimeRangeLabel() }}</div>
            </div>
          </div>

          <div class="stat-card info">
            <div class="stat-icon">✅</div>
            <div class="stat-content">
              <div class="stat-label">总完成内容</div>
              <div class="stat-value">{{ statistics.completedCount }}</div>
              <div class="stat-change">{{ getTimeRangeLabel() }}</div>
            </div>
          </div>

          <div class="stat-card warning">
            <div class="stat-icon">⭐</div>
            <div class="stat-content">
              <div class="stat-label">总星星数</div>
              <div class="stat-value">{{ statistics.totalStars }}</div>
              <div class="stat-change">{{ getTimeRangeLabel() }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 模块统计 -->
      <div class="module-stats-section">
        <h2>📈 各模块学习情况</h2>
        <div class="module-stats-grid">
          <div class="module-stat-card">
            <div class="module-icon">👂</div>
            <div class="module-info">
              <h3>磨耳朵听力</h3>
              <div class="module-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: moduleStats.listening.progress + '%' }"></div>
                </div>
                <span class="progress-text">{{ moduleStats.listening.progress }}%</span>
              </div>
              <div class="module-details">
                <span>学习时长: {{ formatTime(moduleStats.listening.time) }}</span>
                <span>完成内容: {{ moduleStats.listening.completed }}</span>
              </div>
            </div>
          </div>

          <div class="module-stat-card">
            <div class="module-icon">📚</div>
            <div class="module-info">
              <h3>绘本阅读</h3>
              <div class="module-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: moduleStats.reading.progress + '%' }"></div>
                </div>
                <span class="progress-text">{{ moduleStats.reading.progress }}%</span>
              </div>
              <div class="module-details">
                <span>阅读本数: {{ moduleStats.reading.books }}</span>
                <span>平均准确率: {{ moduleStats.reading.accuracy }}%</span>
              </div>
            </div>
          </div>

          <div class="module-stat-card">
            <div class="module-icon">🎮</div>
            <div class="module-info">
              <h3>单词游戏</h3>
              <div class="module-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: moduleStats.game.progress + '%' }"></div>
                </div>
                <span class="progress-text">{{ moduleStats.game.progress }}%</span>
              </div>
              <div class="module-details">
                <span>已通关: {{ moduleStats.game.levels }}/{{ moduleStats.game.totalLevels }}</span>
                <span>最高分: {{ moduleStats.game.highScore }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 学习趋势数据分析大屏 -->
      <div class="dashboard-section">
        <div class="dashboard-header">
          <h2>📊 学习趋势分析</h2>
          <div class="dashboard-controls">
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

        <!-- 图表区域 -->
        <div class="charts-grid">
          <!-- 学习时长对比柱状图 -->
          <div class="chart-card">
            <div class="chart-title">📈 学习时长对比（本周）</div>
            <div class="chart-wrapper">
              <div class="bar-chart-container">
                <div class="bar-chart">
                  <div 
                    v-for="(day, index) in chartData" 
                    :key="index"
                    class="bar-item"
                  >
                    <div class="bar-wrapper">
                      <div 
                        class="bar listening-bar"
                        :style="{ 
                          height: `${day.listeningPercentage}%`,
                          animationDelay: `${index * 0.1 + 0.1}s`
                        }"
                        :title="`磨耳朵听力: ${formatTime(day.listeningTime)}`"
                      >
                        <span class="bar-value">{{ formatTime(day.listeningTime) }}</span>
                      </div>
                      <div 
                        class="bar reading-bar"
                        :style="{ 
                          height: `${day.readingPercentage}%`,
                          animationDelay: `${index * 0.1 + 0.15}s`
                        }"
                        :title="`绘本阅读: ${formatTime(day.readingTime)}`"
                      >
                        <span class="bar-value">{{ formatTime(day.readingTime) }}</span>
                      </div>
                      <div 
                        class="bar game-bar"
                        :style="{ 
                          height: `${day.gamePercentage}%`,
                          animationDelay: `${index * 0.1 + 0.2}s`
                        }"
                        :title="`单词游戏: ${formatTime(day.gameTime)}`"
                      >
                        <span class="bar-value">{{ formatTime(day.gameTime) }}</span>
                      </div>
                    </div>
                    <div class="bar-label">{{ day.dateLabel }}</div>
                  </div>
                </div>
                <div class="chart-legend">
                  <div class="legend-item">
                    <span class="legend-color listening-color"></span>
                    <span>磨耳朵听力</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color reading-color"></span>
                    <span>绘本阅读</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-color game-color"></span>
                    <span>单词游戏</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 模块占比饼图 -->
          <div class="chart-card">
            <div class="chart-title">🥧 模块学习占比</div>
            <div class="chart-wrapper">
              <div class="pie-chart-container">
                <div class="pie-chart-wrapper">
                  <svg viewBox="0 0 300 300" class="pie-svg-new">
                    <defs>
                      <!-- 渐变定义 -->
                      <linearGradient id="listeningGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" :style="{stopColor: '#FFD700', stopOpacity: 1}" />
                        <stop offset="100%" :style="{stopColor: '#FFA500', stopOpacity: 1}" />
                      </linearGradient>
                      <linearGradient id="readingGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" :style="{stopColor: '#4CAF50', stopOpacity: 1}" />
                        <stop offset="100%" :style="{stopColor: '#2E7D32', stopOpacity: 1}" />
                      </linearGradient>
                      <linearGradient id="gameGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" :style="{stopColor: '#9C27B0', stopOpacity: 1}" />
                        <stop offset="100%" :style="{stopColor: '#6A1B9A', stopOpacity: 1}" />
                      </linearGradient>
                      <!-- 阴影滤镜 -->
                      <filter id="glow">
                        <feGaussianBlur stdDeviation="3" result="coloredBlur"/>
                        <feMerge>
                          <feMergeNode in="coloredBlur"/>
                          <feMergeNode in="SourceGraphic"/>
                        </feMerge>
                      </filter>
                    </defs>
                    
                    <!-- 磨耳朵听力扇形 -->
                    <path
                      v-if="pieData.listening.percentage > 0"
                      :d="getPiePath('listening')"
                      :fill="'url(#listeningGradient)'"
                      class="pie-path listening-path"
                      :style="{ animationDelay: '0.2s' }"
                      @mouseenter="hoveredSegment = 'listening'"
                      @mouseleave="hoveredSegment = null"
                    />
                    
                    <!-- 绘本阅读扇形 -->
                    <path
                      v-if="pieData.reading.percentage > 0"
                      :d="getPiePath('reading')"
                      :fill="'url(#readingGradient)'"
                      class="pie-path reading-path"
                      :style="{ animationDelay: '0.4s' }"
                      @mouseenter="hoveredSegment = 'reading'"
                      @mouseleave="hoveredSegment = null"
                    />
                    
                    <!-- 单词游戏扇形 -->
                    <path
                      v-if="pieData.game.percentage > 0"
                      :d="getPiePath('game')"
                      :fill="'url(#gameGradient)'"
                      class="pie-path game-path"
                      :style="{ animationDelay: '0.6s' }"
                      @mouseenter="hoveredSegment = 'game'"
                      @mouseleave="hoveredSegment = null"
                    />
                    
                    <!-- 悬停详情提示框 -->
                    <g v-if="hoveredSegment" class="hover-tooltip">
                      <rect
                        :x="getTooltipPos().x - 60"
                        :y="getTooltipPos().y - 25"
                        width="120"
                        height="50"
                        rx="8"
                        :fill="getModuleColor(hoveredSegment)"
                        opacity="0.95"
                        class="tooltip-bg"
                        filter="url(#glow)"
                      />
                      <text
                        :x="getTooltipPos().x"
                        :y="getTooltipPos().y - 8"
                        fill="#ffffff"
                        class="tooltip-title"
                        text-anchor="middle"
                      >
                        {{ getModuleName(hoveredSegment) }}
                      </text>
                      <text
                        :x="getTooltipPos().x"
                        :y="getTooltipPos().y + 8"
                        fill="#ffffff"
                        class="tooltip-time"
                        text-anchor="middle"
                      >
                        {{ getModuleTime(hoveredSegment) }}分钟
                      </text>
                      <text
                        :x="getTooltipPos().x"
                        :y="getTooltipPos().y + 22"
                        fill="#ffffff"
                        class="tooltip-percent"
                        text-anchor="middle"
                      >
                        {{ getModulePercent(hoveredSegment) }}%
                      </text>
                    </g>
                  </svg>
                  
                  <!-- 中心信息 -->
                  <div class="pie-center-new">
                    <div class="center-icon">📊</div>
                    <div class="center-value">{{ pieData.total }}分钟</div>
                    <div class="center-label">总学习时长</div>
                  </div>
                </div>
                
                <!-- 图例 -->
                <div class="pie-legend-new">
                  <div 
                    class="legend-item-new"
                    :class="{ active: hoveredSegment === 'listening' }"
                    @mouseenter="hoveredSegment = 'listening'"
                    @mouseleave="hoveredSegment = null"
                  >
                    <div class="legend-dot listening-dot"></div>
                    <div class="legend-content">
                      <div class="legend-name">磨耳朵听力</div>
                      <div class="legend-stats">{{ pieData.listening.time }}分钟 · {{ pieData.listening.percentage }}%</div>
                    </div>
                  </div>
                  <div 
                    class="legend-item-new"
                    :class="{ active: hoveredSegment === 'reading' }"
                    @mouseenter="hoveredSegment = 'reading'"
                    @mouseleave="hoveredSegment = null"
                  >
                    <div class="legend-dot reading-dot"></div>
                    <div class="legend-content">
                      <div class="legend-name">绘本阅读</div>
                      <div class="legend-stats">{{ pieData.reading.time }}分钟 · {{ pieData.reading.percentage }}%</div>
                    </div>
                  </div>
                  <div 
                    class="legend-item-new"
                    :class="{ active: hoveredSegment === 'game' }"
                    @mouseenter="hoveredSegment = 'game'"
                    @mouseleave="hoveredSegment = null"
                  >
                    <div class="legend-dot game-dot"></div>
                    <div class="legend-content">
                      <div class="legend-name">单词游戏</div>
                      <div class="legend-stats">{{ pieData.game.time }}分钟 · {{ pieData.game.percentage }}%</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>


          <!-- 详细数据表格 -->
          <div class="chart-card table-card">
            <div class="chart-title">📋 详细数据对比</div>
            <div class="table-wrapper">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>日期</th>
                    <th>磨耳朵听力</th>
                    <th>绘本阅读</th>
                    <th>单词游戏</th>
                    <th>总计</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(day, index) in chartData" :key="index">
                    <td class="date-cell">{{ day.dateLabel }}</td>
                    <td>
                      <div class="table-cell-content">
                        <span class="cell-icon">👂</span>
                        <span>{{ formatTime(day.listeningTime) }}</span>
                        <span class="cell-stars" v-if="day.listeningStars > 0">{{ day.listeningStars }}⭐</span>
                      </div>
                    </td>
                    <td>
                      <div class="table-cell-content">
                        <span class="cell-icon">📚</span>
                        <span>{{ formatTime(day.readingTime) }}</span>
                        <span class="cell-stars" v-if="day.readingStars > 0">{{ day.readingStars }}⭐</span>
                      </div>
                    </td>
                    <td>
                      <div class="table-cell-content">
                        <span class="cell-icon">🎮</span>
                        <span>{{ formatTime(day.gameTime) }}</span>
                        <span class="cell-stars" v-if="day.gameStars > 0">{{ day.gameStars }}⭐</span>
                      </div>
                    </td>
                    <td class="total-cell">
                      <strong>{{ formatTime(day.totalTime) }}</strong>
                      <span class="total-stars" v-if="day.totalStars > 0">{{ day.totalStars }}⭐</span>
                    </td>
                  </tr>
                </tbody>
                <tfoot>
                  <tr class="summary-row">
                    <td><strong>本周总计</strong></td>
                    <td><strong>{{ formatTime(weekSummary.listening) }}</strong></td>
                    <td><strong>{{ formatTime(weekSummary.reading) }}</strong></td>
                    <td><strong>{{ formatTime(weekSummary.game) }}</strong></td>
                    <td class="total-cell"><strong>{{ formatTime(weekSummary.total) }}</strong></td>
                  </tr>
                </tfoot>
              </table>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script>
import { autoSyncLearningRecords } from '@/utils/learningRecordSync';

export default {
  name: 'PersonalStatistics',
  data() {
    return {
      statistics: {
        totalDays: 0,
        currentStreak: 0,
        totalTime: 0, // 分钟
        timeThisWeek: 0,
        completedCount: 0,
        completedThisWeek: 0,
        totalStars: 0,
        starsThisWeek: 0
      },
      moduleStats: {
        listening: {
          progress: 0,
          time: 0,
          completed: 0
        },
        reading: {
          progress: 0,
          books: 0,
          accuracy: 0
        },
        game: {
          progress: 0,
          levels: 0,
          totalLevels: 75,
          highScore: 0
        }
      },
      selectedChartDate: '',
      chartData: [],
      timeRange: 'all', // 'all', 'day', 'week', 'month' - 默认显示全部
      selectedTimeRangeDate: '',
      // 模块对比数据
      moduleComparison: {
        listening: {
          totalTime: 0,
          trend: 'stable' // 'up', 'down', 'stable'
        },
        reading: {
          totalBooks: 0,
          trend: 'stable'
        },
        game: {
          totalLevels: 0,
          trend: 'stable'
        }
      },
      // 饼图数据
      pieData: {
        listening: { time: 0, percentage: 0 },
        reading: { time: 0, percentage: 0 },
        game: { time: 0, percentage: 0 },
        total: 0
      },
      // 折线图最大星星数
      maxStars: 10,
      // 本周汇总
      weekSummary: {
        listening: 0,
        reading: 0,
        game: 0,
        total: 0
      },
      // 当前悬停的扇形
      hoveredSegment: null,
      // 是否已经同步过（防止重复同步）
      hasSynced: false
    };
  },
  async mounted() {
    // 设置默认日期为今天（用于图表）
    const today = new Date();
    this.selectedChartDate = this.formatDateForInput(today);
    // 时间范围选择器默认不设置日期（因为默认是"全部"）
    this.selectedTimeRangeDate = this.formatDateForInput(today); // 先设置，但只在选择非"全部"时使用
    // 确保默认是"全部"
    this.timeRange = 'all';
    await this.loadStatistics();
    // 初始化模块对比数据
    this.updateModuleComparison();
    // 更新图表数据（会同时更新饼图和汇总）
    this.updateChartData();
  },
  methods: {
    goBack() {
      this.$router.push('/');
    },
    
    async refreshData() {
      await this.loadStatistics();
      this.updateChartData();
    },
    
    goToAchievements() {
      this.$router.push('/child/achievements');
    },
    
    // 同步学习记录到服务器
    async syncLearningRecordsToServer() {
      try {
        const result = await autoSyncLearningRecords();
        // 如果是因为正在同步或过于频繁而跳过，不输出警告（这是正常情况）
        if (result.success) {
          console.log('学习记录同步成功，共', result.count, '条记录');
        } else if (!result.skipped) {
          // 只有真正的错误才输出警告
          console.warn('学习记录同步失败:', result.message);
        }
      } catch (error) {
        console.error('同步学习记录异常:', error);
      }
    },
    
    async loadStatistics() {
      try {
        // 从localStorage加载学习数据
        this.loadFromLocalStorage();
      } catch (error) {
        console.error('加载统计数据失败:', error);
      }
    },
    
    loadFromLocalStorage() {
      // 加载听力学习数据（总计）
      const listeningStarsProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      let totalListeningTime = 0;
      let totalListeningCompleted = 0;
      
      // 从history中计算总学习时长和完成内容
      if (listeningStarsProgress.history && Array.isArray(listeningStarsProgress.history)) {
        listeningStarsProgress.history.forEach(record => {
          if (record && record.listeningTime) {
            totalListeningTime += record.listeningTime; // 已经是分钟
          }
          if (record && record.stars && record.stars > 0) {
            totalListeningCompleted++; // 有星星表示有学习内容
          }
        });
      }
      // 兼容：如果今天有学习但还没保存到history，也加上
      const today = new Date().toDateString();
      if (listeningStarsProgress.date === today && listeningStarsProgress.todayListeningTime > 0) {
        const todayMinutes = Math.floor(listeningStarsProgress.todayListeningTime / 60);
        // 检查history中是否已有今天的记录
        const todayInHistory = listeningStarsProgress.history && 
          listeningStarsProgress.history.some(r => {
            try {
              return r.date && new Date(r.date).toDateString() === today;
            } catch (e) {
              return false;
            }
          });
        if (!todayInHistory) {
          totalListeningTime += todayMinutes;
        }
      }
      
      this.moduleStats.listening.time = totalListeningTime;
      this.moduleStats.listening.completed = totalListeningCompleted;
      
      // 加载阅读数据（总计）
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      const completedBookIds = new Set();
      readingRecords.forEach(record => {
        if (record && record.bookId) {
          completedBookIds.add(record.bookId);
        }
      });
      this.moduleStats.reading.books = completedBookIds.size;
      
      // 计算阅读平均准确率（总计）
      let totalAccuracy = 0;
      let accuracyCount = 0;
      readingRecords.forEach(record => {
        if (record && record.scores && record.scores.length > 0) {
          record.scores.forEach(score => {
            if (score !== undefined && score !== null) {
              totalAccuracy += score;
              accuracyCount++;
            }
          });
        }
      });
      this.moduleStats.reading.accuracy = accuracyCount > 0 ? Math.round(totalAccuracy / accuracyCount) : 0;
      
      // 加载游戏数据（总计）
      // 游戏进度存储在 game_progress_easy, game_progress_medium, game_progress_hard 中
      let totalCompletedLevels = 0;
      let highestScore = 0;
      const difficulties = ['easy', 'medium', 'hard'];
      
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');
        
        // 累加完成关卡数
        if (progress.completedCount) {
          totalCompletedLevels += progress.completedCount;
        }
        
        // 查找最高分（遍历所有关卡记录）
        Object.keys(progress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = progress[levelKey];
            if (levelData && levelData.bestAccuracy) {
              if (levelData.bestAccuracy > highestScore) {
                highestScore = levelData.bestAccuracy;
              }
            }
          }
        });
      });
      
      this.moduleStats.game.levels = totalCompletedLevels;
      this.moduleStats.game.highScore = highestScore;
      this.moduleStats.game.progress = this.moduleStats.game.totalLevels > 0 
        ? Math.round((this.moduleStats.game.levels / this.moduleStats.game.totalLevels) * 100) 
        : 0;
      
      // 计算今日数据
      this.calculateTodayStatistics();
      
      // 计算总计数据（根据时间范围）
      this.updateStatistics();
      
      // 计算各模块进度
      this.calculateModuleProgress();
      
      // 加载最近成就
      
      // 自动同步学习记录到服务器（只在首次加载时同步，避免重复）
      if (!this.hasSynced) {
        this.syncLearningRecordsToServer();
        this.hasSynced = true;
      }
    },
    
    // 计算今日统计数据
    calculateTodayStatistics() {
      const today = new Date().toISOString().split('T')[0]; // YYYY-MM-DD
      const todayDateString = new Date().toDateString(); // 用于匹配
      
      // 今日学习时长
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
      
      let todayTime = 0;
      // 听力模块
      if (listeningProgress.date === todayDateString) {
        todayTime += Math.floor((listeningProgress.todayListeningTime || 0) / 60);
      }
      // 阅读模块
      if (readingProgress.date === todayDateString) {
        todayTime += Math.floor((readingProgress.todayReadingTime || 0) / 60);
      }
      // 游戏模块（单词游戏）
      const difficulties = ['easy', 'medium', 'hard'];
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const gameProgress = JSON.parse(localStorage.getItem(key) || '{}');
        
        // 遍历所有关卡记录
        Object.keys(gameProgress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = gameProgress[levelKey];
            
            // 新数据格式：有 attempts 数组
            if (Array.isArray(levelData.attempts) && levelData.attempts.length > 0) {
              levelData.attempts.forEach(attempt => {
                if (attempt && (attempt.completeTime || attempt.time)) {
                  try {
                    const attemptTime = attempt.completeTime || attempt.time;
                    const completeDate = new Date(attemptTime);
                    const attemptDateStr = completeDate.toISOString().split('T')[0];
                    
                    // 如果是今天的记录，累加时长
                    if (attemptDateStr === today) {
                      const durationSeconds = attempt.duration || 0;
                      if (durationSeconds > 0) {
                        todayTime += Math.max(1, Math.floor(durationSeconds / 60)); // 至少1分钟
                      } else {
                        // 如果没有记录时长，根据难度估算
                        let estimatedMinutes = 5;
                        if (difficulty === 'easy') estimatedMinutes = 4;
                        else if (difficulty === 'medium') estimatedMinutes = 5;
                        else if (difficulty === 'hard') estimatedMinutes = 6;
                        todayTime += estimatedMinutes;
                      }
                    }
                  } catch (e) {
                    // 忽略解析错误
                  }
                }
              });
            }
            // 旧数据格式：只有 completeTime
            else if (levelData && levelData.completeTime) {
              try {
                const completeDate = new Date(levelData.completeTime);
                const completeDateStr = completeDate.toISOString().split('T')[0];
                
                // 如果是今天的记录，累加时长
                if (completeDateStr === today) {
                  // 根据难度估算时长
                  let estimatedMinutes = 5;
                  if (difficulty === 'easy') estimatedMinutes = 4;
                  else if (difficulty === 'medium') estimatedMinutes = 5;
                  else if (difficulty === 'hard') estimatedMinutes = 6;
                  todayTime += estimatedMinutes;
                }
              } catch (e) {
                // 忽略解析错误
              }
            }
          }
        });
      });
      
      this.statistics.todayTime = todayTime;
      
      // 调试日志：输出今日学习时长明细
      const listeningTime = listeningProgress.date === todayDateString ? Math.floor((listeningProgress.todayListeningTime || 0) / 60) : 0;
      const readingTime = readingProgress.date === todayDateString ? Math.floor((readingProgress.todayReadingTime || 0) / 60) : 0;
      const gameTime = todayTime - listeningTime - readingTime;
      
      console.log('[今日统计] 今日学习时长明细:', {
        听力: listeningTime,
        阅读: readingTime,
        游戏: gameTime,
        总计: todayTime,
        听力原始数据: listeningProgress.date === todayDateString ? listeningProgress.todayListeningTime : '今天无数据',
        阅读原始数据: readingProgress.date === todayDateString ? readingProgress.todayReadingTime : '今天无数据'
      });
      
      // 今日完成内容
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      const todayReadingRecords = readingRecords.filter(r => r.readDate === today);
      this.statistics.todayCompleted = todayReadingRecords.length;
      
      // 今日获得星星
      let todayStars = 0;
      if (listeningProgress.date === todayDateString) {
        todayStars += listeningProgress.dailyStars || 0;
      }
      if (readingProgress.date === todayDateString) {
        todayStars += readingProgress.dailyStars || 0;
      }
      // 游戏模块的星星（从今天的游戏记录中统计）
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const gameProgress = JSON.parse(localStorage.getItem(key) || '{}');
        Object.keys(gameProgress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = gameProgress[levelKey];
            
            // 新数据格式
            if (Array.isArray(levelData.attempts) && levelData.attempts.length > 0) {
              levelData.attempts.forEach(attempt => {
                if (attempt && (attempt.completeTime || attempt.time)) {
                  try {
                    const attemptTime = attempt.completeTime || attempt.time;
                    const completeDate = new Date(attemptTime);
                    const attemptDateStr = completeDate.toISOString().split('T')[0];
                    
                    if (attemptDateStr === today) {
                      todayStars += attempt.stars || 0;
                    }
                  } catch (e) {
                    // 忽略解析错误
                  }
                }
              });
            }
            // 旧数据格式
            else if (levelData && levelData.completeTime) {
              try {
                const completeDate = new Date(levelData.completeTime);
                const completeDateStr = completeDate.toISOString().split('T')[0];
                
                if (completeDateStr === today) {
                  if (levelData.totalStars !== undefined) {
                    todayStars += levelData.totalStars;
                  } else if (levelData.stars !== undefined) {
                    todayStars += levelData.stars;
                  }
                }
              } catch (e) {
                // 忽略解析错误
              }
            }
          }
        });
      });
      
      this.statistics.todayStars = todayStars;
    },
    
    // 更新统计数据（根据时间范围）
    updateStatistics() {
      try {
        const allRecords = this.getAllRecords();
        const allLearningDates = this.getAllLearningDates();
        
        let filteredRecords = allRecords;
        let filteredDates = allLearningDates;
        
        if (this.timeRange !== 'all' && this.selectedTimeRangeDate) {
          const selectedDate = new Date(this.selectedTimeRangeDate);
          if (isNaN(selectedDate.getTime())) {
            console.warn('无效的日期:', this.selectedTimeRangeDate);
            return;
          }
          let startDate, endDate;
        
        if (this.timeRange === 'day') {
          // 选择的那一天
          startDate = new Date(selectedDate);
          startDate.setHours(0, 0, 0, 0);
          endDate = new Date(selectedDate);
          endDate.setHours(23, 59, 59, 999);
        } else if (this.timeRange === 'week') {
          // 选择日期所在的那一周
          const dayOfWeek = selectedDate.getDay();
          startDate = new Date(selectedDate);
          startDate.setDate(selectedDate.getDate() - dayOfWeek);
          startDate.setHours(0, 0, 0, 0);
          endDate = new Date(startDate);
          endDate.setDate(startDate.getDate() + 6);
          endDate.setHours(23, 59, 59, 999);
        } else if (this.timeRange === 'month') {
          // 选择日期所在的那一月
          startDate = new Date(selectedDate.getFullYear(), selectedDate.getMonth(), 1);
          startDate.setHours(0, 0, 0, 0);
          endDate = new Date(selectedDate.getFullYear(), selectedDate.getMonth() + 1, 0);
          endDate.setHours(23, 59, 59, 999);
        }
        
        // 过滤记录
        filteredRecords = allRecords.filter(record => {
          if (!record || !record.date) return false;
          try {
            const recordDate = new Date(record.date);
            if (isNaN(recordDate.getTime())) return false;
            return recordDate >= startDate && recordDate <= endDate;
          } catch (e) {
            return false;
          }
        });
        
        filteredDates = allLearningDates.filter(dateStr => {
          if (!dateStr) return false;
          try {
            const recordDate = new Date(dateStr);
            if (isNaN(recordDate.getTime())) return false;
            return recordDate >= startDate && recordDate <= endDate;
          } catch (e) {
            return false;
          }
        });
      }
      
      // 计算总学习天数
      const uniqueDays = new Set(filteredDates);
      this.statistics.totalDays = uniqueDays.size;
      
      // 计算总学习时长
      let totalTime = 0;
      filteredRecords.forEach(record => {
        if (record.duration) {
          totalTime += record.duration;
        }
      });
      this.statistics.totalTime = totalTime;
      
      // 计算完成内容数
      this.statistics.completedCount = filteredRecords.length;
      
      // 计算总星星数（三个模块的星星数总和）
      let listeningStars = 0;
      let readingStars = 0;
      let gameStars = 0;
      
      if (this.timeRange === 'all') {
        // 全部模式：显示三个模块的总星星数
        // 1. 磨耳朵听力的星星数
        const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
        listeningStars = listeningProgress.totalStars || 0;
        
        // 2. 绘本阅读的星星数
        const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
        readingStars = readingProgress.totalStars || 0;
        
        // 3. 单词游戏的星星数（从三个难度中累加）
        const difficulties = ['easy', 'medium', 'hard'];
        difficulties.forEach(difficulty => {
          const key = `game_progress_${difficulty}`;
          const progress = JSON.parse(localStorage.getItem(key) || '{}');
          // 遍历所有关卡，累加星星积分
          Object.keys(progress).forEach(levelKey => {
            if (levelKey.startsWith('level_')) {
              const levelData = progress[levelKey];
              if (levelData && levelData.totalStars !== undefined) {
                gameStars += levelData.totalStars;
              }
            }
          });
        });
      } else {
        // 时间范围模式：计算该时间范围内三个模块的星星数
        if (this.selectedTimeRangeDate) {
          const selectedDate = new Date(this.selectedTimeRangeDate);
          let startDate, endDate;
          
          if (this.timeRange === 'day') {
            startDate = new Date(selectedDate);
            startDate.setHours(0, 0, 0, 0);
            endDate = new Date(selectedDate);
            endDate.setHours(23, 59, 59, 999);
          } else if (this.timeRange === 'week') {
            const dayOfWeek = selectedDate.getDay();
            startDate = new Date(selectedDate);
            startDate.setDate(selectedDate.getDate() - dayOfWeek);
            startDate.setHours(0, 0, 0, 0);
            endDate = new Date(startDate);
            endDate.setDate(startDate.getDate() + 6);
            endDate.setHours(23, 59, 59, 999);
          } else if (this.timeRange === 'month') {
            startDate = new Date(selectedDate.getFullYear(), selectedDate.getMonth(), 1);
            startDate.setHours(0, 0, 0, 0);
            endDate = new Date(selectedDate.getFullYear(), selectedDate.getMonth() + 1, 0);
            endDate.setHours(23, 59, 59, 999);
          }
          
          // 1. 磨耳朵听力的星星数（从history中计算）
          const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
          if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
            listeningProgress.history.forEach(record => {
              if (record && record.date) {
                try {
                  const recordDate = new Date(record.date);
                  if (!isNaN(recordDate.getTime()) && recordDate >= startDate && recordDate <= endDate) {
                    listeningStars += record.stars || 0;
                  }
                } catch (e) {
                  // 忽略无效日期
                }
              }
            });
          }
          
          // 2. 绘本阅读的星星数（从history中计算）
          const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
          if (readingProgress.history && Array.isArray(readingProgress.history)) {
            readingProgress.history.forEach(record => {
              if (record && record.date) {
                try {
                  const recordDate = new Date(record.date);
                  if (!isNaN(recordDate.getTime()) && recordDate >= startDate && recordDate <= endDate) {
                    readingStars += record.stars || 0;
                  }
                } catch (e) {
                  // 忽略无效日期
                }
              }
            });
          }
          
          // 3. 单词游戏的星星数（从关卡记录中计算，根据completeTime判断）
          const difficulties = ['easy', 'medium', 'hard'];
          difficulties.forEach(difficulty => {
            const key = `game_progress_${difficulty}`;
            const progress = JSON.parse(localStorage.getItem(key) || '{}');
            Object.keys(progress).forEach(levelKey => {
              if (levelKey.startsWith('level_')) {
                const levelData = progress[levelKey];
                if (levelData && levelData.completeTime) {
                  try {
                    const completeDate = new Date(levelData.completeTime);
                    if (!isNaN(completeDate.getTime()) && completeDate >= startDate && completeDate <= endDate) {
                      // 只计算在该时间范围内完成的关卡的星星数
                      if (levelData.totalStars !== undefined) {
                        gameStars += levelData.totalStars;
                      }
                    }
                  } catch (e) {
                    // 忽略无效日期
                  }
                }
              }
            });
          });
        }
      }
      
      this.statistics.totalStars = listeningStars + readingStars + gameStars;
      
      // 计算连续学习天数（只在全部模式下计算）
      if (this.timeRange === 'all') {
        this.statistics.currentStreak = this.calculateStreak(allLearningDates);
      }
      } catch (error) {
        console.error('更新统计数据失败:', error);
      }
    },
    
    // 获取时间范围标签
    getTimeRangeLabel() {
      if (this.timeRange === 'all') {
        return '全部统计';
      } else if (this.timeRange === 'day' && this.selectedTimeRangeDate) {
        const date = new Date(this.selectedTimeRangeDate);
        const today = new Date();
        if (date.toDateString() === today.toDateString()) {
          return '今日';
        }
        return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' });
      } else if (this.timeRange === 'week' && this.selectedTimeRangeDate) {
        const selectedDate = new Date(this.selectedTimeRangeDate);
        const dayOfWeek = selectedDate.getDay();
        const startDate = new Date(selectedDate);
        startDate.setDate(selectedDate.getDate() - dayOfWeek);
        const endDate = new Date(startDate);
        endDate.setDate(startDate.getDate() + 6);
        return `${startDate.getMonth() + 1}/${startDate.getDate()} - ${endDate.getMonth() + 1}/${endDate.getDate()}`;
      } else if (this.timeRange === 'month' && this.selectedTimeRangeDate) {
        const date = new Date(this.selectedTimeRangeDate);
        return `${date.getFullYear()}年${date.getMonth() + 1}月`;
      }
      return '';
    },
    
    getAllLearningDates() {
      const dates = [];
      
      try {
        // 从听力学习记录的history中获取日期
        const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
        if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
          listeningProgress.history.forEach(record => {
            if (record && record.date) {
              try {
                const dateObj = new Date(record.date);
                if (!isNaN(dateObj.getTime())) {
                  dates.push(dateObj.toDateString());
                }
              } catch (e) {
                console.warn('无效的听力记录日期:', record.date);
              }
            }
          });
        }
        // 兼容旧数据
        if (listeningProgress.date && !listeningProgress.history) {
          try {
            const dateObj = new Date(listeningProgress.date);
            if (!isNaN(dateObj.getTime())) {
              dates.push(dateObj.toDateString());
            }
          } catch (e) {
            console.warn('无效的听力记录日期:', listeningProgress.date);
          }
        }
        
        // 从阅读记录中获取日期
        const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
        if (Array.isArray(readingRecords)) {
          readingRecords.forEach(record => {
            if (record && record.readDate) {
              try {
                // 将 YYYY-MM-DD 转换为 Date 对象再转回 toDateString()
                const dateObj = new Date(record.readDate);
                if (!isNaN(dateObj.getTime())) {
                  dates.push(dateObj.toDateString());
                }
              } catch (e) {
                console.warn('无效的阅读记录日期:', record.readDate);
              }
            }
          });
        }
        
        // 从阅读进度记录的history中获取日期
        const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
        if (readingProgress.history && Array.isArray(readingProgress.history)) {
          readingProgress.history.forEach(record => {
            if (record && record.date) {
              try {
                const dateObj = new Date(record.date);
                if (!isNaN(dateObj.getTime())) {
                  dates.push(dateObj.toDateString());
                }
              } catch (e) {
                console.warn('无效的阅读进度记录日期:', record.date);
              }
            }
          });
        }
        
        // 从游戏记录中获取日期
        const gameProgress = JSON.parse(localStorage.getItem('game_progress') || '{}');
        if (gameProgress && gameProgress.lastPlayDate) {
          try {
            const dateObj = new Date(gameProgress.lastPlayDate);
            if (!isNaN(dateObj.getTime())) {
              dates.push(dateObj.toDateString());
            }
          } catch (e) {
            console.warn('无效的游戏记录日期:', gameProgress.lastPlayDate);
          }
        }
      } catch (error) {
        console.error('获取学习日期失败:', error);
      }
      
      return dates;
    },
    
    getAllRecords() {
      const records = [];
      
      try {
        // 从阅读记录中获取
        const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
        if (Array.isArray(readingRecords)) {
          readingRecords.forEach(record => {
            if (record && record.details && record.details.length > 0) {
              record.details.forEach(detail => {
                // 将 readDate (YYYY-MM-DD) 转换为 Date 对象
                if (record.readDate) {
                  try {
                    const recordDate = new Date(record.readDate);
                    if (!isNaN(recordDate.getTime())) {
                      records.push({
                        date: recordDate.toDateString(),
                        duration: 10, // 假设每次阅读10分钟
                        type: 'reading',
                        stars: 1 // 每条记录1颗星
                      });
                    }
                  } catch (e) {
                    console.warn('无效的阅读记录日期:', record.readDate);
                  }
                }
              });
            }
          });
        }
        
        // 从听力记录中获取（从history中获取）
        const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
        if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
          listeningProgress.history.forEach(historyRecord => {
            if (historyRecord && historyRecord.date) {
              try {
                const recordDate = new Date(historyRecord.date);
                if (!isNaN(recordDate.getTime())) {
                  records.push({
                    date: recordDate.toDateString(),
                    duration: historyRecord.listeningTime || 0,
                    type: 'listening',
                    stars: historyRecord.stars || 0
                  });
                }
              } catch (e) {
                console.warn('无效的听力记录日期:', historyRecord.date);
              }
            }
          });
        }
        
        // 从阅读进度记录中获取（从history中获取）
        const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
        if (readingProgress.history && Array.isArray(readingProgress.history)) {
          readingProgress.history.forEach(historyRecord => {
            if (historyRecord && historyRecord.date) {
              try {
                const recordDate = new Date(historyRecord.date);
                if (!isNaN(recordDate.getTime())) {
                  const dateStr = recordDate.toDateString();
                  // 检查是否已有该日期的记录（避免重复）
                  const existingRecord = records.find(r => r.date === dateStr && r.type === 'reading');
                  if (!existingRecord) {
                    records.push({
                      date: dateStr,
                      duration: historyRecord.readingTime || 0,
                      type: 'reading',
                      stars: historyRecord.stars || 0
                    });
                  }
                }
              } catch (e) {
                console.warn('无效的阅读进度记录日期:', historyRecord.date);
              }
            }
          });
        }
      } catch (error) {
        console.error('获取学习记录失败:', error);
      }
      
      return records;
    },
    
    getThisWeekRecords() {
      const today = new Date();
      const weekStart = new Date(today);
      weekStart.setDate(today.getDate() - today.getDay()); // 本周日
      weekStart.setHours(0, 0, 0, 0);
      
      const allRecords = this.getAllRecords();
      return allRecords.filter(record => {
        const recordDate = new Date(record.date);
        return recordDate >= weekStart;
      });
    },
    
    calculateStreak(dates) {
      if (dates.length === 0) return 0;
      
      const sortedDates = [...new Set(dates)].sort().reverse();
      let streak = 0;
      const today = new Date().toISOString().split('T')[0];
      const yesterday = new Date();
      yesterday.setDate(yesterday.getDate() - 1);
      const yesterdayStr = yesterday.toISOString().split('T')[0];
      
      // 检查今天或昨天是否有学习
      if (sortedDates.includes(today) || sortedDates.includes(yesterdayStr)) {
        streak = 1;
        let currentDate = new Date(sortedDates[0]);
        
        for (let i = 1; i < sortedDates.length; i++) {
          const prevDate = new Date(sortedDates[i - 1]);
          const currDate = new Date(sortedDates[i]);
          const diffDays = Math.floor((prevDate - currDate) / (1000 * 60 * 60 * 24));
          
          if (diffDays === 1) {
            streak++;
          } else {
            break;
          }
        }
      }
      
      return streak;
    },
    
    calculateModuleProgress() {
      // 听力进度（基于学习时长）
      const targetMinutes = 30 * 7; // 每周30分钟，假设7周
      this.moduleStats.listening.progress = targetMinutes > 0 
        ? Math.min(100, Math.round((this.moduleStats.listening.time / targetMinutes) * 100))
        : 0;
      
      // 阅读进度（基于阅读本数）
      const targetBooks = 10; // 假设目标10本
      this.moduleStats.reading.progress = targetBooks > 0
        ? Math.min(100, Math.round((this.moduleStats.reading.books / targetBooks) * 100))
        : 0;
    },
    
    
    updateChartData() {
      if (!this.selectedChartDate) return;
      
      const selectedDate = new Date(this.selectedChartDate);
      const weekStart = new Date(selectedDate);
      weekStart.setDate(selectedDate.getDate() - selectedDate.getDay());
      weekStart.setHours(0, 0, 0, 0);
      
      const weekData = [];
      const weekdays = ['日', '一', '二', '三', '四', '五', '六'];
      
      // 获取三个模块的数据
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
      const difficulties = ['easy', 'medium', 'hard'];
      
      let maxDuration = 0;
      let maxStars = 0;
      
      for (let i = 0; i < 7; i++) {
        const date = new Date(weekStart);
        date.setDate(weekStart.getDate() + i);
        const dateStr = date.toISOString().split('T')[0];
        const month = date.getMonth() + 1;
        const day = date.getDate();
        const weekday = weekdays[date.getDay()];
        const dayDateString = date.toDateString();
        
        // 磨耳朵听力数据
        let listeningTime = 0;
        let listeningStars = 0;
        if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
          const dayRecord = listeningProgress.history.find(r => {
            if (!r || !r.date) return false;
            try {
              return new Date(r.date).toDateString() === dayDateString;
            } catch (e) {
              return false;
            }
          });
          if (dayRecord) {
            listeningTime = dayRecord.listeningTime || 0;
            listeningStars = dayRecord.stars || 0;
          }
        }
        // 兼容今天的数据
        if (listeningProgress.date === dayDateString && listeningProgress.todayListeningTime > 0) {
          const todayMinutes = Math.floor(listeningProgress.todayListeningTime / 60);
          if (listeningTime === 0) {
            listeningTime = todayMinutes;
            listeningStars = listeningProgress.dailyStars || 0;
          }
        }
        
        // 绘本阅读数据
        let readingTime = 0;
        let readingStars = 0;
        if (readingProgress.history && Array.isArray(readingProgress.history)) {
          const dayRecord = readingProgress.history.find(r => {
            if (!r || !r.date) return false;
            try {
              return new Date(r.date).toDateString() === dayDateString;
            } catch (e) {
              return false;
            }
          });
          if (dayRecord) {
            readingTime = dayRecord.readingTime || 0;
            readingStars = dayRecord.stars || 0;
          }
        }
        
        // 单词游戏数据（根据completeTime判断）
        let gameTime = 0;
        let gameStars = 0;
        difficulties.forEach(difficulty => {
          const key = `game_progress_${difficulty}`;
          const progress = JSON.parse(localStorage.getItem(key) || '{}');
          Object.keys(progress).forEach(levelKey => {
            if (levelKey.startsWith('level_')) {
              const levelData = progress[levelKey];
              if (levelData && levelData.completeTime) {
                try {
                  const completeDate = new Date(levelData.completeTime);
                  if (!isNaN(completeDate.getTime()) && completeDate.toDateString() === dayDateString) {
                    gameTime += 5; // 假设每关5分钟
                    if (levelData.totalStars) {
                      gameStars += levelData.totalStars;
                    }
                  }
                } catch (e) {
                  // 忽略无效日期
                }
              }
            }
          });
        });
        
        const totalTime = listeningTime + readingTime + gameTime;
        const totalStars = listeningStars + readingStars + gameStars;
        
        weekData.push({
          date: dateStr,
          dateLabel: `${month}/${day} 周${weekday}`,
          listeningTime: listeningTime,
          readingTime: readingTime,
          gameTime: gameTime,
          totalTime: totalTime,
          listeningStars: listeningStars,
          readingStars: readingStars,
          gameStars: gameStars,
          totalStars: totalStars
        });
        
        maxDuration = Math.max(maxDuration, totalTime);
        maxStars = Math.max(maxStars, totalStars);
      }
      
      // 计算百分比
      weekData.forEach(day => {
        day.listeningPercentage = maxDuration > 0 ? Math.round((day.listeningTime / maxDuration) * 100) : 0;
        day.readingPercentage = maxDuration > 0 ? Math.round((day.readingTime / maxDuration) * 100) : 0;
        day.gamePercentage = maxDuration > 0 ? Math.round((day.gameTime / maxDuration) * 100) : 0;
      });
      
      this.maxStars = Math.max(maxStars, 10); // 至少10，确保图表有足够高度
      this.chartData = weekData;
      
      // 更新模块对比数据
      this.updateModuleComparison();
      
      // 更新饼图数据
      this.updatePieData();
      
      // 更新本周汇总
      this.updateWeekSummary();
    },
    
    // 更新模块对比数据
    updateModuleComparison() {
      // 磨耳朵听力
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      let listeningTotalTime = 0;
      if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
        listeningProgress.history.forEach(r => {
          if (r && r.listeningTime) {
            listeningTotalTime += r.listeningTime;
          }
        });
      }
      this.moduleComparison.listening.totalTime = listeningTotalTime;
      
      // 绘本阅读
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      const completedBookIds = new Set();
      readingRecords.forEach(record => {
        if (record && record.bookId) {
          completedBookIds.add(record.bookId);
        }
      });
      this.moduleComparison.reading.totalBooks = completedBookIds.size;
      
      // 单词游戏
      const difficulties = ['easy', 'medium', 'hard'];
      let totalCompleted = 0;
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');
        totalCompleted += progress.completedCount || 0;
      });
      this.moduleComparison.game.totalLevels = totalCompleted;
      
      // 计算趋势（简化处理，可以根据本周和上周对比）
      this.moduleComparison.listening.trend = 'stable';
      this.moduleComparison.reading.trend = 'stable';
      this.moduleComparison.game.trend = 'stable';
    },
    
    // 更新饼图数据
    updatePieData() {
      let listeningTotal = 0;
      let readingTotal = 0;
      let gameTotal = 0;
      
      this.chartData.forEach(day => {
        listeningTotal += day.listeningTime;
        readingTotal += day.readingTime;
        gameTotal += day.gameTime;
      });
      
      const total = listeningTotal + readingTotal + gameTotal;
      
      // 如果总时长为0，设置默认值（各占33.33%）
      if (total === 0) {
        this.pieData = {
          listening: { time: 0, percentage: 0 },
          reading: { time: 0, percentage: 0 },
          game: { time: 0, percentage: 0 },
          total: 0
        };
        return;
      }
      
      // 计算百分比，使用更精确的方法确保加起来是100%
      let listeningPercent = (listeningTotal / total) * 100;
      let readingPercent = (readingTotal / total) * 100;
      let gamePercent = (gameTotal / total) * 100;
      
      // 先保留一位小数，然后四舍五入到整数
      listeningPercent = Math.round(listeningPercent * 10) / 10;
      readingPercent = Math.round(readingPercent * 10) / 10;
      gamePercent = Math.round(gamePercent * 10) / 10;
      
      // 四舍五入到整数
      let listeningPercentInt = Math.round(listeningPercent);
      let readingPercentInt = Math.round(readingPercent);
      let gamePercentInt = Math.round(gamePercent);
      
      // 如果总和不是100%，调整最大的那个
      let sum = listeningPercentInt + readingPercentInt + gamePercentInt;
      if (sum !== 100) {
        const diff = 100 - sum;
        // 找到最大的百分比
        if (listeningPercent >= readingPercent && listeningPercent >= gamePercent) {
          listeningPercentInt += diff;
        } else if (readingPercent >= gamePercent) {
          readingPercentInt += diff;
        } else {
          gamePercentInt += diff;
        }
      }
      
      this.pieData = {
        listening: {
          time: listeningTotal,
          percentage: listeningPercentInt
        },
        reading: {
          time: readingTotal,
          percentage: readingPercentInt
        },
        game: {
          time: gameTotal,
          percentage: gamePercentInt
        },
        total: total
      };
    },
    
    // 更新本周汇总
    updateWeekSummary() {
      this.weekSummary = {
        listening: this.chartData.reduce((sum, day) => sum + day.listeningTime, 0),
        reading: this.chartData.reduce((sum, day) => sum + day.readingTime, 0),
        game: this.chartData.reduce((sum, day) => sum + day.gameTime, 0),
        total: this.chartData.reduce((sum, day) => sum + day.totalTime, 0)
      };
    },
    
    // 获取模块颜色
    getModuleColor(module) {
      const colors = {
        listening: '#FFD700', // 金色
        reading: '#4CAF50', // 绿色
        game: '#9C27B0' // 紫色
      };
      return colors[module] || '#667eea';
    },
    
    // 获取折线图点坐标
    getLinePoints(module) {
      if (!this.chartData || this.chartData.length === 0) return '';
      const points = [];
      const maxValue = this.maxStars;
      const width = 700;
      const height = 200;
      
      this.chartData.forEach((day, index) => {
        const x = (index + 1) * (width / 8);
        const stars = module === 'listening' ? day.listeningStars : 
                     module === 'reading' ? day.readingStars : day.gameStars;
        const y = height - (stars / maxValue) * height;
        points.push(`${x},${y}`);
      });
      
      return points.join(' ');
    },
    
    formatTime(minutes) {
      if (!minutes || minutes === 0) return '0分钟';
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours > 0) {
        return `${hours}小时${mins}分钟`;
      }
      return `${mins}分钟`;
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    formatWeekRange(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const weekStart = new Date(date);
      weekStart.setDate(date.getDate() - date.getDay());
      const weekEnd = new Date(weekStart);
      weekEnd.setDate(weekStart.getDate() + 6);
      
      const startMonth = weekStart.getMonth() + 1;
      const startDay = weekStart.getDate();
      const endMonth = weekEnd.getMonth() + 1;
      const endDay = weekEnd.getDate();
      
      return `${startMonth}/${startDay} 至 ${endMonth}/${endDay}`;
    },
    
    // 计算饼图扇形路径
    getPiePath(module) {
      const centerX = 150;
      const centerY = 150;
      const radius = 100;
      const innerRadius = 50;
      
      let startAngle = -90; // 从顶部开始
      let endAngle = -90;
      
      if (module === 'listening') {
        endAngle = startAngle + (this.pieData.listening.percentage * 3.6);
      } else if (module === 'reading') {
        startAngle = -90 + (this.pieData.listening.percentage * 3.6);
        endAngle = startAngle + (this.pieData.reading.percentage * 3.6);
      } else if (module === 'game') {
        startAngle = -90 + ((this.pieData.listening.percentage + this.pieData.reading.percentage) * 3.6);
        endAngle = startAngle + (this.pieData.game.percentage * 3.6);
      }
      
      const startAngleRad = (startAngle * Math.PI) / 180;
      const endAngleRad = (endAngle * Math.PI) / 180;
      
      const x1 = centerX + radius * Math.cos(startAngleRad);
      const y1 = centerY + radius * Math.sin(startAngleRad);
      const x2 = centerX + radius * Math.cos(endAngleRad);
      const y2 = centerY + radius * Math.sin(endAngleRad);
      
      const x3 = centerX + innerRadius * Math.cos(endAngleRad);
      const y3 = centerY + innerRadius * Math.sin(endAngleRad);
      const x4 = centerX + innerRadius * Math.cos(startAngleRad);
      const y4 = centerY + innerRadius * Math.sin(startAngleRad);
      
      const largeArcFlag = (endAngle - startAngle) > 180 ? 1 : 0;
      
      return `M ${x1} ${y1} A ${radius} ${radius} 0 ${largeArcFlag} 1 ${x2} ${y2} L ${x3} ${y3} A ${innerRadius} ${innerRadius} 0 ${largeArcFlag} 0 ${x4} ${y4} Z`;
    },
    
    // 获取悬停提示框位置
    getTooltipPos() {
      const centerX = 150;
      const centerY = 150;
      
      let angle = -90;
      if (this.hoveredSegment === 'listening') {
        angle = -90 + (this.pieData.listening.percentage / 2) * 3.6;
      } else if (this.hoveredSegment === 'reading') {
        angle = -90 + this.pieData.listening.percentage * 3.6 + (this.pieData.reading.percentage / 2) * 3.6;
      } else if (this.hoveredSegment === 'game') {
        angle = -90 + (this.pieData.listening.percentage + this.pieData.reading.percentage) * 3.6 + (this.pieData.game.percentage / 2) * 3.6;
      }
      
      const radian = (angle * Math.PI) / 180;
      const distance = 130;
      const x = centerX + distance * Math.cos(radian);
      const y = centerY + distance * Math.sin(radian);
      
      return { x, y };
    },
    
    // 获取模块名称
    getModuleName(module) {
      const names = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏'
      };
      return names[module] || '';
    },
    
    // 获取模块时长
    getModuleTime(module) {
      if (module === 'listening') return this.pieData.listening.time;
      if (module === 'reading') return this.pieData.reading.time;
      if (module === 'game') return this.pieData.game.time;
      return 0;
    },
    
    // 获取模块百分比
    getModulePercent(module) {
      if (module === 'listening') return this.pieData.listening.percentage;
      if (module === 'reading') return this.pieData.reading.percentage;
      if (module === 'game') return this.pieData.game.percentage;
      return 0;
    }
  }
};
</script>

<style scoped>
.personal-statistics {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
  background: white;
  padding: 20px 30px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
  color: #2c3e50;
  flex: 1;
  text-align: center;
}

.back-btn {
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0;
}

.stats-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.section-title {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 20px;
}

.section-header-with-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.time-range-selector {
  display: flex;
  align-items: center;
  gap: 10px;
}

.time-range-selector label {
  font-size: 14px;
  color: #7f8c8d;
}

.range-select {
  padding: 8px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
}

.range-date-input {
  padding: 8px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 20px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  font-size: 48px;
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
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 8px;
}

.stat-change {
  font-size: 12px;
  color: #27ae60;
}

.module-stats-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.module-stats-section h2 {
  margin: 0 0 20px 0;
  color: #2c3e50;
}

.module-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.module-stat-card {
  background: #f8f9fa;
  border-radius: 15px;
  padding: 20px;
  display: flex;
  gap: 15px;
  align-items: center;
}

.module-icon {
  font-size: 40px;
}

.module-info {
  flex: 1;
}

.module-info h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.module-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s;
}

.progress-text {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
  min-width: 45px;
}

.module-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12px;
  color: #7f8c8d;
}

.dashboard-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.dashboard-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 24px;
}

.dashboard-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.overview-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 15px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  position: relative;
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  animation: slideInUp 0.6s ease-out;
}

.overview-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.overview-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.listening-card::before {
  background: linear-gradient(90deg, #FFD700 0%, #FFA500 100%);
}

.reading-card::before {
  background: linear-gradient(90deg, #4CAF50 0%, #2E7D32 100%);
}

.game-card::before {
  background: linear-gradient(90deg, #9C27B0 0%, #7B1FA2 100%);
}

.overview-icon {
  font-size: 48px;
  opacity: 0.8;
}

.overview-content {
  flex: 1;
}

.overview-label {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 5px;
}

.overview-subtitle {
  font-size: 12px;
  color: #95a5a6;
}

.overview-trend {
  font-size: 24px;
  font-weight: bold;
}

.overview-trend.up {
  color: #27ae60;
}

.overview-trend.down {
  color: #e74c3c;
}

.overview-trend.stable {
  color: #95a5a6;
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: #fffef0;
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  animation: fadeInScale 0.8s ease-out;
  border: 1px solid #ffeaa7;
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.table-card {
  /* 单列布局，不需要特殊处理 */
}

.chart-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e0e0e0;
}

.chart-wrapper {
  min-height: 500px;
}

/* 柱状图样式 */
.bar-chart-container {
  height: 100%;
  overflow: visible;
  position: relative;
}

.bar-chart {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 400px;
  gap: 15px;
  padding: 60px 10px 0 10px; /* 顶部增加padding为数值标签留空间，左右留边距 */
  overflow: visible; /* 确保数值标签不被裁剪 */
  position: relative;
}

.bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  height: 100%;
  animation: slideInUp 0.6s ease-out backwards;
  position: relative;
  padding-bottom: 40px; /* 为日期标签留出空间 */
}

.bar-item:nth-child(1) { animation-delay: 0.1s; }
.bar-item:nth-child(2) { animation-delay: 0.2s; }
.bar-item:nth-child(3) { animation-delay: 0.3s; }
.bar-item:nth-child(4) { animation-delay: 0.4s; }
.bar-item:nth-child(5) { animation-delay: 0.5s; }
.bar-item:nth-child(6) { animation-delay: 0.6s; }
.bar-item:nth-child(7) { animation-delay: 0.7s; }

.bar-wrapper {
  display: flex;
  gap: 2px;
  width: 100%;
  flex: 1;
  align-items: flex-end;
  justify-content: center;
  position: relative;
  margin-bottom: 10px; /* 与日期标签的间距 */
}

.bar {
  flex: 1;
  border-radius: 4px 4px 0 0;
  min-height: 4px;
  position: relative;
  transition: all 0.3s ease;
  animation: growBar 1s ease-out;
  transform-origin: bottom;
  overflow: visible; /* 确保数值标签不被裁剪 */
}

.bar:hover {
  opacity: 0.9;
  transform: scaleY(1.1) translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.listening-bar {
  background: linear-gradient(180deg, #FFD700 0%, #FFA500 100%);
}

.reading-bar {
  background: linear-gradient(180deg, #4CAF50 0%, #2E7D32 100%);
}

.game-bar {
  background: linear-gradient(180deg, #9C27B0 0%, #7B1FA2 100%);
}

.bar-value {
  position: absolute;
  top: -40px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 13px;
  font-weight: 700;
  color: #000000;
  white-space: nowrap;
  animation: fadeInDown 0.8s ease-out;
  animation-delay: 0.5s;
  animation-fill-mode: both;
  z-index: 100;
  pointer-events: none;
  text-align: center;
}

.bar-label {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  font-size: 14px;
  font-weight: 700;
  color: #000000 !important;
  text-align: center;
  min-height: 20px;
  line-height: 20px;
  white-space: nowrap;
  z-index: 10;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 15px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #2c3e50;
  animation: fadeIn 0.8s ease-out;
  animation-delay: 0.8s;
  animation-fill-mode: both;
  transition: transform 0.3s ease;
}

.legend-item:hover {
  transform: scale(1.1);
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
}

.listening-color {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
}

.reading-color {
  background: linear-gradient(135deg, #4CAF50 0%, #2E7D32 100%);
}

.game-color {
  background: linear-gradient(135deg, #9C27B0 0%, #7B1FA2 100%);
}

/* 新饼图样式 */
.pie-chart-container {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  gap: 40px;
  padding: 40px;
}

.pie-chart-wrapper {
  position: relative;
  width: 500px;
  height: 500px;
  flex-shrink: 0;
  animation: fadeInScale 0.8s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.pie-svg-new {
  width: 100%;
  height: 100%;
  filter: drop-shadow(0 10px 30px rgba(0, 0, 0, 0.15));
}

.pie-path {
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  stroke: rgba(255, 255, 255, 0.3);
  stroke-width: 2;
  animation: pieDraw 1.2s cubic-bezier(0.34, 1.56, 0.64, 1) backwards;
  transform-origin: 150px 150px;
}

.pie-path:hover {
  transform: scale(1.05);
  filter: brightness(1.1) drop-shadow(0 0 15px currentColor);
  stroke-width: 3;
}

.listening-path {
  animation-delay: 0.2s;
}

.reading-path {
  animation-delay: 0.4s;
}

.game-path {
  animation-delay: 0.6s;
}

/* 中心信息 */
.pie-center-new {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  z-index: 10;
  animation: centerBounce 1s cubic-bezier(0.34, 1.56, 0.64, 1) 0.8s backwards;
}

.center-icon {
  font-size: 48px;
  margin-bottom: 10px;
  animation: iconSpin 2s ease-in-out infinite;
  filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.2));
}

.center-value {
  font-size: 42px;
  font-weight: 800;
  color: #2c3e50;
  line-height: 1;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: numberCount 1s ease-out 1.2s backwards;
}

.center-label {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
}

/* 悬停提示框 */
.hover-tooltip {
  pointer-events: none;
  animation: tooltipFadeIn 0.3s ease-out;
}

.tooltip-bg {
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.3));
  transition: all 0.3s ease;
}

.tooltip-title {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.3px;
}

.tooltip-time {
  font-size: 14px;
  font-weight: 800;
}

.tooltip-percent {
  font-size: 11px;
  font-weight: 600;
  opacity: 0.9;
}

/* 新图例样式 */
.pie-legend-new {
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex: 1;
  max-width: 400px;
  justify-content: center;
}

.legend-item-new {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  cursor: pointer;
  animation: slideInRight 0.6s ease-out backwards;
  border: 2px solid transparent;
}

.legend-item-new:nth-child(1) {
  animation-delay: 0.8s;
}

.legend-item-new:nth-child(2) {
  animation-delay: 1s;
}

.legend-item-new:nth-child(3) {
  animation-delay: 1.2s;
}

.legend-item-new:hover,
.legend-item-new.active {
  transform: translateX(10px) scale(1.02);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-color: currentColor;
}

.legend-dot {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  position: relative;
}

.legend-dot::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: white;
  opacity: 0.8;
}

.listening-dot {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
}

.reading-dot {
  background: linear-gradient(135deg, #4CAF50 0%, #2E7D32 100%);
}

.game-dot {
  background: linear-gradient(135deg, #9C27B0 0%, #6A1B9A 100%);
}

.legend-item-new:hover .legend-dot,
.legend-item-new.active .legend-dot {
  transform: scale(1.3);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.legend-content {
  flex: 1;
}

.legend-name {
  font-size: 18px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 4px;
}

.legend-stats {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 500;
}

.legend-item-new.active .legend-name {
  color: #667eea;
}

.legend-item-new.active .legend-stats {
  color: #95a5a6;
  font-weight: 600;
}

/* 折线图样式 */
.line-chart-container {
  height: 100%;
}

.line-chart {
  position: relative;
  height: 400px;
  padding: 30px;
}

.line-chart-grid {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.grid-line {
  position: absolute;
  left: 0;
  right: 0;
  height: 1px;
  background: #e0e0e0;
}

.grid-label {
  position: absolute;
  left: -40px;
  top: -8px;
  font-size: 11px;
  color: #95a5a6;
}

.line-svg {
  position: absolute;
  top: 20px;
  left: 40px;
  right: 20px;
  bottom: 40px;
  width: calc(100% - 60px);
  height: calc(100% - 60px);
}

.line-path {
  stroke-linecap: round;
  stroke-linejoin: round;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
  animation: drawLine 1.5s ease-out;
  transition: stroke-width 0.3s ease;
}

.line-path:hover {
  stroke-width: 4;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.2));
}

.line-points {
  position: absolute;
  top: 20px;
  left: 40px;
  right: 20px;
  bottom: 40px;
}

.line-point {
  position: absolute;
  top: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 3px;
}

.point {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: 2px solid white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  animation: pulse 2s infinite, scaleIn 0.5s ease-out;
  cursor: pointer;
  transition: all 0.3s ease;
}

.point:hover {
  transform: scale(1.5);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.listening-point {
  background: #FFD700;
}

.reading-point {
  background: #4CAF50;
}

.game-point {
  background: #9C27B0;
}

.line-labels {
  position: absolute;
  bottom: 0;
  left: 40px;
  right: 20px;
  display: flex;
  justify-content: space-around;
}

.line-label {
  font-size: 11px;
  color: #7f8c8d;
  text-align: center;
}

/* 表格样式 */
.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.data-table thead {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.data-table th {
  padding: 15px;
  text-align: left;
  font-weight: 600;
  border-bottom: 2px solid rgba(255, 255, 255, 0.2);
}

.data-table tbody tr {
  border-bottom: 1px solid #e0e0e0;
  transition: all 0.3s ease;
  animation: fadeInLeft 0.5s ease-out backwards;
}

.data-table tbody tr:nth-child(1) { animation-delay: 0.1s; }
.data-table tbody tr:nth-child(2) { animation-delay: 0.2s; }
.data-table tbody tr:nth-child(3) { animation-delay: 0.3s; }
.data-table tbody tr:nth-child(4) { animation-delay: 0.4s; }
.data-table tbody tr:nth-child(5) { animation-delay: 0.5s; }
.data-table tbody tr:nth-child(6) { animation-delay: 0.6s; }
.data-table tbody tr:nth-child(7) { animation-delay: 0.7s; }

.data-table tbody tr:hover {
  background: #fffef0;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.data-table td {
  padding: 12px 15px;
}

.date-cell {
  font-weight: 600;
  color: #2c3e50;
}

.table-cell-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cell-icon {
  font-size: 18px;
}

.cell-stars {
  color: #FFD700;
  font-size: 12px;
}

.total-cell {
  font-weight: 600;
  color: #667eea;
}

.total-stars {
  color: #FFD700;
  margin-left: 8px;
  font-size: 12px;
}

.summary-row {
  background: #f8f9fa;
  font-weight: 600;
}

.summary-row td {
  padding: 15px;
  border-top: 2px solid #e0e0e0;
}

/* 动画 */
@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes growBar {
  from {
    height: 0;
  }
}

@keyframes pieDraw {
  0% {
    opacity: 0;
    transform: scale(0) rotate(-180deg);
  }
  60% {
    transform: scale(1.1) rotate(10deg);
  }
  100% {
    opacity: 1;
    transform: scale(1) rotate(0deg);
  }
}

@keyframes centerBounce {
  0% {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0);
  }
  50% {
    transform: translate(-50%, -50%) scale(1.2);
  }
  70% {
    transform: translate(-50%, -50%) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

@keyframes iconSpin {
  0%, 100% {
    transform: rotate(0deg);
  }
  25% {
    transform: rotate(-5deg);
  }
  75% {
    transform: rotate(5deg);
  }
}

@keyframes numberCount {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes tooltipFadeIn {
  0% {
    opacity: 0;
    transform: scale(0.8);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-40px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes drawLine {
  from {
    stroke-dasharray: 1000;
    stroke-dashoffset: 1000;
  }
  to {
    stroke-dasharray: 1000;
    stroke-dashoffset: 0;
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.3);
    opacity: 0.8;
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translate(-50%, -10px);
  }
  to {
    opacity: 1;
    transform: translate(-50%, 0);
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.8);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

@keyframes fadeInScale {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.chart-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  margin: 0;
  color: #2c3e50;
}

.chart-controls {
  display: flex;
  gap: 15px;
  align-items: center;
}

.date-input {
  padding: 8px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
}

.week-range-display {
  color: #7f8c8d;
  font-size: 14px;
}

.chart-container {
  margin-top: 20px;
}

.chart-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 300px;
  gap: 10px;
}

.chart-bar {
  flex: 1;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px 8px 0 0;
  min-height: 20px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
  padding: 10px 5px;
  position: relative;
  transition: all 0.3s;
}

.chart-bar:hover {
  opacity: 0.8;
  transform: scaleY(1.05);
}

/* 这些样式已被上面的样式覆盖，删除重复定义 */

.achievements-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.achievements-section h2 {
  margin: 0 0 20px 0;
  color: #2c3e50;
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.achievement-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 15px;
  padding: 20px;
  display: flex;
  gap: 15px;
  align-items: center;
}

.achievement-icon {
  font-size: 40px;
}

.achievement-info {
  flex: 1;
}

.achievement-info h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
}

.achievement-info p {
  margin: 0 0 5px 0;
  color: #7f8c8d;
  font-size: 14px;
}

.achievement-date {
  font-size: 12px;
  color: #95a5a6;
}

.no-achievements {
  text-align: center;
  padding: 40px;
  color: #7f8c8d;
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .module-stats-grid {
    grid-template-columns: 1fr;
  }
  
  .dashboard-overview {
    grid-template-columns: 1fr;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .table-card {
    grid-column: 1;
  }
  
  .bar-chart {
    height: 200px;
  }
  
  .line-chart {
    height: 200px;
  }
  
  .pie-chart {
    width: 150px;
    height: 150px;
  }
  
  .data-table {
    font-size: 12px;
  }
  
  .data-table th,
  .data-table td {
    padding: 8px;
  }
}
</style>

