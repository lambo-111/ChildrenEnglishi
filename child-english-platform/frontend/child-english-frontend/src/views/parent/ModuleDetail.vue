<template>
  <div class="module-detail-overlay">
    <div class="module-detail modal-dialog">
      <!-- 页面头部 -->
      <div class="page-header">
        <button class="back-btn" @click="goBack">
          × 关闭
        </button>
        <h1>{{ moduleTitle }}</h1>
      </div>

      <!-- 主要内容：仅保留四项统计 -->
      <div class="content-container">
        <div class="module-stats">
          <div class="stat-item">
            <div class="stat-label">学习天数</div>
            <div class="stat-value">{{ moduleData.totalDays }} 天</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">总学习时长</div>
            <div class="stat-value">{{ formatTime(moduleData.totalTime) }}</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">完成内容</div>
            <div class="stat-value">{{ moduleData.completedCount }} 项</div>
          </div>
          <div class="stat-item">
            <div class="stat-label">平均进度</div>
            <div class="stat-value">{{ moduleData.avgProgress }}%</div>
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
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'ModuleDetail',
  props: {
    moduleTypeProp: { type: String, default: '' },
    childIdProp: { type: Number, default: null },
    yearProp: { type: Number, default: null },
    monthProp: { type: Number, default: null },
    inlineMode: { type: Boolean, default: false }
  },
  data() {
    return {
      moduleType: '', // listening, reading, game
      selectedChildId: null,
      children: [],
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
    // 支持外部传入（弹窗模式）或路由参数
    this.moduleType = this.moduleTypeProp || this.$route.params.module || 'listening';
    const year = this.yearProp || parseInt(this.$route.query.year) || new Date().getFullYear();
    const month = this.monthProp || parseInt(this.$route.query.month) || new Date().getMonth() + 1;
    this.currentDate = new Date(year, month - 1, 1);
    
    // 先加载孩子列表
    await this.loadChildren();
    
    // 从路由参数获取孩子ID，如果没有则使用第一个孩子
    const routeChildId = this.childIdProp || parseInt(this.$route.query.childId);
    if (routeChildId && this.children.some(c => c.id === routeChildId)) {
      this.selectedChildId = routeChildId;
    } else if (this.children.length > 0) {
      this.selectedChildId = this.children[0].id;
    }
    
    // 加载模块数据
    if (this.selectedChildId) {
      await this.loadModuleData();
    }
  },
  methods: {
    // 加载孩子列表
    async loadChildren() {
      try {
        console.log('[ModuleDetail] 开始加载孩子列表...');
        const response = await childEnglishApi.getParentChildren();
        console.log('[ModuleDetail] 获取孩子列表响应:', response);
        
        if (response && response.code === 200) {
          if (response.data && Array.isArray(response.data)) {
            // 确保数据格式正确，包含id、name、age字段
            this.children = response.data.map(child => ({
              id: child.id || child.userId,
              name: child.name || child.nickname || '',
              age: child.age || 0,
              username: child.username || '',
              nickname: child.nickname || child.name || ''
            }));
            console.log('[ModuleDetail] 孩子列表加载成功，共', this.children.length, '个孩子:', this.children);
          } else {
            console.warn('[ModuleDetail] 响应数据格式不正确:', response.data);
            this.children = [];
          }
        } else {
          console.error('[ModuleDetail] 获取孩子列表失败:', response?.message || '未知错误');
          this.children = [];
        }
      } catch (error) {
        console.error('[ModuleDetail] 获取孩子列表异常:', error);
        this.children = [];
      }
    },
    
    async loadModuleData() {
      if (!this.selectedChildId) {
        console.warn('[ModuleDetail] 未选择孩子，无法加载数据');
        return;
      }
      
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
      // 从API获取真实的学习记录数据
      await this.loadModuleDataFromAPI('listening');
    },
    
    async loadModuleDataFromAPI(moduleType) {
      if (!this.selectedChildId) {
        console.warn('[ModuleDetail] 未选择孩子，无法加载数据');
        return;
      }
      
      try {
        // 获取当前月份的开始和结束日期
        const year = this.currentDate.getFullYear();
        const month = this.currentDate.getMonth();
        const startDate = new Date(year, month, 1);
        const endDate = new Date(year, month + 1, 0, 23, 59, 59, 999);
        
        // 格式化日期为 YYYY-MM-DD 格式（避免时区问题）
        const formatLocalDate = (date) => {
          const y = date.getFullYear();
          const m = String(date.getMonth() + 1).padStart(2, '0');
          const d = String(date.getDate()).padStart(2, '0');
          return `${y}-${m}-${d}`;
        };
        
        const startDateStr = formatLocalDate(startDate);
        const endDateStr = formatLocalDate(endDate);
        
        console.log('[ModuleDetail] 开始加载学习记录:', {
          studentId: this.selectedChildId,
          moduleType: moduleType,
          year,
          month: month + 1,
          startDate: startDateStr,
          endDate: endDateStr,
          startDateObj: startDate,
          endDateObj: endDate
        });
        
        // 从API获取学习记录
        const response = await childEnglishApi.getStudentLearningRecords(
          this.selectedChildId,
          startDate,
          endDate
        );
        
        if (response && response.code === 200 && response.data && Array.isArray(response.data)) {
          console.log('[ModuleDetail] API返回的原始数据:', {
            totalRecords: response.data.length,
            sampleRecords: response.data.slice(0, 5).map(r => ({
              id: r.id,
              studentId: r.studentId,
              studyDate: r.studyDate,
              moduleType: r.moduleType,
              module_type: r.module_type,
              studyTimeMinutes: r.studyTimeMinutes,
              completedCount: r.completedCount,
              starsEarned: r.starsEarned
            }))
          });
          
          // 筛选出当前模块的记录
          const moduleTypeMap = {
            'listening': ['listening', 'Listening', '磨耳朵听力'],
            'reading': ['reading', 'Reading', '绘本阅读'],
            'game': ['game', 'Game', 'games', 'Games', '单词游戏']
          };
          
          const moduleTypes = moduleTypeMap[moduleType] || [];
          
          // 更宽松的匹配逻辑：检查所有可能的字段名和值
          const moduleRecords = response.data.filter(record => {
            // 尝试多种字段名（API返回的是moduleType）
            const recordModuleTypeRaw = record.moduleType || record.module_type || '';
            const recordModuleType = recordModuleTypeRaw.toString().toLowerCase().trim();
            
            // 如果模块类型为空，根据当前模块类型决定是否包含（用于调试）
            if (!recordModuleType && moduleType === 'listening') {
              console.warn('[ModuleDetail] 发现模块类型为空的记录:', record);
            }
            
            // 检查是否匹配（使用更宽松的匹配逻辑）
            let matched = false;
            for (const type of moduleTypes) {
              const typeLower = type.toLowerCase().trim();
              if (recordModuleType === typeLower || 
                  recordModuleType.includes(typeLower) ||
                  typeLower.includes(recordModuleType)) {
                matched = true;
                break;
              }
            }
            
            // 调试日志：输出所有记录的匹配情况（只输出前5个）
            const recordIndex = response.data.indexOf(record);
            if (recordIndex < 5) {
              console.log(`[ModuleDetail] 记录 ${recordIndex} 的匹配检查:`, {
                recordModuleTypeRaw,
                recordModuleType,
                moduleTypes,
                matched,
                record: {
                  id: record.id,
                  studentId: record.studentId,
                  moduleType: record.moduleType,
                  module_type: record.module_type,
                  studyDate: record.studyDate,
                  studyTimeMinutes: record.studyTimeMinutes,
                  completedCount: record.completedCount,
                  starsEarned: record.starsEarned
                }
              });
            }
            
            return matched;
          });
          
          // 如果筛选后没有记录，但原始数据有记录，输出警告
          if (moduleRecords.length === 0 && response.data.length > 0) {
            console.warn('[ModuleDetail] 筛选后没有记录，但原始数据有记录:', {
              moduleType,
              moduleTypes,
              allModuleTypes: [...new Set(response.data.map(r => r.moduleType || r.module_type))],
              totalRecords: response.data.length,
              sampleRecords: response.data.slice(0, 3).map(r => ({
                moduleType: r.moduleType,
                module_type: r.module_type,
                studyDate: r.studyDate
              }))
            });
          }
          
          console.log('[ModuleDetail] 筛选后的学习记录:', {
            totalRecords: response.data.length,
            moduleRecords: moduleRecords.length,
            moduleType: moduleType,
            moduleRecordsSample: moduleRecords.slice(0, 3).map(r => ({
              id: r.id,
              studyDate: r.studyDate,
              moduleType: r.moduleType || r.module_type,
              studyTimeMinutes: r.studyTimeMinutes,
              completedCount: r.completedCount
            }))
          });
          
          // 转换为页面需要的格式
          const formattedRecords = moduleRecords.map((record, index) => {
            const studyDate = record.studyDate || record.study_date;
            const studyTimeMinutes = record.studyTimeMinutes || record.study_time_minutes || 0;
            const completedCount = record.completedCount || record.completed_count || 0;
            const starsEarned = record.starsEarned || record.stars_earned || 0;
            const recordProgress = record.progressPercent ?? record.progress_percent ?? Math.min(Math.round((studyTimeMinutes / 30) * 100), 100);
            
            // 生成时间范围（根据记录索引生成不同的时间，避免所有记录时间相同）
            // 使用记录ID或索引来生成一个合理的时间
            const hourOffset = (record.id || index) % 8; // 8点到16点之间
            const minuteOffset = ((record.id || index) * 7) % 60; // 0-59分钟
            const startHour = 8 + hourOffset;
            const startMinute = minuteOffset;
            const startTime = `${String(startHour).padStart(2, '0')}:${String(startMinute).padStart(2, '0')}`;
            const endTime = this.calculateEndTime(startTime, studyTimeMinutes);
            const timeRange = `${startTime} - ${endTime}`;
            
            // 计算分数（基于星星数，每颗星20分）
            const score = starsEarned > 0 ? starsEarned * 20 : null;
            
            // 计算学习效果
            let effect = '良好';
            if (score !== null) {
              effect = score >= 90 ? '优秀' : score >= 80 ? '良好' : '一般';
            } else if (starsEarned >= 3) {
              effect = '优秀';
            } else if (starsEarned >= 2) {
              effect = '良好';
            }
            
            // 生成标题（根据模块类型和完成内容数生成）
            let title = '';
            if (moduleType === 'listening') {
              const titles = ['儿童英语儿歌合集', '基础单词发音练习', '日常对话听力训练', '英文故事 - 小红帽', '英文儿歌 - ABC Song'];
              title = titles[completedCount % titles.length] || '磨耳朵听力练习';
            } else if (moduleType === 'reading') {
              const titles = ['绘本 - 小王子', '绘本 - 三只小猪', '绘本 - 白雪公主', '绘本 - 灰姑娘', '绘本 - 小红帽'];
              title = titles[completedCount % titles.length] || '绘本阅读';
            } else if (moduleType === 'game') {
              title = `单词游戏 - 第${completedCount || 1}关`;
            }
            
            return {
              id: record.id || `${studyDate}-${index}`,
              title: title,
              date: studyDate,
              time: timeRange,
              duration: studyTimeMinutes,
              progress: recordProgress,
              score: score,
              stars: starsEarned,
              effect: effect
            };
          });
          
          // 计算统计数据
          const uniqueDays = new Set(formattedRecords.map(r => r.date));
          let totalTime = 0;
          let totalProgress = 0;
          
          formattedRecords.forEach(record => {
            totalTime += record.duration;
            totalProgress += record.progress;
          });
          
          const avgProgress = formattedRecords.length > 0 ? Math.round(totalProgress / formattedRecords.length) : 0;
          
          this.moduleData = {
            totalDays: uniqueDays.size,
            totalTime: totalTime,
            completedCount: formattedRecords.length,
            avgProgress: avgProgress,
            records: formattedRecords
          };
          
          console.log('[ModuleDetail] 数据加载完成:', {
            totalDays: this.moduleData.totalDays,
            totalTime: this.moduleData.totalTime,
            completedCount: this.moduleData.completedCount,
            avgProgress: this.moduleData.avgProgress,
            recordsCount: this.moduleData.records.length
          });
        } else {
          console.warn('[ModuleDetail] API返回数据格式异常:', response);
          // 初始化空数据
          this.moduleData = {
            totalDays: 0,
            totalTime: 0,
            completedCount: 0,
            avgProgress: 0,
            records: []
          };
        }
      } catch (error) {
        console.error('[ModuleDetail] 加载学习记录失败:', error);
        // 初始化空数据
        this.moduleData = {
          totalDays: 0,
          totalTime: 0,
          completedCount: 0,
          avgProgress: 0,
          records: []
        };
      }
    },
    
    getAllRecordsForModule() {
      // 读取与学生端一致的本地记录，确保与外层日历一致
      const baseRecords = this.getAllRecordsFromLocal();
      
      // 根据模块类型筛选记录
      let moduleRecords = [];
      if (this.moduleType === 'listening') {
        moduleRecords = baseRecords.filter(r => r.module === 'listening');
      } else if (this.moduleType === 'reading') {
        moduleRecords = baseRecords.filter(r => r.module === 'reading');
      } else if (this.moduleType === 'game') {
        moduleRecords = baseRecords.filter(r => r.module === 'game');
      }
      
      // 转换为 ModuleDetail 需要的格式（添加 progress, score, effect 等字段）
      return moduleRecords.map(record => {
        const startTime = record.time || this.formatClockTimeFromDate(record.timestamp);
        const endTime = this.calculateEndTime(startTime || '10:00', record.duration || 10);
        const timeRange = `${startTime || '10:00'} - ${endTime}`;
        
        // 进度
        const progress = record.progress !== undefined
          ? record.progress
          : (record.module === 'game'
              ? (record.passed ? 100 : (typeof record.accuracy === 'number' ? Math.round(record.accuracy) : 0))
              : 100);
        
        // 分数与效果
        let score = null;
        let effect = '良好';
        if (record.module === 'listening' || record.module === 'game') {
          score = record.score || (record.stars ? record.stars * 20 : 85);
          effect = score >= 90 ? '优秀' : score >= 80 ? '良好' : '一般';
        } else if (record.module === 'reading') {
          effect = record.stars >= 3 ? '优秀' : record.stars >= 2 ? '良好' : '一般';
        }
        
        return {
          id: record.id,
          title: record.title,
          date: record.date,
          time: timeRange,
          duration: record.duration || 0,
          progress,
          score,
          stars: record.stars || 0,
          effect
        };
      });
    },

    getAllRecordsFromLocal() {
      const records = [];

      // 阅读记录
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      if (Array.isArray(readingRecords)) {
        readingRecords.forEach(record => {
          if (record && record.details && record.details.length > 0 && record.readDate) {
            const date = new Date(record.readDate);
            if (!isNaN(date.getTime())) {
              records.push({
                id: `reading_${date.getTime()}`,
                title: '绘本阅读',
                date: this.formatDateForInput(date),
                time: '',
                duration: 10,
                stars: 1,
                module: 'reading',
                timestamp: date.getTime()
              });
            }
          }
        });
      }

      // 阅读进度 history
      const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
      if (readingProgress.history && Array.isArray(readingProgress.history)) {
        readingProgress.history.forEach(historyRecord => {
          if (historyRecord && historyRecord.date) {
            const date = new Date(historyRecord.date);
            if (!isNaN(date.getTime())) {
              records.push({
                id: `reading_history_${date.getTime()}`,
                title: '绘本阅读',
                date: this.formatDateForInput(date),
                time: '',
                duration: historyRecord.readingTime || 0,
                stars: historyRecord.stars || 0,
                module: 'reading',
                timestamp: date.getTime()
              });
            }
          }
        });
      }

      // 听力 history
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
        listeningProgress.history.forEach(historyRecord => {
          if (historyRecord && historyRecord.date) {
            const date = new Date(historyRecord.date);
            if (!isNaN(date.getTime())) {
              records.push({
                id: `listening_${date.getTime()}`,
                title: '磨耳朵听力',
                date: this.formatDateForInput(date),
                time: '',
                duration: historyRecord.listeningTime || 0,
                stars: historyRecord.stars || 0,
                module: 'listening',
                timestamp: date.getTime()
              });
            }
          }
        });
      }

      // 单词游戏记录
      const gameRecords = this.buildGameRecordsFromStorage();
      gameRecords.forEach(gr => {
        records.push({
          id: gr.id,
          title: gr.title,
          date: this.formatDateForInput(new Date(gr.date)),
          time: gr.time || '',
          duration: gr.duration || 10,
          stars: gr.stars || 0,
          module: 'game',
          progress: gr.accuracy !== undefined ? Math.round(gr.accuracy) : (gr.passed ? 100 : 0),
          timestamp: gr.timestamp
        });
      });

      // 按时间倒序
      records.sort((a, b) => (b.timestamp || new Date(b.date).getTime()) - (a.timestamp || new Date(a.date).getTime()));
      return records;
    },

    buildGameRecordsFromStorage() {
      const records = [];
      const difficulties = ['easy', 'medium', 'hard'];
      const difficultyNames = { easy: '简单', medium: '中等', hard: '困难' };

      difficulties.forEach(difficulty => {
        const key = `game_progress_${difficulty}`;
        const progress = JSON.parse(localStorage.getItem(key) || '{}');

        Object.keys(progress).forEach(levelKey => {
          if (!levelKey.startsWith('level_')) return;
          const levelData = progress[levelKey];
          if (!levelData) return;
          const levelNum = parseInt(levelKey.replace('level_', ''));
          const levelTitle = this.getGameLevelName(difficulty, levelNum);

          const pushRecord = (attempt) => {
            const timeStr = attempt?.completeTime || attempt?.time || levelData.completeTime;
            if (!timeStr) return;
            const recordDate = new Date(timeStr);
            if (isNaN(recordDate.getTime())) return;

            const stars = typeof attempt?.stars === 'number'
              ? attempt.stars
              : (typeof attempt?.displayStars === 'number' ? attempt.displayStars : (levelData.stars || 0));

            records.push({
              id: `${difficulty}_${levelNum}_${recordDate.getTime()}`,
              title: levelTitle,
              date: recordDate.toDateString(),
              time: this.formatClockTime(recordDate),
              duration: levelData.duration || attempt?.duration || 10,
              stars,
              module: 'game',
              timestamp: recordDate.getTime(),
              level: levelNum,
              difficulty: difficultyNames[difficulty] || difficulty,
              accuracy: typeof attempt?.accuracy === 'number' ? attempt.accuracy : (levelData.accuracy || 0),
              passed: attempt?.passed === true || levelData.passed === true || levelData.completed === true
            });
          };

          if (Array.isArray(levelData.attempts) && levelData.attempts.length > 0) {
            levelData.attempts.forEach(attempt => pushRecord(attempt));
          } else {
            pushRecord(levelData);
          }
        });
      });

      return records.sort((a, b) => b.timestamp - a.timestamp);
    },

    // 与学生端一致的关卡名称
    getGameLevelName(difficulty, level) {
      const levelConfigs = this.getLevelConfigsByDifficultyStatic(difficulty);
      if (levelConfigs && levelConfigs[level - 1]) {
        return `单词游戏 - ${levelConfigs[level - 1].name}`;
      }
      return `单词游戏 - 第${level}关`;
    },

    // 关卡配置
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

    formatClockTime(dateObj) {
      const hours = String(dateObj.getHours()).padStart(2, '0');
      const mins = String(dateObj.getMinutes()).padStart(2, '0');
      return `${hours}:${mins}`;
    },

    formatClockTimeFromDate(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      if (isNaN(date.getTime())) return '';
      return this.formatClockTime(date);
    },

    formatDateForInput(date) {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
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
      // 从API获取真实的学习记录数据
      await this.loadModuleDataFromAPI('reading');
    },

    async loadGameModuleData() {
      // 从API获取真实的学习记录数据
      await this.loadModuleDataFromAPI('game');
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
      if (this.inlineMode) {
        this.$emit('close');
        return;
      }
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
.module-detail-overlay {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.35);
  z-index: 9999;
}

.module-detail {
  background: #ffffff;
  padding: 20px;
  border-radius: 14px;
  width: 90%;
  max-width: 1200px;
  max-height: 90vh;
  overflow: auto;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.back-btn {
  padding: 10px 20px;
  background: #eef2ff;
  border: 1px solid #d7ddff;
  border-radius: 10px;
  color: #4c51bf;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.back-btn:hover {
  background: #e0e7ff;
}

.page-header h1 {
  margin: 0;
  color: #2d2f55;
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

