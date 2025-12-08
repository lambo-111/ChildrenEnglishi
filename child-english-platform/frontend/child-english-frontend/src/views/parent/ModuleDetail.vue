<template>
  <div class="module-detail">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>{{ moduleTitle }}</h1>
      <!-- 孩子选择器 -->
      <div class="child-selector">
        <label>选择孩子：</label>
        <select v-model="selectedChildId" @change="loadModuleData" class="child-select">
          <option v-for="child in children" :key="child.id" :value="child.id">
            {{ child.name }} ({{ child.age }}岁)
          </option>
        </select>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <!-- 模块统计信息 -->
      <div class="module-stats">
        <div class="stat-item" @click="showStatDetail('days')">
          <div class="stat-label">学习天数</div>
          <div class="stat-value">{{ moduleData.totalDays }} 天</div>
          <div class="stat-arrow">→</div>
        </div>
        <div class="stat-item" @click="showStatDetail('time')">
          <div class="stat-label">总学习时长</div>
          <div class="stat-value">{{ formatTime(moduleData.totalTime) }}</div>
          <div class="stat-arrow">→</div>
        </div>
        <div class="stat-item" @click="showStatDetail('completed')">
          <div class="stat-label">完成内容</div>
          <div class="stat-value">{{ moduleData.completedCount }} 项</div>
          <div class="stat-arrow">→</div>
        </div>
        <div class="stat-item" @click="showStatDetail('progress')">
          <div class="stat-label">平均进度</div>
          <div class="stat-value">{{ moduleData.avgProgress }}%</div>
          <div class="stat-arrow">→</div>
        </div>
      </div>

      <!-- 学习记录列表 -->
      <div class="learning-records">
        <h2>学习记录</h2>
        <div v-if="groupedRecords.length > 0" class="records-by-date">
          <div 
            v-for="(group, index) in groupedRecords" 
            :key="group.date"
            class="date-group"
          >
            <div class="date-header">
              <div class="date-label">{{ formatDateLabel(group.date) }}</div>
              <div class="date-count">{{ group.records.length }} 条记录</div>
            </div>
            <div class="records-list">
              <div 
                v-for="record in group.records" 
                :key="record.id"
                class="record-card"
              >
                <div class="record-header">
                  <div class="record-title">{{ record.title }}</div>
                </div>
                <div class="record-details">
                  <div class="detail-row">
                    <span class="detail-label">学习时间：</span>
                    <span class="detail-value">{{ record.time }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">学习时长：</span>
                    <span class="detail-value">{{ formatTime(record.duration) }}</span>
                  </div>
                  <div class="detail-row">
                    <span class="detail-label">完成进度：</span>
                    <span class="detail-value">
                      <div class="progress-bar-inline">
                        <div class="progress-fill-inline" :style="{ width: `${record.progress}%` }"></div>
                      </div>
                      <span class="progress-text">{{ record.progress }}%</span>
                    </span>
                  </div>
                  <div v-if="record.score !== undefined" class="detail-row">
                    <span class="detail-label">得分：</span>
                    <span class="detail-value">{{ record.score }} 分</span>
                  </div>
                  <div v-if="record.stars !== undefined" class="detail-row">
                    <span class="detail-label">获得星星：</span>
                    <span class="detail-value">{{ record.stars }} ⭐</span>
                  </div>
                  <div v-if="record.effect" class="detail-row">
                    <span class="detail-label">学习效果：</span>
                    <span class="detail-value effect-badge" :class="getEffectClass(record.effect)">{{ record.effect }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-records">
          <div class="empty-icon">📭</div>
          <div class="empty-text">暂无学习记录</div>
        </div>
      </div>
    </div>

    <!-- 统计详情模态框 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeStatDetail">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h2>{{ statDetailTitle }}</h2>
          <button class="modal-close" @click="closeStatDetail">×</button>
        </div>
        <div class="modal-body">
          <div class="stat-detail-content">
            <div v-if="selectedStatType === 'days'" class="detail-info">
              <div class="detail-summary">
                <div class="summary-item">
                  <div class="summary-label">总学习天数</div>
                  <div class="summary-value">{{ moduleData.totalDays }} 天</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">有学习记录的日期</div>
                  <div class="summary-value">{{ uniqueLearningDates.length }} 天</div>
                </div>
              </div>
              <div class="detail-list">
                <h3>学习日期列表</h3>
                <div class="date-list">
                  <div v-for="date in uniqueLearningDates" :key="date" class="date-item">
                    {{ formatDateLabel(date) }}
                  </div>
                </div>
              </div>
            </div>
            <div v-else-if="selectedStatType === 'time'" class="detail-info">
              <div class="detail-summary">
                <div class="summary-item">
                  <div class="summary-label">总学习时长</div>
                  <div class="summary-value">{{ formatTime(moduleData.totalTime) }}</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">平均每次学习时长</div>
                  <div class="summary-value">{{ formatTime(avgDuration) }}</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">最长学习时长</div>
                  <div class="summary-value">{{ formatTime(maxDuration) }}</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">最短学习时长</div>
                  <div class="summary-value">{{ formatTime(minDuration) }}</div>
                </div>
              </div>
            </div>
            <div v-else-if="selectedStatType === 'completed'" class="detail-info">
              <div class="detail-summary">
                <div class="summary-item">
                  <div class="summary-label">完成内容总数</div>
                  <div class="summary-value">{{ moduleData.completedCount }} 项</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">已完成</div>
                  <div class="summary-value">{{ completedCount }} 项</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">进行中</div>
                  <div class="summary-value">{{ inProgressCount }} 项</div>
                </div>
              </div>
              <div class="detail-list">
                <h3>完成内容列表</h3>
                <div class="content-list">
                  <div v-for="record in moduleData.records" :key="record.id" class="content-item">
                    <div class="content-title">{{ record.title }}</div>
                    <div class="content-meta">
                      <span>{{ formatDateLabel(record.date) }}</span>
                      <span>{{ record.time }}</span>
                      <span class="progress-badge" :class="getProgressClass(record.progress)">{{ record.progress }}%</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else-if="selectedStatType === 'progress'" class="detail-info">
              <div class="detail-summary">
                <div class="summary-item">
                  <div class="summary-label">平均进度</div>
                  <div class="summary-value">{{ moduleData.avgProgress }}%</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">已完成 (100%)</div>
                  <div class="summary-value">{{ completedCount }} 项</div>
                </div>
                <div class="summary-item">
                  <div class="summary-label">进行中 (0-99%)</div>
                  <div class="summary-value">{{ inProgressCount }} 项</div>
                </div>
              </div>
              <div class="progress-chart">
                <h3>进度分布</h3>
                <div class="progress-bars">
                  <div v-for="record in moduleData.records" :key="record.id" class="progress-bar-item">
                    <div class="progress-bar-label">{{ record.title }}</div>
                    <div class="progress-bar-container">
                      <div class="progress-bar-fill" :style="{ width: record.progress + '%' }"></div>
                      <span class="progress-bar-text">{{ record.progress }}%</span>
                    </div>
                  </div>
                </div>
              </div>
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
  name: 'ModuleDetail',
  data() {
    return {
      moduleType: '', // listening, reading, game
      selectedChildId: 1,
      children: [
        { id: 1, name: '小明', age: 6 },
        { id: 2, name: '小红', age: 5 }
      ],
      currentDate: new Date(),
      moduleData: {
        totalDays: 0,
        totalTime: 0,
        completedCount: 0,
        avgProgress: 0,
        records: []
      },
      showDetailModal: false,
      selectedStatType: '' // days, time, completed, progress
    };
  },
  computed: {
    moduleTitle() {
      const titles = {
        listening: '👂 磨耳朵听力详情',
        reading: '📚 绘本阅读详情',
        game: '🎮 单词游戏详情'
      };
      return titles[this.moduleType] || '模块详情';
    },
    statDetailTitle() {
      const titles = {
        days: '学习天数详情',
        time: '学习时长详情',
        completed: '完成内容详情',
        progress: '学习进度详情'
      };
      return titles[this.selectedStatType] || '统计详情';
    },
    uniqueLearningDates() {
      const dates = new Set(this.moduleData.records.map(r => r.date));
      return Array.from(dates).sort((a, b) => new Date(b) - new Date(a));
    },
    avgDuration() {
      if (this.moduleData.records.length === 0) return 0;
      const total = this.moduleData.records.reduce((sum, r) => sum + r.duration, 0);
      return Math.round(total / this.moduleData.records.length);
    },
    maxDuration() {
      if (this.moduleData.records.length === 0) return 0;
      return Math.max(...this.moduleData.records.map(r => r.duration));
    },
    minDuration() {
      if (this.moduleData.records.length === 0) return 0;
      return Math.min(...this.moduleData.records.map(r => r.duration));
    },
    completedCount() {
      return this.moduleData.records.filter(r => r.progress === 100).length;
    },
    inProgressCount() {
      return this.moduleData.records.filter(r => r.progress < 100).length;
    },
    groupedRecords() {
      // 按日期分组记录
      const groups = {};
      this.moduleData.records.forEach(record => {
        const date = record.date;
        if (!groups[date]) {
          groups[date] = {
            date: date,
            records: []
          };
        }
        groups[date].records.push(record);
      });
      
      // 转换为数组并按日期倒序排序（最新的在前）
      return Object.values(groups).sort((a, b) => {
        return new Date(b.date) - new Date(a.date);
      });
    }
  },
  async mounted() {
    this.moduleType = this.$route.params.module || 'listening';
    this.selectedChildId = parseInt(this.$route.query.childId) || 1;
    // 从路由参数获取月份信息，如果没有则使用当前月份
    const year = parseInt(this.$route.query.year) || new Date().getFullYear();
    const month = parseInt(this.$route.query.month) || new Date().getMonth() + 1;
    this.currentDate = new Date(year, month - 1, 1);
    await this.loadModuleData();
  },
  methods: {
    async loadModuleData() {
      try {
        switch (this.moduleType) {
          case 'listening':
            await this.loadListeningModuleData();
            break;
          case 'reading':
            await this.loadReadingModuleData();
            break;
          case 'game':
            await this.loadGameModuleData();
            break;
        }
      } catch (error) {
        console.error('加载模块数据失败:', error);
      }
    },

    async loadListeningModuleData() {
      // 根据当前月份加载数据
      await this.loadModuleDataByMonth();
    },
    
    async loadModuleDataByMonth() {
      // 根据当前月份筛选记录
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      const monthStr = String(month).padStart(2, '0');
      const yearMonth = `${year}-${monthStr}`;
      
      // 获取所有记录
      const allRecords = this.getAllRecordsForModule();
      
      // 筛选出当前月份的记录
      const monthRecords = allRecords.filter(record => record.date.startsWith(yearMonth));
      
      // 计算统计数据
      const uniqueDays = new Set(monthRecords.map(r => r.date));
      let totalTime = 0;
      let totalProgress = 0;
      
      monthRecords.forEach(record => {
        totalTime += record.duration;
        totalProgress += record.progress;
      });
      
      const avgProgress = monthRecords.length > 0 ? Math.round(totalProgress / monthRecords.length) : 0;
      
      this.moduleData = {
        totalDays: uniqueDays.size,
        totalTime: totalTime,
        completedCount: monthRecords.length,
        avgProgress: avgProgress,
        records: monthRecords
      };
    },
    
    getAllRecordsForModule() {
      // 使用与 ChildProgress.vue 相同的数据源，确保数据一致性
      // TODO: 对接真实API获取所有记录
      const baseRecords = this.getAllBaseRecords();
      
      // 根据模块类型筛选记录
      let moduleRecords = [];
      if (this.moduleType === 'listening') {
        moduleRecords = baseRecords.filter(r => 
          !r.module || r.module === 'listening' || 
          r.title.includes('听力') || r.title.includes('儿歌') || r.title.includes('故事')
        );
      } else if (this.moduleType === 'reading') {
        moduleRecords = baseRecords.filter(r => 
          r.module === 'reading' || 
          r.title.includes('绘本') || r.title.includes('小王子') || r.title.includes('三只小猪') ||
          r.title.includes('白雪公主') || r.title.includes('灰姑娘') || r.title.includes('小红帽')
        );
      } else if (this.moduleType === 'game') {
        moduleRecords = baseRecords.filter(r => 
          r.module === 'game' || 
          r.title.includes('单词游戏') || r.title.includes('第')
        );
      }
      
      // 转换为 ModuleDetail 需要的格式（添加 progress, score, effect 等字段）
      return moduleRecords.map(record => {
        // 生成时间范围
        const time = record.time || '10:00';
        const startTime = time.split(' - ')[0] || time;
        const endTime = this.calculateEndTime(startTime, record.duration);
        const timeRange = `${startTime} - ${endTime}`;
        
        // 根据分数/星星数计算效果
        let effect = '良好';
        if (this.moduleType === 'listening' || this.moduleType === 'game') {
          const score = record.score || (record.stars ? record.stars * 20 : 85);
          effect = score >= 90 ? '优秀' : score >= 80 ? '良好' : '一般';
        } else if (this.moduleType === 'reading') {
          effect = record.stars >= 3 ? '优秀' : record.stars >= 2 ? '良好' : '一般';
        }
        
        // 计算进度（假设已完成的学习都是100%）
        const progress = 100;
        
        // 计算分数（基于星星数或默认值）
        let score = null;
        if (this.moduleType === 'listening' || this.moduleType === 'game') {
          score = record.score || (record.stars ? record.stars * 20 : 85);
        }
        
        // 格式化标题
        let title = record.title;
        if (this.moduleType === 'reading' && !title.includes('绘本')) {
          title = title.replace('绘本 - ', '');
        }
        
        return {
          id: record.id,
          title: title,
          date: record.date,
          time: timeRange,
          duration: record.duration || 0,
          progress: progress,
          score: score,
          stars: record.stars || 0,
          effect: effect
        };
      });
    },
    
    getAllBaseRecords() {
      // 与 ChildProgress.vue 保持一致的基础数据源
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
    },
    
    calculateEndTime(startTime, duration) {
      // 计算结束时间
      const [hours, minutes] = startTime.split(':').map(Number);
      const startMinutes = hours * 60 + minutes;
      const endMinutes = startMinutes + duration;
      const endHours = Math.floor(endMinutes / 60);
      const endMins = endMinutes % 60;
      return `${String(endHours).padStart(2, '0')}:${String(endMins).padStart(2, '0')}`;
    },
    

    async loadReadingModuleData() {
      // 根据当前月份加载数据
      await this.loadModuleDataByMonth();
    },

    async loadGameModuleData() {
      // 根据当前月份加载数据
      await this.loadModuleDataByMonth();
    },
    
    showStatDetail(type) {
      this.selectedStatType = type;
      this.showDetailModal = true;
    },
    
    closeStatDetail() {
      this.showDetailModal = false;
      this.selectedStatType = '';
    },
    
    getProgressClass(progress) {
      if (progress === 100) return 'progress-complete';
      if (progress >= 80) return 'progress-high';
      if (progress >= 50) return 'progress-medium';
      return 'progress-low';
    },

    formatTime(minutes) {
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours > 0) {
        return `${hours}小时${mins}分钟`;
      }
      return `${mins}分钟`;
    },

    formatDateLabel(dateStr) {
      const date = new Date(dateStr);
      const today = new Date();
      const yesterday = new Date(today);
      yesterday.setDate(yesterday.getDate() - 1);
      
      // 格式化日期为 YYYY-MM-DD 用于比较
      const formatDate = (d) => {
        return d.toISOString().split('T')[0];
      };
      
      if (formatDate(date) === formatDate(today)) {
        return '今天';
      } else if (formatDate(date) === formatDate(yesterday)) {
        return '昨天';
      } else {
        // 显示为 "11月19日" 格式
        const month = date.getMonth() + 1;
        const day = date.getDate();
        return `${month}月${day}日`;
      }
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

    goBack() {
      // 返回时，通过路由参数传递月份信息，以便ProgressDetail恢复月份
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      this.$router.push({
        name: 'ProgressDetail',
        params: { type: 'learningDays' },
        query: { 
          childId: this.selectedChildId,
          year: year,
          month: month
        }
      });
    }
  }
};
</script>

<style scoped>
.module-detail {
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

.page-header {
  position: relative;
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

.child-selector label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.child-select {
  flex: 1;
  max-width: 300px;
  padding: 8px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.child-select:hover {
  border-color: #667eea;
}

.module-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 25px;
}

.stat-item {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.2);
  border: 2px solid #667eea;
}

.stat-arrow {
  position: absolute;
  top: 15px;
  right: 15px;
  font-size: 18px;
  color: #667eea;
  opacity: 0.5;
  transition: all 0.3s ease;
}

.stat-item:hover .stat-arrow {
  opacity: 1;
  transform: translateX(5px);
}

.stat-label {
  font-size: 13px;
  color: #7f8c8d;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #667eea;
}

.learning-records {
  margin-top: 30px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.learning-records h2 {
  color: #2c3e50;
  font-size: 18px;
  margin-bottom: 20px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
  font-weight: 600;
}

.records-by-date {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.date-group {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.date-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  color: white;
}

.date-label {
  font-size: 16px;
  font-weight: 600;
}

.date-count {
  font-size: 14px;
  opacity: 0.9;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.record-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.record-header {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.record-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.detail-row {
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
  display: flex;
  align-items: center;
  gap: 10px;
}

.progress-bar-inline {
  flex: 1;
  height: 6px;
  background: #e0e0e0;
  border-radius: 3px;
  overflow: hidden;
  max-width: 200px;
}

.progress-fill-inline {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 14px;
  color: #667eea;
  font-weight: 600;
  min-width: 45px;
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

.empty-records {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 15px;
}

.empty-text {
  font-size: 16px;
}

/* 统计详情模态框样式 */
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
  padding: 20px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.modal-content {
  background: white;
  border-radius: 20px;
  max-width: 800px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(50px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 25px;
  border-bottom: 2px solid #e0e0e0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 20px 20px 0 0;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.modal-close {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  font-size: 28px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  line-height: 1;
}

.modal-close:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: rotate(90deg);
}

.modal-body {
  padding: 25px;
}

.stat-detail-content {
  min-height: 200px;
}

.detail-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.summary-item {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.summary-label {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 10px;
}

.summary-value {
  font-size: 24px;
  font-weight: 700;
  color: #667eea;
}

.detail-list h3,
.progress-chart h3 {
  font-size: 18px;
  color: #2c3e50;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e0e0e0;
}

.date-list,
.content-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.date-item,
.content-item {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #e0e0e0;
}

.content-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content-title {
  font-weight: 600;
  color: #2c3e50;
  font-size: 16px;
}

.content-meta {
  display: flex;
  gap: 15px;
  align-items: center;
  font-size: 14px;
  color: #7f8c8d;
}

.progress-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.progress-complete {
  background: #d4edda;
  color: #155724;
}

.progress-high {
  background: #d1ecf1;
  color: #0c5460;
}

.progress-medium {
  background: #fff3cd;
  color: #856404;
}

.progress-low {
  background: #f8d7da;
  color: #721c24;
}

.progress-bars {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.progress-bar-item {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
}

.progress-bar-label {
  font-size: 14px;
  color: #2c3e50;
  margin-bottom: 8px;
  font-weight: 600;
}

.progress-bar-container {
  position: relative;
  background: #e0e0e0;
  border-radius: 10px;
  height: 30px;
  overflow: hidden;
}

.progress-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  transition: width 0.3s ease;
}

.progress-bar-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 12px;
  font-weight: 600;
  color: #2c3e50;
}

@media (max-width: 768px) {
  .module-stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .record-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>

