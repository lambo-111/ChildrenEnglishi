<template>
  <div class="learning-report">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📊 学习报告</h1>
    </div>

    <!-- 标签页 -->
    <div class="tabs">
      <button
        :class="['tab-btn', { active: activeTab === 'dashboard' }]"
        @click="activeTab = 'dashboard'"
      >
        📈 数据仪表盘
      </button>
    </div>

    <!-- 数据仪表盘 -->
    <div v-if="activeTab === 'dashboard'" class="tab-content">
      <div class="section-header">
        <h2>学生学习报告 - 数据仪表盘</h2>
        <div class="header-actions">
          <select v-model="selectedClass" class="class-select" @change="loadDashboardData">
          <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
            {{ classItem.name }}
          </option>
        </select>
          <select v-model="selectedTimeRange" class="class-select" @change="loadDashboardData">
            <option value="today">今天</option>
            <option value="week">周</option>
            <option value="month">月</option>
            <option value="year">年</option>
        </select>
        </div>
      </div>

      <!-- 班级整体学习数据概览 -->
      <div class="dashboard-overview">
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <div class="stat-value">{{ classStats.totalStudents }}</div>
            <div class="stat-label">总学生数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📚</div>
          <div class="stat-info">
            <div class="stat-value">{{ classStats.avgProgress }}%</div>
            <div class="stat-label">平均学习进度</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">⏱️</div>
          <div class="stat-info">
            <div class="stat-value">{{ classStats.avgStudyTime }}</div>
            <div class="stat-label">平均学习时长</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">🎯</div>
          <div class="stat-info">
            <div class="stat-value">{{ classStats.completionRate }}%</div>
            <div class="stat-label">完成率</div>
          </div>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-section">
        <div class="chart-card">
          <h3>学习进度趋势</h3>
          <div class="chart-container">
            <div v-if="trendChartData && (trendChartData.listening?.length > 0 || trendChartData.reading?.length > 0 || trendChartData.game?.length > 0)" class="trend-chart-wrapper">
              <svg class="trend-chart" :viewBox="`0 0 ${trendChartWidth} ${trendChartHeight}`" preserveAspectRatio="xMidYMid meet">
                <defs>
                  <linearGradient id="listeningGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#f59e0b;stop-opacity:0.3" />
                    <stop offset="100%" style="stop-color:#f59e0b;stop-opacity:0.05" />
                  </linearGradient>
                  <linearGradient id="readingGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#10b981;stop-opacity:0.3" />
                    <stop offset="100%" style="stop-color:#10b981;stop-opacity:0.05" />
                  </linearGradient>
                  <linearGradient id="gameGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                    <stop offset="0%" style="stop-color:#8b5cf6;stop-opacity:0.3" />
                    <stop offset="100%" style="stop-color:#8b5cf6;stop-opacity:0.05" />
                  </linearGradient>
                  <filter id="glow">
                    <feGaussianBlur stdDeviation="2" result="coloredBlur"/>
                    <feMerge>
                      <feMergeNode in="coloredBlur"/>
                      <feMergeNode in="SourceGraphic"/>
                    </feMerge>
                  </filter>
                </defs>

                <!-- Y轴标题 -->
                <text
                  x="20"
                  y="15"
                  fill="#2c3e50"
                  font-size="12"
                  font-weight="bold"
                  text-anchor="middle"
                  transform="rotate(-90 20 15)"
                >学习进度 (%)</text>
                
                <!-- X轴标题 -->
                <text
                  :x="trendChartWidth / 2"
                  :y="trendChartHeight - 8"
                  fill="#2c3e50"
                  font-size="12"
                  font-weight="bold"
                  text-anchor="middle"
                >学生/班级</text>
          
                <!-- Y轴和网格线 -->
                <g v-for="(line, index) in trendGridLines" :key="'grid-' + index">
                  <line
                    x1="50"
                    :y1="line.y"
                    :x2="trendChartWidth - 50"
                    :y2="line.y"
                    stroke="#e8e8e8"
                    stroke-width="1"
                    stroke-dasharray="3,3"
                  />
                  <text
                    x="42"
                    :y="line.y + 4"
                    fill="#7f8c8d"
                    font-size="11"
                    text-anchor="end"
                    font-weight="500"
                  >{{ line.label }}</text>
                </g>
                
                <!-- X轴基线 -->
                <line
                  x1="50"
                  :y1="trendChartHeight - 50"
                  :x2="trendChartWidth - 50"
                  :y2="trendChartHeight - 50"
                  stroke="#2c3e50"
                  stroke-width="2"
                />

                <!-- Y轴基线 -->
                <line
                  x1="50"
                  y1="50"
                  x2="50"
                  :y2="trendChartHeight - 50"
                  stroke="#2c3e50"
                  stroke-width="2"
                />
                
                <!-- 磨耳朵听力 - 数据区域填充 -->
                <path
                  v-if="trendChartAreaPath && trendChartAreaPath.listening"
                  :d="trendChartAreaPath.listening"
                  fill="url(#listeningGradient)"
                  class="trend-area"
                />
                
                <!-- 绘本阅读 - 数据区域填充 -->
                <path
                  v-if="trendChartAreaPath && trendChartAreaPath.reading"
                  :d="trendChartAreaPath.reading"
                  fill="url(#readingGradient)"
                  class="trend-area"
                />
                
                <!-- 单词游戏 - 数据区域填充 -->
                <path
                  v-if="trendChartAreaPath && trendChartAreaPath.game"
                  :d="trendChartAreaPath.game"
                  fill="url(#gameGradient)"
                  class="trend-area"
                />
                
                <!-- 磨耳朵听力 - 数据线 -->
                <polyline
                  v-if="trendChartPoints && trendChartPoints.listening"
                  :points="trendChartPoints.listening"
                  fill="none"
                  stroke="#f59e0b"
                  stroke-width="3"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  class="trend-line"
                  filter="url(#glow)"
                />

                <!-- 绘本阅读 - 数据线 -->
                <polyline
                  v-if="trendChartPoints && trendChartPoints.reading"
                  :points="trendChartPoints.reading"
                  fill="none"
                  stroke="#10b981"
                  stroke-width="3"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  class="trend-line"
                  filter="url(#glow)"
                />
                
                <!-- 单词游戏 - 数据线 -->
                <polyline
                  v-if="trendChartPoints && trendChartPoints.game"
                  :points="trendChartPoints.game"
                  fill="none"
                  stroke="#8b5cf6"
                  stroke-width="3"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  class="trend-line"
                  filter="url(#glow)"
                />
          
                <!-- 磨耳朵听力 - 数据点和数值标签 -->
                <g v-for="(point, index) in (trendChartData.listening || [])" :key="'listening-point-' + index" class="point-group">
                  <circle
                    :cx="point.x"
                    :cy="point.y"
                    r="5"
                    fill="#f59e0b"
                    stroke="#fff"
                    stroke-width="2"
                    class="trend-point"
          />
                  <g class="point-tooltip" opacity="0">
                    <rect
                      :x="point.x - 30"
                      :y="point.y - 38"
                      width="60"
                      height="24"
                      rx="6"
                      fill="#2c3e50"
                      opacity="0.95"
                    />
                    <text
                      :x="point.x"
                      :y="point.y - 22"
                      fill="#fff"
                      font-size="10"
                      font-weight="bold"
                      text-anchor="middle"
                    >{{ point.percent }}%</text>
                  </g>
                </g>
          
                <!-- 绘本阅读 - 数据点和数值标签 -->
                <g v-for="(point, index) in (trendChartData.reading || [])" :key="'reading-point-' + index" class="point-group">
                  <circle
                    :cx="point.x"
                    :cy="point.y"
                    r="5"
                    fill="#10b981"
                    stroke="#fff"
                    stroke-width="2"
                    class="trend-point"
                  />
                  <g class="point-tooltip" opacity="0">
                    <rect
                      :x="point.x - 30"
                      :y="point.y - 38"
                      width="60"
                      height="24"
                      rx="6"
                      fill="#2c3e50"
                      opacity="0.95"
                  />
                    <text
                      :x="point.x"
                      :y="point.y - 22"
                      fill="#fff"
                      font-size="10"
                      font-weight="bold"
                      text-anchor="middle"
                    >{{ point.percent }}%</text>
                  </g>
                </g>
                
                <!-- 单词游戏 - 数据点和数值标签 -->
                <g v-for="(point, index) in (trendChartData.game || [])" :key="'game-point-' + index" class="point-group">
                  <circle
                    :cx="point.x"
                    :cy="point.y"
                    r="5"
                    fill="#8b5cf6"
                    stroke="#fff"
                    stroke-width="2"
                    class="trend-point"
                  />
                  <g class="point-tooltip" opacity="0">
                    <rect
                      :x="point.x - 30"
                      :y="point.y - 38"
                      width="60"
                      height="24"
                      rx="6"
                      fill="#2c3e50"
                      opacity="0.95"
                    />
                    <text
                      :x="point.x"
                      :y="point.y - 22"
                      fill="#fff"
                      font-size="10"
                      font-weight="bold"
                      text-anchor="middle"
                    >{{ point.percent }}%</text>
                  </g>
                </g>
                
                <!-- X轴标签（使用第一个模块的数据点，显示完整名称） -->
                <text
                  v-for="(point, index) in (trendChartData.listening || trendChartData.reading || trendChartData.game || [])"
                  :key="'label-' + index"
                  :x="point.x"
                  :y="trendChartHeight - 32"
                  fill="#5d6d7e"
                  font-size="10"
                  font-weight="500"
                  text-anchor="middle"
                  class="trend-label"
                >{{ point.label }}</text>

                <!-- 图例 -->
                <g class="chart-legend">
                  <g class="legend-item">
                    <line :x1="trendChartWidth - 150" y1="60" :x2="trendChartWidth - 130" y2="60" stroke="#f59e0b" stroke-width="3" stroke-linecap="round"/>
                    <text :x="trendChartWidth - 125" y="64" fill="#2c3e50" font-size="11" font-weight="500">磨耳朵听力</text>
                  </g>
                  <g class="legend-item">
                    <line :x1="trendChartWidth - 150" y1="80" :x2="trendChartWidth - 130" y2="80" stroke="#10b981" stroke-width="3" stroke-linecap="round"/>
                    <text :x="trendChartWidth - 125" y="84" fill="#2c3e50" font-size="11" font-weight="500">绘本阅读</text>
                  </g>
                  <g class="legend-item">
                    <line :x1="trendChartWidth - 150" y1="100" :x2="trendChartWidth - 130" y2="100" stroke="#8b5cf6" stroke-width="3" stroke-linecap="round"/>
                    <text :x="trendChartWidth - 125" y="104" fill="#2c3e50" font-size="11" font-weight="500">单词游戏</text>
                  </g>
                </g>
              </svg>
          </div>
            <div v-else class="chart-empty">
              <p>📊 暂无数据</p>
          </div>
        </div>
      </div>
        <div class="chart-card">
          <h3>学习时长分布</h3>
          <div class="chart-container">
            <div v-if="distributionChartData.length > 0" class="distribution-chart-wrapper">
              <div class="distribution-chart">
                <div
                  v-for="(item, index) in distributionChartData"
                  :key="'bar-' + index"
                  class="distribution-bar-item"
          >
                  <div class="bar-container">
                    <div
                      class="distribution-bar"
                      :style="{
                        height: `${item.percentage}%`,
                        animationDelay: `${index * 0.05}s`
                      }"
                      :title="`${item.name}: ${item.value}`"
          >
                      <span class="bar-value">{{ item.value }}</span>
        </div>
              </div>
                  <div class="bar-label">{{ item.name }}</div>
              </div>
            </div>
          </div>
            <div v-else class="chart-empty">
              <p>📊 暂无数据</p>
              </div>
          </div>
              </div>
            </div>
          </div>

    <!-- 个性化指导和推送推荐已删除 -->
  </div>
</template>

<script>
import AudioRecorder from '@/components/AudioRecorder.vue';
import CoursewareUploadDialog from '@/components/CoursewareUploadDialog.vue';
import { childEnglishApi } from '@/api/childEnglishApi';
import { showAlert, showConfirm } from '@/services/dialogService';
import { userService } from '@/services/userService';
import { fileService } from '@/services/fileService';

