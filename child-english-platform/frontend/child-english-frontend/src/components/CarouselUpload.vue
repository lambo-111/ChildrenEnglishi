<template>
  <div class="carousel-upload">
    <div class="upload-header">
      <h2>🎠 轮播图管理</h2>
      <p class="upload-hint">管理首页轮播图，可以上传、编辑和删除</p>
    </div>

    <!-- 轮播图列表 -->
    <div class="slides-list-section">
      <div class="section-header">
        <h3>现有轮播图</h3>
        <button class="btn-add-new" @click="showAddForm">
          ➕ 添加新轮播图
        </button>
      </div>

      <div v-if="loading" class="loading-state">
        <p>加载中...</p>
      </div>

      <div v-else-if="slides.length === 0" class="empty-state">
        <p>暂无轮播图，点击"添加新轮播图"开始创建</p>
      </div>

      <div v-else class="slides-grid">
        <div 
          v-for="slide in slides" 
          :key="slide.id"
          class="slide-card"
        >
          <div class="slide-preview">
            <div 
              class="preview-image"
              :style="hasValidImage(slide.imageUrl) ? { backgroundImage: `url(${getImageUrl(slide.imageUrl)})` } : {}"
            >
              <div v-if="!hasValidImage(slide.imageUrl)" class="no-image">
                <span>📷</span>
                <p>无图片</p>
              </div>
              <div v-if="hasValidImage(slide.imageUrl)" class="image-overlay"></div>
            </div>
            <div class="slide-info">
              <h4 v-if="slide.title">{{ slide.title }}</h4>
              <p v-if="slide.subtitle" class="slide-subtitle">{{ slide.subtitle }}</p>
              <p v-if="!slide.title && !slide.subtitle" class="no-content">无标题和描述</p>
              <div class="slide-meta">
                <span>顺序: {{ slide.displayOrder || 0 }}</span>
                <span :class="slide.status === 1 ? 'status-active' : 'status-inactive'">
                  {{ slide.status === 1 ? '启用' : '禁用' }}
                </span>
              </div>
            </div>
          </div>
          <div class="slide-actions">
            <button class="btn-edit" @click="editSlide(slide)">
              ✏️ 编辑
            </button>
            <button class="btn-delete" @click="deleteSlide(slide.id)">
              🗑️ 删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 上传/编辑表单 -->
    <div v-if="showForm" class="upload-form-section">
      <div class="section-header">
        <h3>{{ editingSlide ? '编辑轮播图' : '添加新轮播图' }}</h3>
        <button class="btn-close-form" @click="closeForm">×</button>
      </div>

      <div class="upload-form">
        <div class="form-group">
          <label>标题（可选）</label>
          <input 
            type="text" 
            v-model="formData.title" 
            placeholder="输入标题"
            class="form-input"
          />
        </div>

        <div class="form-group">
          <label>描述（可选）</label>
          <textarea 
            v-model="formData.subtitle" 
            placeholder="输入描述"
            class="form-textarea"
            rows="3"
          ></textarea>
        </div>

        <div class="form-group">
          <label>轮播图片 <span class="required">*</span></label>
          <div 
            class="upload-area" 
            @drop="handleDrop"
            @dragover="handleDragOver"
            @dragleave="handleDragLeave"
            :class="{ 'drag-over': isDragOver }"
            @click="triggerFileInput"
          >
            <div v-if="!previewImage && !editingSlide?.imageUrl" class="upload-placeholder">
              <span class="upload-icon">📤</span>
              <p>点击或拖拽图片到此处上传</p>
              <p class="upload-hint-text">支持 JPG、PNG、GIF 格式，建议尺寸 1920x600</p>
            </div>
            <div v-else class="uploaded-preview">
              <img :src="previewImage || getImageUrl(editingSlide?.imageUrl)" alt="预览" />
              <button class="btn-remove-image" @click.stop="removeImage">🗑️ 删除</button>
            </div>
            <input 
              type="file" 
              ref="fileInput"
              accept="image/*"
              @change="handleFileSelect"
              style="display: none"
            />
          </div>
          <div v-if="uploading" class="upload-progress">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
            </div>
            <p>上传中... {{ uploadProgress }}%</p>
          </div>
          <p v-if="editingSlide && !selectedFile" class="form-hint">
            当前使用现有图片，如需更换请上传新图片
          </p>
        </div>

        <div class="form-group">
          <label>显示顺序</label>
          <input 
            type="number" 
            v-model.number="formData.displayOrder" 
            placeholder="数字越小越靠前"
            class="form-input"
            min="0"
          />
        </div>

        <div class="form-group">
          <label>状态</label>
          <select v-model.number="formData.status" class="form-input">
            <option :value="1">启用</option>
            <option :value="0">禁用</option>
          </select>
        </div>

        <div class="form-actions">
          <button class="btn-cancel" @click="closeForm">取消</button>
          <button 
            class="btn-submit" 
            @click="submitForm" 
            :disabled="uploading || (!selectedFile && !editingSlide)"
          >
            {{ uploading ? '上传中...' : (editingSlide ? '保存修改' : '上传轮播图') }}
          </button>
        </div>
      </div>
    </div>

    <!-- 成功提示 -->
    <div v-if="showSuccess" class="success-message">
      <span class="success-icon">✅</span>
      <span>{{ successMessage }}</span>
      <button class="btn-close-success" @click="showSuccess = false">×</button>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { showAlert, showConfirm } from '@/services/dialogService';

