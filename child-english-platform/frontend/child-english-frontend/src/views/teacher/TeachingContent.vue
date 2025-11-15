<template>
  <div class="teaching-content">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📝 教学内容</h1>
    </div>

    <!-- 标签页 -->
    <div class="tabs">
      <button
        :class="['tab-btn', { active: activeTab === 'courseware' }]"
        @click="activeTab = 'courseware'"
      >
        📄 课件管理
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'picturebook' }]"
        @click="activeTab = 'picturebook'"
      >
        📚 绘本管理
      </button>
      <button
        :class="['tab-btn', { active: activeTab === 'recommend' }]"
        @click="activeTab = 'recommend'"
      >
        ⭐ 每日推荐
      </button>
    </div>

    <!-- 课件管理 -->
    <div v-if="activeTab === 'courseware'" class="tab-content">
      <div class="section-header">
        <h2>课件上传下载</h2>
        <div class="header-actions">
          <button class="btn-primary" @click="showUploadDialog = true">
            📤 上传课件
          </button>
          <button class="btn-secondary" @click="showBatchPanel = !showBatchPanel">
            📋 批量操作
          </button>
        </div>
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
              全选课件库
            </label>
          </div>
          <button class="btn-primary" @click="batchPush">
            🚀 一键推送
          </button>
        </div>
      </div>

      <!-- 课件列表 -->
      <div class="content-list">
        <div class="content-card" v-for="courseware in coursewares" :key="courseware.id">
          <div class="content-header">
            <h3>{{ courseware.title }}</h3>
            <span class="content-meta">
              大小: {{ courseware.size }} | 上传时间: {{ courseware.uploadTime }}
            </span>
          </div>
          <div class="content-actions">
            <label class="checkbox-label">
              <input type="checkbox" v-model="courseware.selected" />
              选择
            </label>
            <button class="btn-secondary" @click="downloadCourseware(courseware)">
              ⬇️ 下载
            </button>
            <button class="btn-secondary" @click="previewCourseware(courseware)">
              👁️ 预览
            </button>
            <button class="btn-danger" @click="deleteCourseware(courseware)">
              🗑️ 删除
            </button>
          </div>
        </div>
        <div v-if="coursewares.length === 0" class="empty-state">
          <p>暂无课件，请上传课件</p>
        </div>
      </div>
    </div>

    <!-- 绘本管理 -->
    <div v-if="activeTab === 'picturebook'" class="tab-content">
      <div class="section-header">
        <h2>绘本管理</h2>
        <div class="header-actions">
          <button class="btn-primary" @click="showUploadDialog = true">
            📤 上传绘本
          </button>
          <button class="btn-secondary" @click="showBatchPanel = !showBatchPanel">
            📋 批量操作
          </button>
        </div>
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
              全选绘本库
            </label>
          </div>
          <button class="btn-primary" @click="batchPush">
            🚀 一键推送
          </button>
        </div>
      </div>

      <!-- 绘本列表 -->
      <div class="content-list">
        <div class="content-card" v-for="book in picturebooks" :key="book.id">
          <div class="content-header">
            <h3>{{ book.title }}</h3>
            <span class="content-meta">
              作者: {{ book.author }} | 难度: {{ book.level }} | 上传时间: {{ book.uploadTime }}
            </span>
          </div>
          <div class="content-actions">
            <label class="checkbox-label">
              <input type="checkbox" v-model="book.selected" />
              选择
            </label>
            <button class="btn-secondary" @click="downloadPicturebook(book)">
              ⬇️ 下载
            </button>
            <button class="btn-secondary" @click="previewPicturebook(book)">
              👁️ 预览
            </button>
            <button class="btn-danger" @click="deletePicturebook(book)">
              🗑️ 删除
            </button>
          </div>
        </div>
        <div v-if="picturebooks.length === 0" class="empty-state">
          <p>暂无绘本，请上传绘本</p>
        </div>
      </div>
    </div>

    <!-- 每日推荐 -->
    <div v-if="activeTab === 'recommend'" class="tab-content">
      <div class="section-header">
        <h2>每日课件或英语绘本推荐</h2>
        <div class="header-actions">
          <button class="btn-secondary" @click="showBatchPanel = !showBatchPanel">
            📋 批量操作
          </button>
        </div>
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
          <button class="btn-primary" @click="batchPush">
            🚀 一键推送
          </button>
        </div>
      </div>

      <!-- 推荐内容选择 -->
      <div class="recommend-section">
        <div class="recommend-type-selector">
          <button
            :class="['type-btn', { active: recommendType === 'courseware' }]"
            @click="recommendType = 'courseware'"
          >
            📄 课件推荐
          </button>
          <button
            :class="['type-btn', { active: recommendType === 'picturebook' }]"
            @click="recommendType = 'picturebook'"
          >
            📚 绘本推荐
          </button>
        </div>

        <div class="recommend-content">
          <div v-if="recommendType === 'courseware'" class="content-list">
            <div class="content-card" v-for="courseware in coursewares" :key="courseware.id">
              <div class="content-header">
                <h3>{{ courseware.title }}</h3>
                <span class="content-meta">大小: {{ courseware.size }}</span>
              </div>
              <div class="content-actions">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="courseware.selected" />
                  推荐
                </label>
              </div>
            </div>
          </div>

          <div v-if="recommendType === 'picturebook'" class="content-list">
            <div class="content-card" v-for="book in picturebooks" :key="book.id">
              <div class="content-header">
                <h3>{{ book.title }}</h3>
                <span class="content-meta">作者: {{ book.author }} | 难度: {{ book.level }}</span>
              </div>
              <div class="content-actions">
                <label class="checkbox-label">
                  <input type="checkbox" v-model="book.selected" />
                  推荐
                </label>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 上传对话框 -->
    <div v-if="showUploadDialog" class="modal-overlay" @click="showUploadDialog = false">
      <div class="modal-content" @click.stop>
        <h3>上传{{ activeTab === 'courseware' ? '课件' : '绘本' }}</h3>
        <p class="hint">支持大文件上传，请使用大文件上传组件</p>
        <button class="btn-primary" @click="openBigFileUpload">
          使用大文件上传
        </button>
        <button class="btn-secondary" @click="showUploadDialog = false">
          取消
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TeachingContent',
  data() {
    return {
      activeTab: 'courseware',
      showBatchPanel: false,
      showUploadDialog: false,
      batchSelectedClass: '',
      selectAll: false,
      recommendType: 'courseware',
      classes: [
        { id: 1, name: '幼儿英语启蒙班' },
        { id: 2, name: '少儿英语基础班' },
        { id: 3, name: '少儿英语进阶班' }
      ],
      coursewares: [
        { id: 1, title: '基础单词课件', size: '15.2MB', uploadTime: '2024-01-15', selected: false },
        { id: 2, title: '语法练习课件', size: '22.8MB', uploadTime: '2024-01-16', selected: false },
        { id: 3, title: '听力训练课件', size: '18.5MB', uploadTime: '2024-01-17', selected: false }
      ],
      picturebooks: [
        { id: 1, title: 'The Very Hungry Caterpillar', author: 'Eric Carle', level: '初级', uploadTime: '2024-01-15', selected: false },
        { id: 2, title: 'Where the Wild Things Are', author: 'Maurice Sendak', level: '中级', uploadTime: '2024-01-16', selected: false },
        { id: 3, title: 'Goodnight Moon', author: 'Margaret Wise Brown', level: '初级', uploadTime: '2024-01-17', selected: false }
      ]
    };
  },
  methods: {
    goBack() {
      this.$router.push('/');
    },
    toggleSelectAll() {
      const items = this.activeTab === 'courseware' ? this.coursewares : 
                   this.activeTab === 'picturebook' ? this.picturebooks : [];
      items.forEach(item => {
        item.selected = this.selectAll;
      });
    },
    batchPush() {
      const items = this.activeTab === 'courseware' ? this.coursewares : 
                   this.activeTab === 'picturebook' ? this.picturebooks : [];
      const selected = items.filter(item => item.selected);
      const className = this.batchSelectedClass ? 
        this.classes.find(c => c.id === this.batchSelectedClass)?.name : '全部班级';
      alert(`将向${className}推送${selected.length}个${this.activeTab === 'courseware' ? '课件' : '绘本'}`);
    },
    downloadCourseware(courseware) {
      alert(`下载课件: ${courseware.title}`);
    },
    previewCourseware(courseware) {
      alert(`预览课件: ${courseware.title}`);
    },
    deleteCourseware(courseware) {
      if (confirm(`确定要删除课件 "${courseware.title}" 吗？`)) {
        alert('删除功能待实现');
      }
    },
    downloadPicturebook(book) {
      alert(`下载绘本: ${book.title}`);
    },
    previewPicturebook(book) {
      alert(`预览绘本: ${book.title}`);
    },
    deletePicturebook(book) {
      if (confirm(`确定要删除绘本 "${book.title}" 吗？`)) {
        alert('删除功能待实现');
      }
    },
    openBigFileUpload() {
      // 跳转到大文件上传组件或打开大文件上传对话框
      alert('打开大文件上传组件');
    }
  }
};
</script>

<style scoped>
.teaching-content {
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
}

.tab-btn {
  flex: 1;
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

.btn-danger {
  padding: 8px 16px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-danger:hover {
  background: #c0392b;
}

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

.class-select {
  padding: 8px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
}

.checkbox-group label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: bold;
  color: #2c3e50;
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
  flex-wrap: wrap;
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

.recommend-section {
  margin-top: 20px;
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

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-state p {
  font-size: 18px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 30px;
  border-radius: 12px;
  max-width: 500px;
  width: 90%;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.modal-content h3 {
  margin: 0 0 15px 0;
  color: #2c3e50;
}

.modal-content .hint {
  color: #7f8c8d;
  margin-bottom: 20px;
}

.modal-content button {
  margin-right: 10px;
  margin-top: 10px;
}
</style>