export default {
  name: 'LearningReport',
  components: {
    AudioRecorder,
    CoursewareUploadDialog
  },
  data() {
    return {
      activeTab: 'dashboard',
      selectedClass: '',
      selectedTimeRange: 'today', // 时间范围：today/week/month/year（用于数据仪表盘）
      showBatchPanel: false,
      batchSelectedClass: '',
      selectAll: false,
      pushType: 'courseware',
      selectedStudent: null, // 保留用于兼容，但主要使用selectedStudents
      selectedStudents: [], // 多选学生列表
      editorContent: '',
      isComposing: false, // 输入法组合状态
      activeFormats: {
        bold: false,
        italic: false,
        underline: false
      },
      showAudioRecorder: false,
      showCoursewareUpload: false,
      showPreviewModal: false,
      previewContent: '',
      previewItems: [], // 预览中的可删除项（音频和文件）
      selectedPreviewItems: [], // 选中的预览项
      classes: [],
      selectedClasses: [],
      loadingClasses: false,
      loadingStudents: false,
      // 个性化指导资源相关
      guidanceResourceType: 'courseware', // 资源类型：courseware/picturebook/audio
      guidanceCoursewares: [], // 指导用的课件列表
      guidancePicturebooks: [], // 指导用的绘本列表
      guidanceAudios: [], // 指导用的音频列表
      loadingGuidanceCoursewares: false,
      loadingGuidancePicturebooks: false,
      loadingGuidanceAudios: false,
      classStats: {
        totalStudents: 0,
        avgProgress: 0,
        avgStudyTime: '0小时',
        completionRate: 0
      },
      dashboardStudents: [], // 仪表盘显示的学生列表
      dashboardLearningRecords: [], // 仪表盘显示的学习记录
      // 图表相关
      trendChartWidth: 1200,
      trendChartHeight: 400,
      padding: 50, // 图表内边距
      distributionChartData: [], // 学习时长分布数据
      moduleStatsData: {}, // 存储各模块的统计数据 { date: { listening: 0, reading: 0, game: 0 } }
      studentModuleRecords: {}, // 存储每个学生的模块学习记录 { studentId: { listening: [], reading: [], game: [] } }
      students: [],
      coursewares: [
        { id: 1, title: '基础单词课件', size: '15.2MB', selected: false },
        { id: 2, title: '语法练习课件', size: '22.8MB', selected: false }
      ],
      picturebooks: [
        { id: 1, title: 'The Very Hungry Caterpillar', author: 'Eric Carle', selected: false },
        { id: 2, title: 'Where the Wild Things Are', author: 'Maurice Sendak', selected: false }
      ],
      guidanceList: [
        { id: 1, studentName: '小明', title: '学习指导', createTime: '2024-01-15', preview: '小明同学在学习单词方面表现良好...', selected: false },
        { id: 2, studentName: '小红', title: '学习指导', createTime: '2024-01-16', preview: '小红同学在阅读方面进步明显...', selected: false }
      ]
    };
  },
  mounted() {
    // 确保编辑器中的删除按钮可以正常工作
    this.$nextTick(() => {
      this.setupEditorEventListeners();
      // 初始化编辑器内容
      if (this.$refs.richEditor && this.editorContent) {
        this.$refs.richEditor.innerHTML = this.editorContent;
      }
    });
    // 加载班级列表和仪表盘数据（延迟加载，避免同时发起太多请求）
    this.loadClasses();
    // 延迟加载仪表盘数据，避免与班级列表请求冲突
    setTimeout(() => {
      this.loadDashboardData();
    }, 300);
  },
  computed: {
    // 根据选择的班级过滤学生
    filteredStudents() {
      if (this.selectedClasses.length === 0) {
        return [];
      }
      return this.students.filter(student => 
        student.classId && this.selectedClasses.includes(student.classId)
      );
    },
    // 班级全选状态
    allClassesSelected() {
      return this.classes.length > 0 && this.selectedClasses.length === this.classes.length;
    },
    someClassesSelected() {
      return this.selectedClasses.length > 0 && this.selectedClasses.length < this.classes.length;
    },
    // 学生全选状态
    allStudentsSelected() {
      return this.filteredStudents.length > 0 && this.selectedStudents.length === this.filteredStudents.length;
    },
    someStudentsSelected() {
      return this.selectedStudents.length > 0 && this.selectedStudents.length < this.filteredStudents.length;
    },
    // 当前资源列表（根据资源类型）
    currentGuidanceResourceList() {
      if (this.guidanceResourceType === 'courseware') {
        return this.guidanceCoursewares || [];
      } else if (this.guidanceResourceType === 'picturebook') {
        return this.guidancePicturebooks || [];
      } else if (this.guidanceResourceType === 'audio') {
        return this.guidanceAudios || [];
      }
      return [];
    },
    // 资源全选状态
    allGuidanceResourcesSelected() {
      const list = this.currentGuidanceResourceList;
      return list.length > 0 && list.every(item => item.selected);
    },
    someGuidanceResourcesSelected() {
      const list = this.currentGuidanceResourceList;
      const selectedCount = list.filter(item => item.selected).length;
      return selectedCount > 0 && selectedCount < list.length;
    },
    // 学习进度趋势图表数据（三个模块）- 横坐标显示班级，纵坐标显示进度百分比
    trendChartData() {
      if (!this.dashboardStudents || this.dashboardStudents.length === 0) {
        return { listening: [], reading: [], game: [] };
      }
      
      const { startDate, endDate } = this.getTimeRangeDates();
      const padding = 50;
      const chartWidth = this.trendChartWidth - padding * 2;
      const chartHeight = this.trendChartHeight - padding * 2;
      
      const modules = {
        listening: { data: [], color: '#f59e0b', name: '磨耳朵听力' },
        reading: { data: [], color: '#10b981', name: '绘本阅读' },
        game: { data: [], color: '#8b5cf6', name: '单词游戏' }
      };
      
      // 判断是按班级统计还是按学生统计
      // 由于已删除"全部班级"选项，现在始终按选择的班级统计
      const isAllClasses = false;
      
      if (isAllClasses) {
        // 按班级统计：将学生按班级分组，计算每个班级的平均进度
        const classGroups = {};
        
        // 按班级分组学生
        this.dashboardStudents.forEach(student => {
          const classId = student.classId || 'unknown';
          const className = student.className || '未知班级';
          
          if (!classGroups[classId]) {
            classGroups[classId] = {
              classId,
              className,
              students: []
            };
          }
          classGroups[classId].students.push(student);
        });
        
        // 计算每个班级的平均进度
        const classList = Object.values(classGroups);
        const stepX = classList.length > 1 ? chartWidth / (classList.length - 1) : 0;
        
        // 如果没有学生记录数据，等待数据加载完成
        // 但是不要立即返回空数据，而是尝试使用批量统计数据
        if (!this.studentModuleRecords || Object.keys(this.studentModuleRecords).length === 0) {
          // 如果studentModuleRecords为空，尝试从批量统计数据中获取
          console.log('[趋势图-全部班级] studentModuleRecords为空，尝试使用批量统计数据', {
            studentModuleRecords: this.studentModuleRecords,
            dashboardStudentsCount: this.dashboardStudents.length,
            classListLength: classList.length
          });
          
          // 如果批量统计数据也不可用，返回空数据
          // 但不要阻止图表渲染，让Vue的响应式系统在数据加载完成后自动更新
          // return { listening: [], reading: [], game: [] };
        }
        
        // 调试日志：输出数据匹配情况
        console.log('[趋势图-全部班级] 开始计算班级进度', {
          studentModuleRecordsKeys: this.studentModuleRecords ? Object.keys(this.studentModuleRecords).slice(0, 10) : [],
          studentModuleRecordsExists: !!this.studentModuleRecords,
          classListLength: classList.length,
          firstClassStudents: classList[0]?.students?.slice(0, 3).map(s => ({
            id: s.id,
            userId: s.userId,
            studentId: s.studentId,
            name: s.name || s.username
          }))
        });
        
        classList.forEach((classGroup, index) => {
          const x = padding + (index * stepX);
          
          // 计算该班级所有学生的平均进度
          let totalListeningTime = 0;
          let totalReadingTime = 0;
          let totalGameTime = 0;
          let totalListeningCompleted = 0;
          let totalReadingCompleted = 0;
          let totalGameCompleted = 0;
          let studentCount = 0;
          let matchedCount = 0; // 统计匹配到的学生数
          
          classGroup.students.forEach(student => {
            const studentId = student.id || student.userId || student.studentId;
            const studentIdNum = Number(studentId);
            const studentIdStr = String(studentId);
            
            let studentRecords = null;
            if (this.studentModuleRecords && Object.keys(this.studentModuleRecords).length > 0) {
              // 尝试多种key格式（按优先级顺序）
              const possibleKeys = [
                studentIdNum,
                studentIdStr,
                studentId,
                String(studentId),
                student.userId,
                String(student.userId),
                student.id,
                String(student.id),
                student.studentId,
                String(student.studentId)
              ];
              
              // 尝试每个可能的key
              for (const key of possibleKeys) {
                if (key != null && key !== undefined && this.studentModuleRecords[key]) {
                  studentRecords = this.studentModuleRecords[key];
                  break;
                }
              }
              
              // 调试日志：输出第一个学生的匹配情况
              if (studentCount === 0 && index === 0) {
                console.log(`[趋势图-全部班级] 学生 ${student.name || student.username || student.nickname} 的数据匹配:`, {
                  studentObject: {
                    id: student.id,
                    userId: student.userId,
                    studentId: student.studentId,
                    nickname: student.nickname,
                    username: student.username
                  },
                  computedStudentId: studentId,
                  studentIdNum,
                  studentIdStr,
                  possibleKeys: possibleKeys.slice(0, 5),
                  studentModuleRecordsKeys: Object.keys(this.studentModuleRecords).slice(0, 10),
                  found: !!studentRecords,
                  foundByKey: studentRecords ? (() => {
                    for (const key of possibleKeys) {
                      if (key != null && this.studentModuleRecords[key] === studentRecords) {
                        return key;
                      }
                    }
                    return 'unknown';
                  })() : null,
                  studentRecords: studentRecords ? {
                    listening: studentRecords.listening?.length || 0,
                    reading: studentRecords.reading?.length || 0,
                    game: studentRecords.game?.length || 0,
                    listeningData: studentRecords.listening,
                    readingData: studentRecords.reading,
                    gameData: studentRecords.game
                  } : null
                });
              }
            } else {
              // 调试日志：studentModuleRecords为空
              if (studentCount === 0 && index === 0) {
                console.warn(`[趋势图-全部班级] studentModuleRecords为空或未初始化`, {
                  studentModuleRecords: this.studentModuleRecords,
                  studentId,
                  student
                });
              }
            }
            
            if (studentRecords) {
              matchedCount++;
            }
            
            if (!studentRecords) {
              studentRecords = { listening: [], reading: [], game: [] };
            }
            
            const listeningTime = (studentRecords.listening || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
            const readingTime = (studentRecords.reading || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
            const gameTime = (studentRecords.game || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
            
            const listeningCompleted = (studentRecords.listening || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
            const readingCompleted = (studentRecords.reading || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
            const gameCompleted = (studentRecords.game || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
            
            totalListeningTime += listeningTime;
            totalReadingTime += readingTime;
            totalGameTime += gameTime;
            totalListeningCompleted += listeningCompleted;
            totalReadingCompleted += readingCompleted;
            totalGameCompleted += gameCompleted;
            studentCount++;
          });
          
          // 计算平均进度
          const avgListeningTime = studentCount > 0 ? totalListeningTime / studentCount : 0;
          const avgReadingTime = studentCount > 0 ? totalReadingTime / studentCount : 0;
          const avgGameTime = studentCount > 0 ? totalGameTime / studentCount : 0;
          
          const avgListeningCompleted = studentCount > 0 ? totalListeningCompleted / studentCount : 0;
          const avgReadingCompleted = studentCount > 0 ? totalReadingCompleted / studentCount : 0;
          const avgGameCompleted = studentCount > 0 ? totalGameCompleted / studentCount : 0;
          
          // 计算进度百分比（根据时间范围选择不同的目标值）
          // 如果是"今天"，使用今日目标（30分钟），否则使用总目标（210分钟）
          const isToday = this.selectedTimeRange === 'today';
          const listeningTargetMinutes = isToday ? 30 : 210; // 今天30分钟，总计210分钟
          const listeningProgress = avgListeningTime > 0 
            ? Math.min(100, Math.round((avgListeningTime / listeningTargetMinutes) * 100)) 
            : 0;
          
          const readingTargetBooks = 10;
          const readingProgress = avgReadingCompleted > 0 
            ? Math.min(100, Math.round((avgReadingCompleted / readingTargetBooks) * 100)) 
            : 0;
          
          const gameTargetLevels = 75;
          const gameProgress = avgGameCompleted > 0 
            ? Math.min(100, Math.round((avgGameCompleted / gameTargetLevels) * 100)) 
            : 0;
          
          // 调试日志：输出班级进度计算结果
          if (index === 0) {
            console.log(`[趋势图-全部班级] 班级 ${classGroup.className} 的进度:`, {
              studentCount,
              matchedCount,
              avgListeningTime,
              avgReadingTime,
              avgGameTime,
              avgListeningCompleted,
              avgReadingCompleted,
              avgGameCompleted,
              listeningProgress,
              readingProgress,
              gameProgress
            });
          }
          
          // 添加数据点（显示完整班级名称）
          modules.listening.data.push({
            x: x,
            y: padding + chartHeight - (listeningProgress / 100) * chartHeight,
            value: listeningProgress,
            percent: listeningProgress,
            label: classGroup.className
          });
          
          modules.reading.data.push({
            x: x,
            y: padding + chartHeight - (readingProgress / 100) * chartHeight,
            value: readingProgress,
            percent: readingProgress,
            label: classGroup.className
          });
          
          modules.game.data.push({
            x: x,
            y: padding + chartHeight - (gameProgress / 100) * chartHeight,
            value: gameProgress,
            percent: gameProgress,
            label: classGroup.className
          });
        });
        
        // 调试日志：输出最终结果
        console.log('[趋势图-全部班级] 最终图表数据:', {
          listeningPoints: modules.listening.data.length,
          readingPoints: modules.reading.data.length,
          gamePoints: modules.game.data.length,
          listeningData: modules.listening.data,
          readingData: modules.reading.data,
          gameData: modules.game.data
        });
      } else {
        // 按学生统计（选择单个班级时）
        const stepX = this.dashboardStudents.length > 1 ? chartWidth / (this.dashboardStudents.length - 1) : 0;
        
        // 遍历每个学生，计算其在三个模块上的进度
        this.dashboardStudents.forEach((student, index) => {
          const x = padding + (index * stepX);
          
          // 尝试多种可能的ID字段，优先使用id
          const studentId = student.id || student.userId || student.studentId;
          // 统一转换为数字类型（如果可能）
          const studentIdNum = Number(studentId);
          const studentIdStr = String(studentId);
          
          // 安全检查：确保 studentModuleRecords 存在，尝试多种key格式
          let studentRecords = null;
          if (this.studentModuleRecords) {
            // 按优先级尝试：数字key -> 字符串key -> 其他可能的key
            studentRecords = this.studentModuleRecords[studentIdNum]
              || this.studentModuleRecords[studentIdStr]
              || this.studentModuleRecords[studentId]
              || this.studentModuleRecords[String(studentId)]
              || this.studentModuleRecords[student.userId]
              || this.studentModuleRecords[String(student.userId)]
              || this.studentModuleRecords[student.id]
              || this.studentModuleRecords[String(student.id)];
            
            // 调试日志：输出第一个学生的匹配情况
            if (index === 0) {
              console.log(`[趋势图-按学生统计] 学生 ${student.nickname || student.username || student.name} 的数据匹配:`, {
                studentObject: {
                  id: student.id,
                  userId: student.userId,
                  studentId: student.studentId,
                  nickname: student.nickname,
                  username: student.username
                },
                computedStudentId: studentId,
                studentIdNum,
                studentIdStr,
                studentModuleRecordsKeys: Object.keys(this.studentModuleRecords).slice(0, 10),
                found: !!studentRecords,
                foundByKey: studentRecords ? (() => {
                  const possibleKeys = [studentIdNum, studentIdStr, studentId, String(studentId), student.userId, String(student.userId), student.id, String(student.id)];
                  for (const key of possibleKeys) {
                    if (key != null && this.studentModuleRecords[key] === studentRecords) {
                      return key;
                    }
                  }
                  return 'unknown';
                })() : null,
                studentRecords: studentRecords ? {
                  listening: studentRecords.listening?.length || 0,
                  reading: studentRecords.reading?.length || 0,
                  game: studentRecords.game?.length || 0
                } : null
              });
            }
          } else {
            // 调试日志：studentModuleRecords为空
            if (index === 0) {
              console.warn(`[趋势图-按学生统计] studentModuleRecords为空或未初始化`, {
                studentModuleRecords: this.studentModuleRecords,
                studentId,
                student
              });
            }
          }
          if (!studentRecords) {
            studentRecords = { listening: [], reading: [], game: [] };
          }
          
          // 计算各模块的学习时长（分钟）
          const listeningTime = (studentRecords.listening || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
          const readingTime = (studentRecords.reading || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
          const gameTime = (studentRecords.game || []).reduce((sum, r) => sum + (r.timeMinutes || 0), 0);
          
          // 计算完成内容数
          const listeningCompleted = (studentRecords.listening || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
          const readingCompleted = (studentRecords.reading || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
          const gameCompleted = (studentRecords.game || []).reduce((sum, r) => sum + (r.completedCount || 0), 0);
          
          // 计算各模块的进度百分比（根据时间范围选择不同的目标值）
          // 如果是"今天"，使用今日目标（30分钟），否则使用总目标（210分钟）
          const isToday = this.selectedTimeRange === 'today';
          const listeningTargetMinutes = isToday ? 30 : 210; // 今天30分钟，总计210分钟
          const listeningProgress = listeningTime > 0 
            ? Math.min(100, Math.round((listeningTime / listeningTargetMinutes) * 100)) 
            : 0;
          
          const readingTargetBooks = 10;
          const readingProgress = readingCompleted > 0 
            ? Math.min(100, Math.round((readingCompleted / readingTargetBooks) * 100)) 
            : 0;
          
          const gameTargetLevels = 75;
          const gameProgress = gameCompleted > 0 
            ? Math.min(100, Math.round((gameCompleted / gameTargetLevels) * 100)) 
            : 0;
          
          const studentName = student.nickname || student.username || student.name || `学生${studentId}`;
          
          // 调试日志：输出第一个学生的计算结果
          if (index === 0) {
            console.log(`[趋势图-按学生统计] 学生 ${studentName} 的进度计算:`, {
              listeningTime,
              readingTime,
              gameTime,
              listeningCompleted,
              readingCompleted,
              gameCompleted,
              listeningProgress,
              readingProgress,
              gameProgress,
              isToday,
              listeningTargetMinutes: isToday ? 30 : 210
            });
          }
          
          // 添加数据点
          modules.listening.data.push({
            x: x,
            y: padding + chartHeight - (listeningProgress / 100) * chartHeight,
            value: listeningProgress,
            percent: listeningProgress,
            label: studentName.length > 4 ? studentName.substring(0, 4) : studentName
          });
          
          modules.reading.data.push({
            x: x,
            y: padding + chartHeight - (readingProgress / 100) * chartHeight,
            value: readingProgress,
            percent: readingProgress,
            label: studentName.length > 4 ? studentName.substring(0, 4) : studentName
          });
          
          modules.game.data.push({
            x: x,
            y: padding + chartHeight - (gameProgress / 100) * chartHeight,
            value: gameProgress,
            percent: gameProgress,
            label: studentName.length > 4 ? studentName.substring(0, 4) : studentName
          });
        });
        
        // 调试日志：输出最终结果
        console.log('[趋势图-按学生统计] 最终图表数据:', {
          studentCount: this.dashboardStudents.length,
          listeningPoints: modules.listening.data.length,
          readingPoints: modules.reading.data.length,
          gamePoints: modules.game.data.length,
          listeningData: modules.listening.data.slice(0, 3),
          readingData: modules.reading.data.slice(0, 3),
          gameData: modules.game.data.slice(0, 3)
        });
      }
      
      return {
        listening: modules.listening.data,
        reading: modules.reading.data,
        game: modules.game.data
      };
    },
    // 折线图点坐标字符串（三个模块）
    trendChartPoints() {
      const modules = this.trendChartData;
      return {
        listening: modules.listening && modules.listening.length > 0 
          ? modules.listening.map(point => `${point.x},${point.y}`).join(' ') 
          : '',
        reading: modules.reading && modules.reading.length > 0 
          ? modules.reading.map(point => `${point.x},${point.y}`).join(' ') 
          : '',
        game: modules.game && modules.game.length > 0 
          ? modules.game.map(point => `${point.x},${point.y}`).join(' ') 
          : ''
      };
    },
    // 填充区域路径（三个模块）
    trendChartAreaPath() {
      const modules = this.trendChartData;
      const padding = 50;
      const chartHeight = this.trendChartHeight - padding * 2;
      
      const buildPath = (data) => {
        if (!data || data.length === 0) return '';
        const firstPoint = data[0];
        const lastPoint = data[data.length - 1];
        let path = `M ${firstPoint.x},${padding + chartHeight} `;
        path += `L ${firstPoint.x},${firstPoint.y} `;
        data.forEach(point => {
          path += `L ${point.x},${point.y} `;
        });
        path += `L ${lastPoint.x},${padding + chartHeight} Z`;
        return path;
      };
      
      return {
        listening: buildPath(modules.listening),
        reading: buildPath(modules.reading),
        game: buildPath(modules.game)
      };
    },
    // 网格线（显示进度百分比）
    trendGridLines() {
      const lines = [];
      const padding = 50;
      const chartHeight = this.trendChartHeight - padding * 2;
      
      // 生成5个刻度点（0%, 25%, 50%, 75%, 100%）
      for (let i = 0; i <= 4; i++) {
        const percentage = 100 - (i * 25);
        const y = padding + (i * chartHeight / 4);
        lines.push({
          y: y,
          label: percentage
        });
      }
      
      return lines;
    }
  },
  watch: {
    editorContent() {
      // 当编辑器内容更新时，重新设置事件监听器
      // 注意：不要在这里更新innerHTML，避免与输入法冲突
      this.$nextTick(() => {
        this.setupEditorEventListeners();
      });
    },
    selectedClass() {
      // 当仪表盘班级选择变化时，重新加载数据
      if (this.activeTab === 'dashboard') {
        this.loadDashboardData();
      }
    },
    selectedTimeRange() {
      // 当时间范围选择变化时，重新加载数据
      if (this.activeTab === 'dashboard') {
        this.loadDashboardData();
      }
    }
  },
  methods: {
    // 加载班级列表
    async loadClasses() {
      if (this.loadingClasses) return;
      this.loadingClasses = true;
      try {
        const response = await childEnglishApi.getClasses();
        if (response && response.code === 200 && response.data && response.data.classes) {
          this.classes = response.data.classes;
          // 如果没有选择班级且班级列表不为空，自动选择第一个班级
          if (!this.selectedClass && this.classes.length > 0) {
            this.selectedClass = this.classes[0].id;
            // 自动加载该班级的数据
            this.$nextTick(() => {
              this.loadDashboardData();
            });
          }
        }
      } catch (error) {
        console.error('加载班级列表失败:', error);
        this.$message?.error('加载班级列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loadingClasses = false;
      }
    },

    // 加载学生列表
    async loadStudents() {
      if (this.loadingStudents) return;
      this.loadingStudents = true;
      try {
        const response = await childEnglishApi.getStudents();
        if (response && response.code === 200 && response.data && response.data.students) {
          this.students = response.data.students;
        }
      } catch (error) {
        console.error('加载学生列表失败:', error);
        this.$message?.error('加载学生列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loadingStudents = false;
      }
    },

    // 获取时间范围的开始和结束日期
    getTimeRangeDates() {
      const now = new Date();
      let startDate, endDate;
      
      switch (this.selectedTimeRange) {
        case 'today':
          startDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
          endDate = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59, 999);
          break;
        case 'week':
          const dayOfWeek = now.getDay();
          const diff = dayOfWeek === 0 ? 6 : dayOfWeek - 1; // 周一为0
          startDate = new Date(now.getFullYear(), now.getMonth(), now.getDate() - diff);
          startDate.setHours(0, 0, 0, 0);
          endDate = new Date(startDate);
          endDate.setDate(startDate.getDate() + 6);
          endDate.setHours(23, 59, 59, 999);
          break;
        case 'month':
          startDate = new Date(now.getFullYear(), now.getMonth(), 1);
          endDate = new Date(now.getFullYear(), now.getMonth() + 1, 0, 23, 59, 59, 999);
          break;
        case 'year':
          startDate = new Date(now.getFullYear(), 0, 1);
          endDate = new Date(now.getFullYear(), 11, 31, 23, 59, 59, 999);
          break;
        default:
          startDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
          endDate = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59, 999);
      }
      
      return { startDate, endDate };
    },

    // 检查日期是否在时间范围内
    isDateInRange(date, startDate, endDate) {
      const checkDate = new Date(date);
      return checkDate >= startDate && checkDate <= endDate;
    },

    // 格式化学习时长（分钟转小时）
    formatStudyTime(minutes) {
      if (!minutes || minutes === 0) return '0小时';
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      if (hours === 0) {
        return `${mins}分钟`;
      } else if (mins === 0) {
        return `${hours}小时`;
      } else {
        return `${hours}小时${mins}分钟`;
      }
    },

    // 加载仪表盘数据
    async loadDashboardData() {
      try {
        // 加载学生列表
        const classId = this.selectedClass || null;
        const response = await childEnglishApi.getStudents(classId);
        
        if (response && response.code === 200 && response.data && response.data.students) {
          this.dashboardStudents = response.data.students;
          
          // 获取时间范围
          const { startDate, endDate } = this.getTimeRangeDates();
          
          // 计算统计数据
          this.calculateDashboardStats(this.dashboardStudents, startDate, endDate);
        } else {
          this.dashboardStudents = [];
          this.resetDashboardStats();
        }
      } catch (error) {
        console.error('加载仪表盘数据失败:', error);
        this.$message?.error('加载仪表盘数据失败: ' + (error.message || '未知错误'));
        this.resetDashboardStats();
      }
    },

    // 重置仪表盘统计数据
    resetDashboardStats() {
      this.classStats = {
        totalStudents: 0,
        avgProgress: 0,
        avgStudyTime: '0小时',
        completionRate: 0
      };
    },

    // 计算仪表盘统计数据
    async calculateDashboardStats(students, startDate, endDate) {
      if (!students || students.length === 0) {
        this.resetDashboardStats();
        return;
      }

      // 1. 总学生数
      const totalStudents = students.length;
      
      // 2. 批量获取学生的学习统计（只使用批量API，避免触发限流）
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      const todayEnd = new Date(today);
      todayEnd.setHours(23, 59, 59, 999);
      
      const studentIds = students.map(s => s.id);
      let statsMap = {};
      let todayStatsMap = {};
      
      try {
        // 批量获取指定时间范围内的学习统计
        const batchResponse = await childEnglishApi.getStudentsLearningStats(studentIds, startDate, endDate);
        
        if (batchResponse && batchResponse.code === 200 && batchResponse.data) {
          if (Array.isArray(batchResponse.data)) {
            batchResponse.data.forEach(stat => {
              if (stat && stat.studentId) {
                statsMap[stat.studentId] = stat;
              }
            });
          } else if (typeof batchResponse.data === 'object') {
            // 如果返回的是对象，直接使用
            Object.keys(batchResponse.data).forEach(studentId => {
              statsMap[studentId] = batchResponse.data[studentId];
            });
          }
        }
        
        // 批量获取今天的学习统计
        const todayBatchResponse = await childEnglishApi.getStudentsLearningStats(studentIds, today, todayEnd);
        if (todayBatchResponse && todayBatchResponse.code === 200 && todayBatchResponse.data) {
          if (Array.isArray(todayBatchResponse.data)) {
            todayBatchResponse.data.forEach(stat => {
              if (stat && stat.studentId) {
                todayStatsMap[stat.studentId] = stat;
              }
            });
          } else if (typeof todayBatchResponse.data === 'object') {
            // 如果返回的是对象，直接使用
            Object.keys(todayBatchResponse.data).forEach(studentId => {
              todayStatsMap[studentId] = todayBatchResponse.data[studentId];
            });
          }
        }
        
        // 计算统计数据
        let totalStudyTime = 0;
        let studentsWithStudyInRange = 0;
        
        students.forEach(student => {
          // 尝试多种可能的ID格式来匹配统计数据
          const studentId = student.id || student.userId || student.studentId;
          const studentIdNum = Number(studentId);
          const studentIdStr = String(studentId);
          
          // 尝试从statsMap中查找匹配的统计数据
          const stat = statsMap[studentId] || statsMap[studentIdNum] || statsMap[studentIdStr] || 
                      statsMap[student.id] || statsMap[student.userId] || statsMap[student.studentId] ||
                      { studyTimeMinutes: 0 };
          
          const studyTime = stat.studyTimeMinutes || 0;
          totalStudyTime += studyTime;
          
          // 检查在选定时间范围内是否有学习（使用statsMap，基于选定时间范围）
          if (stat && (stat.studyTimeMinutes || 0) > 0) {
            studentsWithStudyInRange++;
          }
        });
        
        // 3. 平均学习时长 = 总学习时长 / 学生人数
        const avgStudyTimeMinutes = totalStudents > 0 ? Math.round(totalStudyTime / totalStudents) : 0;
        const avgStudyTime = this.formatStudyTime(avgStudyTimeMinutes);
        
        // 4. 完成率 = 在选定时间范围内学习的学生数 / 总学生数 * 100
        const completionRate = totalStudents > 0 ? Math.round((studentsWithStudyInRange / totalStudents) * 100) : 0;
        
        // 调试日志：输出完成率计算详情
        console.log('[完成率计算]', {
          totalStudents,
          studentsWithStudyInRange,
          completionRate,
          selectedTimeRange: this.selectedTimeRange,
          startDate: startDate.toISOString().split('T')[0],
          endDate: endDate.toISOString().split('T')[0],
          sampleStats: Object.keys(statsMap).slice(0, 3).map(id => ({
            studentId: id,
            studyTimeMinutes: statsMap[id]?.studyTimeMinutes || 0,
            hasStudy: (statsMap[id]?.studyTimeMinutes || 0) > 0
          }))
        });
        
        // 5. 平均学习进度
        const avgProgress = this.calculateAvgProgress(students);
        
        // 更新统计数据
        this.classStats = {
          totalStudents,
          avgProgress,
          avgStudyTime,
          completionRate
        };
        
        // 更新学习时长分布图表数据（传入统计数据）
        this.updateDistributionChart(students, startDate, endDate, statsMap);
        
        // 更新模块统计数据（用于趋势图）
        console.log('[calculateDashboardStats] 开始调用updateModuleStatsData');
        await this.updateModuleStatsData(students, startDate, endDate);
        console.log('[calculateDashboardStats] updateModuleStatsData完成，studentModuleRecords:', {
          exists: !!this.studentModuleRecords,
          keys: this.studentModuleRecords ? Object.keys(this.studentModuleRecords).slice(0, 10) : [],
          student10: this.studentModuleRecords ? (this.studentModuleRecords[10] || this.studentModuleRecords['10']) : null
        });
        return;
      } catch (error) {
        console.error('批量获取学生学习统计失败:', error);
        // 批量API失败时，使用默认值（避免触发限流）
        this.resetDashboardStats();
        this.classStats.totalStudents = totalStudents;
        // 调用updateDistributionChart处理默认数据（会按班级或学生分组）
        this.updateDistributionChart(students, startDate, endDate, {});
        // 即使出错也要尝试更新模块统计数据（用于趋势图）
        try {
          await this.updateModuleStatsData(students, startDate, endDate);
        } catch (e) {
          console.error('更新模块统计数据失败:', e);
        }
        return;
      }
      
      // 如果批量API没有返回数据，使用默认值
      this.resetDashboardStats();
      this.classStats.totalStudents = totalStudents;
      // 调用updateDistributionChart处理默认数据（会按班级或学生分组）
      this.updateDistributionChart(students, startDate, endDate, {});
      // 即使没有批量数据也要尝试更新模块统计数据（用于趋势图）
      try {
        await this.updateModuleStatsData(students, startDate, endDate);
      } catch (e) {
        console.error('更新模块统计数据失败:', e);
      }
    },
    
    // 更新学习时长分布图表（按班级统计）
    async updateDistributionChart(students, startDate, endDate, statsMap = null) {
      if (!students || students.length === 0) {
        this.distributionChartData = [];
        return;
      }
      
      // 判断是按班级统计还是按学生统计
      // 由于已删除"全部班级"选项，现在始终按选择的班级统计
      const isAllClasses = false;
      
      if (isAllClasses) {
        // 按班级统计：将学生按班级分组，计算每个班级的总学习时长
        const classGroups = {};
        
        // 按班级分组学生
        students.forEach(student => {
          const classId = student.classId || 'unknown';
          const className = student.className || '未知班级';
          
          if (!classGroups[classId]) {
            classGroups[classId] = {
              classId,
              className,
              students: []
            };
          }
          classGroups[classId].students.push(student);
        });
        
        // 如果没有提供统计数据映射，尝试批量获取
        if (!statsMap) {
          try {
            const studentIds = students.map(s => s.id);
            const batchResponse = await childEnglishApi.getStudentsLearningStats(studentIds, startDate, endDate);
            
            if (batchResponse && batchResponse.code === 200 && batchResponse.data) {
              statsMap = {};
              if (Array.isArray(batchResponse.data)) {
                batchResponse.data.forEach(stat => {
                  if (stat && stat.studentId) {
                    statsMap[stat.studentId] = stat;
                  }
                });
              } else if (typeof batchResponse.data === 'object') {
                Object.keys(batchResponse.data).forEach(studentId => {
                  statsMap[studentId] = batchResponse.data[studentId];
                });
              }
            }
          } catch (error) {
            console.warn('批量获取学生学习统计失败（用于图表）:', error);
            statsMap = {};
          }
        }
        
        // 计算每个班级的总学习时长
        const classData = [];
        Object.values(classGroups).forEach(classGroup => {
          let totalMinutes = 0;
          
          classGroup.students.forEach(student => {
            let studyTime = 0;
            if (statsMap) {
              const stat = statsMap[student.id] || statsMap[String(student.id)] || 
                          statsMap[student.userId] || statsMap[String(student.userId)];
              if (stat) {
                studyTime = stat.studyTimeMinutes || 0;
              }
            }
            totalMinutes += studyTime;
          });
          
          classData.push({
            name: classGroup.className,
            value: totalMinutes === 0 ? '0分钟' : this.formatStudyTime(totalMinutes),
            minutes: totalMinutes
          });
        });
        
        // 按学习时长排序（降序），0分钟的在最后
        classData.sort((a, b) => {
          if (a.minutes === 0 && b.minutes === 0) return 0;
          if (a.minutes === 0) return 1;
          if (b.minutes === 0) return -1;
          return b.minutes - a.minutes;
        });
        
        // 计算最大学习时长用于计算百分比（排除0）
        const nonZeroData = classData.filter(d => d.minutes > 0);
        const maxMinutes = nonZeroData.length > 0 ? Math.max(...nonZeroData.map(d => d.minutes)) : 1;
        
        // 计算百分比，0分钟的显示为最小高度（5%），其他柱子使用更大的百分比范围
        this.distributionChartData = classData.map(item => ({
          ...item,
          percentage: item.minutes > 0 
            ? Math.max((item.minutes / maxMinutes) * 85, 15) + 10 // 调整范围：15-95%
            : 5 // 0分钟显示为5%
        }));
      } else {
        // 按学生统计（选择单个班级时）
        const studentData = [];
        
        // 如果没有提供统计数据映射，尝试批量获取
        if (!statsMap) {
          try {
            const studentIds = students.map(s => s.id);
            const batchResponse = await childEnglishApi.getStudentsLearningStats(studentIds, startDate, endDate);
            
            if (batchResponse && batchResponse.code === 200 && batchResponse.data) {
              statsMap = {};
              if (Array.isArray(batchResponse.data)) {
                batchResponse.data.forEach(stat => {
                  if (stat && stat.studentId) {
                    statsMap[stat.studentId] = stat;
                  }
                });
              } else if (typeof batchResponse.data === 'object') {
                Object.keys(batchResponse.data).forEach(studentId => {
                  statsMap[studentId] = batchResponse.data[studentId];
                });
              }
            }
          } catch (error) {
            console.warn('批量获取学生学习统计失败（用于图表）:', error);
            statsMap = {};
          }
        }
        
        for (const student of students) {
          let studyTime = 0;
          
          if (statsMap) {
            const stat = statsMap[student.id] || statsMap[String(student.id)] || 
                        statsMap[student.userId] || statsMap[String(student.userId)];
            if (stat) {
              studyTime = stat.studyTimeMinutes || 0;
            }
          }
          
          studentData.push({
            name: student.nickname || student.username || student.name || `学生${student.id}`,
            value: studyTime === 0 ? '0分钟' : this.formatStudyTime(studyTime),
            minutes: studyTime
          });
        }
        
        // 按学习时长排序（降序），0分钟的在最后
        studentData.sort((a, b) => {
          if (a.minutes === 0 && b.minutes === 0) return 0;
          if (a.minutes === 0) return 1;
          if (b.minutes === 0) return -1;
          return b.minutes - a.minutes;
        });
        
        // 计算最大学习时长用于计算百分比（排除0）
        const nonZeroData = studentData.filter(d => d.minutes > 0);
        const maxMinutes = nonZeroData.length > 0 ? Math.max(...nonZeroData.map(d => d.minutes)) : 1;
        
        // 计算百分比，0分钟的显示为最小高度（5%），其他柱子使用更大的百分比范围
        this.distributionChartData = studentData.map(item => ({
          ...item,
          percentage: item.minutes > 0 
            ? Math.max((item.minutes / maxMinutes) * 85, 15) + 10 // 调整范围：15-95%
            : 5 // 0分钟显示为5%
        }));
      }
    },

    // 获取学生在时间范围内的学习时长（分钟）
    async getStudentStudyTimeInRange(studentId, startDate, endDate) {
      try {
        // 尝试从API获取真实数据
        const response = await childEnglishApi.getStudentLearningStats(studentId, startDate, endDate);
        if (response && response.code === 200 && response.data) {
          // 返回实际的学习时长（分钟）
          return response.data.studyTimeMinutes || 0;
        }
      } catch (error) {
        console.warn(`获取学生 ${studentId} 的学习统计失败:`, error);
        // API不存在或失败时，尝试从localStorage读取（仅用于测试）
        // 注意：这只适用于当前登录用户是学生的情况
        const studyTime = this.getStudyTimeFromLocalStorage(studentId, startDate, endDate);
        if (studyTime > 0) {
          return studyTime;
        }
      }
      // 如果没有API或API失败，返回0
      return 0;
    },
    
    // 从localStorage读取学习时长（临时方案，仅用于测试）
    getStudyTimeFromLocalStorage(studentId, startDate, endDate) {
      try {
        // 检查当前用户是否是该学生（仅用于测试场景）
        const user = userService.getCurrentUser();
        if (!user || (user.id !== studentId && user.userId !== studentId)) {
          return 0; // 不是当前用户，无法读取localStorage
        }
        
        // 从localStorage读取学习数据
        const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
        const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
        
        let totalMinutes = 0;
        const today = new Date().toDateString();
        const startDateStr = startDate.toDateString();
        const endDateStr = endDate.toDateString();
        
        // 检查时间范围是否包含今天
        const todayDate = new Date();
        todayDate.setHours(0, 0, 0, 0);
        const isTodayInRange = todayDate >= startDate && todayDate <= endDate;
        
        // 如果时间范围包含今天，加上今天的学习时长
        if (isTodayInRange) {
          if (listeningProgress.date === today) {
            totalMinutes += Math.floor((listeningProgress.todayListeningTime || 0) / 60);
          }
          if (readingProgress.date === today) {
            totalMinutes += Math.floor((readingProgress.todayReadingTime || 0) / 60);
          }
        }
        
        // 从历史记录中读取指定时间范围的数据
        if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
          listeningProgress.history.forEach(record => {
            if (record && record.date) {
              const recordDate = new Date(record.date);
              if (recordDate >= startDate && recordDate <= endDate) {
                totalMinutes += (record.listeningTime || 0);
              }
            }
          });
        }
        
        if (readingProgress.history && Array.isArray(readingProgress.history)) {
          readingProgress.history.forEach(record => {
            if (record && record.date) {
              const recordDate = new Date(record.date);
              if (recordDate >= startDate && recordDate <= endDate) {
                totalMinutes += (record.readingTime || 0);
              }
            }
          });
        }
        
        return totalMinutes;
      } catch (error) {
        console.warn('从localStorage读取学习时长失败:', error);
        return 0;
      }
    },

    // 检查学生今天是否有学习
    async checkStudentStudyToday(studentId, todayStart, todayEnd) {
      try {
        // 尝试从API获取真实数据
        const response = await childEnglishApi.getStudentLearningStats(studentId, todayStart, todayEnd);
        if (response && response.code === 200 && response.data) {
          // 如果有学习时长，说明今天有学习
          return (response.data.studyTimeMinutes || 0) > 0;
        }
      } catch (error) {
        console.warn(`检查学生 ${studentId} 今天是否有学习失败:`, error);
        // API不存在或失败时，尝试从localStorage读取（仅用于测试）
        const studyTime = this.getStudyTimeFromLocalStorage(studentId, todayStart, todayEnd);
        return studyTime > 0;
      }
      // 如果没有API或API失败，返回false
      return false;
    },

    // 计算平均学习进度
    calculateAvgProgress(students) {
      if (!students || students.length === 0) return 0;
      
      const totalProgress = students.reduce((sum, student) => {
        return sum + (student.progress || 0);
      }, 0);
      
      return Math.round(totalProgress / students.length);
    },
    
    // 更新模块统计数据（用于趋势图）
    async updateModuleStatsData(students, startDate, endDate) {
      console.log('[updateModuleStatsData] 开始执行，参数:', {
        studentsCount: students?.length,
        students: students?.slice(0, 3).map(s => ({ id: s.id, userId: s.userId, nickname: s.nickname, username: s.username })),
        startDate,
        endDate
      });
      
      if (!students || students.length === 0) {
        console.warn('[updateModuleStatsData] 学生列表为空，初始化空数据');
        this.moduleStatsData = {};
        this.studentModuleRecords = {};
        return;
      }
      
      // 获取学生ID列表（确保使用正确的ID字段）
      const studentIds = students.map(s => {
        const id = s.id || s.userId || s.studentId;
        // 调试日志：输出学生ID映射
        if (s.nickname === '小明' || s.username === 'child_xiaoming') {
          console.log(`[数据同步] 学生ID映射:`, {
            student: s,
            id: id,
            sId: s.id,
            userId: s.userId,
            studentId: s.studentId
          });
        }
        return id;
      });
      
      console.log('[updateModuleStatsData] 学生ID列表:', studentIds);
      
      const moduleStatsByDate = {}; // { date: { listening: 0, reading: 0, game: 0 } }
      const studentRecords = {}; // { studentId: { listening: [], reading: [], game: [] } }
      
      // 如果学生数量太多（>15），使用批量统计API而不是详细记录API
      const MAX_STUDENTS_FOR_DETAILED_RECORDS = 15;
      
      if (studentIds.length > MAX_STUDENTS_FOR_DETAILED_RECORDS) {
        // 学生数量太多，使用批量统计API获取模块级别的汇总数据
        console.log(`学生数量较多（${studentIds.length}），使用批量统计API获取模块数据`);
        
        try {
          // 使用批量统计API获取数据（现在返回模块级别的数据）
          const batchResponse = await childEnglishApi.getStudentsLearningStats(studentIds, startDate, endDate);
          
          if (batchResponse && batchResponse.code === 200 && batchResponse.data) {
            // 将批量统计数据转换为studentModuleRecords格式
            const batchStatsMap = {};
            if (Array.isArray(batchResponse.data)) {
              batchResponse.data.forEach(stat => {
                if (stat && stat.studentId) {
                  // 统一使用数字类型作为key
                  const studentIdNum = Number(stat.studentId);
                  batchStatsMap[studentIdNum] = stat;
                  batchStatsMap[String(studentIdNum)] = stat; // 同时保存字符串key
                }
              });
            } else if (typeof batchResponse.data === 'object') {
              Object.keys(batchResponse.data).forEach(studentIdKey => {
                const studentIdNum = Number(studentIdKey);
                batchStatsMap[studentIdNum] = batchResponse.data[studentIdKey];
                batchStatsMap[String(studentIdNum)] = batchResponse.data[studentIdKey]; // 同时保存字符串key
              });
            }
            
            // 调试日志：输出批量统计数据
            console.log('[批量统计] 批量统计数据:', {
              responseData: batchResponse.data,
              batchStatsMap: batchStatsMap,
              student10Data: batchStatsMap[10] || batchStatsMap['10']
            });
            
            // 将批量统计数据转换为studentModuleRecords格式
            // 需要确保使用前端学生对象的ID作为key，而不是API返回的studentId
            students.forEach(student => {
              const frontendStudentId = student.id || student.userId || student.studentId;
              const frontendStudentIdNum = Number(frontendStudentId);
              const frontendStudentIdStr = String(frontendStudentId);
              
              // 尝试从batchStatsMap中查找匹配的数据（可能使用不同的key格式）
              let stat = null;
              const possibleApiKeys = [
                frontendStudentIdNum,
                frontendStudentIdStr,
                frontendStudentId,
                String(frontendStudentId),
                student.id,
                String(student.id),
                student.userId,
                String(student.userId),
                student.studentId,
                String(student.studentId)
              ];
              
              for (const apiKey of possibleApiKeys) {
                if (apiKey != null && batchStatsMap[apiKey]) {
                  stat = batchStatsMap[apiKey];
                  break;
                }
              }
              
              if (!stat) {
                // 如果没有找到匹配的数据，跳过这个学生
                console.warn(`[批量统计] 未找到学生 ${frontendStudentId} (${student.nickname || student.username}) 的统计数据`, {
                  frontendStudentId,
                  frontendStudentIdNum,
                  frontendStudentIdStr,
                  batchStatsMapKeys: Object.keys(batchStatsMap).slice(0, 10),
                  studentObject: student
                });
                return; // 跳过这个学生
              }
              
              const moduleTime = stat.moduleTime || {};
              
              // 调试日志：输出学生10的批量统计数据
              if (frontendStudentIdNum === 10) {
                console.log(`[批量统计] 学生 ${frontendStudentIdNum} 的数据:`, {
                  frontendStudentId,
                  frontendStudentIdNum,
                  frontendStudentIdStr,
                  stat,
                  moduleTime,
                  matchedByKey: (() => {
                    for (const apiKey of possibleApiKeys) {
                      if (apiKey != null && batchStatsMap[apiKey] === stat) {
                        return apiKey;
                      }
                    }
                    return 'unknown';
                  })()
                });
              }
              
              // 使用前端学生对象的ID作为key（确保匹配）
              if (!studentRecords[frontendStudentIdNum]) {
                studentRecords[frontendStudentIdNum] = { listening: [], reading: [], game: [] };
              }
              if (!studentRecords[frontendStudentIdStr]) {
                studentRecords[frontendStudentIdStr] = { listening: [], reading: [], game: [] };
              }
              
              // 为每个模块添加汇总记录
              const moduleCompleted = stat.moduleCompleted || {}; // 获取模块级别的completedCount
              
              ['listening', 'reading', 'game'].forEach(moduleType => {
                const timeMinutes = moduleTime[moduleType] || 0;
                const completedCount = moduleCompleted[moduleType] || 0; // 使用模块级别的completedCount
                const starsEarned = stat.starsEarned || 0; // 批量API不提供模块级别的starsEarned，使用总数
                
                // 调试日志：输出学生10的模块数据
                if (frontendStudentIdNum === 10) {
                  console.log(`[批量统计] 学生 ${frontendStudentIdNum} 模块 ${moduleType}:`, {
                    timeMinutes,
                    completedCount,
                    moduleTime,
                    moduleCompleted,
                    moduleTimeKeys: Object.keys(moduleTime),
                    moduleCompletedKeys: Object.keys(moduleCompleted)
                  });
                }
                
                // 只要有时长或完成数就添加记录
                if (timeMinutes > 0 || completedCount > 0) {
                  const recordData = {
                    date: startDate.toISOString().split('T')[0],
                    timeMinutes: timeMinutes,
                    completedCount: completedCount, // 使用模块级别的completedCount
                    starsEarned: Math.floor(starsEarned / 3) // 平均分配到三个模块
                  };
                  
                  studentRecords[frontendStudentIdNum][moduleType].push(recordData);
                  // 同时保存到字符串key（兼容性）
                  if (studentRecords[frontendStudentIdStr]) {
                    const existing = studentRecords[frontendStudentIdStr][moduleType].find(
                      r => r.date === recordData.date && r.timeMinutes === timeMinutes
                    );
                    if (!existing) {
                      studentRecords[frontendStudentIdStr][moduleType].push(recordData);
                    }
                  }
                }
              });
            });
            
            this.moduleStatsData = moduleStatsByDate;
            // 使用 Vue.set 确保响应式更新，或者直接赋值新对象
            this.studentModuleRecords = { ...studentRecords }; // 创建新对象，确保Vue检测到变化
            
            // 调试日志：输出赋值后的studentModuleRecords
            console.log('[批量统计] 赋值后的studentModuleRecords:', {
              studentModuleRecordsKeys: Object.keys(this.studentModuleRecords).slice(0, 10),
              student10Records: this.studentModuleRecords[10] || this.studentModuleRecords['10'],
              student10RecordsDetail: this.studentModuleRecords[10] || this.studentModuleRecords['10'],
              totalStudents: Object.keys(this.studentModuleRecords).length,
              // 检查前几个学生的数据
              sampleRecords: Object.keys(this.studentModuleRecords).slice(0, 5).map(key => ({
                key,
                keyType: typeof key,
                hasListening: !!(this.studentModuleRecords[key]?.listening?.length),
                hasReading: !!(this.studentModuleRecords[key]?.reading?.length),
                hasGame: !!(this.studentModuleRecords[key]?.game?.length)
              }))
            });
            
            // 强制触发视图更新
            this.$nextTick(() => {
              this.$forceUpdate();
            });
            return;
          }
        } catch (error) {
          console.error('批量获取学习统计失败:', error);
          // 即使出错也要初始化，避免undefined
          this.moduleStatsData = {};
          this.studentModuleRecords = {};
        }
        
        // 如果批量API失败或没有返回数据，初始化为空数据
        if (!this.studentModuleRecords || Object.keys(this.studentModuleRecords).length === 0) {
          console.log(`[批量统计] 批量API失败或没有数据，初始化为空对象`);
          this.moduleStatsData = {};
          this.studentModuleRecords = {};
        }
        return;
      }
      
      // 控制并发和请求频率，避免触发限流（每秒最多5个请求）
      const MAX_CONCURRENT = 3; // 最多3个并发请求
      const REQUEST_DELAY = 200; // 每个请求之间延迟200ms（每秒最多5个）
      const results = [];
      
      try {
        // 分批处理请求
        for (let i = 0; i < studentIds.length; i += MAX_CONCURRENT) {
          const batch = studentIds.slice(i, i + MAX_CONCURRENT);
          const batchPromises = batch.map(async (studentId, batchIndex) => {
            // 添加延迟，避免同时发送请求
            await new Promise(resolve => setTimeout(resolve, batchIndex * REQUEST_DELAY));
            
            try {
              const response = await childEnglishApi.getStudentLearningRecords(studentId, startDate, endDate);
              if (response && response.code === 200 && response.data && Array.isArray(response.data)) {
                // 调试日志：输出学生10的记录
                if (studentId === 10) {
                  console.log(`[数据获取] 学生 ${studentId} 的学习记录响应:`, {
                    studentId,
                    recordsCount: response.data.length,
                    records: response.data
                  });
                }
                return { studentId, records: response.data };
              }
            } catch (error) {
              // 如果是429错误，等待更长时间后重试一次
              if (error.response && error.response.status === 429) {
                console.warn(`获取学生 ${studentId} 的学习记录被限流，等待后重试...`);
                await new Promise(resolve => setTimeout(resolve, 1000)); // 等待1秒
                try {
                  const retryResponse = await childEnglishApi.getStudentLearningRecords(studentId, startDate, endDate);
                  if (retryResponse && retryResponse.code === 200 && retryResponse.data && Array.isArray(retryResponse.data)) {
                    return { studentId, records: retryResponse.data };
                  }
                } catch (retryError) {
                  console.warn(`获取学生 ${studentId} 的学习记录重试失败:`, retryError);
                }
              } else {
                console.warn(`获取学生 ${studentId} 的学习记录失败:`, error);
              }
            }
            // 没有数据时返回空记录，不估算
            return { studentId, records: [] };
          });
          
          const batchResults = await Promise.all(batchPromises);
          results.push(...batchResults);
          
          // 批次之间也添加延迟
          if (i + MAX_CONCURRENT < studentIds.length) {
            await new Promise(resolve => setTimeout(resolve, REQUEST_DELAY));
          }
        }
        
        // 处理详细记录（只使用真实数据，不估算）
        results.forEach(({ studentId, records }) => {
          // 确保studentId是数字类型，统一使用数字作为key
          const studentIdKey = Number(studentId);
          
          if (!studentRecords[studentIdKey]) {
            studentRecords[studentIdKey] = { listening: [], reading: [], game: [] };
          }
          
          // 同时使用字符串key作为备份（兼容性）
          const studentIdKeyString = String(studentIdKey);
          if (!studentRecords[studentIdKeyString]) {
            studentRecords[studentIdKeyString] = { listening: [], reading: [], game: [] };
          }
          
          // 调试日志：输出小明的记录
          if (studentIdKey === 10) {
            console.log(`[数据同步] 学生 ${studentIdKey} 的学习记录:`, {
              studentId,
              studentIdKey,
              studentIdKeyString,
              recordsCount: records.length,
              records: records
            });
          }
          
          records.forEach(record => {
            if (record && record.studyDate && record.moduleType) {
              const dateStr = record.studyDate;
              // 统一转换为小写，处理大小写不一致的问题（API可能返回'Listening'，但代码使用'listening'）
              let moduleType = (record.moduleType || '').toLowerCase();
              
              // 兼容处理：如果模块类型不标准，进行映射
              if (moduleType === 'listening' || moduleType === '磨耳朵听力') {
                moduleType = 'listening';
              } else if (moduleType === 'reading' || moduleType === '绘本阅读') {
                moduleType = 'reading';
              } else if (moduleType === 'game' || moduleType === '单词游戏' || moduleType === 'games') {
                moduleType = 'game';
              }
              
              const timeMinutes = record.studyTimeMinutes || 0;
              
              // 调试日志：输出小明的每条记录
              if (studentIdKey === 10) {
                console.log(`[数据同步] 学生 ${studentIdKey} 的记录:`, {
                  dateStr,
                  originalModuleType: record.moduleType,
                  normalizedModuleType: moduleType,
                  timeMinutes,
                  record,
                  recordStudentId: record.studentId
                });
              }
              
              // 只处理有效的模块类型
              if (!['listening', 'reading', 'game'].includes(moduleType)) {
                console.warn(`[数据同步] 忽略无效的模块类型: ${record.moduleType} -> ${moduleType}`);
                return;
              }
              
              // 按日期汇总
              if (!moduleStatsByDate[dateStr]) {
                moduleStatsByDate[dateStr] = { listening: 0, reading: 0, game: 0 };
              }
              
              if (moduleStatsByDate[dateStr][moduleType] !== undefined) {
                moduleStatsByDate[dateStr][moduleType] += timeMinutes;
              }
              
              // 按学生和模块汇总（同时使用数字和字符串key）
              const recordData = {
                date: dateStr,
                timeMinutes: timeMinutes,
                completedCount: record.completedCount || 0,
                starsEarned: record.starsEarned || 0
              };
              
              if (studentRecords[studentIdKey][moduleType] !== undefined) {
                studentRecords[studentIdKey][moduleType].push(recordData);
              }
              // 同时保存到字符串key（兼容性）
              if (studentRecords[studentIdKeyString] && studentRecords[studentIdKeyString][moduleType] !== undefined) {
                // 避免重复添加
                const existing = studentRecords[studentIdKeyString][moduleType].find(
                  r => r.date === dateStr && r.timeMinutes === timeMinutes
                );
                if (!existing) {
                  studentRecords[studentIdKeyString][moduleType].push(recordData);
                }
              }
            }
          });
        });
        
        // 调试日志：输出最终的学生记录
        console.log('[数据同步] 最终的学生记录:', {
          studentRecordsKeys: Object.keys(studentRecords),
          studentRecords: studentRecords,
          student10Records: studentRecords[10],
          student10RecordsString: studentRecords['10'],
          allStudents: students.map(s => ({ 
            id: s.id, 
            userId: s.userId, 
            nickname: s.nickname, 
            username: s.username,
            studentId: s.studentId
          })),
          allStudentIds: students.map(s => s.id || s.userId || s.studentId)
        });
        
        this.moduleStatsData = moduleStatsByDate;
        this.studentModuleRecords = studentRecords;
        
        // 强制触发视图更新，确保图表重新计算
        this.$forceUpdate();
      } catch (error) {
        console.error('更新模块统计数据失败:', error);
        this.moduleStatsData = {};
        this.studentModuleRecords = {};
      }
    },
    
    // 计算指定时间段的平均进度
    calculateAvgProgressForTimeRange(startHour, endHour) {
      // TODO: 对接真实API获取该时间段的进度数据
      // 暂时使用模拟数据
      const baseProgress = this.classStats.avgProgress || 50;
      const variation = (Math.random() - 0.5) * 20; // -10 到 +10 的随机变化
      return Math.max(0, Math.min(100, baseProgress + variation));
    },
    
    // 计算指定日期范围的平均进度
    calculateAvgProgressForDateRange(startDate, endDate) {
      // TODO: 对接真实API获取该日期范围的进度数据
      // 暂时使用模拟数据
      const baseProgress = this.classStats.avgProgress || 50;
      const daysDiff = Math.ceil((endDate - startDate) / (1000 * 60 * 60 * 24));
      const progressIncrease = Math.min(daysDiff * 2, 30); // 每天增加2%，最多30%
      const variation = (Math.random() - 0.5) * 15; // -7.5 到 +7.5 的随机变化
      return Math.max(0, Math.min(100, baseProgress + progressIncrease + variation));
    },

    // 切换班级选择
    toggleClass(classId) {
      const index = this.selectedClasses.indexOf(classId);
      if (index > -1) {
        this.selectedClasses.splice(index, 1);
      } else {
        this.selectedClasses.push(classId);
      }
    },

    // 全选/取消全选班级
    toggleAllClasses() {
      if (this.allClassesSelected) {
        // 如果已全选，则取消全选
        this.selectedClasses = [];
      } else {
        // 如果未全选，则全选
        this.selectedClasses = this.classes.map(c => c.id);
      }
    },
    setupEditorEventListeners() {
      // 为编辑器中的删除按钮设置事件监听器
      const editor = this.$refs.richEditor || document.querySelector('.rich-editor');
      if (editor) {
        // 移除旧的事件监听器（如果存在）
        const newHandler = (e) => this.handleEditorClick(e);
        editor._deleteHandler = newHandler;
        editor.addEventListener('click', newHandler);
      }
    },
    goBack() {
      this.$router.push('/');
    },
    selectStudent(student) {
      // 保留兼容性，但主要使用多选
      this.selectedStudent = student;
      // 如果不在选中列表中，添加到选中列表
      if (!this.selectedStudents.includes(student.id)) {
        this.selectedStudents.push(student.id);
      }
      // 保留原有的编辑器内容，或者初始化新内容
      if (!this.editorContent || this.editorContent.trim() === '' || this.editorContent.includes('撰写的学习指导...')) {
        this.editorContent = `为 ${student.nickname || student.username || student.name} 撰写的学习指导...`;
        // 更新编辑器显示
        this.$nextTick(() => {
          if (this.$refs.richEditor) {
            this.$refs.richEditor.innerHTML = this.editorContent;
          }
        });
      }
    },
    // 切换学生选择（多选）
    toggleStudent(studentId) {
      const index = this.selectedStudents.indexOf(studentId);
      if (index > -1) {
        this.selectedStudents.splice(index, 1);
      } else {
        this.selectedStudents.push(studentId);
      }
    },
    // 全选/取消全选学生
    toggleAllStudents() {
      if (this.allStudentsSelected) {
        this.selectedStudents = [];
      } else {
        this.selectedStudents = this.filteredStudents.map(s => s.id);
      }
    },
    // 切换资源全选
    toggleAllGuidanceResources() {
      const list = this.currentGuidanceResourceList;
      const shouldSelect = !this.allGuidanceResourcesSelected;
      list.forEach(item => {
        item.selected = shouldSelect;
      });
    },
    // 输入法开始组合
    onCompositionStart() {
      this.isComposing = true;
    },

    // 输入法结束组合
    onCompositionEnd(event) {
      this.isComposing = false;
      // 组合结束后更新内容
      this.$nextTick(() => {
        this.updateEditorContent(event);
      });
    },

    // 更新编辑器内容
    updateEditorContent(event) {
      // 如果正在输入法组合中，不更新内容（避免中间状态）
      if (this.isComposing) {
        return;
      }
      
      const element = event.target;
      if (!element) return;
      
      // 保存HTML内容用于富文本显示
      // 清理可能的输入法残留标记
      let htmlContent = element.innerHTML;
      
      // 移除输入法相关的标记（如果有）
      htmlContent = htmlContent.replace(/<mark[^>]*>.*?<\/mark>/gi, '');
      
      this.editorContent = htmlContent;
    },
    handleEditorClickAndCheckFormat(event) {
      // 处理删除按钮点击
      if (event.target.classList.contains('delete-btn')) {
        event.preventDefault();
        event.stopPropagation();
        const item = event.target.closest('.editable-item');
        if (item) {
          // 确认删除
          const kind = item.classList.contains('audio-embed') ? '语音' : '文件';
          showConfirm({
            title: '删除确认',
            message: '确定要删除这个' + kind + '吗？',
            confirmText: '删除',
            cancelText: '取消',
            variant: 'warning'
          }).then((ok) => {
            if (!ok) return;
            item.remove();
            // 更新编辑器内容
            if (this.$refs.richEditor) {
              this.updateEditorContent({ target: this.$refs.richEditor });
            }
          });
        }
        return;
      }
      
      // 检查格式状态
      this.$nextTick(() => {
        this.checkFormatState();
      });
    },
    formatText(type) {
      const editor = this.$refs.richEditor || document.querySelector('.rich-editor');
      if (!editor) return;
      
      editor.focus();
      
      // 检查是否有选中的文字
      const selection = window.getSelection();
      const hasSelection = selection && selection.toString().trim().length > 0;
      
      // 如果没有选中文字，选中全部文字
      if (!hasSelection) {
        const range = document.createRange();
        range.selectNodeContents(editor);
        selection.removeAllRanges();
        selection.addRange(range);
      }
      
      // 切换格式状态
      if (type === 'bold') {
        this.activeFormats.bold = !this.activeFormats.bold;
      } else if (type === 'italic') {
        this.activeFormats.italic = !this.activeFormats.italic;
      } else if (type === 'underline') {
        this.activeFormats.underline = !this.activeFormats.underline;
      }
      
      // 执行格式化命令
      document.execCommand(type, false, null);
      
      // 如果没有选中文字，取消选中（避免全部文字被选中）
      if (!hasSelection) {
        selection.removeAllRanges();
        // 将光标移到末尾
        const range = document.createRange();
        range.collapse(false);
        selection.addRange(range);
      }
      
      // 检查当前选中文本的格式状态
      this.$nextTick(() => {
        this.checkFormatState();
      });
    },
    
    // 检查当前选中文本的格式状态
    checkFormatState() {
      const editor = this.$refs.richEditor || document.querySelector('.rich-editor');
      if (!editor) return;
      
      try {
        // 检查当前格式状态
        this.activeFormats.bold = document.queryCommandState('bold');
        this.activeFormats.italic = document.queryCommandState('italic');
        this.activeFormats.underline = document.queryCommandState('underline');
      } catch (e) {
        // 如果queryCommandState不支持，忽略错误
        console.debug('格式状态检查失败:', e);
      }
    },
    insertVoice() {
      if (!this.selectedStudent) {
        showAlert({ title: '提示', message: '请先选择学生', variant: 'warning' });
        return;
      }
      this.showAudioRecorder = true;
    },
    insertLink() {
      if (!this.selectedStudent) {
        showAlert({ title: '提示', message: '请先选择学生', variant: 'warning' });
        return;
      }
      this.showCoursewareUpload = true;
    },
    handleInsertAudio(audioData) {
      // 插入音频到编辑器
      const editor = document.querySelector('.rich-editor');
      if (editor) {
        // 确保URL是完整的
        let audioUrl = audioData.url;
        if (audioUrl && !audioUrl.startsWith('http')) {
          // 如果是相对路径，添加服务器地址
          const baseUrl = childEnglishApi.getCurrentServer();
          if (audioUrl.startsWith('/')) {
            audioUrl = baseUrl + audioUrl;
          } else {
            audioUrl = baseUrl + '/' + audioUrl;
          }
        }
        const audioId = 'audio_' + Date.now();
        const audioHtml = `
          <div class="audio-embed editable-item" data-audio-id="${audioId}" data-audio-url="${audioUrl}" data-audio-duration="${audioData.duration}">
            <div class="audio-content">
              <div class="audio-info">
                <audio controls src="${audioUrl}"></audio>
                <span class="audio-meta">语音指导 (时长: ${this.formatTime(audioData.duration)})</span>
              </div>
            </div>
            <button class="delete-btn" data-action="delete-audio" title="删除语音">×</button>
          </div>
        `;
        // 将音频插入到编辑器末尾（在所有附件之后）
        const range = document.createRange();
        range.selectNodeContents(editor);
        range.collapse(false); // 折叠到末尾
        const selection = window.getSelection();
        selection.removeAllRanges();
        selection.addRange(range);
        document.execCommand('insertHTML', false, audioHtml);
        this.updateEditorContent({ target: editor });
      }
    },
    handleInsertCourseware(fileData) {
      // 插入课件链接到编辑器
      const editor = document.querySelector('.rich-editor');
      if (editor) {
        // 确保URL是完整的
        let fileUrl = fileData.url;
        if (fileUrl && !fileUrl.startsWith('http')) {
          // 如果是相对路径，添加服务器地址
          const baseUrl = childEnglishApi.getCurrentServer();
          if (fileUrl.startsWith('/')) {
            fileUrl = baseUrl + fileUrl;
          } else {
            fileUrl = baseUrl + '/' + fileUrl;
          }
        }
        const fileId = 'file_' + Date.now();
        const fileHtml = `
          <div class="courseware-link editable-item" data-file-id="${fileId}" data-file-url="${fileUrl}">
            <a href="${fileUrl}" target="_blank" class="file-content">
              <div class="file-info">
                <span class="file-name">${fileData.fileName}</span>
                <span class="file-meta">${this.formatFileSize(fileData.fileSize)}</span>
              </div>
            </a>
            <button class="delete-btn" data-action="delete-file" title="删除文件">×</button>
          </div>
        `;
        // 查找第一个音频附件的位置，将文件插入到音频之前
        // 如果没有音频，则插入到末尾
        const audioEmbeds = editor.querySelectorAll('.audio-embed');
        if (audioEmbeds.length > 0) {
          // 如果有音频，插入到第一个音频之前
          const firstAudio = audioEmbeds[0];
          const range = document.createRange();
          range.setStartBefore(firstAudio);
          range.collapse(true);
          const selection = window.getSelection();
          selection.removeAllRanges();
          selection.addRange(range);
        } else {
          // 如果没有音频，插入到末尾
          const range = document.createRange();
          range.selectNodeContents(editor);
          range.collapse(false);
          const selection = window.getSelection();
          selection.removeAllRanges();
          selection.addRange(range);
        }
        document.execCommand('insertHTML', false, fileHtml);
        this.updateEditorContent({ target: editor });
      }
    },
    getFileIcon(fileType) {
      if (!fileType) return '📄';
      if (fileType.includes('pdf')) return '📕';
      if (fileType.includes('powerpoint') || fileType.includes('presentation')) return '📊';
      if (fileType.includes('word') || fileType.includes('document')) return '📝';
      if (fileType.includes('excel') || fileType.includes('spreadsheet')) return '📈';
      if (fileType.includes('image')) return '🖼️';
      if (fileType.includes('video')) return '🎬';
      if (fileType.includes('audio')) return '🎵';
      if (fileType.includes('zip') || fileType.includes('rar')) return '📦';
      return '📄';
    },
    formatTime(seconds) {
      const mins = Math.floor(seconds / 60);
      const secs = seconds % 60;
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    },
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
    },
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      if (isNaN(date.getTime())) return dateStr;
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      return `${year}/${month}/${day} ${hours}:${minutes}:${seconds}`;
    },
    // 加载指导用的课件列表
    async loadGuidanceCoursewares() {
      this.loadingGuidanceCoursewares = true;
      try {
        const response = await fileService.getFileList({ type: 'courseware' });
        let fileList = [];
        if (response && response.code === 200 && response.data) {
          fileList = Array.isArray(response.data) ? response.data : [];
        } else if (Array.isArray(response)) {
          fileList = response;
        }
        const filteredList = fileList.filter(file => {
          const fileType = file.type || file.fileType;
          return fileType === 'courseware';
        });
        this.guidanceCoursewares = filteredList.map(file => ({
          ...file,
          id: file.id || file.fileName,
          name: file.originalName || file.name || file.fileName,
          displayName: file.originalName || file.name || file.fileName,
          selected: false
        }));
        console.log('加载指导课件列表成功，数量:', this.guidanceCoursewares.length);
      } catch (error) {
        console.error('加载课件列表失败:', error);
        this.$message?.error('加载课件列表失败');
      } finally {
        this.loadingGuidanceCoursewares = false;
      }
    },
    // 加载指导用的绘本列表
    async loadGuidancePicturebooks() {
      this.loadingGuidancePicturebooks = true;
      try {
        const response = await fileService.getFileList({ type: 'picturebook' });
        let fileList = [];
        if (response && response.code === 200 && response.data) {
          fileList = Array.isArray(response.data) ? response.data : [];
        } else if (Array.isArray(response)) {
          fileList = response;
        }
        const filteredList = fileList.filter(file => {
          const fileType = file.type || file.fileType;
          return fileType === 'picturebook';
        });
        this.guidancePicturebooks = filteredList.map(file => ({
          ...file,
          id: file.id || file.fileName,
          name: file.originalName || file.name || file.fileName,
          displayName: file.originalName || file.name || file.fileName,
          selected: false
        }));
        console.log('加载指导绘本列表成功，数量:', this.guidancePicturebooks.length);
      } catch (error) {
        console.error('加载绘本列表失败:', error);
        this.$message?.error('加载绘本列表失败');
      } finally {
        this.loadingGuidancePicturebooks = false;
      }
    },
    // 加载指导用的音频列表
    async loadGuidanceAudios() {
      this.loadingGuidanceAudios = true;
      try {
        const response = await fileService.getFileList({ type: 'audio' });
        let fileList = [];
        if (response && response.code === 200 && response.data) {
          fileList = Array.isArray(response.data) ? response.data : [];
        } else if (Array.isArray(response)) {
          fileList = response;
        }
        const filteredList = fileList.filter(file => {
          const fileType = file.type || file.fileType;
          return fileType === 'audio';
        });
        this.guidanceAudios = filteredList.map(file => ({
          ...file,
          id: file.id || file.fileName,
          name: file.originalName || file.name || file.fileName,
          displayName: file.originalName || file.name || file.fileName,
          selected: false
        }));
        console.log('加载指导音频列表成功，数量:', this.guidanceAudios.length);
      } catch (error) {
        console.error('加载音频列表失败:', error);
        this.$message?.error('加载音频列表失败');
      } finally {
        this.loadingGuidanceAudios = false;
      }
    },
    previewGuidance() {
      if (this.selectedStudents.length === 0) {
        showAlert({ title: '提示', message: '请先选择学生', variant: 'warning' });
        return;
      }
      // 重置选中项
      this.selectedPreviewItems = [];
      this.previewItems = [];
      // 处理预览内容，确保音频和文件链接正确，并添加复选框
      this.previewContent = this.processPreviewContent(this.editorContent);
      // 显示预览对话框
      this.showPreviewModal = true;
      // 等待DOM更新后设置事件监听器
      this.$nextTick(() => {
        this.setupPreviewCheckboxes();
      });
    },
    processPreviewContent(content) {
      // 处理预览内容，确保所有相对URL都转换为绝对URL，并为每个可删除项添加复选框
      if (!content) return '';
      
      let processedContent = content;
      const baseUrl = childEnglishApi.getCurrentServer();
      this.previewItems = [];
      
      // 创建一个临时DOM元素来解析HTML
      const tempDiv = document.createElement('div');
      tempDiv.innerHTML = content;
      
      // 处理音频项
      const audioEmbeds = tempDiv.querySelectorAll('.audio-embed');
      audioEmbeds.forEach((audioEmbed) => {
        const audioId = audioEmbed.getAttribute('data-audio-id') || 'audio_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
        let audioUrl = audioEmbed.getAttribute('data-audio-url') || '';
        const duration = audioEmbed.getAttribute('data-audio-duration') || '0';
        
        // 确保audioId存在
        if (!audioEmbed.getAttribute('data-audio-id')) {
          audioEmbed.setAttribute('data-audio-id', audioId);
        }
        
        // 转换URL为绝对URL
        if (audioUrl && !audioUrl.startsWith('http')) {
          if (audioUrl.startsWith('/')) {
            audioUrl = baseUrl + audioUrl;
          } else {
            audioUrl = baseUrl + '/' + audioUrl;
          }
          audioEmbed.setAttribute('data-audio-url', audioUrl);
        }
        
        // 更新audio标签的src
        const audioTag = audioEmbed.querySelector('audio');
        if (audioTag && audioUrl) {
          audioTag.src = audioUrl;
        }
        
        // 添加到预览项列表
        this.previewItems.push({
          id: audioId,
          type: 'audio',
          url: audioUrl,
          originalUrl: audioEmbed.getAttribute('data-audio-url'),
          duration: duration
        });
        
        // 包装音频项，添加复选框（复选框在右边）
        // 检查是否已经被包装
        if (audioEmbed.parentNode && audioEmbed.parentNode.classList.contains('preview-item-wrapper')) {
          // 已经包装过了，只更新复选框
          const existingWrapper = audioEmbed.parentNode;
          const existingCheckbox = existingWrapper.querySelector('.preview-item-checkbox');
          if (existingCheckbox) {
            existingCheckbox.setAttribute('data-item-id', audioId);
          }
        } else {
          // 创建新的包装器
          const wrapper = document.createElement('div');
          wrapper.className = 'preview-item-wrapper';
          // 先将音频项添加到包装器
          if (audioEmbed.parentNode) {
            audioEmbed.parentNode.insertBefore(wrapper, audioEmbed);
          }
          wrapper.appendChild(audioEmbed);
          // 然后在右边添加复选框
          const checkboxLabel = document.createElement('label');
          checkboxLabel.className = 'preview-checkbox-label';
          const checkbox = document.createElement('input');
          checkbox.type = 'checkbox';
          checkbox.className = 'preview-item-checkbox';
          checkbox.setAttribute('data-item-id', audioId);
          checkboxLabel.appendChild(checkbox);
          wrapper.appendChild(checkboxLabel);
        }
      });
      
      // 处理文件项
      const coursewareLinks = tempDiv.querySelectorAll('.courseware-link');
      coursewareLinks.forEach((coursewareLink) => {
        const fileId = coursewareLink.getAttribute('data-file-id') || 'file_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
        let fileUrl = coursewareLink.getAttribute('data-file-url') || '';
        
        // 确保fileId存在
        if (!coursewareLink.getAttribute('data-file-id')) {
          coursewareLink.setAttribute('data-file-id', fileId);
        }
        
        // 转换URL为绝对URL
        if (fileUrl && !fileUrl.startsWith('http') && !fileUrl.startsWith('#')) {
          if (fileUrl.startsWith('/')) {
            fileUrl = baseUrl + fileUrl;
          } else {
            fileUrl = baseUrl + '/' + fileUrl;
          }
          coursewareLink.setAttribute('data-file-url', fileUrl);
        }
        
        // 更新链接的href
        const linkTag = coursewareLink.querySelector('a.file-content');
        if (linkTag && fileUrl) {
          linkTag.href = fileUrl;
        }
        
        // 提取文件名
        const fileNameEl = coursewareLink.querySelector('.file-name');
        const fileName = fileNameEl ? fileNameEl.textContent : '未知文件';
        
        // 添加到预览项列表
        this.previewItems.push({
          id: fileId,
          type: 'file',
          url: fileUrl,
          originalUrl: coursewareLink.getAttribute('data-file-url'),
          fileName: fileName
        });
        
        // 包装文件项，添加复选框（复选框在右边）
        // 检查是否已经被包装
        if (coursewareLink.parentNode && coursewareLink.parentNode.classList.contains('preview-item-wrapper')) {
          // 已经包装过了，只更新复选框
          const existingWrapper = coursewareLink.parentNode;
          const existingCheckbox = existingWrapper.querySelector('.preview-item-checkbox');
          if (existingCheckbox) {
            existingCheckbox.setAttribute('data-item-id', fileId);
          }
        } else {
          // 创建新的包装器
          const wrapper = document.createElement('div');
          wrapper.className = 'preview-item-wrapper';
          // 先将文件项添加到包装器
          if (coursewareLink.parentNode) {
            coursewareLink.parentNode.insertBefore(wrapper, coursewareLink);
          }
          wrapper.appendChild(coursewareLink);
          // 然后在右边添加复选框
          const checkboxLabel = document.createElement('label');
          checkboxLabel.className = 'preview-checkbox-label';
          const checkbox = document.createElement('input');
          checkbox.type = 'checkbox';
          checkbox.className = 'preview-item-checkbox';
          checkbox.setAttribute('data-item-id', fileId);
          checkboxLabel.appendChild(checkbox);
          wrapper.appendChild(checkboxLabel);
        }
      });
      
      return tempDiv.innerHTML;
    },
    setupPreviewCheckboxes() {
      // 为预览对话框中的复选框设置事件监听器
      const checkboxes = document.querySelectorAll('.preview-item-checkbox');
      checkboxes.forEach(checkbox => {
        checkbox.addEventListener('change', (e) => {
          const itemId = e.target.getAttribute('data-item-id');
          if (e.target.checked) {
            if (!this.selectedPreviewItems.includes(itemId)) {
              this.selectedPreviewItems.push(itemId);
            }
          } else {
            const index = this.selectedPreviewItems.indexOf(itemId);
            if (index > -1) {
              this.selectedPreviewItems.splice(index, 1);
            }
          }
        });
      });
    },
    toggleSelectAll(event) {
      if (event.target.checked) {
        // 全选
        this.selectedPreviewItems = this.previewItems.map(item => item.id);
        const checkboxes = document.querySelectorAll('.preview-item-checkbox');
        checkboxes.forEach(checkbox => {
          checkbox.checked = true;
        });
      } else {
        // 取消全选
        this.selectedPreviewItems = [];
        const checkboxes = document.querySelectorAll('.preview-item-checkbox');
        checkboxes.forEach(checkbox => {
          checkbox.checked = false;
        });
      }
    },
    async deleteSelectedItems() {
      if (this.selectedPreviewItems.length === 0) {
        showAlert({ title: '提示', message: '请先选择要删除的项', variant: 'warning' });
        return;
      }
      
      const ok = await showConfirm({
        title: '删除确认',
        message: `确定要删除选中的 ${this.selectedPreviewItems.length} 项吗？`,
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      });
      if (!ok) return;
      
      // 从编辑器中删除选中的项
      const editor = this.$refs.richEditor || document.querySelector('.rich-editor');
      if (editor) {
        this.selectedPreviewItems.forEach(itemId => {
          // 在编辑器中查找对应的项并删除
          const item = editor.querySelector(`[data-audio-id="${itemId}"], [data-file-id="${itemId}"]`);
          if (item) {
            item.remove();
          }
        });
        
        // 更新编辑器内容
        this.updateEditorContent({ target: editor });
      }
      
      // 从预览项列表中移除
      this.previewItems = this.previewItems.filter(item => !this.selectedPreviewItems.includes(item.id));
      this.selectedPreviewItems = [];
      
      // 重新处理预览内容
      this.previewContent = this.processPreviewContent(this.editorContent);
      
      // 重新设置复选框事件监听器
      this.$nextTick(() => {
        this.setupPreviewCheckboxes();
      });
      
      showAlert({ title: '成功', message: '删除成功', variant: 'success' });
    },
    async sendGuidance() {
      if (this.selectedStudents.length === 0) {
        this.$message?.warning('请先选择学生');
        return;
      }
      if (!this.editorContent || this.editorContent.trim() === '') {
        this.$message?.warning('请先输入指导内容');
        return;
      }

      // 收集所有选中的资源（课件、绘本、音频）
      const selectedResources = [];
      
      // 收集选中的课件
      if (this.guidanceCoursewares && this.guidanceCoursewares.length > 0) {
        const selectedCoursewares = this.guidanceCoursewares.filter(item => item.selected);
        selectedCoursewares.forEach(item => {
          selectedResources.push({
            type: 'courseware',
            fileName: item.fileName || item.name,
            displayName: item.displayName || item.originalName || item.name || item.fileName,
            size: item.size,
            uploadTime: item.uploadTime
          });
        });
      }

      // 收集选中的绘本
      if (this.guidancePicturebooks && this.guidancePicturebooks.length > 0) {
        const selectedPicturebooks = this.guidancePicturebooks.filter(item => item.selected);
        selectedPicturebooks.forEach(item => {
          selectedResources.push({
            type: 'picturebook',
            fileName: item.fileName || item.name,
            displayName: item.displayName || item.originalName || item.name || item.fileName,
            size: item.size,
            uploadTime: item.uploadTime
          });
        });
      }

      // 收集选中的音频
      if (this.guidanceAudios && this.guidanceAudios.length > 0) {
        const selectedAudios = this.guidanceAudios.filter(item => item.selected);
        selectedAudios.forEach(item => {
          selectedResources.push({
            type: 'audio',
            fileName: item.fileName || item.name,
            displayName: item.displayName || item.originalName || item.name || item.fileName,
            size: item.size,
            uploadTime: item.uploadTime
          });
        });
      }

      // 获取选中的班级ID（如果有）
      const classId = this.selectedClasses.length > 0 ? this.selectedClasses[0] : null;

      // 构建发送数据
      const guidanceData = {
        studentIds: this.selectedStudents,
        classId: classId,
        type: 'guidance',
        content: this.editorContent,
        resources: selectedResources
      };

      try {
        const response = await childEnglishApi.sendTeacherRecommendation(guidanceData);
        if (response.code === 200) {
          let message = `指导内容已发送给 ${this.selectedStudents.length} 位学生`;
          if (selectedResources.length > 0) {
            message += `，包含 ${selectedResources.length} 个资源`;
          }
          this.$message?.success(message);
          
          // 清空表单
          this.editorContent = '';
          this.selectedStudents = [];
          this.selectedStudent = null;
          // 清空编辑器
          if (this.$refs.richEditor) {
            this.$refs.richEditor.innerHTML = '';
          }
          // 取消所有资源的选中状态
          if (this.guidanceCoursewares) this.guidanceCoursewares.forEach(item => item.selected = false);
          if (this.guidancePicturebooks) this.guidancePicturebooks.forEach(item => item.selected = false);
          if (this.guidanceAudios) this.guidanceAudios.forEach(item => item.selected = false);
        } else {
          this.$message?.error(response.message || '发送失败');
        }
      } catch (error) {
        console.error('发送指导失败:', error);
        this.$message?.error('发送失败: ' + (error.message || '未知错误'));
      }
    },
    // 旧的sendGuidance方法已替换为上面的async版本，已删除
    toggleSelectAll() {
      const items = this.pushType === 'courseware' ? this.coursewares :
                   this.pushType === 'picturebook' ? this.picturebooks :
                   this.guidanceList;
      items.forEach(item => {
        item.selected = this.selectAll;
      });
    },
    batchPushRecommend() {
      const items = this.pushType === 'courseware' ? this.coursewares :
                   this.pushType === 'picturebook' ? this.picturebooks :
                   this.guidanceList;
      const selected = items.filter(item => item.selected);
      const className = this.batchSelectedClass ?
        this.classes.find(c => c.id === this.batchSelectedClass)?.name : '全部班级';
      showAlert({
        title: '提示',
        message: `将向${className}推送${selected.length}个${this.pushType === 'courseware' ? '课件' : this.pushType === 'picturebook' ? '绘本' : '学习指导'}`,
        variant: 'info'
      });
    }
  }
};
</script>

<style scoped>
.learning-report {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.back-btn {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.back-btn:hover {
  background: #2980b9;
  transform: translateX(-3px);
}

.page-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 2em;
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  background: white;
  padding: 10px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  flex-wrap: wrap;
}

.tab-btn {
  flex: 1;
  min-width: 120px;
  padding: 15px 20px;
  background: #f8f9fa;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  color: #5d6d7e;
  transition: all 0.3s;
}

.tab-btn:hover {
  background: #e9ecef;
}

.tab-btn.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.tab-content {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  min-height: 500px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
}

.section-header h2 {
  margin: 0;
  color: #2c3e50;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.class-select {
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
}

.btn-primary {
  padding: 12px 24px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.4);
}

.btn-secondary {
  padding: 12px 24px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.btn-secondary:hover {
  background: #7f8c8d;
}

/* 数据仪表盘样式 */
.dashboard-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 25px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 3em;
}

.stat-value {
  font-size: 2em;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 0.9em;
  opacity: 0.9;
}

.charts-section {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.chart-card {
  background: #f8f9fa;
  padding: 30px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  width: 100%;
}

.chart-card h3 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 8px;
  color: #7f8c8d;
}

.chart-container {
  min-height: 400px;
  background: white;
  border-radius: 8px;
  padding: 15px;
  overflow: hidden;
}

/* 学习进度趋势图样式 */
.trend-chart-wrapper {
  width: 100%;
  height: 100%;
  position: relative;
}

.trend-chart {
  width: 100%;
  height: 100%;
  overflow: visible;
}

.trend-line {
  stroke-linecap: round;
  stroke-linejoin: round;
  filter: drop-shadow(0 2px 4px rgba(102, 126, 234, 0.3));
  animation: drawLine 1s ease-out;
}

.trend-area {
  opacity: 0.6;
  animation: fadeIn 0.8s ease-out;
}

.trend-point {
  cursor: pointer;
  transition: all 0.3s;
  animation: scaleIn 0.5s ease-out;
}

.point-group:hover .trend-point {
  r: 8;
  filter: drop-shadow(0 0 8px rgba(102, 126, 234, 0.9));
}

.point-group:hover .point-tooltip {
  opacity: 1 !important;
  transition: opacity 0.2s;
}

.trend-label {
  font-weight: 500;
  pointer-events: none;
  overflow: visible;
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

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 0.6;
  }
}

@keyframes scaleIn {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

/* 学习时长分布图样式 */
.distribution-chart-wrapper {
  width: 100%;
  height: 280px; /* 固定高度，减少空白 */
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding: 10px 0;
}

.distribution-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  width: 100%;
  height: 100%;
  gap: 8px;
  padding: 0 10px;
}

.distribution-bar-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  height: 100%;
  min-width: 40px;
  max-width: 80px;
}

.bar-container {
  width: 100%;
  height: calc(100% - 30px); /* 减去标签高度 */
  display: flex;
  align-items: flex-end;
  justify-content: center;
  position: relative;
}

.distribution-bar {
  width: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px 4px 0 0;
  position: relative;
  min-height: 20px;
  transition: all 0.3s;
  animation: barGrow 0.8s ease-out;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
  cursor: pointer;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 5px;
}

.distribution-bar:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.6);
  background: linear-gradient(180deg, #7c8ef5 0%, #8a5fb8 100%);
}

/* 0分钟的特殊样式 */
.distribution-bar-item:has(.distribution-bar[style*="height: 8%"]) .distribution-bar {
  background: linear-gradient(180deg, #bdc3c7 0%, #95a5a6 100%);
  box-shadow: 0 1px 4px rgba(149, 165, 166, 0.3);
}

.distribution-bar-item:has(.distribution-bar[style*="height: 8%"]) .distribution-bar:hover {
  background: linear-gradient(180deg, #a6acb3 0%, #7f8c8d 100%);
}

.bar-value {
  color: white;
  font-size: 11px;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.bar-label {
  margin-top: 8px;
  font-size: 11px;
  color: #7f8c8d;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
  font-weight: 500;
}

@keyframes barGrow {
  from {
    height: 0;
    opacity: 0;
  }
  to {
    height: var(--bar-height);
    opacity: 1;
  }
}

.chart-empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #7f8c8d;
  font-size: 14px;
}

.chart-empty p {
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .distribution-chart {
    gap: 4px;
  }
  
  .distribution-bar-item {
    min-width: 30px;
    max-width: 60px;
  }
  
  .bar-label {
    font-size: 10px;
}

  .bar-value {
    font-size: 10px;
  }
}

/* 分析页面样式 */
/* 个性化指导页面样式 */
.guidance-content {
  padding: 0;
}

/* ========== 个性化指导布局样式（参照每日推荐） ========== */
.guidance-layout {
  display: flex;
  gap: 20px;
  height: calc(100vh - 300px);
  min-height: 600px;
}

/* 左侧：班级和学生列表 */
.guidance-sidebar {
  width: 300px;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  overflow-y: auto;
}

.guidance-sidebar h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 18px;
}

/* 中间：指导内容编辑区 */
.guidance-editor {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 12px;
  padding: 20px;
}

/* 右侧：课件、绘本、音频列表 */
.guidance-resources {
  width: 300px;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  overflow-y: auto;
}

.guidance-resources h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 18px;
}

.resource-type-selector {
  display: flex;
  gap: 8px;
  margin-bottom: 15px;
}

.resource-type-selector .type-btn {
  flex: 1;
  padding: 8px 12px;
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s;
  color: #2c3e50;
}

.resource-type-selector .type-btn:hover {
  background: #e9ecef;
}

.resource-type-selector .type-btn.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.select-all-resources {
  padding: 10px 0;
  margin-bottom: 10px;
  border-bottom: 1px solid #e0e0e0;
}

.select-all-resources .select-all-label {
  font-weight: 500;
  font-size: 14px;
}

.guidance-resources .content-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.guidance-resources .content-card {
  background: white;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.3s;
}

.guidance-resources .content-card:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.guidance-resources .content-header h4 {
  margin: 0 0 8px 0;
  color: #2c3e50;
  font-size: 14px;
}

.guidance-resources .content-meta {
  color: #7f8c8d;
  font-size: 12px;
}

.guidance-resources .empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #7f8c8d;
  font-size: 14px;
}

/* 兼容旧的guidance-layout样式 */
.guidance-layout {
  display: flex;
  gap: 20px;
  height: calc(100vh - 300px);
  min-height: 600px;
}

.sidebar {
  width: 300px;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  overflow-y: auto;
}

.sidebar h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 18px;
}

.class-selector,
.student-selector {
  margin-bottom: 25px;
}

.selector-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 14px;
}

.select-all-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: normal;
  font-size: 13px;
  color: #667eea;
  cursor: pointer;
  margin: 0;
}

