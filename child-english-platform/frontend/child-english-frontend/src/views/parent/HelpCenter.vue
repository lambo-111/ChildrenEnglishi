<template>
  <div class="help-center">
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>❓ 帮助中心</h1>
    </div>

    <div class="content-container">
      <div class="help-sections">
        <div class="help-card">
          <h2>常见问题</h2>
          <div
            v-for="(item, index) in faqs"
            :key="index"
            class="help-item"
            :class="{ expanded: expandedFaqs.includes(index) }"
            @click="toggleFaq(index)"
          >
            <div class="help-q">
              <span>{{ index + 1 }}. {{ item.question }}</span>
              <span class="help-toggle">{{ expandedFaqs.includes(index) ? '−' : '+' }}</span>
            </div>
            <div v-if="expandedFaqs.includes(index)" class="help-a">{{ item.answer }}</div>
          </div>
        </div>

        <div class="help-card">
          <h2>留言区域</h2>
          <div class="help-desc hint-box">
            请一次性输入关键留言信息，管理员在工作时间看见会处理，6小时内仅允许发送一次留言。
          </div>

          <div class="message-form">
            <textarea
              v-model="messageContent"
              class="message-input"
              placeholder="请描述你的问题/建议（后续会接入6小时限制与回复查询）"
              rows="4"
            ></textarea>
            <div class="message-actions">
              <button class="primary-btn" @click.stop="submitMessage">提交留言</button>
              <button class="secondary-btn" @click.stop="viewReplies">查看对应留言回复</button>
            </div>
          </div>
        </div>

        <div class="help-card">
          <h2>问题反馈</h2>
          <div class="help-desc">如遇到功能异常、数据不更新、无法登录等问题，可先尝试刷新页面或重新登录。</div>
          <div class="help-desc">仍无法解决时，请截图并联系管理员或老师协助处理。</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { showAlert } from '@/services/dialogService';
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'HelpCenter',
  data() {
    return {
      expandedFaqs: [],
      messageContent: '',
      myMessages: [],
      faqs: [
        {
          question: '如何查看孩子的学习进度？',
          answer: '在首页“家长监控中心”点击“学习进度”，选择孩子后即可查看统计与详情。'
        },
        {
          question: '如何制定学习计划？',
          answer: '在首页点击“学习计划”，可为不同孩子创建任务并设置周期与目标。'
        },
        {
          question: '如何联系老师？',
          answer: '在首页点击“联系老师”，选择老师后即可发送消息沟通。'
        }
      ]
    };
  },
  methods: {
    formatTime(value) {
      if (!value) return '-';
      try {
        const d = typeof value === 'string' || typeof value === 'number' ? new Date(value) : value;
        if (Number.isNaN(d.getTime())) return String(value);
        const pad = (n) => String(n).padStart(2, '0');
        return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
      } catch (e) {
        return String(value);
      }
    },
    goBack() {
      this.$router.push('/');
    },
    //FAQ展开/收起功能（第101-108行）：实现原理： 使用数组记录展开的FAQ索引，通过数组操作实现展开/收起状态切换。
    toggleFaq(index) {
      const pos = this.expandedFaqs.indexOf(index);
      if (pos >= 0) {
        this.expandedFaqs.splice(pos, 1);
      } else {
        this.expandedFaqs.push(index);
      }
    },
    //留言提交功能（第109-127行）：实现原理： 调用API提交留言，成功后清空输入框并显示成功提示。
    async submitMessage() {
      if (!this.messageContent.trim()) {
        await showAlert({ title: '提示', message: '请先输入留言内容', variant: 'warning' });
        return;
      }
      try {
        const response = await childEnglishApi.submitFeedbackMessage({ content: this.messageContent.trim() });
        if (response && response.code === 200) {
          this.messageContent = '';
          await showAlert({ title: '提示', message: '留言提交成功', variant: 'success' });
        }
      } catch (error) {
        await showAlert({
          title: '提交失败',
          message: error?.response?.data?.message || error.message || '网络错误',
          variant: 'error'
        });
      }
    },
    //查看回复功能（第128-167行）：实现原理： 获取留言列表，格式化显示留言内容和回复状态。
    async viewReplies() {
      try {
        const response = await childEnglishApi.getMyFeedbackMessages();
        if (response && response.code === 200) {
          this.myMessages = response.data?.items || [];
          if (this.myMessages.length === 0) {
            await showAlert({ title: '留言记录', message: '暂无留言记录', variant: 'info' });
            return;
          }

          const text = this.myMessages
            .slice(0, 10)
            .map((m, idx) => {
              const askTime = this.formatTime(m.createTime);
              const hasReply = m && m.status === 1 && m.replyContent && String(m.replyContent).trim();
              const replyTime = hasReply ? this.formatTime(m.replyTime) : '-';
              const replyText = hasReply ? m.replyContent : '暂未回复，耐心等待或联系班主任。';
              return (
                `${idx + 1}. 留言时间：${askTime}\n` +
                `留言内容：${m.content || ''}\n\n` +
                `回复时间：${replyTime}\n` +
                `回复内容：${replyText}`
              );
            })
            .join('\n\n----------------\n\n');

          await showAlert({
            title: '留言记录（最近10条）',
            message: text,
            variant: 'info'
          });
        }
      } catch (error) {
        await showAlert({
          title: '获取失败',
          message: error?.response?.data?.message || error.message || '网络错误',
          variant: 'error'
        });
      }
    }
  }
};
</script>

<style scoped>
.help-center {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #fff;
  padding: 10px 0 20px;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.35);
  color: #fff;
  padding: 8px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.28);
}

.content-container {
  max-width: 1100px;
  margin: 0 auto;
}

.help-sections {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

.help-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 18px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.help-card h2 {
  margin: 0 0 12px;
  font-size: 18px;
  color: #2d3748;
}

.help-item {
  padding: 12px;
  border-radius: 12px;
  background: #f7fafc;
  border: 1px solid #edf2f7;
  cursor: pointer;
  transition: background 0.15s ease;
}

.help-item:hover {
  background: #eef2f7;
}

.help-item + .help-item {
  margin-top: 10px;
}

.help-q {
  font-weight: 700;
  color: #2d3748;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.help-toggle {
  font-size: 18px;
  color: #4a5568;
  flex: 0 0 auto;
}

.help-a,
.help-desc {
  color: #4a5568;
  line-height: 1.7;
}

.help-a {
  margin-top: 8px;
}

.hint-box {
  background: #fffaf0;
  border: 1px solid #feebc8;
  color: #744210;
  border-radius: 12px;
  padding: 12px;
}

.message-form {
  margin-top: 12px;
}

.message-input {
  width: 100%;
  resize: vertical;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  padding: 12px;
  font-size: 14px;
  outline: none;
  background: #fff;
}

.message-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.18);
}

.message-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.primary-btn,
.secondary-btn {
  border-radius: 10px;
  padding: 10px 14px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.15s ease;
}

.primary-btn {
  background: #667eea;
  color: #fff;
}

.primary-btn:hover {
  background: #5a67d8;
}

.secondary-btn {
  background: #fff;
  border-color: #cbd5e0;
  color: #2d3748;
}

.secondary-btn:hover {
  background: #f7fafc;
}

.help-desc + .help-desc {
  margin-top: 8px;
}
</style>