export default {
  name: 'CarouselUpload',
  data() {
    return {
      slides: [],
      loading: false,
      showForm: false,
      editingSlide: null,
      formData: {
        title: '',
        subtitle: '',
        displayOrder: 0,
        status: 1
      },
      selectedFile: null,
      previewImage: null,
      isDragOver: false,
      uploading: false,
      uploadProgress: 0,
      showSuccess: false,
      successMessage: '',
      // 默认轮播图文字列表
      defaultSlides: [
        {
          title: '让英语学习变得有趣而高效',
          subtitle: '智能语音识别 · 语言学协助工具 · 过关式游戏体验'
        },
        {
          title: '磨耳朵听力训练',
          subtitle: '通过听力训练提升英语语感，适合3-8岁孩子'
        },
        {
          title: '游戏化学习体验',
          subtitle: '在游戏中学习英语单词和语法，寓教于乐'
        },
        {
          title: '家长实时监控',
          subtitle: '实时查看孩子学习进度，零压力陪伴'
        }
      ]
    };
  },
  mounted() {
    this.loadSlides();
  },
  methods: {
    async loadSlides() {
      this.loading = true;
      try {
        const response = await childEnglishApi.getAllCarouselSlides();
        if (response && response.code === 200 && response.data) {
          this.slides = response.data;
        }
      } catch (error) {
        console.error('加载轮播图失败:', error);
      } finally {
        this.loading = false;
      }
    },
    showAddForm() {
      this.editingSlide = null;
      this.resetForm();
      this.showForm = true;
    },
    editSlide(slide) {
      this.editingSlide = slide;
      this.formData = {
        title: slide.title || '',
        subtitle: slide.subtitle || '',
        displayOrder: slide.displayOrder || 0,
        status: slide.status !== undefined ? slide.status : 1
      };
      this.selectedFile = null;
      this.previewImage = null;
      this.showForm = true;
    },
    closeForm() {
      this.showForm = false;
      this.editingSlide = null;
      this.resetForm();
    },
    async deleteSlide(id) {
      const ok = await showConfirm({
        title: '删除轮播图',
        message: '确定要删除这张轮播图吗？删除后无法恢复。',
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      });
      if (!ok) return;

      try {
        const response = await childEnglishApi.deleteCarouselSlide(id);
        if (response && response.code === 200) {
          this.successMessage = '轮播图删除成功！';
          this.showSuccess = true;
          this.loadSlides();
          window.dispatchEvent(new CustomEvent('carouselUpdated'));
          setTimeout(() => {
            this.showSuccess = false;
          }, 3000);
        } else {
          throw new Error(response?.message || '删除失败');
        }
      } catch (error) {
        console.error('删除失败:', error);
        showAlert({ title: '删除失败', message: '删除失败: ' + (error.message || '未知错误'), variant: 'error' });
      }
    },
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    handleFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.validateAndSetFile(file);
      }
      event.target.value = '';
    },
    handleDragOver(event) {
      event.preventDefault();
      this.isDragOver = true;
    },
    handleDragLeave(event) {
      event.preventDefault();
      this.isDragOver = false;
    },
    handleDrop(event) {
      event.preventDefault();
      this.isDragOver = false;
      
      const files = event.dataTransfer.files;
      if (files.length > 0) {
        const file = files[0];
        if (file.type.startsWith('image/')) {
          this.validateAndSetFile(file);
        } else {
          showAlert({ title: '提示', message: '请上传图片文件', variant: 'warning' });
        }
      }
    },
    validateAndSetFile(file) {
      if (!file.type.startsWith('image/')) {
        showAlert({ title: '提示', message: '请上传图片文件', variant: 'warning' });
        return;
      }

      if (file.size > 10 * 1024 * 1024) {
        showAlert({ title: '提示', message: '图片大小不能超过10MB', variant: 'warning' });
        return;
      }

      this.selectedFile = file;
      
      const reader = new FileReader();
      reader.onload = (e) => {
        this.previewImage = e.target.result;
      };
      reader.readAsDataURL(file);
    },
    removeImage() {
      this.selectedFile = null;
      this.previewImage = null;
    },
    // 获取一个不重复的默认文字
    getUnusedDefaultText() {
      // 获取已有轮播图中使用的title和subtitle组合
      const usedTexts = new Set();
      this.slides.forEach(slide => {
        if (slide.title && slide.subtitle) {
          usedTexts.add(`${slide.title}|${slide.subtitle}`);
        }
      });
      
      // 从默认列表中选择一个未使用的
      for (const defaultSlide of this.defaultSlides) {
        const textKey = `${defaultSlide.title}|${defaultSlide.subtitle}`;
        if (!usedTexts.has(textKey)) {
          return { title: defaultSlide.title, subtitle: defaultSlide.subtitle };
        }
      }
      
      // 如果所有默认文字都被使用了，返回第一个（或者可以随机选择）
      return { title: this.defaultSlides[0].title, subtitle: this.defaultSlides[0].subtitle };
    },
    
    async submitForm() {
      // 如果没有输入文字，使用默认文字
      let finalTitle = this.formData.title?.trim() || null;
      let finalSubtitle = this.formData.subtitle?.trim() || null;
      
      // 如果title和subtitle都为空，使用默认文字
      if (!finalTitle && !finalSubtitle) {
        const defaultText = this.getUnusedDefaultText();
        finalTitle = defaultText.title;
        finalSubtitle = defaultText.subtitle;
      }
      
      // 编辑时，如果没有选择新文件，使用现有图片
      if (this.editingSlide && !this.selectedFile) {
        // 只更新文本信息，不更新图片
        try {
          const response = await childEnglishApi.updateCarouselSlide(
            this.editingSlide.id,
            finalTitle,
            finalSubtitle,
            null, // 不更新图片
            this.formData.displayOrder,
            this.formData.status
          );

          if (response && response.code === 200) {
            this.successMessage = '轮播图更新成功！';
            this.showSuccess = true;
            this.closeForm();
            this.loadSlides();
            window.dispatchEvent(new CustomEvent('carouselUpdated'));
            setTimeout(() => {
              this.showSuccess = false;
            }, 3000);
          } else {
            throw new Error(response?.message || '更新失败');
          }
        } catch (error) {
          console.error('更新失败:', error);
          showAlert({ title: '更新失败', message: '更新失败: ' + (error.message || '未知错误'), variant: 'error' });
        }
        return;
      }

      // 上传新图片或更新图片
      if (!this.selectedFile) {
        showAlert({ title: '提示', message: '请先选择图片', variant: 'warning' });
        return;
      }

      this.uploading = true;
      this.uploadProgress = 0;

      try {
        let response;
        if (this.editingSlide) {
          // 更新现有轮播图
          response = await childEnglishApi.updateCarouselSlide(
            this.editingSlide.id,
            finalTitle,
            finalSubtitle,
            this.selectedFile,
            this.formData.displayOrder,
            this.formData.status
          );
        } else {
          // 添加新轮播图
          response = await childEnglishApi.addCarouselSlide(
            finalTitle,
            finalSubtitle,
            this.selectedFile,
            this.formData.displayOrder
          );
        }

        if (response && response.code === 200) {
          this.successMessage = this.editingSlide ? '轮播图更新成功！' : '轮播图上传成功！';
          this.showSuccess = true;
          this.closeForm();
          this.loadSlides();
          window.dispatchEvent(new CustomEvent('carouselUpdated'));
          setTimeout(() => {
            this.showSuccess = false;
          }, 3000);
        } else {
          throw new Error(response?.message || '操作失败');
        }
      } catch (error) {
        console.error('操作失败:', error);
        showAlert({ title: '操作失败', message: '操作失败: ' + (error.message || '未知错误'), variant: 'error' });
      } finally {
        this.uploading = false;
        this.uploadProgress = 0;
      }
    },
    resetForm() {
      this.formData = {
        title: '',
        subtitle: '',
        displayOrder: 0,
        status: 1
      };
      this.selectedFile = null;
      this.previewImage = null;
      this.isDragOver = false;
    },
    getImageUrl(imageUrl) {
      if (!imageUrl) return '';
      if (!this.hasValidImage(imageUrl)) return '';
      if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        return imageUrl;
      }
      if (imageUrl.startsWith('/file/download/')) {
        const apiBaseUrl = childEnglishApi?.getCurrentServer?.() || window.location.origin;
        return `${apiBaseUrl}${imageUrl}`;
      }
      return imageUrl;
    },
    hasValidImage(imageUrl) {
      if (!imageUrl) return false;
      if (typeof imageUrl === 'string' && imageUrl.includes('/file/download/demo/carousel/')) return false;
      return true;
    }
  }
};
</script>