.select-all-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
  flex-shrink: 0;
}

.class-list,
.student-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.class-item,
.student-item {
  background: white;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.class-item:hover,
.student-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.class-item.active,
.student-item.active {
  border-color: #667eea;
  background: #e8f0fe;
}

.class-checkbox-label,
.student-checkbox-label {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  width: 100%;
  margin: 0;
}

.class-checkbox-label input[type="checkbox"],
.student-checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  flex-shrink: 0;
}

.class-name {
  flex: 1;
  color: #2c3e50;
  font-size: 14px;
}

.student-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.student-name {
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.student-class {
  font-size: 12px;
  color: #7f8c8d;
}

.empty-hint {
  text-align: center;
  padding: 20px;
  color: #7f8c8d;
  font-size: 14px;
}

.student-name {
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
}

.student-metrics {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.metric {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.metric-label {
  color: #7f8c8d;
}

.metric-value {
  color: #2c3e50;
  font-weight: bold;
}

.main-editor {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 12px;
  padding: 20px;
}

.editor-header h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
}

.editor-toolbar {
  display: flex;
  gap: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.toolbar-btn {
  padding: 8px 16px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
  color: #2c3e50;
}

.toolbar-btn:hover {
  background: #e9ecef;
}

.toolbar-btn.active {
  background: #95a5a6;
  color: white;
  border-color: #95a5a6;
}

.toolbar-btn.active:hover {
  background: #7f8c8d;
  border-color: #7f8c8d;
}

.rich-editor {
  flex: 1;
  min-height: 400px;
  padding: 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  overflow-y: auto;
  outline: none;
  line-height: 1.6;
}

/* 确保编辑器中的内容整齐排列 */
.rich-editor > * {
  margin: 12px 0;
}

.rich-editor > *:first-child {
  margin-top: 0;
}

.rich-editor > *:last-child {
  margin-bottom: 0;
}

/* 编辑器中的文本段落样式 */
.rich-editor p {
  margin: 8px 0;
  line-height: 1.8;
}

.rich-editor p:first-child {
  margin-top: 0;
}

.rich-editor p:last-child {
  margin-bottom: 0;
}

/* 确保音频和文件项目之间有清晰的间距 */
.rich-editor .audio-embed + .audio-embed,
.rich-editor .courseware-link + .courseware-link,
.rich-editor .audio-embed + .courseware-link,
.rich-editor .courseware-link + .audio-embed {
  margin-top: 16px;
}

/* 指导意见和附件之间的间距 */
.rich-editor p + .audio-embed,
.rich-editor p + .courseware-link,
.rich-editor br + .audio-embed,
.rich-editor br + .courseware-link {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #e0e0e0;
}

/* 确保第一个附件前有分隔线（如果有文本内容） */
.rich-editor:not(:empty) > .audio-embed:first-of-type,
.rich-editor:not(:empty) > .courseware-link:first-of-type {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #e0e0e0;
}

.rich-editor:empty:before {
  content: attr(placeholder);
  color: #7f8c8d;
}

.editor-footer {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

/* 推送推荐页面样式 */
.batch-panel {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 25px;
  border: 2px solid #e0e0e0;
}

.batch-panel h3 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.batch-controls {
  display: flex;
  gap: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-group label {
  font-weight: bold;
  color: #2c3e50;
}

.checkbox-group label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: bold;
  color: #2c3e50;
}

.recommend-type-selector {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
}

.type-btn {
  padding: 12px 24px;
  background: #f8f9fa;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  color: #5d6d7e;
  transition: all 0.3s;
}

.type-btn:hover {
  background: #e9ecef;
}

.type-btn.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.content-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.content-card {
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.content-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.content-header {
  margin-bottom: 15px;
}

.content-header h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.content-meta {
  color: #7f8c8d;
  font-size: 14px;
}

.content-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  font-size: 14px;
  color: #2c3e50;
}

.guidance-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.guidance-card {
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.guidance-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.guidance-header {
  margin-bottom: 15px;
}

.guidance-header h3 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.guidance-meta {
  color: #7f8c8d;
  font-size: 14px;
}

.guidance-preview {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 15px;
  color: #2c3e50;
}

/* 预览对话框样式 */
.preview-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.preview-modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.preview-header h3 {
  margin: 0;
  color: #2c3e50;
}

.preview-header .close-btn {
  background: none;
  border: none;
  font-size: 28px;
  color: #7f8c8d;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  line-height: 30px;
  transition: color 0.3s;
}

.preview-header .close-btn:hover {
  color: #e74c3c;
}

.preview-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
  background: #f8f9fa;
}

.preview-toolbar .checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #2c3e50;
}

.preview-toolbar .checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.preview-toolbar .btn-danger {
  padding: 8px 16px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.preview-toolbar .btn-danger:hover:not(:disabled) {
  background: #c0392b;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(231, 76, 60, 0.3);
}

.preview-toolbar .btn-danger:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  opacity: 0.6;
}

.preview-content-wrapper {
  flex: 1;
  overflow-y: auto;
}

.preview-content {
  padding: 20px;
  color: #2c3e50;
  line-height: 1.6;
}

.preview-item-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 15px 0;
  width: 100%;
}

.preview-checkbox-label {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  margin: 0;
  padding: 0;
}

.preview-checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  margin: 0;
  padding: 0;
  flex-shrink: 0;
}

.preview-content .audio-embed,
.preview-content .courseware-link {
  flex: 1;
  margin: 0;
  min-width: 0;
}

.preview-content .audio-embed {
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #3498db;
  gap: 15px;
  min-height: 80px;
}

.preview-content .audio-embed .audio-content {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.preview-content .audio-embed .audio-icon {
  font-size: 28px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8f4fe;
  border-radius: 8px;
}

.preview-content .audio-embed audio {
  width: 100%;
  max-width: 500px;
  height: 40px;
}

.preview-content .audio-embed .audio-meta {
  margin-top: 8px;
  font-size: 12px;
  color: #7f8c8d;
}

.preview-content .courseware-link {
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #2ecc71;
  gap: 15px;
  min-height: 70px;
}

.preview-content .courseware-link .file-content {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
  text-decoration: none;
  color: #2c3e50;
}

.preview-content .courseware-link .file-icon {
  font-size: 32px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8f8f0;
  border-radius: 8px;
}

.preview-content .courseware-link .file-name {
  font-weight: bold;
  font-size: 14px;
  color: #2c3e50;
  word-break: break-all;
  margin-bottom: 4px;
}

.preview-content .courseware-link .file-meta {
  font-size: 12px;
  color: #7f8c8d;
}

.preview-content .delete-btn {
  display: flex !important; /* 预览模式下显示删除按钮 */
  visibility: visible !important;
}

.preview-footer {
  padding: 20px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  justify-content: flex-end;
}

/* 音频嵌入样式 */
.rich-editor .audio-embed {
  display: flex !important;
  align-items: center !important;
  justify-content: flex-start !important;
  margin: 12px 0 !important;
  padding: 12px 15px !important;
  background: #ffffff !important;
  border-radius: 8px !important;
  border: 2px solid #e0e0e0 !important;
  border-left: 4px solid #3498db !important;
  gap: 10px !important;
  min-height: 50px !important;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08) !important;
  transition: all 0.3s !important;
  position: relative !important;
  flex-wrap: nowrap !important;
  width: 100% !important;
  box-sizing: border-box !important;
}

.rich-editor .audio-embed:hover {
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.2) !important;
  border-color: #3498db !important;
  background: #f8fbff !important;
}

