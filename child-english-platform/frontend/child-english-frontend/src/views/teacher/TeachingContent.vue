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

      <!-- 课件卡片列表 -->
      <div class="content-list" v-if="coursewares.length > 0">
        <div class="content-card" v-for="courseware in coursewares" :key="courseware.id || courseware.fileName">
          <div class="content-header">
            <h3>{{ courseware.displayName || courseware.name || courseware.originalName || courseware.fileName }}</h3>
            <span class="content-meta">
              大小: {{ formatFileSize(courseware.size) }} | 上传时间: {{ formatDate(courseware.uploadTime) }}
              <span class="review-status" :class="getReviewStatusClass(courseware.reviewStatus)">
                {{ getReviewStatusText(courseware.reviewStatus) }}
              </span>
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
            <button 
              class="btn-danger" 
              @click="deleteCourseware(courseware)"
              :disabled="(courseware.reviewStatus !== 0 && courseware.reviewStatus !== null && courseware.reviewStatus !== undefined)"
              :title="(courseware.reviewStatus === 0 || courseware.reviewStatus === null || courseware.reviewStatus === undefined) ? '删除' : '已审核的文件不能删除'">
              🗑️ 删除
            </button>
          </div>
        </div>
      </div>
      <div v-if="coursewares.length === 0 && !loadingCoursewares" class="empty-state">
        <p>暂无课件，请上传课件</p>
      </div>
      <div v-if="loadingCoursewares" class="loading-state">
        <p>加载中...</p>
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

      <!-- 绘本卡片列表 -->
      <div class="content-list" v-if="picturebooks.length > 0">
        <div class="content-card" v-for="book in picturebooks" :key="book.id || book.fileName">
          <div class="content-header">
            <h3>{{ book.displayName || book.name || book.originalName || book.fileName }}</h3>
            <span class="content-meta">
              大小: {{ formatFileSize(book.size) }} | 上传时间: {{ formatDate(book.uploadTime) }}
              <span class="review-status" :class="getReviewStatusClass(book.reviewStatus)">
                {{ getReviewStatusText(book.reviewStatus) }}
              </span>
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
            <button 
              class="btn-danger" 
              @click="deletePicturebook(book)"
              :disabled="(book.reviewStatus !== 0 && book.reviewStatus !== null && book.reviewStatus !== undefined)"
              :title="(book.reviewStatus === 0 || book.reviewStatus === null || book.reviewStatus === undefined) ? '删除' : '已审核的文件不能删除'">
              🗑️ 删除
            </button>
          </div>
        </div>
      </div>
      <div v-if="picturebooks.length === 0 && !loadingPicturebooks" class="empty-state">
        <p>暂无绘本，请上传绘本</p>
      </div>
      <div v-if="loadingPicturebooks" class="loading-state">
        <p>加载中...</p>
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
                <h3>{{ courseware.displayName || courseware.name || courseware.originalName || courseware.fileName }}</h3>
                <span class="content-meta">大小: {{ formatFileSize(courseware.size) }} | 上传时间: {{ formatDate(courseware.uploadTime) }}</span>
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
                <h3>{{ book.displayName || book.name || book.originalName || book.fileName }}</h3>
                <span class="content-meta">大小: {{ formatFileSize(book.size) }} | 上传时间: {{ formatDate(book.uploadTime) }}</span>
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

    <!-- 上传对话框 - 集成大文件上传组件 -->
    <div v-if="showUploadDialog" class="modal-overlay" @click="showUploadDialog = false">
      <div class="modal-content upload-modal" @click.stop>
        <div class="modal-header">
          <h3>上传{{ activeTab === 'courseware' ? '课件' : '绘本' }}</h3>
          <button class="modal-close" @click="showUploadDialog = false">×</button>
        </div>
        <div class="modal-body">
          <BigFileUpload
            :max-file-size="2048"
            :chunk-size="5"
            :multiple="true"
            :concurrent-uploads="3"
            :file-type="activeTab === 'courseware' ? 'courseware' : (activeTab === 'picturebook' ? 'picturebook' : null)"
            @upload-completed="handleUploadCompleted"
            @upload-error="handleUploadError"
            @upload-all-completed="handleUploadAllCompleted"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import BigFileUpload from '@/components/BigFileUpload.vue';
