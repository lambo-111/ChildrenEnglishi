<template>
  <div class="module-star-detail">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>{{ moduleTitle }}</h1>
      <!-- 孩子选择器 -->
      <div class="child-selector">
        <label>选择孩子：</label>
        <select v-model="selectedChildId" @change="loadModuleStarData" class="child-select">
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

      <!-- 星星获得记录列表 -->
      <div class="star-records">
        <h2>星星获得记录</h2>
        <div v-if="starRecords.length > 0" class="records-list">
          <div 
            v-for="record in starRecords" 
            :key="record.id"
            class="record-card"
          >
            <div class="record-header">
              <div class="record-icon">{{ getModuleIcon(record.module) }}</div>
              <div class="record-content">
                <div class="record-title">{{ record.title }}</div>
                <div class="record-module">{{ getModuleName(record.module) }}</div>
              </div>
              <div class="record-stars">
                <span class="star-icon">⭐</span>
                <span class="star-count">+{{ record.stars }}</span>
              </div>
            </div>
            <div class="record-details">
              <div class="detail-row">
                <span class="detail-label">获得时间：</span>
                <span class="detail-value">{{ record.date }} {{ record.time }}</span>
              </div>
              <div class="detail-row" v-if="record.duration">
                <span class="detail-label">学习时长：</span>
                <span class="detail-value">{{ formatTime(record.duration) }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-records">
          <div class="empty-icon">⭐</div>
          <div class="empty-text">该模块暂无星星获得记录</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ModuleStarDetail',
  data() {
    return {
      moduleType: '', // listening, reading, game
      selectedChildId: 1,
      children: [
        { id: 1, name: '小明', age: 6 },
        { id: 2, name: '小红', age: 5 }
      ],
      starRecords: [], // 星星获得记录
      allStarRecords: [], // 所有记录（用于筛选）
      filterStartDate: '', // 筛选开始日期
      filterEndDate: '' // 筛选结束日期
    };
  },
  computed: {
    moduleTitle() {
      const titles = {
        listening: '👂 磨耳朵听力 - 星星获得详情',
        reading: '📚 绘本阅读 - 星星获得详情',
        game: '🎮 单词游戏 - 星星获得详情'
      };
      return titles[this.moduleType] || '星星获得详情';
    }
  },
  async mounted() {
    this.moduleType = this.$route.params.module || 'listening';
    this.selectedChildId = parseInt(this.$route.query.childId) || 1;
    
    // 设置默认日期范围为最近30天
    const today = new Date();
    const thirtyDaysAgo = new Date(today);
    thirtyDaysAgo.setDate(today.getDate() - 30);
    this.filterStartDate = this.formatDateForInput(thirtyDaysAgo);
    this.filterEndDate = this.formatDateForInput(today);
    
    await this.loadModuleStarData();
  },
  methods: {
    async loadModuleStarData() {
      // TODO: 对接真实API
      // 获取该模块的所有星星获得记录
      this.allStarRecords = this.getAllStarRecordsForModule();
      
      // 应用日期筛选
      this.filterRecordsByDate();
    },
    
    filterRecordsByDate() {
      if (!this.filterStartDate || !this.filterEndDate) {
        // 如果没有选择日期范围，显示所有记录
        this.starRecords = this.allStarRecords;
        return;
      }
      
      const start = new Date(this.filterStartDate);
      const end = new Date(this.filterEndDate);
      // 设置结束日期为当天的23:59:59
      end.setHours(23, 59, 59, 999);
      
      // 筛选记录
      this.starRecords = this.allStarRecords.filter(record => {
        // 将相对日期（如"今天"、"昨天"）转换为实际日期进行比较
        const recordDate = this.parseRecordDate(record.date);
        if (!recordDate) return true; // 如果无法解析日期，保留记录
        
        return recordDate >= start && recordDate <= end;
      });
    },
    
    parseRecordDate(dateStr) {
      // 解析日期字符串，现在统一使用 YYYY-MM-DD 格式
      if (dateStr && dateStr.includes('-') && dateStr.length === 10) {
        // YYYY-MM-DD 格式
        return new Date(dateStr);
      }
      
      // 兼容旧格式（如果存在）
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      
      if (dateStr === '今天') {
        return new Date(today);
      } else if (dateStr === '昨天') {
        const yesterday = new Date(today);
        yesterday.setDate(today.getDate() - 1);
        return yesterday;
      } else if (dateStr && dateStr.includes('-') && dateStr.length === 5) {
        // 格式：MM-DD，假设是当前年份
        const [month, day] = dateStr.split('-').map(Number);
        const date = new Date(today.getFullYear(), month - 1, day);
        return date;
      }
      
      return null;
    },
    
    clearDateFilter() {
      // 重置为最近30天
      const today = new Date();
      const thirtyDaysAgo = new Date(today);
      thirtyDaysAgo.setDate(today.getDate() - 30);
      this.filterStartDate = this.formatDateForInput(thirtyDaysAgo);
      this.filterEndDate = this.formatDateForInput(today);
      this.filterRecordsByDate();
    },
    
    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    
    getAllStarRecordsForModule() {
      // 使用与 ChildProgress.vue 相同的数据源，确保数据一致性
      // TODO: 对接真实API获取所有星星获得记录
      const allRecords = this.getAllRecords();
      
      // 根据模块类型筛选记录，只返回有星星的记录
      let moduleRecords = [];
      if (this.moduleType === 'listening') {
        moduleRecords = allRecords.filter(r => 
          (!r.module || r.module === 'listening' || 
          r.title.includes('听力') || r.title.includes('儿歌') || r.title.includes('故事')) &&
          r.stars && r.stars > 0
        );
      } else if (this.moduleType === 'reading') {
        moduleRecords = allRecords.filter(r => 
          (r.module === 'reading' || 
          r.title.includes('绘本') || r.title.includes('小王子') || r.title.includes('三只小猪') ||
          r.title.includes('白雪公主') || r.title.includes('灰姑娘') || r.title.includes('小红帽')) &&
          r.stars && r.stars > 0
        );
      } else if (this.moduleType === 'game') {
        moduleRecords = allRecords.filter(r => 
          (r.module === 'game' || 
          r.title.includes('单词游戏') || r.title.includes('第')) &&
          r.stars && r.stars > 0
        );
      }
      
      // 转换为 ModuleStarDetail 需要的格式
      return moduleRecords.map(record => {
        // 格式化标题
        let title = record.title;
        if (this.moduleType === 'listening' && !title.includes('完成')) {
          title = `完成听力练习 - ${title}`;
        } else if (this.moduleType === 'reading' && !title.includes('完成')) {
          title = `完成绘本《${title.replace('绘本 - ', '')}》`;
        } else if (this.moduleType === 'game' && !title.includes('完成')) {
          title = `完成${title}`;
        }
        
        return {
          id: record.id,
          title: title,
          module: this.moduleType,
          date: record.date, // 使用 YYYY-MM-DD 格式
          time: record.time || '10:00',
          stars: record.stars || 0,
          duration: record.duration || 0
        };
      });
    },
    
    getAllRecords() {
      // 与 ChildProgress.vue 保持一致的数据源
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
    
    getModuleName(module) {
      const names = {
        listening: '磨耳朵听力',
        reading: '绘本阅读',
        game: '单词游戏'
      };
      return names[module] || '';
    },
    
    getModuleIcon(module) {
      const icons = {
        listening: '👂',
        reading: '📚',
        game: '🎮'
      };
      return icons[module] || '';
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
      // 返回到获得星星详情页面
      this.$router.push({
        name: 'ProgressDetail',
        params: { type: 'starsEarned' },
        query: { 
          childId: this.selectedChildId
        }
      });
    }
  }
};
</script>

<style scoped>
.module-star-detail {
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

.star-records {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.star-records h2 {
  color: #2c3e50;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #e0e0e0;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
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
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

.record-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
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
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.record-module {
  font-size: 14px;
  color: #7f8c8d;
}

.record-stars {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 24px;
  font-weight: 700;
  color: #fbbf24;
}

.star-icon {
  font-size: 24px;
}

.star-count {
  color: #f59e0b;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 15px;
  border-top: 1px solid #e0e0e0;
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
}
</style>

