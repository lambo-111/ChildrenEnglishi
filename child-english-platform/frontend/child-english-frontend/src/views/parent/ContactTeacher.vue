<template>
  <div class="contact-teacher">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>💬 联系老师</h1>
      <div class="header-actions">
        <button class="action-btn edit-info-btn" @click="showEditInfo = true">
          ✏️ 修改信息
        </button>
        <button class="action-btn search-btn" @click="showSearch = true">
          🔍 搜索老师
        </button>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <div class="contact-layout">
        <!-- 左侧：老师列表 -->
        <div class="teachers-sidebar">
          <div class="sidebar-header">
            <h2>👩‍🏫 我的老师</h2>
          </div>
          
          <div class="teachers-list">
            <div 
              v-for="teacher in teachers" 
              :key="teacher.id"
              class="teacher-item"
              :class="{ active: selectedTeacher?.id === teacher.id }"
              @click="selectTeacher(teacher)"
            >
              <div class="teacher-avatar">
                <span v-if="teacher.unreadCount > 0" class="unread-badge">{{ teacher.unreadCount }}</span>
                <span v-if="teacher.isOnline" class="online-dot"></span>
              </div>
              <div class="teacher-info">
                <div class="teacher-name">
                  <span v-if="teacher.isRelated" class="related-badge">*</span>
                  {{ teacher.name }}
                </div>
                <div class="teacher-subject">{{ teacher.subject }}</div>
                <div class="teacher-last-message">{{ teacher.lastMessage }}</div>
              </div>
              <div class="teacher-time">{{ teacher.lastTime }}</div>
              <button 
                v-if="!teacher.isRelated"
                class="delete-btn" 
                @click.stop="deleteTeacher(teacher)"
                title="删除对话"
              >
                🗑️
              </button>
            </div>
          </div>
        </div>

        <!-- 右侧：聊天界面 -->
        <div class="chat-main">
          <div v-if="selectedTeacher" class="chat-container">
            <!-- 聊天头部 -->
            <div class="chat-header">
              <div class="chat-teacher-info">
                <div class="chat-avatar">
                  <span v-if="selectedTeacher.isOnline" class="online-dot"></span>
                </div>
                <div class="chat-info">
                  <div class="chat-name">{{ selectedTeacher.name }}</div>
                  <div class="chat-status">
                    <span v-if="selectedTeacher.isOnline" class="status-online">在线</span>
                    <span v-else class="status-offline">离线</span>
                  </div>
                </div>
              </div>
              <div class="chat-actions">
                <button class="chat-action-btn" @click="showTeacherInfo = true" title="查看资料">
                  ℹ️
                </button>
              </div>
            </div>

            <!-- 消息列表 -->
            <div class="messages-container" ref="messagesContainer">
              <div 
                v-for="message in messages" 
                :key="message.id"
                class="message-item"
                :class="{ 'own-message': message.isOwn }"
              >
                <div class="message-content">
                  <div class="message-header">
                    <span class="message-sender">{{ message.isOwn ? '我' : selectedTeacher.name }}</span>
                    <span class="message-time">{{ message.time }}</span>
                  </div>
                  <div class="message-text">{{ message.text }}</div>
                  <div v-if="message.attachments && message.attachments.length > 0" class="message-attachments">
                    <div 
                      v-for="(attachment, index) in message.attachments" 
                      :key="index"
                      class="attachment-item"
                    >
                      <template v-if="attachment.type === 'image'">
                        <img :src="getAttachmentImageUrl(attachment)" :alt="attachment.name" class="attachment-image" @click="previewImage(getAttachmentUrl(attachment))" />
                        <div class="attachment-name">{{ attachment.name }}</div>
                      </template>
                      <template v-else>
                        <span class="file-icon">📎</span>
                        <a :href="getAttachmentUrl(attachment)" target="_blank" class="attachment-link">{{ attachment.name }}</a>
                        <span class="attachment-size">({{ formatFileSize(attachment.size) }})</span>
                      </template>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 输入区域 -->
            <div class="message-input-area">
              <div class="input-toolbar">
                <button class="toolbar-btn" @click="showEmojiPicker = !showEmojiPicker" title="表情">
                  😊
                </button>
                <button class="toolbar-btn" @click="triggerFileInput" title="文件">
                  📎
                </button>
                <button class="toolbar-btn" @click="triggerImageInput" title="图片">
                  🖼️
                </button>
              </div>
              <div v-if="showEmojiPicker" class="emoji-picker">
                <span 
                  v-for="emoji in commonEmojis" 
                  :key="emoji"
                  class="emoji-item"
                  @click="insertEmoji(emoji)"
                >
                  {{ emoji }}
                </span>
              </div>
              <!-- 文件预览区域 -->
              <div v-if="selectedFiles.length > 0 || selectedImages.length > 0" class="attachment-preview">
                <div v-for="(file, index) in selectedFiles" :key="'file-' + index" class="attachment-preview-item">
                  <div class="file-preview">
                    <span class="file-icon">📄</span>
                    <span class="file-name">{{ file.name }}</span>
                    <span class="file-size">({{ formatFileSize(file.size) }})</span>
                    <button class="remove-attachment" @click="removeFile(index)">×</button>
                  </div>
                </div>
                <div v-for="(image, index) in selectedImages" :key="'image-' + index" class="attachment-preview-item">
                  <div class="image-preview">
                    <img :src="image.preview" :alt="image.name" />
                    <div class="image-info">
                      <span class="image-name">{{ image.name }}</span>
                      <button class="remove-attachment" @click="removeImage(index)">×</button>
                    </div>
                  </div>
                </div>
              </div>
              <!-- 上传进度 -->
              <div v-if="uploading" class="upload-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
                </div>
                <span class="progress-text">上传中... {{ uploadProgress }}%</span>
              </div>
              <!-- 隐藏的文件输入 -->
              <input
                type="file"
                ref="fileInput"
                @change="handleFileSelect"
                style="display: none"
                accept="*/*"
                multiple
              />
              <input
                type="file"
                ref="imageInput"
                @change="handleImageSelect"
                style="display: none"
                accept="image/*"
                multiple
              />
              <div class="input-wrapper">
                <textarea 
                  v-model="newMessage"
                  class="message-input"
                  placeholder="输入消息..."
                  rows="3"
                  @keydown.enter.exact.prevent="sendMessage"
                  @keydown.enter.shift.exact="newMessage += '\n'"
                ></textarea>
                <button class="ai-suggest-btn" @click="getAISuggestion" :disabled="!newMessage.trim() || uploading" title="AI建议">
                  ✨
                </button>
                <button class="send-btn" @click="sendMessage" :disabled="(!newMessage.trim() && selectedFiles.length === 0 && selectedImages.length === 0) || uploading">
                  发送
                </button>
              </div>
            </div>
          </div>

          <!-- 未选择老师时的提示 -->
          <div v-else class="no-teacher-selected">
            <div class="empty-icon">💬</div>
            <h3>选择一个老师开始聊天</h3>
            <p>从左侧列表中选择一位老师，或添加新老师</p>
            <button class="add-teacher-main-btn" @click="showSearch = true">
              🔍 搜索老师
            </button>
          </div>
        </div>
      </div>

      <!-- 快速联系卡片 -->
      <div class="quick-contact-section">
        <h2>⚡ 快速联系</h2>
        <div class="quick-contact-grid">
          <div class="quick-contact-card" @click="quickContact('question')">
            <div class="quick-icon">❓</div>
            <div class="quick-title">学习问题</div>
            <div class="quick-desc">咨询孩子学习情况</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('progress')">
            <div class="quick-icon">📊</div>
            <div class="quick-title">学习进度</div>
            <div class="quick-desc">了解学习进展</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('homework')">
            <div class="quick-icon">📝</div>
            <div class="quick-title">作业问题</div>
            <div class="quick-desc">询问作业相关</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('suggestion')">
            <div class="quick-icon">💡</div>
            <div class="quick-title">学习建议</div>
            <div class="quick-desc">获取学习建议</div>
          </div>
        </div>
      </div>

      <!-- 常见问题 -->
      <div class="faq-section">
        <h2>❓ 常见问题</h2>
        <div class="faq-list">
          <div 
            v-for="(faq, index) in faqs" 
            :key="index"
            class="faq-item"
            @click="toggleFaq(index)"
          >
            <div class="faq-question">
              <span>{{ faq.question }}</span>
              <span class="faq-toggle">{{ expandedFaqs.includes(index) ? '−' : '+' }}</span>
            </div>
            <div v-if="expandedFaqs.includes(index)" class="faq-answer">
              {{ faq.answer }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索老师弹窗 -->
    <div v-if="showSearch" class="modal-overlay" @click="showSearch = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>搜索老师</h3>
          <button class="modal-close" @click="showSearch = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>搜索老师</label>
            <input 
              type="text" 
              v-model="searchTeacherQuery" 
              placeholder="输入老师姓名或用户名"
              class="form-input"
              @input="searchTeachers"
            >
          </div>
          <div class="search-results">
            <div 
              v-for="teacher in searchResults" 
              :key="teacher.id"
              class="search-result-item"
              @click="selectTeacherFromSearch(teacher)"
            >
              <div class="result-info">
                <div class="result-name">{{ teacher.name }}</div>
                <div class="result-remark" v-if="teacher.remark">{{ teacher.remark }}</div>
                <div class="result-status">
                  <span v-if="teacher.isOnline" class="status-online">在线</span>
                  <span v-else class="status-offline">离线</span>
                </div>
              </div>
            </div>
            <div v-if="searchTeacherQuery && searchResults.length === 0" class="no-results">
              未找到相关老师
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 老师信息弹窗 -->
    <div v-if="showTeacherInfo && selectedTeacher" class="modal-overlay" @click="showTeacherInfo = false">
      <div class="modal-content teacher-info-modal" @click.stop>
        <div class="modal-header">
          <h3>老师资料</h3>
          <button class="modal-close" @click="showTeacherInfo = false">×</button>
        </div>
        <div class="modal-body">
          <div class="teacher-profile">
            <h3>{{ selectedTeacher.name }}</h3>
            <p class="profile-subject">{{ selectedTeacher.subject }}</p>
            <div class="profile-info">
              <div class="info-item">
                <span class="info-label">教学经验</span>
                <span class="info-value">{{ selectedTeacher.experience || '5' }}年</span>
              </div>
              <div class="info-item">
                <span class="info-label">学生评价</span>
                <span class="info-value">⭐ {{ selectedTeacher.rating || '5.0' }}/5.0</span>
              </div>
              <div class="info-item">
                <span class="info-label">在线时间</span>
                <span class="info-value">{{ selectedTeacher.onlineHours || '9:00-18:00' }}</span>
              </div>
            </div>
            <div class="profile-description">
              <h4>个人简介</h4>
              <p>{{ selectedTeacher.description }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改信息弹窗 -->
    <div v-if="showEditInfo" class="modal-overlay" @click="showEditInfo = false">
      <div class="modal-content edit-info-modal" @click.stop>
        <div class="modal-header">
          <h3>修改信息</h3>
          <button class="modal-close" @click="showEditInfo = false">×</button>
        </div>
        <div class="modal-body">
          <div class="edit-form">
            <div class="form-item">
              <label>联系电话</label>
              <input 
                type="text" 
                v-model="userInfo.phone" 
                placeholder="请输入联系电话"
                maxlength="20"
              />
            </div>
            <div class="form-item">
              <label>联系邮箱</label>
              <input 
                type="email" 
                v-model="userInfo.email" 
                placeholder="请输入联系邮箱"
              />
            </div>
            <div class="form-item">
              <label>在线时间</label>
              <input 
                type="text" 
                v-model="userInfo.onlineTime" 
                placeholder="格式：HH:mm-HH:mm（如：19:00-22:00）"
                pattern="\d{2}:\d{2}-\d{2}:\d{2}"
              />
              <small class="form-hint">格式：HH:mm-HH:mm（如：19:00-22:00）</small>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-cancel" @click="showEditInfo = false">取消</button>
          <button class="btn btn-primary" @click="saveUserInfo">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { fileService } from '@/services/fileService';
import { showAlert, showConfirm } from '@/services/dialogService';

export default {
  name: 'ContactTeacher',
  data() {
    return {
      selectedTeacher: null,
      showAddTeacher: false,
      showTeacherInfo: false,
      showEmojiPicker: false,
      showFilePicker: false,
      showImagePicker: false,
      showSearch: false,
      showEditInfo: false,
      userInfo: {
        phone: '',
        email: '',
        onlineTime: '19:00-22:00'
      },
      newMessage: '',
      expandedFaqs: [],
      searchTeacherQuery: '',
      teachers: [
        {
          id: 1,
          name: '李老师',
          subject: '英语',
          avatar: 'https://via.placeholder.com/50/667eea/FFFFFF?text=李',
          lastMessage: '小明最近学习很认真，进步很大！',
          lastTime: '10:30',
          unreadCount: 2,
          isOnline: true,
          experience: '5',
          rating: '4.8',
          onlineHours: '周一至周五 9:00-18:00',
          description: '拥有5年英语教学经验，擅长儿童英语启蒙教育，注重培养孩子的学习兴趣。'
        },
        {
          id: 2,
          name: '王老师',
          subject: '英语',
          avatar: 'https://via.placeholder.com/50/764ba2/FFFFFF?text=王',
          lastMessage: '好的，我会关注一下',
          lastTime: '昨天',
          unreadCount: 0,
          isOnline: false,
          experience: '3',
          rating: '4.6',
          onlineHours: '周一至周五 14:00-20:00',
          description: '专注于幼儿英语教学，善于用游戏和互动的方式激发孩子的学习兴趣。'
        },
        {
          id: 3,
          name: '张老师',
          subject: '英语',
          avatar: 'https://via.placeholder.com/50/27ae60/FFFFFF?text=张',
          lastMessage: '建议每天坚持练习15分钟',
          lastTime: '2天前',
          unreadCount: 1,
          isOnline: true,
          experience: '7',
          rating: '4.9',
          onlineHours: '周一至周日 8:00-22:00',
          description: '资深英语教师，教学经验丰富，注重个性化教学，帮助每个孩子找到适合自己的学习方法。'
        }
      ],
      messages: [
        {
          id: 1,
          text: '您好，我是小明的家长，想了解一下他最近的学习情况。',
          time: '09:15',
          isOwn: true
        },
        {
          id: 2,
          text: '您好！小明最近学习很认真，特别是在单词游戏方面进步很大。',
          time: '09:20',
          isOwn: false
        },
        {
          id: 3,
          text: '太好了！他在家也经常主动要求学习。',
          time: '09:22',
          isOwn: true
        },
        {
          id: 4,
          text: '这很好！建议继续保持，每天坚持15-20分钟的学习时间。',
          time: '09:25',
          isOwn: false
        }
      ],
      commonEmojis: ['😊', '😄', '😁', '👍', '❤️', '🎉', '👏', '💪', '🌟', '🎈'],
      faqs: [
        {
          question: '如何联系老师？',
          answer: '您可以在老师列表中选择要联系的老师，点击后即可开始聊天。也可以使用快速联系功能发送常见问题。'
        },
        {
          question: '老师一般什么时候在线？',
          answer: '老师通常在工作日的9:00-18:00在线，具体时间可以在老师资料中查看。'
        },
        {
          question: '可以发送文件或图片吗？',
          answer: '是的，您可以通过输入框上方的工具栏按钮发送文件、图片等附件。'
        },
        {
          question: '如何查看孩子的学习报告？',
          answer: '您可以在"学习进度"页面查看详细的学习报告，也可以直接向老师询问。'
        }
      ],
      searchResults: [],
      selectedFiles: [],
      selectedImages: [],
      uploading: false,
      uploadProgress: 0,
      currentUserId: null,
      onlineStatusTimer: null
    };
  },
  async mounted() {
    // 获取当前用户ID并连接WebSocket
    await this.initWebSocket();
    // 加载用户信息
    await this.loadUserInfo();
    // 加载老师列表
    this.loadTeachers();
    // 定时刷新在线状态（每30秒）
    this.onlineStatusTimer = setInterval(() => {
      this.updateOnlineStatus();
    }, 30000);
  },
  beforeUnmount() {
    // 断开WebSocket连接
    websocketService.disconnect();
    // 清除定时器
    if (this.onlineStatusTimer) {
      clearInterval(this.onlineStatusTimer);
    }
  },
  methods: {
    async loadTeachers() {
      this.loading = true;
      try {
        const response = await childEnglishApi.getConversations();
        let relatedTeachers = [];
        if (response && response.data && response.data.conversations) {
          // 后端已经根据关系返回了老师列表（家长只能看到孩子的老师）
          relatedTeachers = response.data.conversations.map(conv => ({
            id: conv.id,
            name: conv.name,
            subject: '英语', // 默认科目
            avatar: conv.avatar || `https://via.placeholder.com/50/667eea/FFFFFF?text=${conv.name ? conv.name.substring(0, 1) : 'T'}`,
            lastMessage: conv.lastMessage || '',
            lastTime: conv.lastTime || '',
            unreadCount: conv.unreadCount || 0,
            isOnline: conv.isOnline || false, // 从后端获取在线状态
            experience: '5', // 默认5年
            rating: '5.0', // 默认5.0星
            onlineHours: conv.onlineTime || '9:00-18:00', // 从后端获取，默认9:00-18:00
            description: '',
            isRelated: conv.isRelated !== undefined ? conv.isRelated : true // 标记为有关系
          }));
        }
        
        // 从localStorage加载搜索添加的联系人
        const savedContacts = this.loadSavedContacts();
        const savedTeacherIds = new Set(relatedTeachers.map(t => t.id));
        
        // 合并搜索添加的联系人（排除已存在的）
        for (const saved of savedContacts) {
          if (!savedTeacherIds.has(saved.id)) {
            relatedTeachers.push({
              ...saved,
              isRelated: false // 搜索添加的标记为无关系
            });
          }
        }
        
        this.teachers = relatedTeachers;
        
        // 自动选择第一个联系人（如果有的话）
        if (this.teachers.length > 0 && !this.selectedTeacher) {
          console.log('自动选择第一个联系人:', this.teachers[0]);
          this.selectTeacher(this.teachers[0]);
        }
        this.loading = false;
      } catch (error) {
        console.error('加载老师列表失败:', error);
        this.teachers = [];
        this.loading = false;
      }
    },
    
    async selectTeacher(teacher) {
      this.selectedTeacher = teacher;
      // 加载该老师的聊天记录
      await this.loadMessages(teacher.id);
      // 滚动到底部后，标记消息为已读
      this.$nextTick(() => {
        this.scrollToBottom();
        // 延迟标记为已读，确保用户看到了消息
        setTimeout(() => {
          this.markConversationAsRead(teacher.id);
        }, 500);
      });
    },
    
    // 标记对话为已读
    async markConversationAsRead(teacherId) {
      try {
        console.log('📖 标记消息为已读: teacherId=', teacherId);
        // 调用API标记消息为已读
        await childEnglishApi.markAsRead(teacherId);
        // 更新前端未读消息数
        const teacher = this.teachers.find(t => t.id === teacherId);
        if (teacher) {
          teacher.unreadCount = 0;
        }
        console.log('✅ 消息已标记为已读');
      } catch (error) {
        console.error('❌ 标记消息为已读失败:', error);
      }
    },
    
    // 初始化WebSocket连接
    async initWebSocket() {
      try {
        // 首先尝试从sessionStorage获取用户信息（路由守卫已经验证过用户已登录）
        const userDataStr = sessionStorage.getItem('user');
        if (userDataStr) {
          try {
            const userData = JSON.parse(userDataStr);
            if (userData && userData.id) {
              this.currentUserId = userData.id;
              console.log('从sessionStorage获取用户ID:', this.currentUserId);
              // 连接WebSocket
              this.connectWebSocket();
              return; // 成功获取用户ID，直接返回
            }
          } catch (parseError) {
            console.warn('解析sessionStorage中的用户数据失败:', parseError);
          }
        }
        
        // 如果sessionStorage中没有用户信息，尝试从API获取
        const userInfo = await childEnglishApi.getUserInfo();
        if (userInfo && userInfo.data && userInfo.data.user) {
          this.currentUserId = userInfo.data.user.id;
          // 连接WebSocket
          this.connectWebSocket();
        } else {
          console.warn('无法获取用户信息，但继续使用页面功能（WebSocket可能不可用）');
          // 不跳转，允许用户继续使用页面（只是WebSocket功能不可用）
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        // 即使API调用失败，也不跳转，因为路由守卫已经验证过用户已登录
        // 只是WebSocket功能可能不可用，但页面其他功能仍然可以使用
        console.warn('WebSocket初始化失败，但页面功能仍然可用');
      }
    },

    // 连接WebSocket
    connectWebSocket() {
      if (!this.currentUserId) {
        console.warn('用户ID未获取，无法连接WebSocket');
        return;
      }

      websocketService.connect(
        this.currentUserId,
        (message) => {
          this.handleWebSocketMessage(message);
        },
        (error) => {
          console.error('WebSocket连接错误:', error);
          // WebSocket连接失败不影响页面使用，会降级到HTTP API
        }
      );
    },

    // 处理WebSocket消息
    handleWebSocketMessage(message) {
      if (message.type === 'message') {
        // 收到新消息
        if (this.selectedTeacher && message.senderId === this.selectedTeacher.id) {
          // 当前正在查看的对话，直接添加到消息列表
          const newMessage = {
            id: message.messageId,
            text: message.content,
            time: new Date(message.createTime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
            isOwn: false,
            messageType: message.messageType
          };
          // 处理附件
          if (message.attachments) {
            try {
              let attachments = typeof message.attachments === 'string' 
                ? JSON.parse(message.attachments) 
                : message.attachments;
              
              // 确保附件数组格式正确，并构建完整的URL
              if (Array.isArray(attachments)) {
                attachments = attachments.map(att => {
                  // 如果URL是相对路径，确保以/开头
                  if (att.url && !att.url.startsWith('http') && !att.url.startsWith('/')) {
                    att.url = '/' + att.url;
                  }
                  // 如果URL是文件名，构建完整路径
                  if (att.url && att.url.startsWith('/file/download/')) {
                    // URL已经是完整路径，不需要修改
                  } else if (att.url && !att.url.startsWith('http') && !att.url.startsWith('/')) {
                    att.url = '/file/download/' + att.url;
                  }
                  return att;
                });
              }
              
              newMessage.attachments = attachments;
              console.log('✅ 附件解析成功:', attachments);
            } catch (e) {
              console.error('❌ 解析附件失败:', e, message.attachments);
              newMessage.attachments = [];
            }
          }
          this.messages.push(newMessage);
          this.$nextTick(() => {
            this.scrollToBottom();
          });
          
          // 当前正在查看该对话，自动标记为已读
          this.markConversationAsRead(this.selectedTeacher.id);
        } else {
          // 更新对应联系人的未读消息数和最后消息
          const teacher = this.teachers.find(t => t.id === message.senderId);
          if (teacher) {
            teacher.unreadCount = (teacher.unreadCount || 0) + 1;
            teacher.lastMessage = message.content;
            teacher.lastTime = new Date(message.createTime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
          } else {
            // 如果联系人不在列表中，重新加载联系人列表（可能新增了联系人）
            console.log('收到新消息，但联系人不在列表中，重新加载联系人列表');
            this.loadTeachers();
          }
        }
      } else if (message.type === 'user_online' || message.type === 'user_offline') {
        // 在线状态更新
        const teacher = this.teachers.find(t => t.id === message.userId);
        if (teacher) {
          teacher.isOnline = message.type === 'user_online';
        }
        // 如果当前选中的老师状态更新，也要更新selectedTeacher
        if (this.selectedTeacher && this.selectedTeacher.id === message.userId) {
          this.selectedTeacher.isOnline = message.type === 'user_online';
        }
      } else if (message.type === 'ack') {
        // 消息发送确认
        console.log('消息发送成功:', message.messageId);
      } else if (message.type === 'error') {
        // 错误消息
        console.error('WebSocket错误:', message.message);
        showAlert({ title: '提示', message: message.message, variant: 'error' });
      }
    },
    
    async loadMessages(teacherId) {
      try {
        console.log('📥 加载聊天记录: teacherId=', teacherId);
        const response = await childEnglishApi.getConversation(teacherId);
        if (response && response.data && response.data.messages) {
          this.messages = response.data.messages;
          console.log('✅ 聊天记录加载成功，共', this.messages.length, '条消息');
          
          // 注意：这里不立即清除未读消息数，等用户真正查看消息后再标记为已读
          // 未读消息数会在markConversationAsRead中清除
        } else {
          this.messages = [];
          console.log('📭 暂无聊天记录');
        }
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      } catch (error) {
        console.error('❌ 加载聊天记录失败:', error);
        this.messages = [];
      }
    },
    
    // 更新在线状态
    async updateOnlineStatus() {
      try {
        const response = await childEnglishApi.getConversations();
        if (response && response.data && response.data.conversations) {
          // 更新每个老师的在线状态
          response.data.conversations.forEach(conv => {
            const teacher = this.teachers.find(t => t.id === conv.id);
            if (teacher) {
              teacher.isOnline = conv.isOnline || false;
            }
            // 如果当前选中的老师，也要更新selectedTeacher
            if (this.selectedTeacher && this.selectedTeacher.id === conv.id) {
              this.selectedTeacher.isOnline = conv.isOnline || false;
            }
          });
        }
      } catch (error) {
        console.error('更新在线状态失败:', error);
      }
    },
    
    triggerFileInput() {
      this.$refs.fileInput.click();
    },

    triggerImageInput() {
      this.$refs.imageInput.click();
    },

    handleFileSelect(event) {
      const files = Array.from(event.target.files);
      files.forEach(file => {
        // 检查文件大小（最大50MB）
        if (file.size > 50 * 1024 * 1024) {
          showAlert({ title: '提示', message: `文件 ${file.name} 大小超过50MB限制`, variant: 'warning' });
          return;
        }
        this.selectedFiles.push(file);
      });
      // 清空input值，允许重复选择同一文件
      event.target.value = '';
    },

    handleImageSelect(event) {
      const files = Array.from(event.target.files);
      files.forEach(file => {
        // 检查是否为图片
        if (!file.type.startsWith('image/')) {
          showAlert({ title: '提示', message: `文件 ${file.name} 不是图片格式`, variant: 'warning' });
          return;
        }
        // 检查文件大小（最大10MB）
        if (file.size > 10 * 1024 * 1024) {
          showAlert({ title: '提示', message: `图片 ${file.name} 大小超过10MB限制`, variant: 'warning' });
          return;
        }
        // 创建预览
        const reader = new FileReader();
        reader.onload = (e) => {
          this.selectedImages.push({
            file: file,
            name: file.name,
            preview: e.target.result
          });
        };
        reader.readAsDataURL(file);
      });
      // 清空input值
      event.target.value = '';
    },

    removeFile(index) {
      this.selectedFiles.splice(index, 1);
    },

    removeImage(index) {
      this.selectedImages.splice(index, 1);
    },

    formatFileSize(bytes) {
      if (bytes === 0) return '0 Bytes';
      const k = 1024;
      const sizes = ['Bytes', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
    },

    async uploadAttachments() {
      const attachments = [];
      
      // 上传文件
      for (const file of this.selectedFiles) {
        try {
          this.uploading = true;
          this.uploadProgress = 0;
          
          // 检查文件大小（限制100MB）
          const maxSize = 100 * 1024 * 1024; // 100MB
          if (file.size > maxSize) {
            throw new Error(`文件 ${file.name} 大小超过100MB限制`);
          }
          
          const response = await childEnglishApi.uploadFile(file, (progressEvent) => {
            if (progressEvent.total) {
              this.uploadProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            }
          });
          
          if (response && response.data) {
            // 构建完整的文件URL
            const fileUrl = response.data.url || `/file/download/${response.data.fileName}`;
            attachments.push({
              name: file.name || response.data.originalName,
              url: fileUrl,
              type: 'file',
              size: file.size || response.data.size
            });
            console.log('✅ 文件上传成功:', {
              name: file.name,
              url: fileUrl,
              fileName: response.data.fileName
            });
          } else {
            throw new Error('服务器返回数据格式错误');
          }
        } catch (error) {
          console.error(`上传文件 ${file.name} 失败:`, error);
          
          // 提供更详细的错误信息
          let errorMessage = `文件 ${file.name} 上传失败`;
          if (error.message) {
            if (error.message.includes('Network Error') || error.code === 'ERR_NETWORK') {
              errorMessage = `文件 ${file.name} 上传失败：网络连接错误，请检查网络连接或联系管理员`;
            } else if (error.message.includes('timeout') || error.code === 'ECONNABORTED') {
              errorMessage = `文件 ${file.name} 上传失败：上传超时，文件可能过大，请尝试较小的文件`;
            } else if (error.response) {
              errorMessage = `文件 ${file.name} 上传失败：${error.response.data?.message || error.message}`;
            } else {
              errorMessage = `文件 ${file.name} 上传失败：${error.message}`;
            }
          }
          
          showAlert({ title: '上传失败', message: errorMessage, variant: 'error' });
          // 移除失败的文件
          this.selectedFiles = this.selectedFiles.filter(f => f !== file);
        } finally {
          this.uploading = false;
          this.uploadProgress = 0;
        }
      }

      // 上传图片
      for (const imageData of this.selectedImages) {
        try {
          this.uploading = true;
          this.uploadProgress = 0;
          
          // 检查图片大小（限制10MB）
          const maxSize = 10 * 1024 * 1024; // 10MB
          if (imageData.file.size > maxSize) {
            throw new Error(`图片 ${imageData.name} 大小超过10MB限制`);
          }
          
          const response = await childEnglishApi.uploadFile(imageData.file, (progressEvent) => {
            if (progressEvent.total) {
              this.uploadProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
            }
          }, 'image');
          
          if (response && response.data) {
            // 构建完整的图片URL
            const imageUrl = response.data.url || `/file/download/${response.data.fileName}`;
            attachments.push({
              name: imageData.name || response.data.originalName,
              url: imageUrl,
              type: 'image',
              preview: imageData.preview,  // 保留预览图（base64）
              size: imageData.file.size || response.data.size
            });
            console.log('✅ 图片上传成功:', {
              name: imageData.name,
              url: imageUrl,
              fileName: response.data.fileName
            });
          } else {
            throw new Error('服务器返回数据格式错误');
          }
        } catch (error) {
          console.error(`上传图片 ${imageData.name} 失败:`, error);
          
          // 提供更详细的错误信息
          let errorMessage = `图片 ${imageData.name} 上传失败`;
          if (error.message) {
            if (error.message.includes('Network Error') || error.code === 'ERR_NETWORK') {
              errorMessage = `图片 ${imageData.name} 上传失败：网络连接错误，请检查网络连接或联系管理员`;
            } else if (error.message.includes('timeout') || error.code === 'ECONNABORTED') {
              errorMessage = `图片 ${imageData.name} 上传失败：上传超时，图片可能过大，请尝试较小的图片`;
            } else if (error.response) {
              errorMessage = `图片 ${imageData.name} 上传失败：${error.response.data?.message || error.message}`;
            } else {
              errorMessage = `图片 ${imageData.name} 上传失败：${error.message}`;
            }
          }
          
          showAlert({ title: '上传失败', message: errorMessage, variant: 'error' });
          // 移除失败的图片
          this.selectedImages = this.selectedImages.filter(img => img !== imageData);
        } finally {
          this.uploading = false;
          this.uploadProgress = 0;
        }
      }

      this.uploading = false;
      this.uploadProgress = 0;
      return attachments;
    },

    async sendMessage() {
      if ((!this.newMessage.trim() && this.selectedFiles.length === 0 && this.selectedImages.length === 0) || !this.selectedTeacher) {
        return;
      }
      
      // 先上传附件
      let attachments = [];
      if (this.selectedFiles.length > 0 || this.selectedImages.length > 0) {
        attachments = await this.uploadAttachments();
      }
      
      const message = {
        id: Date.now(),
        text: this.newMessage || (attachments.length > 0 ? '[附件]' : ''),
        time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
        isOwn: true,
        attachments: attachments
      };
      
      this.messages.push(message);
      const messageText = this.newMessage || (attachments.length > 0 ? '[附件]' : '');
      this.newMessage = '';
      this.showEmojiPicker = false;
      this.selectedFiles = [];
      this.selectedImages = [];
      
      // 更新最后一条消息
      if (this.selectedTeacher) {
        this.selectedTeacher.lastMessage = messageText;
        this.selectedTeacher.lastTime = message.time;
      }
      
      try {
        // 准备附件JSON字符串（移除preview字段，避免数据过长）
        let attachmentsJson = null;
        if (attachments && attachments.length > 0) {
          // 只保留必要的字段，移除preview（base64预览图）以减小数据大小
          const attachmentsForDb = attachments.map(att => ({
            name: att.name,
            url: att.url,
            type: att.type,
            size: att.size
            // 不包含preview字段，因为它是base64编码的图片，数据量很大
          }));
          attachmentsJson = JSON.stringify(attachmentsForDb);
          console.log('📎 准备发送附件（已移除preview）:', attachmentsForDb.length, '个附件');
        }
        
        // 验证是否选择了联系人
        if (!this.selectedTeacher || !this.selectedTeacher.id) {
          console.error('❌ 发送消息失败: 未选择联系人');
          showAlert({ title: '提示', message: '请先选择要发送消息的老师', variant: 'warning' });
          this.messages.pop(); // 移除刚添加的消息
          return;
        }
        
        // 验证receiverId是否有效（不能发送给自己）
        if (this.selectedTeacher.id === this.currentUserId) {
          console.error('❌ 发送消息失败: 不能发送消息给自己', {
            receiverId: this.selectedTeacher.id,
            currentUserId: this.currentUserId
          });
          showAlert({ title: '提示', message: '不能发送消息给自己，请选择其他联系人', variant: 'warning' });
          this.messages.pop(); // 移除刚添加的消息
          return;
        }
        
        console.log('📤 发送消息: receiverId=', this.selectedTeacher.id, 'currentUserId=', this.currentUserId, 
                    'selectedTeacher=', this.selectedTeacher, 
                    'websocketConnected=', websocketService.isConnected());
        
        // 优先使用WebSocket发送
        if (websocketService.isConnected()) {
          console.log('✅ WebSocket已连接，使用WebSocket发送消息');
          const sent = websocketService.sendMessage(
            this.selectedTeacher.id,
            messageText,
            attachments && attachments.length > 0 ? 'file' : 'text',
            attachmentsJson
          );
          if (!sent) {
            // WebSocket发送失败，降级到HTTP API
            await childEnglishApi.sendMessage({
              receiverId: this.selectedTeacher.id,
              content: messageText,
              messageType: attachments && attachments.length > 0 ? 'file' : 'text',
              attachments: attachmentsJson
            });
          }
        } else {
          // WebSocket未连接，使用HTTP API
          await childEnglishApi.sendMessage({
            receiverId: this.selectedTeacher.id,
            content: messageText,
            messageType: attachments && attachments.length > 0 ? 'file' : 'text',
            attachments: attachmentsJson
          });
        }
      } catch (error) {
        console.error('发送消息失败:', error);
        showAlert({ title: '发送失败', message: '发送消息失败，请稍后重试', variant: 'error' });
        // 如果发送失败，从消息列表中移除刚添加的消息
        this.messages.pop();
      }
      
      this.scrollToBottom();
    },
    
    insertEmoji(emoji) {
      this.newMessage += emoji;
      this.showEmojiPicker = false;
    },
    
    scrollToBottom() {
      const container = this.$refs.messagesContainer;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    },
    
    toggleFaq(index) {
      const idx = this.expandedFaqs.indexOf(index);
      if (idx > -1) {
        this.expandedFaqs.splice(idx, 1);
      } else {
        this.expandedFaqs.push(index);
      }
    },
    
    quickContact(type) {
      if (!this.selectedTeacher) {
        showAlert({ title: '提示', message: '请先选择一位老师', variant: 'warning' });
        return;
      }
      
      const templates = {
        question: '您好，想咨询一下孩子最近的学习情况。',
        progress: '您好，想了解一下孩子的学习进度。',
        homework: '您好，关于孩子的作业有一些问题想咨询。',
        suggestion: '您好，希望能获得一些学习建议。'
      };
      
      this.newMessage = templates[type] || '';
      this.sendMessage();
    },
    
    // 加载用户信息
    async loadUserInfo() {
      try {
        const response = await childEnglishApi.getUserInfo();
        if (response && response.data && response.data.user) {
          const user = response.data.user;
          this.userInfo = {
            phone: user.phone || '',
            email: user.email || '',
            onlineTime: user.onlineTime || '19:00-22:00'
          };
          console.log('✅ 用户信息加载成功:', this.userInfo);
        }
      } catch (error) {
        console.error('❌ 加载用户信息失败:', error);
        // 使用默认值
        this.userInfo.onlineTime = '19:00-22:00';
      }
    },
    
    // 保存用户信息
    async saveUserInfo() {
      // 验证在线时间格式（允许一位或两位数字，如 9:00 或 09:00）
      if (this.userInfo.onlineTime && !this.userInfo.onlineTime.match(/^\d{1,2}:\d{2}-\d{1,2}:\d{2}$/)) {
        await showAlert({
          title: '提示',
          message: '在线时间格式不正确，应为：HH:mm-HH:mm（如：19:00-22:00 或 9:00-18:00）',
          variant: 'warning'
        });
        return;
      }
      
      // 验证邮箱格式（如果填写了）
      if (this.userInfo.email && !this.userInfo.email.match(/^[^\s@]+@[^\s@]+\.[^\s@]+$/)) {
        await showAlert({ title: '提示', message: '邮箱格式不正确', variant: 'warning' });
        return;
      }
      
      try {
        const response = await childEnglishApi.updateParentInfo({
          phone: this.userInfo.phone || null,
          email: this.userInfo.email || null,
          onlineTime: this.userInfo.onlineTime || '19:00-22:00'
        });
        
        if (response && response.code === 200) {
          await showAlert({ title: '成功', message: '信息更新成功', variant: 'success' });
          this.showEditInfo = false;
          // 重新加载用户信息
          await this.loadUserInfo();
        } else {
          await showAlert({ title: '操作失败', message: response.msg || '信息更新失败', variant: 'error' });
        }
      } catch (error) {
        console.error('❌ 保存用户信息失败:', error);
        await showAlert({ title: '操作失败', message: '信息更新失败，请稍后重试', variant: 'error' });
      }
    },
    
    // 删除对话（从列表中移除，不删除数据库记录）
    deleteTeacher(teacher) {
      // 有关系的联系人不能删除
      if (teacher.isRelated) {
        showAlert({ title: '提示', message: '有关系的联系人不能删除', variant: 'warning' });
        return;
      }

      showConfirm({
        title: '删除对话',
        message: `确定要删除与${teacher.name}的对话吗？\n（消息记录不会被删除）`,
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      }).then((ok) => {
        if (!ok) return;

        // 如果删除的是当前选中的老师，清空选中状态
        if (this.selectedTeacher && this.selectedTeacher.id === teacher.id) {
          this.selectedTeacher = null;
          this.messages = [];
        }

        // 从列表中移除
        const index = this.teachers.findIndex(t => t.id === teacher.id);
        if (index > -1) {
          this.teachers.splice(index, 1);
          console.log('✅ 已删除对话:', teacher.name);
        }

        // 从localStorage中删除
        this.removeSavedContact(teacher.id);
      });
    },
    
    // 从localStorage加载保存的联系人
    loadSavedContacts() {
      try {
        const saved = localStorage.getItem('parent_saved_contacts');
        if (saved) {
          return JSON.parse(saved);
        }
      } catch (error) {
        console.error('加载保存的联系人失败:', error);
      }
      return [];
    },
    
    // 保存联系人到localStorage
    saveContact(teacher) {
      try {
        const saved = this.loadSavedContacts();
        // 检查是否已存在
        const exists = saved.find(t => t.id === teacher.id);
        if (!exists) {
          saved.push({
            id: teacher.id,
            name: teacher.name,
            subject: teacher.subject || '英语',
            experience: teacher.experience || '5',
            rating: teacher.rating || '5.0',
            onlineHours: teacher.onlineHours || teacher.onlineTime || '9:00-18:00'
          });
          localStorage.setItem('parent_saved_contacts', JSON.stringify(saved));
          console.log('✅ 已保存联系人到localStorage:', teacher.name);
        }
      } catch (error) {
        console.error('保存联系人失败:', error);
      }
    },
    
    // 从localStorage删除联系人
    removeSavedContact(teacherId) {
      try {
        const saved = this.loadSavedContacts();
        const filtered = saved.filter(t => t.id !== teacherId);
        localStorage.setItem('parent_saved_contacts', JSON.stringify(filtered));
        console.log('✅ 已从localStorage删除联系人:', teacherId);
      } catch (error) {
        console.error('删除保存的联系人失败:', error);
      }
    },
    
    // 从搜索结果中选择老师，直接打开对话框
    async selectTeacherFromSearch(teacher) {
      // 构建老师对象
      const teacherObj = {
        id: teacher.id,
        name: teacher.name,
        subject: '英语', // 默认科目
        experience: '5', // 默认5年
        rating: '5.0', // 默认5.0星
        onlineHours: teacher.onlineTime || '9:00-18:00',
        isOnline: teacher.isOnline || false,
        lastMessage: '',
        lastTime: '',
        unreadCount: 0,
        isRelated: false // 搜索添加的标记为无关系
      };
      
      // 检查是否已经在列表中
      const existingTeacher = this.teachers.find(t => t.id === teacher.id);
      if (existingTeacher) {
        // 如果已存在，直接选择
        this.selectTeacher(existingTeacher);
      } else {
        // 如果不存在，添加到列表并选择
        this.teachers.push(teacherObj);
        // 保存到localStorage（搜索添加的联系人）
        this.saveContact(teacherObj);
        this.selectTeacher(teacherObj);
      }
      
      // 关闭搜索弹窗
      this.showSearch = false;
      this.searchTeacherQuery = '';
      this.searchResults = [];
    },
    
    // 搜索老师
    async searchTeachers() {
      if (!this.searchTeacherQuery || this.searchTeacherQuery.trim().length === 0) {
        this.searchResults = [];
        return;
      }
      
      try {
        const response = await childEnglishApi.searchContacts(this.searchTeacherQuery.trim(), '03');
        if (response && response.data && response.data.contacts) {
          this.searchResults = response.data.contacts;
          console.log('✅ 搜索老师成功:', this.searchResults);
        } else {
          this.searchResults = [];
        }
      } catch (error) {
        console.error('❌ 搜索老师失败:', error);
        this.searchResults = [];
      }
    },
    
    previewImage(url) {
      // 打开图片预览窗口
      const baseUrl = childEnglishApi?.getCurrentServer?.() || window.location.origin;
      const fullUrl = url.startsWith('http') ? url : (url.startsWith('/') ? `${baseUrl}${url}` : `${baseUrl}/${url}`);
      window.open(fullUrl, '_blank');
    },
    
    // 获取附件URL（确保是完整URL）
    getAttachmentUrl(attachment) {
      if (!attachment || !attachment.url) {
        return '';
      }
      const baseUrl = childEnglishApi?.getCurrentServer?.() || window.location.origin;
      // 如果已经是完整URL，直接返回
      if (attachment.url.startsWith('http')) {
        return attachment.url;
      }
      // 如果是相对路径，构建完整URL
      if (attachment.url.startsWith('/')) {
        return `${baseUrl}${attachment.url}`;
      }
      // 如果只是文件名，构建完整路径
      return `${baseUrl}/file/download/${attachment.url}`;
    },
    
    // 获取图片显示URL（优先使用preview，否则使用url）
    getAttachmentImageUrl(attachment) {
      if (!attachment) {
        return '';
      }
      // 如果有预览图（base64），直接使用
      if (attachment.preview) {
        return attachment.preview;
      }
      // 否则使用完整URL
      return this.getAttachmentUrl(attachment);
    },

    formatChatHistory() {
      // 格式化最近5条消息作为历史
      if (!this.selectedTeacher || !this.messages || this.messages.length === 0) {
        return '';
      }
      return this.messages.slice(-5).map(m => 
        `${m.isOwn ? '我' : this.selectedTeacher.name}: ${m.text}`
      ).join('\n');
    },

    async getAISuggestion() {
      if (!this.newMessage.trim() || !this.selectedTeacher) {
        return;
      }
      
      if (this.uploading) {
        showAlert({ title: '提示', message: '正在上传文件，请稍候...', variant: 'info' });
        return;
      }
      
      try {
        const chatHistory = this.formatChatHistory();
        const response = await childEnglishApi.getChatSuggestion({
          message: this.newMessage,
          history: chatHistory,
          role: 'parent'
        });
        
        if (response && response.data) {
          // 显示AI建议，用户可以选择使用
          const suggestion = response.data;
          showConfirm({
            title: '使用AI建议',
            message: `AI建议回复：\n\n${suggestion}\n\n是否使用此建议？`,
            confirmText: '使用',
            cancelText: '取消',
            variant: 'info'
          }).then((ok) => {
            if (!ok) return;
            this.newMessage = suggestion;
          });
        } else {
          showAlert({ title: '获取失败', message: '获取AI建议失败，请稍后重试', variant: 'error' });
        }
      } catch (error) {
        console.error('获取AI建议失败:', error);
        showAlert({
          title: '获取失败',
          message: '获取AI建议失败：' + (error.message || '请检查网络连接或AI服务配置'),
          variant: 'error'
        });
      }
    },

    goBack() {
      this.$router.push('/');
    }
  }
};
</script>

<style scoped>
.contact-teacher {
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

.contact-layout {
  display: grid;
  grid-template-columns: 350px 1fr;
  gap: 20px;
  margin-bottom: 30px;
  height: 600px;
}

.teachers-sidebar,
.chat-main {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.sidebar-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 20px;
}

.add-teacher-btn {
  width: 30px;
  height: 30px;
  border: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-teacher-btn:hover {
  transform: scale(1.1);
}

.teachers-list {
  flex: 1;
  overflow-y: auto;
}

.teacher-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.teacher-item:hover {
  background: #f8f9fa;
}

.teacher-item.active {
  background: #f0f4ff;
  border-left: 4px solid #667eea;
}

.teacher-avatar {
  position: relative;
  flex-shrink: 0;
}

.teacher-avatar img {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
}

.unread-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #e74c3c;
  color: white;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 10px;
  font-weight: 600;
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background: #27ae60;
  border: 2px solid white;
  border-radius: 50%;
}

.teacher-info {
  flex: 1;
  min-width: 0;
}

.teacher-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 3px;
}

.teacher-subject {
  font-size: 12px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.teacher-last-message {
  font-size: 12px;
  color: #95a5a6;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.teacher-time {
  font-size: 11px;
  color: #95a5a6;
  flex-shrink: 0;
}

.delete-btn {
  background: transparent;
  border: none;
  font-size: 16px;
  cursor: pointer;
  padding: 5px 8px;
  border-radius: 4px;
  opacity: 0;
  transition: all 0.3s ease;
  color: #e74c3c;
  flex-shrink: 0;
}

.teacher-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  background: #fee;
  transform: scale(1.1);
}

.related-badge {
  color: #667eea;
  font-weight: bold;
  font-size: 16px;
  margin-right: 4px;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.chat-teacher-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.chat-avatar {
  position: relative;
}

.chat-avatar img {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  object-fit: cover;
}

.chat-info {
  display: flex;
  flex-direction: column;
}

.chat-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 3px;
}

.chat-status {
  font-size: 12px;
}

.status-online {
  color: #27ae60;
}

.status-offline {
  color: #95a5a6;
}

.chat-actions {
  display: flex;
  gap: 10px;
}

.chat-action-btn {
  width: 35px;
  height: 35px;
  border: none;
  background: #f5f5f5;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.chat-action-btn:hover {
  background: #e0e0e0;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f8f9fa;
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.message-item.own-message {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-avatar img {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  object-fit: cover;
}

.message-content {
  max-width: 70%;
  background: white;
  padding: 12px 15px;
  border-radius: 12px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

.own-message .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 12px;
  opacity: 0.7;
}

.message-text {
  word-wrap: break-word;
  line-height: 1.5;
}

.message-attachments {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 0, 0, 0.1);
}

.attachment-item {
  font-size: 12px;
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.attachment-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  cursor: pointer;
  margin-top: 5px;
}

.attachment-link {
  color: inherit;
  text-decoration: underline;
}

.attachment-size {
  color: rgba(255, 255, 255, 0.7);
  font-size: 11px;
}

.file-icon {
  font-size: 14px;
}

.attachment-preview {
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.attachment-preview-item {
  position: relative;
}

.file-preview {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  font-size: 12px;
}

.file-name {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  color: #7f8c8d;
  font-size: 11px;
}

.image-preview {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e0e0e0;
}

.image-preview img {
  display: block;
  max-width: 150px;
  max-height: 150px;
  object-fit: cover;
}

.image-info {
  padding: 5px 8px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 11px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.image-name {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.remove-attachment {
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #e74c3c;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  margin-left: 5px;
}

.remove-attachment:hover {
  background: #e74c3c;
  color: white;
}

.upload-progress {
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 5px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 12px;
  color: #7f8c8d;
}

.message-input-area {
  padding: 15px 20px;
  border-top: 1px solid #e0e0e0;
  background: white;
}

.input-toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.toolbar-btn {
  width: 35px;
  height: 35px;
  border: none;
  background: #f5f5f5;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.toolbar-btn:hover {
  background: #e0e0e0;
}

.emoji-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.emoji-item {
  font-size: 20px;
  cursor: pointer;
  padding: 5px;
  transition: all 0.3s ease;
}

.emoji-item:hover {
  transform: scale(1.2);
}

.input-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.message-input {
  flex: 1;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 14px;
  resize: none;
  font-family: inherit;
}

.message-input:focus {
  outline: none;
  border-color: #667eea;
}

.send-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.ai-suggest-btn {
  padding: 12px 16px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ai-suggest-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.3);
}

.ai-suggest-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.no-teacher-selected {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #7f8c8d;
  text-align: center;
  padding: 40px;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.no-teacher-selected h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.add-teacher-main-btn {
  margin-top: 20px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-teacher-main-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.quick-contact-section,
.faq-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.quick-contact-section h2,
.faq-section h2 {
  color: #2c3e50;
  font-size: 24px;
  margin-bottom: 25px;
}

.quick-contact-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.quick-contact-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 25px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid #e0e0e0;
}

.quick-contact-card:hover {
  border-color: #667eea;
  transform: translateY(-5px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
}

.quick-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.quick-title {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.quick-desc {
  font-size: 12px;
  color: #7f8c8d;
}

.faq-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.faq-item {
  background: #f8f9fa;
  border-radius: 10px;
  border: 2px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.faq-item:hover {
  border-color: #667eea;
}

.faq-question {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  font-weight: 600;
  color: #2c3e50;
}

.faq-toggle {
  font-size: 20px;
  color: #667eea;
  font-weight: bold;
}

.faq-answer {
  padding: 0 20px 15px 20px;
  color: #7f8c8d;
  line-height: 1.6;
}

/* 弹窗样式 */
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
  backdrop-filter: blur(5px);
}

.modal-content {
  background: white;
  border-radius: 15px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 20px;
}

.modal-close {
  width: 30px;
  height: 30px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
}

.modal-close:hover {
  background: #e74c3c;
  color: white;
}

.modal-body {
  padding: 25px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.form-input {
  width: 100%;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  color: #2c3e50;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
}

.search-results {
  margin-top: 20px;
}

.search-result-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.search-result-item:hover {
  background: #e0e0e0;
}

.result-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.result-info {
  flex: 1;
}

.result-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 3px;
}

.result-subject {
  font-size: 12px;
  color: #7f8c8d;
}

.result-remark {
  font-size: 12px;
  color: #666;
  margin-top: 3px;
}

.result-status {
  font-size: 11px;
  margin-top: 5px;
}

.status-online {
  color: #27ae60;
}

.status-offline {
  color: #95a5a6;
}

.no-results {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.add-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
}

.teacher-info-modal {
  max-width: 400px;
}

.edit-info-modal {
  max-width: 500px;
}

.edit-form {
  padding: 20px 0;
}

.form-item {
  margin-bottom: 20px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.form-item input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-item input:focus {
  outline: none;
  border-color: #667eea;
}

.form-hint {
  display: block;
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 15px 20px;
  border-top: 1px solid #eee;
}

.btn {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background: #f5f5f5;
  color: #333;
}

.btn-cancel:hover {
  background: #e0e0e0;
}

.btn-primary {
  background: #667eea;
  color: white;
}

.btn-primary:hover {
  background: #5568d3;
}

.edit-info-btn {
  margin-right: 10px;
}

.teacher-profile {
  text-align: center;
}

.profile-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 15px;
}

.teacher-profile h3 {
  color: #2c3e50;
  margin-bottom: 5px;
}

.profile-subject {
  color: #7f8c8d;
  margin-bottom: 20px;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
}

.info-item {
  display: flex;
  justify-content: space-between;
}

.info-label {
  color: #7f8c8d;
}

.info-value {
  font-weight: 600;
  color: #2c3e50;
}

.profile-description {
  text-align: left;
}

.profile-description h4 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.profile-description p {
  color: #7f8c8d;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .contact-layout {
    grid-template-columns: 1fr;
    height: auto;
  }

  .teachers-sidebar {
    max-height: 300px;
  }

  .chat-main {
    min-height: 500px;
  }

  .quick-contact-grid {
    grid-template-columns: 1fr;
  }
}
</style>