<style scoped>
.carousel-upload {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  max-width: 1200px;
  margin: 0 auto;
}

.upload-header {
  margin-bottom: 30px;
  text-align: center;
}

.upload-header h2 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.upload-hint {
  color: #7f8c8d;
  font-size: 14px;
  margin: 0;
}

/* 轮播图列表区域 */
.slides-list-section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.section-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.2em;
}

.btn-add-new {
  background: #3498db;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-add-new:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

.loading-state, .empty-state {
  text-align: center;
  padding: 40px;
  color: #999;
}

.slides-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.slide-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
}

.slide-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.slide-preview {
  margin-bottom: 15px;
}

.preview-image {
  width: 100%;
  height: 150px;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-size: cover;
  background-position: center;
  position: relative;
  overflow: hidden;
  margin-bottom: 10px;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.2);
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
}

.no-image span {
  font-size: 2em;
  margin-bottom: 5px;
}

.slide-info h4 {
  margin: 0 0 5px 0;
  color: #2c3e50;
  font-size: 1em;
}

.slide-subtitle {
  margin: 5px 0;
  color: #7f8c8d;
  font-size: 0.9em;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.no-content {
  color: #bbb;
  font-style: italic;
  font-size: 0.9em;
}

.slide-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 0.85em;
  color: #7f8c8d;
}