.rich-editor .audio-embed .audio-content {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
  flex-wrap: nowrap;
  overflow: visible;
  pointer-events: none;
}

.rich-editor .audio-embed .audio-content * {
  pointer-events: auto;
}

.rich-editor .audio-embed .audio-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
  flex-wrap: nowrap;
  overflow: visible;
}

.rich-editor .audio-embed audio {
  width: auto;
  min-width: 120px;
  max-width: 250px;
  height: 32px;
  flex-shrink: 1;
}

.rich-editor .audio-embed .audio-meta {
  font-size: 12px;
  color: #7f8c8d;
  white-space: nowrap;
  flex-shrink: 0;
}

/* 课件链接样式 */
.rich-editor .courseware-link {
  display: flex !important;
  align-items: center !important;
  justify-content: flex-start !important;
  margin: 12px 0 !important;
  padding: 12px 15px !important;
  background: #ffffff !important;
  border-radius: 8px !important;
  border: 2px solid #e0e0e0 !important;
  border-left: 4px solid #2ecc71 !important;
  gap: 10px !important;
  min-height: 50px !important;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08) !important;
  transition: all 0.3s !important;
  position: relative !important;
  flex-wrap: nowrap !important;
  width: 100% !important;
  box-sizing: border-box !important;
}

.rich-editor .courseware-link:hover {
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.2) !important;
  border-color: #2ecc71 !important;
  background: #f8fff9 !important;
}