import { fileService } from '@/services/fileService';

export default {
  name: 'TeachingContent',
  components: {
    BigFileUpload
  },
  data() {
    return {
      activeTab: 'courseware',
      showBatchPanel: false,
      showUploadDialog: false,
      batchSelectedClass: '',
      selectAll: false,
      recommendType: 'courseware',
      loadingCoursewares: false,
      loadingPicturebooks: false,
      classes: [
        { id: 1, name: '幼儿英语启蒙班' },
        { id: 2, name: '少儿英语基础班' },
        { id: 3, name: '少儿英语进阶班' }
      ],
      coursewares: [],
      picturebooks: []
    };
  },
  watch: {
    activeTab(newTab) {
      // 切换标签页时重新加载文件列表
      if (newTab === 'courseware') {
        this.loadCoursewares();
      } else if (newTab === 'picturebook') {
        this.loadPicturebooks();
      }
    }
  },
  mounted() {
    // 初始化加载文件列表
    this.loadCoursewares();
    this.loadPicturebooks();
  },
  methods: {
    // 加载课件列表
    async loadCoursewares() {
      this.loadingCoursewares = true;
      try {
        console.log('开始加载课件列表，参数: { type: "courseware" }');
        const response = await fileService.getFileList({ type: 'courseware' });
        console.log('课件列表API完整响应:', JSON.stringify(response, null, 2));
        
        // 处理响应数据 - API拦截器返回的是response.data，即后端R对象的JSON
        let fileList = [];
        
        if (response) {
          // 检查是否是标准的R格式响应 {code, message, data}
          if (response.code === 200 && response.data) {
            fileList = Array.isArray(response.data) ? response.data : [];
            console.log('从response.data获取文件列表，数量:', fileList.length);
          } 
          // 如果直接是数组（不应该发生，但兼容处理）
          else if (Array.isArray(response)) {
            fileList = response;
            console.log('响应直接是数组，数量:', fileList.length);
          }
          // 如果data字段存在但不是标准格式
          else if (response.data && Array.isArray(response.data)) {
            fileList = response.data;
            console.log('从response.data（非标准格式）获取文件列表，数量:', fileList.length);
          } else {
            console.warn('无法解析响应数据，响应结构:', response);
          }
        }
        
        console.log('解析后的文件列表:', fileList);
        
        this.coursewares = fileList.map(file => {
          const fileItem = {
            ...file,
            id: file.id || file.fileName,
            // 优先使用 originalName，然后是 name，最后是 fileName
            name: file.originalName || file.name || file.fileName,
            // 保存原始文件名用于显示
            displayName: file.originalName || file.name || file.fileName,
            selected: false,
            downloading: false,
            paused: false,
            completed: false,
            progress: 0
          };
          console.log('处理文件项:', fileItem);
          return fileItem;
        });
        
        console.log('最终课件列表，数量:', this.coursewares.length, '列表:', this.coursewares);
        
        if (this.coursewares.length === 0) {
          console.warn('课件列表为空，可能的原因：1. 没有上传文件 2. 文件类型不匹配 3. 后端筛选逻辑问题');
        }
      } catch (error) {
        console.error('加载课件列表失败:', error);
        console.error('错误详情:', error.response || error.message);
        this.$message?.error('加载课件列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loadingCoursewares = false;
      }
    },

    // 加载绘本列表
    async loadPicturebooks() {
      this.loadingPicturebooks = true;
      try {
        const response = await fileService.getFileList({ type: 'picturebook' });
        console.log('绘本列表API响应:', response);
        
        // 处理响应数据 - API拦截器已经返回了response.data
        let fileList = [];
        if (response && response.code === 200 && response.data) {
          fileList = response.data;
        } else if (Array.isArray(response)) {
          // 如果直接返回数组
          fileList = response;
        } else if (response && response.data && Array.isArray(response.data)) {
          fileList = response.data;
        }
        
        this.picturebooks = fileList.map(file => ({
          ...file,
          id: file.id || file.fileName,
          // 优先使用 originalName，然后是 name，最后是 fileName
          name: file.originalName || file.name || file.fileName,
          displayName: file.originalName || file.name || file.fileName,
          selected: false,
          downloading: false,
          paused: false,
          completed: false,
          progress: 0
        }));
        
        console.log('处理后的绘本列表:', this.picturebooks);
      } catch (error) {
        console.error('加载绘本列表失败:', error);
        this.$message?.error('加载绘本列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loadingPicturebooks = false;
      }
    },

    // 上传完成回调
    handleUploadCompleted(fileItem) {
      console.log('文件上传完成:', fileItem);
      this.$message?.success(`文件 "${fileItem.name}" 上传成功`);
      
      // 延迟一下再刷新列表，确保后端文件已保存
      setTimeout(() => {
        // 重新加载文件列表
        if (this.activeTab === 'courseware') {
          this.loadCoursewares();
        } else if (this.activeTab === 'picturebook') {
          this.loadPicturebooks();
        }
      }, 500);
    },

    // 上传错误回调
    handleUploadError(fileItem, error) {
      console.error('文件上传失败:', error);
      this.$message?.error(`文件 "${fileItem.name}" 上传失败: ${error.message || '未知错误'}`);
    },

    // 所有文件上传完成回调
    handleUploadAllCompleted() {
      console.log('所有文件上传完成，准备刷新列表');
      
      // 关闭上传对话框
      this.showUploadDialog = false;
      
      // 延迟刷新文件列表，确保后端文件已保存
      setTimeout(() => {
        console.log('开始刷新文件列表，当前标签页:', this.activeTab);
        if (this.activeTab === 'courseware') {
          this.loadCoursewares();
        } else if (this.activeTab === 'picturebook') {
          this.loadPicturebooks();
        }
      }, 1000);
    },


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
      this.$message?.info(`将向${className}推送${selected.length}个${this.activeTab === 'courseware' ? '课件' : '绘本'}`);
    },

    // 下载课件
    async downloadCourseware(courseware) {
      try {
        const fileName = courseware.fileName || courseware.name;
        if (!fileName) {
          this.$message?.error('文件名不存在');
          return;
        }

        // 使用大文件下载服务
        console.log('开始下载课件:', fileName, '原始文件名:', courseware.displayName || courseware.name);
        await fileService.downloadLargeFile(fileName, {
          onProgress: (progress) => {
            courseware.progress = progress;
            courseware.downloading = true;
          },
          onSuccess: (blob) => {
            console.log('下载成功，Blob大小:', blob.size, 'bytes');
            if (!blob || blob.size === 0) {
              console.error('下载的文件为空！');
              this.$message?.error('下载的文件为空，请检查文件是否上传成功');
              courseware.downloading = false;
              return;
            }
            
            // 创建下载链接，使用原始文件名
            const downloadName = courseware.displayName || courseware.name || fileName;
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = downloadName;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);

            courseware.downloading = false;
            courseware.completed = true;
            this.$message?.success(`课件 "${downloadName}" 下载完成`);
          },
          onError: (error) => {
            console.error('下载失败:', error);
            courseware.downloading = false;
            this.$message?.error(`课件 "${fileName}" 下载失败: ${error.message}`);
          }
        });
      } catch (error) {
        console.error('下载课件失败:', error);
        this.$message?.error(`下载课件失败: ${error.message || '未知错误'}`);
      }
    },

    // 预览课件
    previewCourseware(courseware) {
      const fileName = courseware.fileName || courseware.name;
      if (!fileName) {
        this.$message?.error('文件名不存在');
        return;
      }

      // 使用前端预览页面
      const previewUrl = `/file/preview/${encodeURIComponent(fileName)}`;
      console.log('打开预览:', previewUrl, '文件名:', fileName);
      window.open(previewUrl, '_blank');
    },

    // 删除课件
    async deleteCourseware(courseware) {
      const fileName = courseware.fileName || courseware.name;
      if (!fileName) {
        this.$message?.error('文件名不存在');
        return;
      }

      // 检查审核状态，只有待审核状态才能删除
      if (courseware.reviewStatus !== 0 && courseware.reviewStatus !== null && courseware.reviewStatus !== undefined) {
        this.$message?.warning('已审核的文件不能删除');
        return;
      }

      if (confirm(`确定要删除课件 "${fileName}" 吗？`)) {
        try {
          await fileService.deleteFile(fileName);
          this.$message?.success(`课件 "${fileName}" 删除成功`);
          // 重新加载列表
          this.loadCoursewares();
        } catch (error) {
          console.error('删除课件失败:', error);
          this.$message?.error(`删除课件失败: ${error.message || '未知错误'}`);
        }
      }
    },

    // 下载绘本
    async downloadPicturebook(book) {
      try {
        const fileName = book.fileName || book.name;
        if (!fileName) {
          this.$message?.error('文件名不存在');
          return;
        }

        // 使用大文件下载服务
        await fileService.downloadLargeFile(fileName, {
          onProgress: (progress) => {
            book.progress = progress;
            book.downloading = true;
          },
          onSuccess: (blob) => {
            // 创建下载链接，使用原始文件名
            const downloadName = book.displayName || book.name || fileName;
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = downloadName;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);

            book.downloading = false;
            book.completed = true;
            this.$message?.success(`绘本 "${downloadName}" 下载完成`);
          },
          onError: (error) => {
            book.downloading = false;
            const displayName = book.displayName || book.name || fileName;
            this.$message?.error(`绘本 "${displayName}" 下载失败: ${error.message}`);
          }
        });
      } catch (error) {
        console.error('下载绘本失败:', error);
        this.$message?.error(`下载绘本失败: ${error.message || '未知错误'}`);
      }
    },

    // 预览绘本
    previewPicturebook(book) {
      const fileName = book.fileName || book.name;
      if (!fileName) {
        this.$message?.error('文件名不存在');
        return;
      }

      // 使用前端预览页面
      const previewUrl = `/file/preview/${encodeURIComponent(fileName)}`;
      console.log('打开预览:', previewUrl, '文件名:', fileName);
      window.open(previewUrl, '_blank');
    },

    // 删除绘本
    async deletePicturebook(book) {
      const fileName = book.fileName || book.name;
      if (!fileName) {
        this.$message?.error('文件名不存在');
        return;
      }

      // 检查审核状态，只有待审核状态才能删除
      if (book.reviewStatus !== 0 && book.reviewStatus !== null && book.reviewStatus !== undefined) {
        this.$message?.warning('已审核的文件不能删除');
        return;
      }

      if (confirm(`确定要删除绘本 "${fileName}" 吗？`)) {
        try {
          await fileService.deleteFile(fileName);
          this.$message?.success(`绘本 "${fileName}" 删除成功`);
          // 重新加载列表
          this.loadPicturebooks();
        } catch (error) {
          console.error('删除绘本失败:', error);
          this.$message?.error(`删除绘本失败: ${error.message || '未知错误'}`);
        }
      }
    },

    // 格式化文件大小
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    },

    // 格式化日期
    formatDate(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
    },

    // 获取审核状态文本
    getReviewStatusText(reviewStatus) {
      if (reviewStatus === null || reviewStatus === undefined || reviewStatus === 0) {
        return '审核中';
      } else if (reviewStatus === 1) {
        return '已通过';
      } else if (reviewStatus === 2) {
        return '已拒绝';
      }
      return '未知';
    },

    // 获取审核状态样式类
    getReviewStatusClass(reviewStatus) {
      if (reviewStatus === null || reviewStatus === undefined || reviewStatus === 0) {
        return 'status-pending';
      } else if (reviewStatus === 1) {
        return 'status-approved';
      } else if (reviewStatus === 2) {
        return 'status-rejected';
      }
      return '';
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

.upload-modal {
  max-width: 900px;
  width: 95%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
  margin-bottom: 20px;
}

.modal-header h3 {
  margin: 0;
  color: #2c3e50;
}

.modal-close {
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s;
}

.modal-close:hover {
  background: #f0f0f0;
  color: #333;
}

.modal-body {
  padding: 0;
}

.loading-state {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.loading-state p {
  font-size: 18px;
}

/* 审核状态样式 */
.review-status {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  margin-left: 10px;
}

.review-status.status-pending {
  background: #fff3cd;
  color: #856404;
  border: 1px solid #ffc107;
}

.review-status.status-approved {
  background: #d4edda;
  color: #155724;
  border: 1px solid #28a745;
}

.review-status.status-rejected {
  background: #f8d7da;
  color: #721c24;
  border: 1px solid #dc3545;
}

.btn-danger:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #95a5a6;
}
</style>