.status-active {
  color: #27ae60;
  font-weight: bold;
}

.status-inactive {
  color: #e74c3c;
  font-weight: bold;
}

.slide-actions {
  display: flex;
  gap: 10px;
}

.btn-edit, .btn-delete {
  flex: 1;
  padding: 8px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-edit {
  background: #3498db;
  color: white;
}

.btn-edit:hover {
  background: #2980b9;
}

.btn-delete {
  background: #e74c3c;
  color: white;
}

.btn-delete:hover {
  background: #c0392b;
}

/* 表单区域 */
.upload-form-section {
  margin-top: 30px;
  padding-top: 30px;
  border-top: 2px solid #f0f0f0;
}

.btn-close-form {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-close-form:hover {
  color: #333;
}

.upload-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  color: #2c3e50;
  font-weight: bold;
  font-size: 14px;
}

.required {
  color: #e74c3c;
}

.form-input, .form-textarea {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  font-family: inherit;
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

.form-hint {
  font-size: 12px;
  color: #7f8c8d;
  margin-top: 5px;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-area:hover, .upload-area.drag-over {
  border-color: #3498db;
  background: #f0f8ff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.upload-icon {
  font-size: 3em;
}

.upload-hint-text {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.uploaded-preview {
  position: relative;
  width: 100%;
}

.uploaded-preview img {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  display: block;
  margin: 0 auto;
}

.btn-remove-image {
  margin-top: 10px;
  padding: 8px 16px;
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-remove-image:hover {
  background: #c0392b;
}

.upload-progress {
  margin-top: 10px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #3498db;
  transition: width 0.3s ease;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-cancel, .btn-submit {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: bold;
  transition: all 0.3s ease;
}

.btn-cancel {
  background: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background: #7f8c8d;
}

.btn-submit {
  background: #27ae60;
  color: white;
}

.btn-submit:hover:not(:disabled) {
  background: #219a52;
}

.btn-submit:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.success-message {
  position: fixed;
  top: 20px;
  right: 20px;
  background: #27ae60;
  color: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 1000;
  animation: slideInRight 0.3s ease;
}

.success-icon {
  font-size: 20px;
}

.btn-close-success {
  background: none;
  border: none;
  color: white;
  font-size: 20px;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 10px;
}

@keyframes slideInRight {
  from {
    transform: translateX(400px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@media (max-width: 768px) {
  .slides-grid {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>
