<template>
  <div class="module-time-detail">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>{{ moduleTitle }}</h1>
      <!-- 孩子选择器 -->
      <div class="child-selector">
        <label>选择孩子：</label>
        <select v-model="selectedChildId" @change="loadModuleTimeData" class="child-select">
          <option v-for="child in children" :key="child.id" :value="child.id">
            {{ child.name }} ({{ child.age }}岁)
          </option>
        </select>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <!-- 日期范围选择 -->
      <div class="date-filter-section">
        <div class="date-filter">
          <label>选择日期范围：</label>
          <input 
            type="date" 
            v-model="filterStartDate" 
            @change="filterRecordsByDate"
            class="date-input"
          />
          <span class="date-separator">至</span>
          <input 
            type="date" 
            v-model="filterEndDate" 
            @change="filterRecordsByDate"
            class="date-input"
          />
          <button class="clear-filter-btn" @click="clearDateFilter">清除筛选</button>
        </div>
      </div>

      <!-- 学习时长记录列表 -->
      <div class="time-records">
        <h2>学习时长记录</h2>
        <div v-if="groupedRecords.length > 0" class="records-by-date">
          <div 
            v-for="(group, index) in groupedRecords" 
            :key="group.date"
            class="date-group"
          >
            <div class="date-header">
              <div class="date-label">{{ formatDateLabel(group.date) }}</div>
              <div class="date-total-time">总时长：{{ formatTime(group.totalTime) }}</div>
            </div>
            <div class="records-list">
              <div 
                v-for="record in group.records" 
                :key="record.id"
                class="record-card"
              >
                <div class="record-header">
                  <div class="record-title">{{ record.title }}</div>
                  <div class="record-duration">{{ formatTime(record.duration) }}</div>
                </div>
                <div class="record-details">
                  <div class="detail-row">
                    <span class="detail-label">学习时间：</span>
                    <span class="detail-value">{{ record.time }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-records">
          <div class="empty-icon">📭</div>
          <div class="empty-text">该时间段内没有学习记录</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'ModuleTimeDetail',
  data() {
    return {
      moduleType: '', // listening, reading, game
      selectedChildId: null,
      children: [],
      currentDate: new Date(),
      filterStartDate: '',
      filterEndDate: '',
      learningRecords: [],
      timeRecords: [] // 学习时长记录
    };
  },
  computed: {
    moduleTitle() {
      const titles = {
        listening: '👂 磨耳朵听力 - 学习时长详情',
        reading: '📚 绘本阅读 - 学习时长详情',
        game: '🎮 单词游戏 - 学习时长详情'
      };
      return titles[this.moduleType] || '学习时长详情';
    },
    groupedRecords() {
      // 按日期分组记录，并计算每天的总时长
      const groups = {};
      this.timeRecords.forEach(record => {
        const date = record.date;
        if (!groups[date]) {
          groups[date] = {
            date: date,
            records: [],
            totalTime: 0
          };
        }
        groups[date].records.push(record);
        groups[date].totalTime += record.duration;
      });
      
      // 转换为数组并按日期倒序排序（最新的在前）
      return Object.values(groups).sort((a, b) => {
        return new Date(b.date) - new Date(a.date);
      });
    }
  },
  async mounted() {
    this.moduleType = this.$route.params.module || 'listening';
    this.selectedChildId = this.$route.query.childId ? parseInt(this.$route.query.childId) : null;
    // 从路由参数获取月份信息，如果没有则使用当前月份
    const year = parseInt(this.$route.query.year) || new Date().getFullYear();
    const month = parseInt(this.$route.query.month) || new Date().getMonth() + 1;
    this.currentDate = new Date(year, month - 1, 1);
    
    // 设置默认日期范围为本月
    const today = new Date();
    const firstDay = new Date(year, month - 1, 1);
    this.filterStartDate = this.formatDateForInput(firstDay);
    this.filterEndDate = this.formatDateForInput(today);
    
    await this.loadChildren();
    await this.loadModuleTimeData();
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

    async loadModuleTimeData() {
      if (!this.selectedChildId) {
        this.learningRecords = [];
        this.timeRecords = [];
        return;
      }

      const startDate = this.filterStartDate ? new Date(this.filterStartDate) : new Date(2000, 0, 1);
      const endDate = this.filterEndDate ? new Date(this.filterEndDate) : new Date();

      try {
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
      } catch (error) {
        console.error('加载学习记录失败:', error);
        this.learningRecords = [];
      }

      const normalizeModule = (moduleType) => {
        const t = (moduleType || '').toString().toLowerCase();
        if (t.includes('listen')) return 'listening';
        if (t.includes('read')) return 'reading';
        if (t.includes('game')) return 'game';
        return t === 'listening' || t === 'reading' || t === 'game' ? t : 'listening';
      };

      const records = this.learningRecords
        .filter(r => r && typeof r.studyDate === 'string')
        .filter(r => normalizeModule(r.moduleType) === this.moduleType)
        .map((r, idx) => {
          const startTime = '10:00';
          const duration = typeof r.studyTimeMinutes === 'number' ? r.studyTimeMinutes : 0;
          const endTime = this.calculateEndTime(startTime, duration);
          return {
            id: r.id || idx,
            title: r.progressDetail || '学习记录',
            date: r.studyDate,
            time: `${startTime} - ${endTime}`,
            duration
          };
        });

      this.timeRecords = records;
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
    
    filterRecordsByDate() {
      this.loadModuleTimeData();
    },
    
    clearDateFilter() {
      // 重置为本月
      const year = this.currentDate.getFullYear();
      const month = this.currentDate.getMonth() + 1;
      const firstDay = new Date(year, month - 1, 1);
      const today = new Date();
      this.filterStartDate = this.formatDateForInput(firstDay);
      this.filterEndDate = this.formatDateForInput(today);
      this.loadModuleTimeData();
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    formatDateLabel(dateStr) {
      const date = new Date(dateStr);
      const month = date.getMonth() + 1;
      const day = date.getDate();
      return `${month}月${day}日`;
    },
    
    formatTime(minutes) {
      if (!minutes) return '0分钟';
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours > 0) {
        return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`;
      }
      return `${mins}分钟`;
    },
    
    goBack() {
      // 返回到学习时长详情页面
      this.$router.push({
        name: 'ProgressDetail',
        params: { type: 'learningTime' },
        query: { 
          childId: this.selectedChildId
        }
      });
    }
  }
};
</script>

<style scoped>
.module-time-detail {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
  position: relative;
}

.back-btn {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 10px;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateX(-5px);
}

.page-header h1 {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  color: white;
  font-size: 28px;
  font-weight: 600;
  margin: 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.child-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.95);
  padding: 6px 12px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.child-selector label {
  font-size: 13px;
  color: #2c3e50;
  font-weight: 500;
  white-space: nowrap;
}

.child-select {
  padding: 4px 8px;
  border: 1.5px solid #e0e0e0;
  border-radius: 6px;
  font-size: 13px;
  color: #2c3e50;
  background: white;
  cursor: pointer;
  min-width: 120px;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
}

.date-filter-section {
  margin-bottom: 30px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.date-filter label {
  font-size: 14px;
  color: #2c3e50;
  font-weight: 500;
  white-space: nowrap;
}

.date-input {
  padding: 8px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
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

.clear-filter-btn {
  padding: 8px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  background: white;
  color: #7f8c8d;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-left: 10px;
}

.clear-filter-btn:hover {
  border-color: #667eea;
  color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.time-records {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.time-records h2 {
  color: #2c3e50;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e0e0e0;
}

.records-by-date {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.date-group {
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  overflow: hidden;
  background: #f8f9fa;
}

.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.date-label {
  font-size: 18px;
  font-weight: 600;
}

.date-total-time {
  font-size: 16px;
  font-weight: 500;
  opacity: 0.95;
}

.records-list {
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.record-card {
  background: white;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.record-card:hover {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.record-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  flex: 1;
}

.record-duration {
  font-size: 20px;
  font-weight: 700;
  color: #667eea;
  margin-left: 15px;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-row {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.detail-label {
  color: #7f8c8d;
  font-weight: 500;
  min-width: 90px;
}

.detail-value {
  color: #2c3e50;
}

.empty-records {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 18px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .page-header {
    flex-wrap: wrap;
    gap: 15px;
  }
  
  .page-header h1 {
    position: static;
    transform: none;
    width: 100%;
    text-align: center;
    order: 2;
  }
  
  .back-btn {
    order: 1;
  }
  
  .child-selector {
    order: 3;
    margin-left: auto;
  }
  
  .date-filter {
    flex-direction: column;
    align-items: stretch;
  }
  
  .date-input {
    width: 100%;
  }
  
  .clear-filter-btn {
    margin-left: 0;
    width: 100%;
  }
}
</style>

