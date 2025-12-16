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
        <select v-model="selectedChildId" @change="loadChildProgress" class="child-select" :disabled="children.length === 0">
          <option v-if="children.length === 0" value="">暂无关联的孩子</option>
          <option v-for="child in children" :key="child.id" :value="child.id">
            {{ child.name }} ({{ child.age }}岁)
          </option>
        </select>
        <span v-if="children.length === 0" class="no-children-hint">（请先关联孩子）</span>
        <span v-else class="children-count">（共{{ children.length }}个孩子）</span>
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
                <span class="stat-value">{{ moduleStats?.game ? `${moduleStats.game.completed}/${moduleStats.game.total}` : '0/75' }}</span>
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
import { showAlert } from '@/services/dialogService';

export default {
  name: 'ChildProgress',
  data() {
    return {
      selectedChildId: null,
      children: [],
      statistics: {
        totalDays: 0,
        daysThisWeek: 0,
        completedCourses: 0,
        coursesThisWeek: 0,
        totalTime: 0, // 分钟
        timeThisWeek: 0,
        totalStars: 0,
        starsThisWeek: 0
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
    // 加载孩子列表
    await this.loadChildren();
    // 设置默认日期为今天
    const today = new Date();
    this.selectedChartDate = this.formatDateForInput(today);
    // 如果有选中的孩子，加载学习进度
    if (this.selectedChildId) {
      await this.loadChildProgress();
      this.updateChartData();
    }
  },
  methods: {
    // 加载孩子列表
    async loadChildren() {
      try {
        console.log('开始加载孩子列表...');
        const response = await childEnglishApi.getParentChildren();
        console.log('获取孩子列表响应:', response);
        
        if (response && response.code === 200) {
          if (response.data && Array.isArray(response.data)) {
            // 确保数据格式正确，包含id、name、age字段
            this.children = response.data.map(child => ({
              id: child.id,
              name: child.name || child.nickname || '',
              age: child.age || 0,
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
            showAlert({ title: '提示', message: '获取孩子列表失败：' + response.message, variant: 'error' });
          }
        }
      } catch (error) {
        console.error('获取孩子列表异常:', error);
        this.children = [];
        this.selectedChildId = null;
      }
    },
    
    async loadChildProgress() {
      if (!this.selectedChildId) {
        console.warn('未选择孩子，无法加载学习进度');
        // 清空统计数据
        this.statistics = {
          totalDays: 0,
          daysThisWeek: 0,
          completedCourses: 0,
          coursesThisWeek: 0,
          totalTime: 0,
          timeThisWeek: 0,
          totalStars: 0,
          starsThisWeek: 0
        };
        this.chartData = [];
        return;
      }
      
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
        // 更新图表数据
        this.updateChartData();
      } catch (error) {
        console.error('加载学习进度失败:', error);
      }
    },
    
    calculateStatistics() {
      // 计算统计数据（与学生端逻辑保持一致）
      if (!this.selectedChildId) {
        this.statistics = {
          totalDays: 0,
          daysThisWeek: 0,
          completedCourses: 0,
          coursesThisWeek: 0,
          totalTime: 0,
          timeThisWeek: 0,
          totalStars: 0,
          starsThisWeek: 0
        };
        return;
      }
      
      // 获取所有记录和学习日期
      const allRecords = this.getAllRecords();
      const allLearningDates = this.getAllLearningDates();
      
      // 计算总学习天数（去重）
      const uniqueDays = new Set(allLearningDates);
      this.statistics.totalDays = uniqueDays.size;
      
      // 计算本周学习天数
      const thisWeekDays = this.getThisWeekLearningDays();
      this.statistics.daysThisWeek = thisWeekDays;
      
      // 计算完成课程数（所有模块的记录数）
      this.statistics.completedCourses = allRecords.length;
      
      // 计算本周完成课程数
      const thisWeekRecords = this.getThisWeekRecords();
      this.statistics.coursesThisWeek = thisWeekRecords.length;
      
      // 计算总学习时长（所有记录的时长总和，单位：分钟）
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
      
      // 计算总星星数（三个模块的星星数总和，与学生端逻辑一致）
      let listeningStars = 0;
      let readingStars = 0;
      let gameStars = 0;
      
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
        Object.keys(progress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = progress[levelKey];
            if (levelData && levelData.totalStars !== undefined) {
              gameStars += levelData.totalStars;
            }
          }
        });
      });
      
      this.statistics.totalStars = listeningStars + readingStars + gameStars;
      
      // 计算本周获得星星数（从记录中计算）
      let starsThisWeek = 0;
      thisWeekRecords.forEach(record => {
        if (record.stars) {
          starsThisWeek += record.stars;
        }
      });
      this.statistics.starsThisWeek = starsThisWeek;
    },
    
    getAllLearningDates() {
      // 从localStorage获取所有学习日期（与学生端逻辑保持一致）
      const dates = [];
      
      if (!this.selectedChildId) {
        return [];
      }
      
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
        
        // 从阅读记录中获取日期
        const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
        if (Array.isArray(readingRecords)) {
          readingRecords.forEach(record => {
            if (record && record.readDate) {
              try {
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
        
        // 从游戏记录中获取日期（使用completeTime字段）
        const difficulties = ['easy', 'medium', 'hard'];
        difficulties.forEach(difficulty => {
          const key = `game_progress_${difficulty}`;
          const progress = JSON.parse(localStorage.getItem(key) || '{}');
          Object.keys(progress).forEach(levelKey => {
            if (levelKey.startsWith('level_')) {
              const levelData = progress[levelKey];
              if (levelData && levelData.completeTime) {
                try {
                  const dateObj = new Date(levelData.completeTime);
                  if (!isNaN(dateObj.getTime())) {
                    dates.push(dateObj.toDateString());
                  }
                } catch (e) {
                  console.warn('无效的游戏记录日期:', levelData.completeTime);
                }
              }
            }
          });
        });
      } catch (error) {
        console.error('获取学习日期失败:', error);
      }
      
      return dates;
    },
    
    getAllRecords() {
      // 从localStorage获取所有真实学习记录（与学生端逻辑保持一致）
      const records = [];
      
      if (!this.selectedChildId) {
        return [];
      }
      
      try {
        // 从阅读记录中获取
        const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
        if (Array.isArray(readingRecords)) {
          readingRecords.forEach(record => {
            if (record && record.details && record.details.length > 0) {
              record.details.forEach(detail => {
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
                    duration: historyRecord.listeningTime || 0, // 已经是分钟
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
                      duration: historyRecord.readingTime || 0, // 已经是分钟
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
      
      // 转换为家长端需要的格式
      return records.map((record, index) => {
        // 将toDateString()格式转换为YYYY-MM-DD格式用于显示
        let dateStr = '';
        try {
          const date = new Date(record.date);
          if (!isNaN(date.getTime())) {
            dateStr = this.formatDateForInput(date);
          }
        } catch (e) {
          dateStr = record.date;
        }
        
        return {
          id: `${record.type}_${index}`,
          title: record.type === 'listening' ? '磨耳朵听力' : record.type === 'reading' ? '绘本阅读' : '单词游戏',
          date: dateStr,
          duration: record.duration || 0,
          stars: record.stars || 0,
          module: record.type === 'listening' ? 'listening' : record.type === 'reading' ? 'reading' : 'game'
        };
      });
    },
    
    getThisWeekLearningDays() {
      // 计算本周学习天数，基于实际学习记录（与学生端逻辑一致）
      const today = new Date();
      const dayOfWeek = today.getDay();
      const startOfWeek = new Date(today);
      startOfWeek.setDate(today.getDate() - dayOfWeek); // 周日
      startOfWeek.setHours(0, 0, 0, 0);
      
      const endOfWeek = new Date(startOfWeek);
      endOfWeek.setDate(startOfWeek.getDate() + 6); // 周六
      endOfWeek.setHours(23, 59, 59, 999);
      
      // 从实际学习日期中获取本周的日期
      const allLearningDates = this.getAllLearningDates();
      const weekDates = new Set();
      
      allLearningDates.forEach(dateStr => {
        try {
          const recordDate = new Date(dateStr);
          if (!isNaN(recordDate.getTime()) && recordDate >= startOfWeek && recordDate <= endOfWeek) {
            weekDates.add(dateStr);
          }
        } catch (e) {
          // 忽略无效日期
        }
      });
      
      return weekDates.size;
    },
    
    getThisWeekRecords() {
      // 获取本周的学习记录（与学生端逻辑一致）
      const today = new Date();
      const dayOfWeek = today.getDay();
      const startOfWeek = new Date(today);
      startOfWeek.setDate(today.getDate() - dayOfWeek); // 周日
      startOfWeek.setHours(0, 0, 0, 0);
      
      const endOfWeek = new Date(startOfWeek);
      endOfWeek.setDate(startOfWeek.getDate() + 6); // 周六
      endOfWeek.setHours(23, 59, 59, 999);
      
      const allRecords = this.getAllRecords();
      return allRecords.filter(record => {
        if (!record || !record.date) return false;
        try {
          const recordDate = new Date(record.date);
          if (isNaN(recordDate.getTime())) return false;
          return recordDate >= startOfWeek && recordDate <= endOfWeek;
        } catch (e) {
          return false;
        }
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
      const date = new Date(selectedDate);
      const dayOfWeek = date.getDay(); // 0=周日, 1=周一, ..., 6=周六
      
      // 计算到本周周一需要往前推的天数
      // 如果今天是周日(0)，往前推6天到周一
      // 如果今天是周一(1)，往前推0天
      // 如果今天是周二(2)，往前推1天
      // ...
      // 如果今天是周六(6)，往前推5天
      const daysToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      
      // 计算本周周一
      const startDate = new Date(date);
      startDate.setDate(date.getDate() - daysToMonday);
      startDate.setHours(0, 0, 0, 0);
      
      // 计算本周周日（周一+6天）
      const endDate = new Date(startDate);
      endDate.setDate(startDate.getDate() + 6);
      endDate.setHours(23, 59, 59, 999);
      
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
      showAlert({ title: '成功', message: '数据已刷新！', variant: 'success' });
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
        showAlert({ title: '成功', message: '报告导出成功！', variant: 'success' });
      } catch (error) {
        console.error('导出报告失败:', error);
        showAlert({ title: '导出失败', message: '导出报告失败，请稍后重试。', variant: 'error' });
      }
    },
    
    calculateModuleProgress() {
      // 计算各模块的进度，基于真实学习数据（与学生端逻辑一致）
      if (!this.selectedChildId) {
        this.moduleProgress = { listening: 0, reading: 0, game: 0 };
        this.moduleStats = {
          listening: { completed: 0, total: 20, thisWeek: 0 },
          reading: { completed: 0, total: 15, thisWeek: 0 },
          game: { completed: 0, total: 75, stars: 0 }
        };
        return;
      }
      
      // 计算本周时间范围（周一到周日）
      const today = new Date();
      const dayOfWeek = today.getDay();
      const daysToMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1;
      const weekStart = new Date(today);
      weekStart.setDate(today.getDate() - daysToMonday);
      weekStart.setHours(0, 0, 0, 0);
      const weekEnd = new Date(weekStart);
      weekEnd.setDate(weekStart.getDate() + 6);
      weekEnd.setHours(23, 59, 59, 999);
      
      // 1. 磨耳朵听力
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      let listeningCompleted = 0; // 完成课程数（有星星的记录数）
      let listeningThisWeek = 0; // 本周学习次数
      
      if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
        listeningProgress.history.forEach(record => {
          if (record && record.stars && record.stars > 0) {
            listeningCompleted++; // 有星星表示有学习内容
          }
          // 计算本周学习次数
          if (record && record.date) {
            try {
              const recordDate = new Date(record.date);
              if (!isNaN(recordDate.getTime()) && recordDate >= weekStart && recordDate <= weekEnd) {
                listeningThisWeek++;
              }
            } catch (e) {
              // 忽略无效日期
            }
          }
        });
      }
      // 兼容今天的数据
      const todayDateString = new Date().toDateString();
      if (listeningProgress.date === todayDateString && listeningProgress.dailyStars > 0) {
        // 检查今天是否在本周范围内
        if (today >= weekStart && today <= weekEnd) {
          // 检查history中是否已有今天的记录
          const todayInHistory = listeningProgress.history && 
            listeningProgress.history.some(r => {
              try {
                return r.date && new Date(r.date).toDateString() === todayDateString;
              } catch (e) {
                return false;
              }
            });
          if (!todayInHistory) {
            listeningThisWeek++;
            if (listeningProgress.dailyStars > 0) {
              listeningCompleted++;
            }
          }
        }
      }
      
      const listeningTotal = 20; // 总课程数
      const listeningProgressPercent = Math.min(Math.round((listeningCompleted / listeningTotal) * 100), 100);
      
      // 2. 绘本阅读
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      const completedBookIds = new Set(); // 已读绘本ID（去重）
      let readingThisWeek = 0; // 本周阅读本数
      const thisWeekBookIds = new Set(); // 本周阅读的绘本ID（去重）
      
      readingRecords.forEach(record => {
        if (record && record.bookId) {
          completedBookIds.add(record.bookId);
          
          // 计算本周阅读本数
          if (record.readDate) {
            try {
              const recordDate = new Date(record.readDate);
              if (!isNaN(recordDate.getTime()) && recordDate >= weekStart && recordDate <= weekEnd) {
                thisWeekBookIds.add(record.bookId);
              }
            } catch (e) {
              // 忽略无效日期
            }
          }
        }
      });
      
      readingThisWeek = thisWeekBookIds.size;
      const readingTotal = 15; // 总绘本数
      const readingCompleted = completedBookIds.size;
      const readingProgressPercent = Math.min(Math.round((readingCompleted / readingTotal) * 100), 100);
      
      // 3. 单词游戏
      const difficulties = ['easy', 'medium', 'hard'];
      let gameCompleted = 0; // 通关关卡数
      let gameStars = 0; // 获得星星数
      
      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');
        
        // 累加完成关卡数
        if (progress.completedCount) {
          gameCompleted += progress.completedCount;
        }
        
        // 累加星星数
        Object.keys(progress).forEach(levelKey => {
          if (levelKey.startsWith('level_')) {
            const levelData = progress[levelKey];
            if (levelData && levelData.totalStars !== undefined) {
              gameStars += levelData.totalStars;
            }
          }
        });
      });
      
      const gameTotal = 75; // 总关卡数（easy 20关 + medium 25关 + hard 30关 = 75关）
      const gameProgressPercent = Math.min(Math.round((gameCompleted / gameTotal) * 100), 100);
      
      this.moduleProgress = {
        listening: listeningProgressPercent,
        reading: readingProgressPercent,
        game: gameProgressPercent
      };
      
      // 更新模块统计信息
      this.moduleStats = {
        listening: {
          completed: listeningCompleted,
          total: listeningTotal,
          thisWeek: listeningThisWeek
        },
        reading: {
          completed: readingCompleted,
          total: readingTotal,
          thisWeek: readingThisWeek
        },
        game: {
          completed: gameCompleted,
          total: gameTotal,
          stars: gameStars
        }
      };
    },
    
    loadRecentRecords() {
      // 从真实数据加载最近的学习记录（最近5条）
      if (!this.selectedChildId) {
        this.recentRecords = [];
        return;
      }
      
      const allRecords = this.getAllRecords();
      
      // 按日期排序，最新的在前
      const sortedRecords = allRecords.sort((a, b) => {
        try {
          const dateA = new Date(a.date);
          const dateB = new Date(b.date);
          return dateB - dateA;
        } catch (e) {
          return 0;
        }
      });
      
      // 只取最近5条
      const recent = sortedRecords.slice(0, 5).map(record => {
        // 格式化日期显示
        let dateStr = '';
        try {
          const recordDate = new Date(record.date);
          const today = new Date();
          today.setHours(0, 0, 0, 0);
          const yesterday = new Date(today);
          yesterday.setDate(today.getDate() - 1);
          
          if (recordDate >= today) {
            dateStr = '今天';
          } else if (recordDate >= yesterday) {
            dateStr = '昨天';
          } else {
            dateStr = `${recordDate.getMonth() + 1}-${recordDate.getDate()}`;
          }
        } catch (e) {
          dateStr = record.date || '';
        }
        
        // 确定模块图标和描述
        let icon = '📚';
        let description = record.title || '学习记录';
        if (record.module === 'listening') {
          icon = '👂';
          description = record.title || '磨耳朵听力';
        } else if (record.module === 'reading') {
          icon = '📚';
          description = record.title || '绘本阅读';
        } else if (record.module === 'game') {
          icon = '🎮';
          description = record.title || '单词游戏';
        }
        
        return {
          id: record.id,
          icon: icon,
          title: record.title || description,
          description: description,
          time: `${dateStr} ${record.time || ''}`.trim(),
          duration: record.duration ? `${record.duration}分钟` : '0分钟',
          status: 'completed'
        };
      });
      
      this.recentRecords = recent;
    },
    
    loadRecentAchievements() {
      // 基于真实学习数据生成成就
      if (!this.selectedChildId) {
        this.recentAchievements = [];
        return;
      }
      
      const allRecords = this.getAllRecords();
      const achievements = [];
      
      // 检查连续学习天数
      const allDates = this.getAllLearningDates();
      if (allDates.length > 0) {
        const sortedDates = [...allDates].sort().reverse();
        let consecutiveDays = 1;
        for (let i = 0; i < sortedDates.length - 1; i++) {
          try {
            const date1 = new Date(sortedDates[i]);
            const date2 = new Date(sortedDates[i + 1]);
            const diffDays = Math.floor((date1 - date2) / (1000 * 60 * 60 * 24));
            if (diffDays === 1) {
              consecutiveDays++;
            } else {
              break;
            }
          } catch (e) {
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
      }
      
      // 检查单词游戏成就
      const gameRecords = allRecords.filter(r => r.module === 'game');
      if (gameRecords.length >= 5) {
        const lastGameRecord = gameRecords.sort((a, b) => {
          try {
            return new Date(b.date) - new Date(a.date);
          } catch (e) {
            return 0;
          }
        })[0];
        achievements.push({
          id: 2,
          icon: '⭐',
          name: '单词小达人',
          date: lastGameRecord ? lastGameRecord.date : ''
        });
      }
      
      // 检查绘本阅读成就
      const readingRecords = allRecords.filter(r => r.module === 'reading');
      const uniqueReadingBooks = new Set(readingRecords.map(r => r.title || r.id));
      if (uniqueReadingBooks.size >= 5) {
        const lastReadingRecord = readingRecords.sort((a, b) => {
          try {
            return new Date(b.date) - new Date(a.date);
          } catch (e) {
            return 0;
          }
        })[0];
        achievements.push({
          id: 3,
          icon: '📚',
          name: '阅读小能手',
          date: lastReadingRecord ? lastReadingRecord.date : ''
        });
      }
      
      // 检查总星星数成就
      let totalStars = 0;
      allRecords.forEach(record => {
        if (record.stars) {
          totalStars += record.stars;
        }
      });
      if (totalStars >= 50) {
        achievements.push({
          id: 4,
          icon: '⭐',
          name: `获得${totalStars}颗星星`,
          date: allRecords.length > 0 ? allRecords[0].date : ''
        });
      }
      
      // 按日期排序，最新的在前，只显示最近3个成就
      achievements.sort((a, b) => {
        try {
          return new Date(b.date) - new Date(a.date);
        } catch (e) {
          return 0;
        }
      });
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
}

.child-select:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
  color: #999;
}

.no-children-hint {
  color: #999;
  font-size: 14px;
  margin-left: 10px;
}

.children-count {
  color: #667eea;
  font-size: 14px;
  margin-left: 10px;
  font-weight: 500;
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
