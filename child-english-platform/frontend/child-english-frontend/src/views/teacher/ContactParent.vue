<template>
  <div class="contact-parent">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>💬 联系家长</h1>
      <div class="header-actions">
        <button class="action-btn edit-info-btn" @click="showEditInfo = true">
          ✏️ 修改信息
        </button>
        <button class="action-btn search-btn" @click="showSearch = true">
          🔍 搜索家长
        </button>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-container">
      <div class="contact-layout">
        <!-- 左侧：家长列表 -->
        <div class="parents-sidebar">
          <div class="sidebar-header">
            <h2>👨‍👩‍👧‍👦 我的家长</h2>
          </div>

          <div class="parents-list">
            <div
              v-for="parent in parents"
              :key="parent.id"
              class="parent-item"
              :class="{ active: selectedParent?.id === parent.id }"
              @click="selectParent(parent)"
            >
              <div class="parent-avatar">
                <span v-if="parent.unreadCount > 0" class="unread-badge">{{ parent.unreadCount }}</span>
                <span v-if="parent.isOnline" class="online-dot"></span>
              </div>
              <div class="parent-info">
                <div class="parent-name">
                  <span v-if="parent.isRelated" class="related-badge">*</span>
                  {{ parent.name }}
                  <span v-if="isVipParent(parent)" class="vip-badge">VIP</span>
                </div>
                <div class="parent-child">{{ parent.childName }}<span v-if="isVipParent(parent)" class="vip-child-badge">VIP</span></div>
                <div class="parent-last-message">{{ parent.lastMessage }}</div>
              </div>
              <div class="parent-time">{{ parent.lastTime }}</div>
              <button
                v-if="!parent.isRelated"
                class="delete-btn"
                @click.stop="deleteParent(parent)"
                title="删除对话"
              >
                🗑️
              </button>
            </div>
          </div>
        </div>

        <!-- 右侧：聊天界面 -->
        <div class="chat-main">
          <div v-if="selectedParent" class="chat-container">
            <!-- 聊天头部 -->
            <div class="chat-header">
              <div class="chat-parent-info">
                <div class="chat-avatar">
                  <span v-if="selectedParent.isOnline" class="online-dot"></span>
                </div>
                <div class="chat-info">
                  <div class="chat-name">{{ selectedParent.name }}<span v-if="isVipParent(selectedParent)" class="vip-badge">VIP</span></div>
                  <div class="chat-status">
                    <span v-if="selectedParent.isOnline" class="status-online">在线</span>
                    <span v-else class="status-offline">离线</span>
                  </div>
                  <div class="chat-child">孩子：{{ selectedParent.childName }}<span v-if="isVipParent(selectedParent)" class="vip-child-badge">VIP</span></div>
                </div>
              </div>
              <div class="chat-actions">
                <button class="chat-action-btn" @click="showParentInfo = true" title="查看资料">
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
                    <span class="message-sender">{{ message.isOwn ? '我' : selectedParent.name }}</span>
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

          <!-- 未选择家长时的提示 -->
          <div v-else class="no-parent-selected">
            <div class="empty-icon">💬</div>
            <h3>选择一个家长开始聊天</h3>
            <p>从左侧列表中选择一位家长，或添加新家长</p>
            <button class="add-parent-main-btn" @click="showSearch = true">
              🔍 搜索家长
            </button>
          </div>
        </div>
      </div>

      <!-- 快速联系卡片 -->
      <div class="quick-contact-section">
        <h2>⚡ 快速联系</h2>
        <div class="quick-contact-grid">
          <div class="quick-contact-card" @click="quickContact('progress')">
            <div class="quick-icon">📊</div>
            <div class="quick-title">学习进度</div>
            <div class="quick-desc">反馈孩子学习进展</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('performance')">
            <div class="quick-icon">⭐</div>
            <div class="quick-title">学习表现</div>
            <div class="quick-desc">汇报孩子学习情况</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('homework')">
            <div class="quick-icon">📝</div>
            <div class="quick-title">作业反馈</div>
            <div class="quick-desc">反馈作业完成情况</div>
          </div>
          <div class="quick-contact-card" @click="quickContact('suggestion')">
            <div class="quick-icon">💡</div>
            <div class="quick-title">学习建议</div>
            <div class="quick-desc">提供学习建议</div>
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

    <!-- 搜索家长弹窗 -->
    <div v-if="showSearch" class="modal-overlay" @click="showSearch = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>搜索家长</h3>
          <button class="modal-close" @click="showSearch = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>搜索家长</label>
            <input
              type="text"
              v-model="searchParentQuery"
              placeholder="输入家长姓名或用户名"
              class="form-input"
              @input="searchParents"
            >
          </div>
          <div class="search-results">
            <div
              v-for="parent in searchResults"
              :key="parent.id"
              class="search-result-item"
              @click="selectParentFromSearch(parent)"
            >
              <div class="result-info">
                <div class="result-name">{{ parent.name }}</div>
                <div class="result-remark" v-if="parent.remark">{{ parent.remark }}</div>
                <div class="result-status">
                  <span v-if="parent.isOnline" class="status-online">在线</span>
                  <span v-else class="status-offline">离线</span>
                </div>
              </div>
            </div>
            <div v-if="searchParentQuery && searchResults.length === 0" class="no-results">
              未找到相关家长
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 家长信息弹窗 -->
    <div v-if="showParentInfo && selectedParent" class="modal-overlay" @click="showParentInfo = false">
      <div class="modal-content parent-info-modal" @click.stop>
        <div class="modal-header">
          <h3>家长资料</h3>
          <button class="modal-close" @click="showParentInfo = false">×</button>
        </div>
        <div class="modal-body">
          <div class="parent-profile">
            <h3>{{ selectedParent.name }}</h3>
            <p class="profile-child">孩子：{{ selectedParent.childName }}</p>
            <div class="profile-info">
              <div class="info-item">
                <span class="info-label">联系电话</span>
                <span class="info-value">{{ selectedParent.phone || '未设置' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">联系邮箱</span>
                <span class="info-value">{{ selectedParent.email || '未设置' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">在线时间</span>
                <span class="info-value">{{ selectedParent.onlineTime || '19:00-22:00' }}</span>
              </div>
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
              <label>教学经验（年）</label>
              <input
                type="number"
                v-model="teacherInfo.experience"
                placeholder="请输入教学经验（年）"
                min="0"
                max="50"
              />
            </div>
            <div class="form-item">
              <label>学生评价（星）</label>
              <input
                type="number"
                v-model="teacherInfo.rating"
                placeholder="请输入学生评价（0-5.0）"
                min="0"
                max="5"
                step="0.1"
              />
            </div>
            <div class="form-item">
              <label>在线时间</label>
              <input
                type="text"
                v-model="teacherInfo.onlineTime"
                placeholder="格式：HH:mm-HH:mm（如：9:00-18:00）"
                pattern="\d{2}:\d{2}-\d{2}:\d{2}"
              />
              <small class="form-hint">格式：HH:mm-HH:mm（如：9:00-18:00）</small>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-cancel" @click="showEditInfo = false">取消</button>
          <button class="btn btn-primary" @click="saveTeacherInfo">保存</button>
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
  name: 'ContactParent',
  data() {
    return {
      selectedParent: null,
      showAddParent: false,
      showParentInfo: false,
      showEmojiPicker: false,
      showFilePicker: false,
      showImagePicker: false,
      showSearch: false,
      showEditInfo: false,
      teacherInfo: {
        experience: '5',
        rating: '5.0',
        onlineTime: '9:00-18:00'
      },
      newMessage: '',
      expandedFaqs: [],
      searchParentQuery: '',
      parents: [
        {
          id: 1,
          name: '张妈妈',
          childName: '小明',
          avatar: 'https://via.placeholder.com/50/667eea/FFFFFF?text=张',
          lastMessage: '老师，小明最近学习怎么样？',
          lastTime: '10:30',
          unreadCount: 2,
          isOnline: true,
          phone: '138****8888',
          email: 'zhang@example.com',
          onlineHours: '周一至周五 18:00-21:00',
          description: '非常关心孩子的学习情况，经常主动与老师沟通。'
        },
        {
          id: 2,
          name: '李爸爸',
          childName: '小红',
          avatar: 'https://via.placeholder.com/50/764ba2/FFFFFF?text=李',
          lastMessage: '好的，我会督促她完成作业',
          lastTime: '昨天',
          unreadCount: 0,
          isOnline: false,
          phone: '139****9999',
          email: 'li@example.com',
          onlineHours: '周末全天',
          description: '工作较忙，但很重视孩子的教育。'
        },
        {
          id: 3,
          name: '王妈妈',
          childName: '小刚',
          avatar: 'https://via.placeholder.com/50/27ae60/FFFFFF?text=王',
          lastMessage: '谢谢老师的建议！',
          lastTime: '2天前',
          unreadCount: 1,
          isOnline: true,
          phone: '137****7777',
          email: 'wang@example.com',
          onlineHours: '每天 19:00-22:00',
          description: '积极配合老师工作，关注孩子的全面发展。'
        }
      ],
      messages: [],
      commonEmojis: ['😊', '😄', '😁', '👍', '❤️', '🎉', '👏', '💪', '🌟', '🎈'],
      faqs: [
        {
          question: '如何联系家长？',
          answer: '您可以在家长列表中选择要联系的家长，点击后即可开始聊天。也可以使用快速联系功能发送常见反馈。'
        },
        {
          question: '家长一般什么时候在线？',
          answer: '家长通常在晚上或周末在线，具体时间可以在家长资料中查看。'
        },
        {
          question: '可以发送文件或图片吗？',
          answer: '是的，您可以通过输入框上方的工具栏按钮发送文件、图片等附件，方便分享学习资料。'
        },
        {
          question: '如何反馈孩子的学习情况？',
          answer: '您可以使用快速联系功能中的"学习进度"、"学习表现"等模板，快速发送反馈信息。'
        }
      ],
      searchResults: [],
      loading: false,
      selectedFiles: [],
      selectedImages: [],
      uploading: false,
      uploadProgress: 0,
      currentUserId: null,
      onlineStatusTimer: null
    };
  },
  watch: {
    searchParentQuery(newVal) {
      if (newVal.trim()) {
        this.searchParents();
      } else {
        this.searchResults = [];
      }
    }
  },
  async mounted() {
    // 获取当前用户ID并连接WebSocket
    await this.initWebSocket();
    // 加载老师信息
    await this.loadTeacherInfo();
    // 加载家长列表
    this.loadParents();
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
    async loadParents() {
      this.loading = true;
      try {
        const response = await childEnglishApi.getConversations();
        let relatedParents = [];
        if (response && response.data && response.data.conversations) {
          // 转换为前端需要的格式
          relatedParents = response.data.conversations.map(conv => ({
            id: conv.id,
            name: conv.name,
            username: conv.username,
            childName: this.getChildName(conv), // 需要从用户信息中获取
            avatar: conv.avatar || `https://via.placeholder.com/50/667eea/FFFFFF?text=${conv.name ? conv.name.substring(0, 1) : 'U'}`,
            lastMessage: conv.lastMessage || '',
            lastTime: conv.lastTime || '',
            unreadCount: conv.unreadCount || 0,
            isOnline: conv.isOnline || false, // 从后端获取在线状态
            phone: conv.phone || '',
            email: conv.email || '',
            onlineTime: conv.onlineTime || '19:00-22:00',
            description: '',
            isRelated: conv.isRelated !== undefined ? conv.isRelated : true // 标记为有关系
          }));
        }

        // 从localStorage加载搜索添加的联系人
        const savedContacts = this.loadSavedContacts();
        const savedParentIds = new Set(relatedParents.map(p => p.id));

        // 合并搜索添加的联系人（排除已存在的）
        for (const saved of savedContacts) {
          if (!savedParentIds.has(saved.id)) {
            relatedParents.push({
              ...saved,
              isRelated: false // 搜索添加的标记为无关系
            });
          }
        }

        this.parents = relatedParents;

        // 自动选择第一个联系人（如果有的话）
        if (this.parents.length > 0 && !this.selectedParent) {
          console.log('自动选择第一个联系人:', this.parents[0]);
          this.selectParent(this.parents[0]);
        }
        this.loading = false;
      } catch (error) {
        console.error('加载家长列表失败:', error);
        // 如果API失败，使用空列表
        this.parents = [];
        this.loading = false;

        // 即使API失败，也尝试加载localStorage中保存的联系人
        try {
          const savedContacts = this.loadSavedContacts();
          if (savedContacts.length > 0) {
            this.parents = savedContacts.map(saved => ({
              ...saved,
              isRelated: false // 搜索添加的标记为无关系
            }));
            console.log('从localStorage加载了', this.parents.length, '个联系人');
          }
        } catch (e) {
          console.error('从localStorage加载联系人失败:', e);
        }
      }
    },

    getChildName(conv) {
      // 从conversation数据中获取孩子名字
      return conv.childName || '孩子';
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
        if (this.selectedParent && message.senderId === this.selectedParent.id) {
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
          this.markConversationAsRead(this.selectedParent.id);
        } else {
          // 更新对应联系人的未读消息数和最后消息
          const parent = this.parents.find(p => p.id === message.senderId);
          if (parent) {
            parent.unreadCount = (parent.unreadCount || 0) + 1;
            parent.lastMessage = message.content;
            parent.lastTime = new Date(message.createTime).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
          } else {
            // 如果联系人不在列表中，重新加载联系人列表（可能新增了联系人）
            console.log('收到新消息，但联系人不在列表中，重新加载联系人列表');
            this.loadParents();
          }
        }
      } else if (message.type === 'user_online' || message.type === 'user_offline') {
        // 在线状态更新
        const parent = this.parents.find(p => p.id === message.userId);
        if (parent) {
          parent.isOnline = message.type === 'user_online';
        }
        // 如果当前选中的家长状态更新，也要更新selectedParent
        if (this.selectedParent && this.selectedParent.id === message.userId) {
          this.selectedParent.isOnline = message.type === 'user_online';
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

    async selectParent(parent) {
      this.selectedParent = parent;
      // 加载该家长的聊天记录
      await this.loadMessages(parent.id);
      // 滚动到底部后，标记消息为已读
      this.$nextTick(() => {
        this.scrollToBottom();
        // 延迟标记为已读，确保用户看到了消息
        setTimeout(() => {
          this.markConversationAsRead(parent.id);
        }, 500);
      });
    },

    // 标记对话为已读
    async markConversationAsRead(parentId) {
      try {
        console.log('📖 标记消息为已读: parentId=', parentId);
        // 调用API标记消息为已读
        await childEnglishApi.markAsRead(parentId);
        // 更新前端未读消息数
        const parent = this.parents.find(p => p.id === parentId);
        if (parent) {
          parent.unreadCount = 0;
        }
        console.log('✅ 消息已标记为已读');
      } catch (error) {
        console.error('❌ 标记消息为已读失败:', error);
      }
    },

    async loadMessages(parentId) {
      try {
        console.log('📥 加载聊天记录: parentId=', parentId);
        const response = await childEnglishApi.getConversation(parentId);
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
          // 更新每个家长的在线状态
          response.data.conversations.forEach(conv => {
            const parent = this.parents.find(p => p.id === conv.id);
            if (parent) {
              parent.isOnline = conv.isOnline || false;
            }
            // 如果当前选中的家长，也要更新selectedParent
            if (this.selectedParent && this.selectedParent.id === conv.id) {
              this.selectedParent.isOnline = conv.isOnline || false;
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
          }
        } catch (error) {
          console.error(`上传文件 ${file.name} 失败:`, error);
          showAlert({ title: '上传失败', message: `文件 ${file.name} 上传失败`, variant: 'error' });
        }
      }

      // 上传图片
      for (const imageData of this.selectedImages) {
        try {
          this.uploading = true;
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
          }
        } catch (error) {
          console.error(`上传图片 ${imageData.name} 失败:`, error);
          showAlert({ title: '上传失败', message: `图片 ${imageData.name} 上传失败`, variant: 'error' });
        }
      }

      this.uploading = false;
      this.uploadProgress = 0;
      return attachments;
    },

    async sendMessage() {
      if ((!this.newMessage.trim() && this.selectedFiles.length === 0 && this.selectedImages.length === 0) || !this.selectedParent) {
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
      if (this.selectedParent) {
        this.selectedParent.lastMessage = messageText;
        this.selectedParent.lastTime = message.time;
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
        if (!this.selectedParent || !this.selectedParent.id) {
          console.error('❌ 发送消息失败: 未选择联系人');
          showAlert({ title: '提示', message: '请先选择要发送消息的家长', variant: 'warning' });
          this.messages.pop(); // 移除刚添加的消息
          return;
        }

        // 验证receiverId是否有效（不能发送给自己）
        if (this.selectedParent.id === this.currentUserId) {
          console.error('❌ 发送消息失败: 不能发送消息给自己', {
            receiverId: this.selectedParent.id,
            currentUserId: this.currentUserId
          });
          showAlert({ title: '提示', message: '不能发送消息给自己，请选择其他联系人', variant: 'warning' });
          this.messages.pop(); // 移除刚添加的消息
          return;
        }

        console.log('发送消息: receiverId=', this.selectedParent.id, 'currentUserId=', this.currentUserId);

        // 优先使用WebSocket发送
        if (websocketService.isConnected()) {
          const sent = websocketService.sendMessage(
            this.selectedParent.id,
            messageText,
            attachments && attachments.length > 0 ? 'file' : 'text',
            attachmentsJson
          );
          if (!sent) {
            // WebSocket发送失败，降级到HTTP API
            await childEnglishApi.sendMessage({
              receiverId: this.selectedParent.id,
              content: messageText,
              messageType: attachments && attachments.length > 0 ? 'file' : 'text',
              attachments: attachmentsJson
            });
          }
        } else {
          // WebSocket未连接，使用HTTP API
          await childEnglishApi.sendMessage({
            receiverId: this.selectedParent.id,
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
      if (!this.selectedParent) {
        showAlert({ title: '提示', message: '请先选择一位家长', variant: 'warning' });
        return;
      }

      const templates = {
        progress: `您好，${this.selectedParent.childName}最近的学习进度如下：\n\n学习完成度：85%\n本周学习时长：2.5小时\n完成课程：5节\n\n总体表现良好，继续保持！`,
        performance: `您好，关于${this.selectedParent.childName}的学习表现：\n\n✅ 优点：\n- 学习态度积极\n- 作业完成及时\n- 课堂参与度高\n\n💡 建议：\n- 可以增加阅读练习\n- 多进行口语练习`,
        homework: `您好，${this.selectedParent.childName}的作业反馈：\n\n✅ 已完成作业：\n- 单词练习\n- 听力训练\n\n📝 待完成：\n- 阅读练习\n\n请督促孩子按时完成作业。`,
        suggestion: `您好，关于${this.selectedParent.childName}的学习建议：\n\n1. 每天坚持学习15-20分钟\n2. 多听英语音频，培养语感\n3. 鼓励孩子多说多练\n4. 定期复习已学内容\n\n希望这些建议对您有帮助！`
      };

      this.newMessage = templates[type] || '';
      // 自动发送快速联系消息
      if (this.newMessage) {
        this.sendMessage();
      }
    },

    async searchParents() {
      if (!this.searchParentQuery.trim()) {
        this.searchResults = [];
        return;
      }

      try {
        // TODO: 调用API搜索家长
        // const response = await childEnglishApi.searchParents(this.searchParentQuery);
        // if (response && response.data) {
        //   this.searchResults = response.data;
        // }
        // 临时使用示例数据
        this.searchResults = this.parents.filter(parent =>
          parent.name.includes(this.searchParentQuery) ||
          parent.childName.includes(this.searchParentQuery)
        );
      } catch (error) {
        console.error('搜索家长失败:', error);
      }
    },

    // 删除对话（从列表中移除，不删除数据库记录）
    deleteParent(parent) {
      // 有关系的联系人不能删除
      if (parent.isRelated) {
        showAlert({ title: '提示', message: '有关系的联系人不能删除', variant: 'warning' });
        return;
      }

      showConfirm({
        title: '删除对话',
        message: `确定要删除与${parent.name}的对话吗？\n（消息记录不会被删除）`,
        confirmText: '删除',
        cancelText: '取消',
        variant: 'warning'
      }).then((ok) => {
        if (!ok) return;

        // 如果删除的是当前选中的家长，清空选中状态
        if (this.selectedParent && this.selectedParent.id === parent.id) {
          this.selectedParent = null;
          this.messages = [];
        }

        // 从列表中移除
        const index = this.parents.findIndex(p => p.id === parent.id);
        if (index > -1) {
          this.parents.splice(index, 1);
          console.log('✅ 已删除对话:', parent.name);
        }

        // 从localStorage中删除
        this.removeSavedContact(parent.id);
      });
    },

    // 从localStorage加载保存的联系人
    loadSavedContacts() {
      try {
        const saved = localStorage.getItem('teacher_saved_contacts');
        if (saved) {
          return JSON.parse(saved);
        }
      } catch (error) {
        console.error('加载保存的联系人失败:', error);
      }
      return [];
    },

    // 保存联系人到localStorage
    saveContact(parent) {
      try {
        const saved = this.loadSavedContacts();
        // 检查是否已存在
        const exists = saved.find(p => p.id === parent.id);
        if (!exists) {
          saved.push({
            id: parent.id,
            name: parent.name,
            username: parent.username,
            childName: parent.childName || '孩子',
            phone: parent.phone || '',
            email: parent.email || '',
            onlineTime: parent.onlineTime || '19:00-22:00'
          });
          localStorage.setItem('teacher_saved_contacts', JSON.stringify(saved));
          console.log('✅ 已保存联系人到localStorage:', parent.name);
        }
      } catch (error) {
        console.error('保存联系人失败:', error);
      }
    },

    // 从localStorage删除联系人
    removeSavedContact(parentId) {
      try {
        const saved = this.loadSavedContacts();
        const filtered = saved.filter(p => p.id !== parentId);
        localStorage.setItem('teacher_saved_contacts', JSON.stringify(filtered));
        console.log('✅ 已从localStorage删除联系人:', parentId);
      } catch (error) {
        console.error('删除保存的联系人失败:', error);
      }
    },

    // 从搜索结果中选择家长，直接打开对话框
    async selectParentFromSearch(parent) {
      // 构建家长对象
      const parentObj = {
        id: parent.id,
        name: parent.name,
        username: parent.username,
        childName: this.extractChildNameFromRemark(parent.remark) || '孩子',
        phone: parent.phone || '',
        email: parent.email || '',
        onlineTime: parent.onlineTime || '19:00-22:00',
        isOnline: parent.isOnline || false,
        lastMessage: '',
        lastTime: '',
        unreadCount: 0,
        isRelated: false // 搜索添加的标记为无关系
      };

      // 检查是否已经在列表中
      const existingParent = this.parents.find(p => p.id === parent.id);
      if (existingParent) {
        // 如果已存在，直接选择
        this.selectParent(existingParent);
      } else {
        // 如果不存在，添加到列表并选择
        this.parents.push(parentObj);
        // 保存到localStorage（搜索添加的联系人）
        this.saveContact(parentObj);
        this.selectParent(parentObj);
      }

      // 关闭搜索弹窗
      this.showSearch = false;
      this.searchParentQuery = '';
      this.searchResults = [];
    },

    // 从备注中提取孩子名字（备注格式：孩子名(班级)、孩子名(班级)）
    extractChildNameFromRemark(remark) {
      if (!remark || remark === '暂无学生') {
        return null;
      }
      // 备注格式：孩子名(班级)、孩子名(班级)
      // 提取第一个孩子名
      const parts = remark.split('、');
      if (parts.length > 0) {
        const firstPart = parts[0];
        // 如果有括号，提取括号前的部分
        const index = firstPart.indexOf('(');
        if (index > 0) {
          return firstPart.substring(0, index);
        }
        return firstPart;
      }
      return null;
    },

    // 搜索家长
    async searchParents() {
      if (!this.searchParentQuery || this.searchParentQuery.trim().length === 0) {
        this.searchResults = [];
        return;
      }

      try {
        const response = await childEnglishApi.searchContacts(this.searchParentQuery.trim(), '01');
        if (response && response.data && response.data.contacts) {
          this.searchResults = response.data.contacts;
          console.log('✅ 搜索家长成功:', this.searchResults);
        } else {
          this.searchResults = [];
        }
      } catch (error) {
        console.error('❌ 搜索家长失败:', error);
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

    // 加载老师信息
    async loadTeacherInfo() {
      try {
        // 从localStorage加载教学经验和学生评价（前端存储）
        const savedExperience = localStorage.getItem('teacher_experience');
        const savedRating = localStorage.getItem('teacher_rating');

        // 从API获取在线时间（后端存储）
        const response = await childEnglishApi.getUserInfo();
        if (response && response.data && response.data.user) {
          const user = response.data.user;
          this.teacherInfo = {
            experience: savedExperience || '5',
            rating: savedRating || '5.0',
            onlineTime: user.onlineTime || '9:00-18:00'
          };
          console.log('✅ 老师信息加载成功:', this.teacherInfo);
        } else {
          // 如果API失败，使用默认值
          this.teacherInfo = {
            experience: savedExperience || '5',
            rating: savedRating || '5.0',
            onlineTime: '9:00-18:00'
          };
        }
      } catch (error) {
        console.error('❌ 加载老师信息失败:', error);
        // 使用默认值
        const savedExperience = localStorage.getItem('teacher_experience');
        const savedRating = localStorage.getItem('teacher_rating');
        this.teacherInfo = {
          experience: savedExperience || '5',
          rating: savedRating || '5.0',
          onlineTime: '9:00-18:00'
        };
      }
    },

    // 保存老师信息
    async saveTeacherInfo() {
      // 验证在线时间格式（允许一位或两位数字，如 9:00 或 09:00）
      if (this.teacherInfo.onlineTime && !this.teacherInfo.onlineTime.match(/^\d{1,2}:\d{2}-\d{1,2}:\d{2}$/)) {
        await showAlert({
          title: '提示',
          message: '在线时间格式不正确，应为：HH:mm-HH:mm（如：9:00-18:00 或 09:00-18:00）',
          variant: 'warning'
        });
        return;
      }

      // 验证教学经验（0-50年）
      const experience = parseInt(this.teacherInfo.experience);
      if (isNaN(experience) || experience < 0 || experience > 50) {
        await showAlert({ title: '提示', message: '教学经验应在0-50年之间', variant: 'warning' });
        return;
      }

      // 验证学生评价（0-5.0）
      const rating = parseFloat(this.teacherInfo.rating);
      if (isNaN(rating) || rating < 0 || rating > 5) {
        await showAlert({ title: '提示', message: '学生评价应在0-5.0之间', variant: 'warning' });
        return;
      }

      try {
        // 保存教学经验和学生评价到localStorage（前端存储）
        localStorage.setItem('teacher_experience', this.teacherInfo.experience);
        localStorage.setItem('teacher_rating', this.teacherInfo.rating);

        // 保存在线时间到数据库（后端存储）
        const response = await childEnglishApi.updateTeacherInfo({
          onlineTime: this.teacherInfo.onlineTime || '9:00-18:00'
        });

        if (response && response.code === 200) {
          await showAlert({ title: '成功', message: '信息更新成功', variant: 'success' });
          this.showEditInfo = false;
          // 重新加载老师信息
          await this.loadTeacherInfo();
        } else {
          await showAlert({
            title: '操作失败',
            message: response.msg || '信息更新失败',
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('❌ 保存老师信息失败:', error);
        await showAlert({ title: '操作失败', message: '信息更新失败，请稍后重试', variant: 'error' });
      }
    },

    formatChatHistory() {
      // 格式化最近5条消息作为历史
      if (!this.selectedParent || !this.messages || this.messages.length === 0) {
        return '';
      }
      return this.messages.slice(-5).map(m =>
        `${m.isOwn ? '我' : this.selectedParent.name}: ${m.text}`
      ).join('\n');
    },

    async getAISuggestion() {
      if (!this.newMessage.trim() || !this.selectedParent) {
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
          role: 'teacher'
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
    },

    isVipParent(parent) {
      if (!parent) return false;
      if (parent.isVip === true) return true;
      const key = 'vip_parents';
      let vipList = [];
      try {
        vipList = JSON.parse(localStorage.getItem(key) || '[]');
      } catch (e) {
        vipList = [];
      }
      return !!(parent.username && vipList.includes(parent.username));
    }
  }
};
</script>

<style scoped>
.contact-parent {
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

.parents-sidebar,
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

.add-parent-btn {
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

.add-parent-btn:hover {
  transform: scale(1.1);
}

.parents-list {
  flex: 1;
  overflow-y: auto;
}

.parent-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.parent-item:hover {
  background: #f8f9fa;
}

.parent-item.active {
  background: #f0f4ff;
  border-left: 4px solid #667eea;
}

.parent-avatar {
  position: relative;
  flex-shrink: 0;
}

.parent-avatar img {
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

.parent-info {
  flex: 1;
  min-width: 0;
}

.parent-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 3px;
}

.parent-child {
  font-size: 12px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.parent-last-message {
  font-size: 12px;
  color: #95a5a6;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.parent-time {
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

.parent-item:hover .delete-btn {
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

.vip-badge {
  display: inline-block;
  margin-left: 8px;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 900;
  color: #fff;
  background: linear-gradient(135deg, #f6b93b, #e58e26);
}

.vip-child-badge {
  display: inline-block;
  margin-left: 8px;
  padding: 1px 6px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 900;
  color: #6c5ce7;
  background: rgba(108, 92, 231, 0.12);
  border: 1px solid rgba(108, 92, 231, 0.25);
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

.chat-parent-info {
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

.chat-child {
  font-size: 12px;
  color: #7f8c8d;
  margin-top: 3px;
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
  white-space: pre-wrap;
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

.no-parent-selected {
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

.no-parent-selected h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.add-parent-main-btn {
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

.add-parent-main-btn:hover {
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

.result-child {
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

.parent-info-modal {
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

.parent-profile {
  text-align: center;
}

.profile-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 15px;
}

.parent-profile h3 {
  color: #2c3e50;
  margin-bottom: 5px;
}

.profile-child {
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

  .parents-sidebar {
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
