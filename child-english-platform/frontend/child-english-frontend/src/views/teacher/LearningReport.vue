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
      <button
        :class="['tab-btn', { active: activeTab === 'analysis' }]"
        @click="activeTab = 'analysis'"
      >
        🔍 学习记录分析
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'guidance' }]"
        @click="activeTab = 'guidance'"
      >
        ✍️ 个性化指导
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'push' }]"
        @click="activeTab = 'push'"
      >
        📤 推送推荐
      </button>
    </div>

    <!-- 数据仪表盘 -->
    <div v-if="activeTab === 'dashboard'" class="tab-content">
      <div class="section-header">
        <h2>学生学习报告 - 数据仪表盘</h2>
        <select v-model="selectedClass" class="class-select">
          <option value="">全部班级</option>
          <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
            {{ classItem.name }}
          </option>
        </select>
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
          <div class="chart-placeholder">
            <p>📊 图表区域（待实现）</p>
          </div>
        </div>
        <div class="chart-card">
          <h3>学习时长分布</h3>
          <div class="chart-placeholder">
            <p>📊 图表区域（待实现）</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 学习记录分析 -->
    <div v-if="activeTab === 'analysis'" class="tab-content">
      <div class="section-header">
        <h2>分析学习记录</h2>
        <div class="header-actions">
          <select v-model="analysisClass" class="class-select">
            <option value="">全部班级</option>
            <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
              {{ classItem.name }}
            </option>
          </select>
          <button class="btn-primary" @click="generateAnalysis">
            🔄 生成分析报告
          </button>
        </div>
      </div>

      <div class="analysis-content">
        <div class="analysis-section">
          <h3>学习记录详情</h3>
          <div class="record-table">
            <table>
              <thead>
                <tr>
                  <th>学生姓名</th>
                  <th>学习内容</th>
                  <th>学习时长</th>
                  <th>完成度</th>
                  <th>学习时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="record in learningRecords" :key="record.id">
                  <td>{{ record.studentName }}</td>
                  <td>{{ record.content }}</td>
                  <td>{{ record.duration }}</td>
                  <td>
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: record.completion + '%' }"></div>
                      <span class="progress-text">{{ record.completion }}%</span>
                    </div>
                  </td>
                  <td>{{ record.studyTime }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="analysis-section">
          <h3>分析结果</h3>
          <div class="analysis-result">
            <p>{{ analysisResult || '点击"生成分析报告"按钮生成分析结果' }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 个性化指导 -->
    <div v-if="activeTab === 'guidance'" class="tab-content guidance-content">
      <div class="section-header">
        <h2>个性化指导面板</h2>
        <button class="btn-primary" @click="saveGuidance">
          💾 保存指导
        </button>
      </div>

      <div class="guidance-layout">
        <!-- 侧边栏：儿童列表和关键指标 -->
        <div class="sidebar">
          <h3>学生列表</h3>
          <div class="student-list">
            <div
              v-for="student in students"
              :key="student.id"
              :class="['student-item', { active: selectedStudent?.id === student.id }]"
              @click="selectStudent(student)"
            >
              <div class="student-name">{{ student.name }}</div>
              <div class="student-metrics">
                <div class="metric">
                  <span class="metric-label">进度:</span>
                  <span class="metric-value">{{ student.progress }}%</span>
                </div>
                <div class="metric">
                  <span class="metric-label">时长:</span>
                  <span class="metric-value">{{ student.studyTime }}</span>
                </div>
                <div class="metric">
                  <span class="metric-label">完成度:</span>
                  <span class="metric-value">{{ student.completion }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 主区域：富文本编辑器 -->
        <div class="main-editor">
          <div v-if="selectedStudent" class="editor-header">
            <h3>为 {{ selectedStudent.name }} 撰写指导</h3>
          </div>
          <div v-else class="editor-header">
            <h3>请从左侧选择学生</h3>
          </div>
          <div class="editor-toolbar">
            <button class="toolbar-btn" @click="insertVoice">🎤 插入语音</button>
            <button class="toolbar-btn" @click="insertLink">🔗 附加课件链接</button>
            <button class="toolbar-btn" @click="formatText('bold')">B</button>
            <button class="toolbar-btn" @click="formatText('italic')">I</button>
            <button class="toolbar-btn" @click="formatText('underline')">U</button>
          </div>
          <div
            class="rich-editor"
            contenteditable="true"
            v-html="editorContent"
            @input="updateEditorContent"
            placeholder="在此输入指导内容..."
          ></div>
          <div class="editor-footer">
            <button class="btn-secondary" @click="previewGuidance">👁️ 预览</button>
            <button class="btn-primary" @click="sendGuidance">📤 发送指导</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 推送推荐 -->
    <div v-if="activeTab === 'push'" class="tab-content">
      <div class="section-header">
        <h2>推送推荐</h2>
        <button class="btn-secondary" @click="showBatchPanel = !showBatchPanel">
          📋 批量操作
        </button>
      </div>

      <!-- 批量操作面板 -->
      <div v-if="showBatchPanel" class="batch-panel">
        <h3>批量操作面板</h3>
        <div class="batch-controls">
          <div class="filter-group">
            <label>按班级筛选：</label>
            <select v-model="batchSelectedClass" class="class-select">
              <option value="">全部班级</option>
              <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
                {{ classItem.name }}
              </option>
            </select>
          </div>
          <div class="checkbox-group">
            <label>
              <input type="checkbox" v-model="selectAll" @change="toggleSelectAll" />
              全选推荐内容
            </label>
          </div>
          <button class="btn-primary" @click="batchPushRecommend">
            🚀 一键推送
          </button>
        </div>
      </div>

      <!-- 推荐内容列表 -->
      <div class="recommend-list">
        <div class="recommend-type-selector">
          <button
            :class="['type-btn', { active: pushType === 'courseware' }]"
            @click="pushType = 'courseware'"
          >
            📄 课件推荐
          </button>
          <button
            :class="['type-btn', { active: pushType === 'picturebook' }]"
            @click="pushType = 'picturebook'"
          >
            📚 绘本推荐
          </button>
          <button
            :class="['type-btn', { active: pushType === 'guidance' }]"
            @click="pushType = 'guidance'"
          >
            ✍️ 学习指导
          </button>
        </div>

        <div class="push-content">
          <div v-if="pushType === 'courseware'" class="content-list">
            <div class="content-card" v-for="courseware in coursewares" :key="courseware.id">
              <div class="content-header">
                <h3>{{ courseware.title }}</h3>
                <span class="content-meta">大小: {{ courseware.size }}</span>
              </div>
              <div class="content-actions">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="courseware.selected" />
                  推送
                </label>
              </div>
            </div>
          </div>

          <div v-if="pushType === 'picturebook'" class="content-list">
            <div class="content-card" v-for="book in picturebooks" :key="book.id">
              <div class="content-header">
                <h3>{{ book.title }}</h3>
                <span class="content-meta">作者: {{ book.author }}</span>
              </div>
              <div class="content-actions">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="book.selected" />
                  推送
                </label>
              </div>
            </div>
          </div>

          <div v-if="pushType === 'guidance'" class="guidance-list">
            <div class="guidance-card" v-for="guidance in guidanceList" :key="guidance.id">
              <div class="guidance-header">
                <h3>{{ guidance.studentName }} - {{ guidance.title }}</h3>
                <span class="guidance-meta">创建时间: {{ guidance.createTime }}</span>
              </div>
              <div class="guidance-preview" v-html="guidance.preview"></div>
              <div class="content-actions">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="guidance.selected" />
                  推送
                </label>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LearningReport',
  data() {
    return {
      activeTab: 'dashboard',
      selectedClass: '',
      analysisClass: '',
      showBatchPanel: false,
      batchSelectedClass: '',
      selectAll: false,
      pushType: 'courseware',
      selectedStudent: null,
      editorContent: '',
      analysisResult: '',
      classes: [
        { id: 1, name: '幼儿英语启蒙班' },
        { id: 2, name: '少儿英语基础班' },
        { id: 3, name: '少儿英语进阶班' }
      ],
      classStats: {
        totalStudents: 45,
        avgProgress: 68,
        avgStudyTime: '2.5小时',
        completionRate: 75
      },
      students: [
        { id: 1, name: '小明', progress: 65, studyTime: '2小时', completion: 70 },
        { id: 2, name: '小红', progress: 80, studyTime: '3小时', completion: 85 },
        { id: 3, name: '小刚', progress: 45, studyTime: '1.5小时', completion: 50 }
      ],
      learningRecords: [
        { id: 1, studentName: '小明', content: '基础单词学习', duration: '30分钟', completion: 70, studyTime: '2024-01-15 10:00' },
        { id: 2, studentName: '小红', content: '绘本阅读', duration: '45分钟', completion: 85, studyTime: '2024-01-15 14:00' },
        { id: 3, studentName: '小刚', content: '听力训练', duration: '20分钟', completion: 50, studyTime: '2024-01-15 16:00' }
      ],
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
  methods: {
    goBack() {
      this.$router.push('/');
    },
    generateAnalysis() {
      this.analysisResult = '分析报告已生成：\n1. 整体学习进度良好\n2. 部分学生需要加强听力训练\n3. 建议增加互动性学习内容';
    },
    selectStudent(student) {
      this.selectedStudent = student;
      this.editorContent = `为 ${student.name} 撰写的学习指导...`;
    },
    updateEditorContent(event) {
      this.editorContent = event.target.innerHTML;
    },
    formatText(type) {
      document.execCommand(type, false, null);
    },
    insertVoice() {
      alert('插入语音功能待实现');
    },
    insertLink() {
      const link = prompt('请输入课件链接：');
      if (link) {
        document.execCommand('insertHTML', false, `<a href="${link}">课件链接</a>`);
      }
    },
    saveGuidance() {
      if (!this.selectedStudent) {
        alert('请先选择学生');
        return;
      }
      alert('指导内容已保存');
    },
    previewGuidance() {
      if (!this.selectedStudent) {
        alert('请先选择学生');
        return;
      }
      alert('预览功能待实现');
    },
    sendGuidance() {
      if (!this.selectedStudent) {
        alert('请先选择学生');
        return;
      }
      alert('指导已发送');
    },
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
      alert(`将向${className}推送${selected.length}个${this.pushType === 'courseware' ? '课件' : this.pushType === 'picturebook' ? '绘本' : '学习指导'}`);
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
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-card {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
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

/* 分析页面样式 */
.analysis-content {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.analysis-section h3 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.record-table {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

thead {
  background: #f8f9fa;
}

th, td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #e0e0e0;
}

th {
  font-weight: bold;
  color: #2c3e50;
}

.progress-bar {
  position: relative;
  width: 100px;
  height: 20px;
  background: #ecf0f1;
  border-radius: 10px;
  overflow: hidden;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #3498db, #2ecc71);
  transition: width 0.3s;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 12px;
  font-weight: bold;
  color: #2c3e50;
  z-index: 1;
}

.analysis-result {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #3498db;
  white-space: pre-line;
  color: #2c3e50;
}

/* 个性化指导页面样式 */
.guidance-content {
  padding: 0;
}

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
}

.student-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.student-item {
  background: white;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.student-item:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.student-item.active {
  border-color: #667eea;
  background: #e8f0fe;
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
  transition: all 0.3s;
}

.toolbar-btn:hover {
  background: #e9ecef;
}

.rich-editor {
  flex: 1;
  min-height: 400px;
  padding: 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  overflow-y: auto;
  outline: none;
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
</style>