.rich-editor .courseware-link .file-content {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
  text-decoration: none;
  color: #2c3e50;
  flex-wrap: nowrap;
  overflow: visible;
  pointer-events: auto;
}

.rich-editor .courseware-link .file-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
  flex-wrap: nowrap;
  overflow: visible;
}

.rich-editor .courseware-link .file-name {
  font-weight: bold;
  font-size: 14px;
  color: #2c3e50;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 180px;
  flex-shrink: 1;
}

.rich-editor .courseware-link .file-meta {
  font-size: 12px;
  color: #7f8c8d;
  white-space: nowrap;
  flex-shrink: 0;
}

/* 删除按钮样式 */
.rich-editor .delete-btn {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%) !important;
  color: white !important;
  border: none !important;
  border-radius: 8px !important;
  width: 32px !important;
  height: 32px !important;
  min-width: 32px !important;
  min-height: 32px !important;
  cursor: pointer !important;
  font-size: 18px !important;
  line-height: 1 !important;
  flex-shrink: 0 !important;
  transition: all 0.3s ease !important;
  opacity: 1 !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  font-weight: bold !important;
  padding: 0 !important;
  margin-left: auto !important;
  position: relative !important;
  z-index: 1000 !important;
  box-shadow: 0 2px 6px rgba(231, 76, 60, 0.3) !important;
  pointer-events: auto !important;
  user-select: none !important;
}

.rich-editor .delete-btn:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93226 100%) !important;
  transform: scale(1.1) translateY(-1px) !important;
  opacity: 1 !important;
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.5) !important;
}

.rich-editor .delete-btn:active {
  transform: scale(1.05) translateY(0) !important;
  box-shadow: 0 2px 6px rgba(231, 76, 60, 0.4) !important;
}

.rich-editor .editable-item:hover .delete-btn {
  opacity: 1 !important;
}

/* 确保删除按钮始终可见 */
.rich-editor .audio-embed .delete-btn,
.rich-editor .courseware-link .delete-btn {
  visibility: visible !important;
  display: flex !important;
  opacity: 1 !important;
  position: relative !important;
  z-index: 100 !important;
}
</style>

