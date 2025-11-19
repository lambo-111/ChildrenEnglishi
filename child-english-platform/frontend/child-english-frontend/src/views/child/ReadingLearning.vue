<template>
  <div class="reading-learning">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>📚 绘本阅读</h1>
    </div>

    <!-- 标签页导航 -->
    <div class="tabs-nav">
      <button
        :class="['tab-btn', { active: currentTab === 'bookshelf' }]"
        @click="currentTab = 'bookshelf'"
      >
        📖 书架
      </button>
      <button
        :class="['tab-btn', { active: currentTab === 'reader' }]"
        @click="currentTab = 'reader'"
        :disabled="!currentBook"
      >
        📖 阅读
      </button>
      <button
        :class="['tab-btn', { active: currentTab === 'report' }]"
        @click="currentTab = 'report'"
      >
        📊 报告
      </button>
    </div>

    <!-- 绘本书架界面 -->
    <div v-if="currentTab === 'bookshelf'" class="bookshelf-container">
      <div class="bookshelf-card">
        <!-- 书架背景 -->
        <div class="bookshelf-background">
          <div class="shelf shelf-1"></div>
          <div class="shelf shelf-2"></div>
          <div class="shelf shelf-3"></div>
        </div>

        <!-- 绘本列表 -->
        <div class="books-grid">
          <div
            v-for="book in books"
            :key="book.id"
            :class="['book-item', { completed: book.progress === 100 }]"
            @click="openBook(book)"
          >
            <!-- 绘本封面 -->
            <div class="book-cover">
              <div class="cover-image" :style="{ backgroundImage: `url(${book.cover || defaultCover})` }">
                <div v-if="!book.cover" class="cover-placeholder">
                  <div class="cover-icon">📚</div>
                </div>
              </div>
              <!-- 难度角标 -->
              <div class="difficulty-badge" :class="`difficulty-${book.difficulty}`">
                {{ getDifficultyText(book.difficulty) }}
              </div>
              <!-- 进度贴纸 -->
              <div v-if="book.progress > 0" class="progress-sticker" :class="{ completed: book.progress === 100 }">
                <span v-if="book.progress === 100">✓ 已读完</span>
                <span v-else>{{ book.progress }}%</span>
              </div>
            </div>
            <!-- 绘本标题 -->
            <div class="book-title">{{ book.title }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 阅读器界面 -->
    <div v-if="currentTab === 'reader' && currentBook" class="reader-container">
      <!-- 模式选择浮窗 -->
      <div v-if="!readingMode" class="mode-selector-overlay" @click.self="closeModeSelector">
        <div class="mode-selector-modal">
          <h2>选择阅读模式</h2>
          <div class="mode-options">
            <button class="mode-btn" @click="startReading('accompany')">
              <div class="mode-icon">👨‍👩‍👧</div>
              <div class="mode-title">伴读模式</div>
              <div class="mode-desc">家长陪伴，互动学习</div>
            </button>
            <button class="mode-btn" @click="startReading('follow')">
              <div class="mode-icon">🎤</div>
              <div class="mode-title">跟读模式</div>
              <div class="mode-desc">跟读练习，提升发音</div>
            </button>
            <button class="mode-btn" @click="startReading('auto')">
              <div class="mode-icon">▶️</div>
              <div class="mode-title">自动播放</div>
              <div class="mode-desc">自动朗读，轻松聆听</div>
            </button>
          </div>
        </div>
      </div>

      <!-- 阅读器主界面 -->
      <div v-if="readingMode" class="reader-card">
        <!-- 阅读器头部 -->
        <div class="reader-header">
          <button class="reader-back-btn" @click="exitReader">← 返回书架</button>
          <h2 class="reader-title">{{ currentBook.title }}</h2>
          <div class="reader-progress">
            <span>第 {{ currentPage + 1 }} / {{ currentBook.pages.length }} 页</span>
          </div>
        </div>

        <!-- 阅读内容区域 -->
        <div class="reader-content">
          <!-- 左侧：绘本插图 -->
          <div class="reader-image-section">
            <div class="book-image">
              <img
                :src="currentBook.pages[currentPage]?.image || defaultImage"
                :alt="`第${currentPage + 1}页`"
                @error="handleImageError"
              />
            </div>
          </div>

          <!-- 右侧：英文文本 -->
          <div class="reader-text-section">
            <div class="text-content">
              <div
                v-for="(sentence, index) in currentBook.pages[currentPage]?.sentences || []"
                :key="index"
                :class="['sentence-item', { active: currentSentenceIndex === index, highlighted: currentSentenceIndex === index }]"
                @click="playSentence(index)"
              >
                <span class="sentence-text">{{ sentence.text }}</span>
                <div class="sentence-actions">
                  <button class="action-btn play-btn" @click.stop="playSentence(index)">
                    🔊
                  </button>
                  <button
                    v-if="readingMode === 'follow'"
                    class="action-btn follow-btn"
                    @click.stop="startFollowRead(index)"
                  >
                    🎤
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 家长提示（伴读模式） -->
        <div v-if="readingMode === 'accompany' && currentBook.pages[currentPage]?.parentTip" class="parent-tip">
          <div class="tip-icon">💡</div>
          <div class="tip-content">
            <div class="tip-title">家长提示</div>
            <div class="tip-text">{{ currentBook.pages[currentPage].parentTip }}</div>
          </div>
        </div>

        <!-- 阅读器底部控制 -->
        <div class="reader-controls">
          <button class="control-btn" @click="previousPage" :disabled="currentPage === 0">
            ← 上一页
          </button>
          <div class="page-indicator">
            <div
              v-for="(page, index) in currentBook.pages"
              :key="index"
              :class="['page-dot', { active: currentPage === index }]"
              @click="goToPage(index)"
            ></div>
          </div>
          <button class="control-btn" @click="nextPage" :disabled="currentPage === currentBook.pages.length - 1">
            下一页 →
          </button>
        </div>

        <!-- 隐藏的音频元素 -->
        <audio ref="audioPlayer" @ended="onAudioEnded"></audio>
      </div>
    </div>

    <!-- 阅读报告界面 -->
    <div v-if="currentTab === 'report'" class="report-container">
      <div class="report-card">
        <!-- 数据概览 -->
        <div class="report-overview">
          <!-- 本月阅读量勋章 -->
          <div class="stat-badge">
            <div class="badge-icon">🏆</div>
            <div class="badge-content">
              <div class="badge-value">{{ monthlyReadCount }}</div>
              <div class="badge-label">本月阅读量</div>
            </div>
          </div>

          <!-- 平均跟读准确率仪表盘 -->
          <div class="stat-gauge">
            <div class="gauge-header">
              <span class="gauge-icon">📊</span>
              <span class="gauge-title">平均跟读准确率</span>
            </div>
            <div class="gauge-container">
              <div class="gauge-circle">
                <svg class="gauge-svg" viewBox="0 0 120 120">
                  <circle
                    class="gauge-bg"
                    cx="60"
                    cy="60"
                    r="50"
                    fill="none"
                    stroke="#e0e0e0"
                    stroke-width="8"
                  />
                  <circle
                    class="gauge-fill"
                    cx="60"
                    cy="60"
                    r="50"
                    fill="none"
                    stroke="#667eea"
                    stroke-width="8"
                    :stroke-dasharray="`${averageAccuracy * 3.14} 314`"
                    stroke-dashoffset="78.5"
                    transform="rotate(-90 60 60)"
                  />
                </svg>
                <div class="gauge-value">{{ averageAccuracy }}%</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 详细清单 -->
        <div class="report-details">
          <h3 class="details-title">阅读记录</h3>
          <div class="reading-records">
            <div
              v-for="record in readingRecords"
              :key="record.id"
              class="record-item"
            >
              <div class="record-book-info">
                <div class="record-cover">
                  <img :src="record.bookCover || defaultCover" :alt="record.bookTitle" />
                </div>
                <div class="record-info">
                  <div class="record-title">{{ record.bookTitle }}</div>
                  <div class="record-date">{{ record.readDate }}</div>
                </div>
              </div>
              <div class="record-scores">
                <div v-for="(score, index) in record.scores" :key="index" class="score-item">
                  <span class="score-label">第{{ index + 1 }}次</span>
                  <span class="score-value" :class="getScoreClass(score)">{{ score }}%</span>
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
export default {
  name: 'ReadingLearning',
  data() {
    return {
      currentTab: 'bookshelf',
      currentBook: null,
      readingMode: null, // 'accompany', 'follow', 'auto'
      currentPage: 0,
      currentSentenceIndex: -1,
      defaultCover: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjQ4IiBmaWxsPSIjY2NjIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+4pyFPC90ZXh0Pjwvc3ZnPg==',
      defaultImage: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjI0IiBmaWxsPSIjY2NjIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+6L+Z6YeM5Zu+54mHPC90ZXh0Pjwvc3ZnPg==',
      books: [
        {
          id: 1,
          title: 'The Very Hungry Caterpillar',
          cover: '',
          difficulty: 'easy',
          progress: 100,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'In the light of the moon, a little egg lay on a leaf.', audio: '' },
                { text: 'One Sunday morning, the warm sun came up.', audio: '' },
                { text: 'Pop! Out of the egg came a tiny and very hungry caterpillar.', audio: '' }
              ],
              parentTip: '可以问孩子："毛毛虫吃了什么？"引导孩子观察图片中的食物。'
            },
            {
              image: '',
              sentences: [
                { text: 'He started to look for some food.', audio: '' },
                { text: 'On Monday, he ate through one apple.', audio: '' },
                { text: 'But he was still hungry.', audio: '' }
              ],
              parentTip: '让孩子数一数毛毛虫吃了多少个苹果，练习数字。'
            }
          ]
        },
        {
          id: 2,
          title: 'Brown Bear, Brown Bear',
          cover: '',
          difficulty: 'easy',
          progress: 60,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'Brown bear, brown bear, what do you see?', audio: '' },
                { text: 'I see a red bird looking at me.', audio: '' }
              ],
              parentTip: '可以教孩子认识颜色，指着图片问："这是什么颜色？"'
            },
            {
              image: '',
              sentences: [
                { text: 'Red bird, red bird, what do you see?', audio: '' },
                { text: 'I see a yellow duck looking at me.', audio: '' }
              ],
              parentTip: '让孩子模仿动物的叫声，增加趣味性。'
            }
          ]
        },
        {
          id: 3,
          title: 'Where the Wild Things Are',
          cover: '',
          difficulty: 'medium',
          progress: 0,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'The night Max wore his wolf suit and made mischief of one kind and another.', audio: '' },
                { text: 'His mother called him "WILD THING!"', audio: '' }
              ],
              parentTip: '可以问孩子："Max为什么被妈妈叫野东西？"讨论行为规范。'
            }
          ]
        },
        {
          id: 4,
          title: 'Goodnight Moon',
          cover: '',
          difficulty: 'easy',
          progress: 30,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'In the great green room, there was a telephone.', audio: '' },
                { text: 'And a red balloon, and a picture of a cow jumping over the moon.', audio: '' }
              ],
              parentTip: '睡前故事，可以让孩子指认房间里的物品。'
            }
          ]
        },
        {
          id: 5,
          title: 'The Cat in the Hat',
          cover: '',
          difficulty: 'medium',
          progress: 0,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'The sun did not shine. It was too wet to play.', audio: '' },
                { text: 'So we sat in the house all that cold, cold, wet day.', audio: '' }
              ],
              parentTip: '可以问孩子："下雨天可以做什么？"引导思考。'
            }
          ]
        },
        {
          id: 6,
          title: 'Green Eggs and Ham',
          cover: '',
          difficulty: 'easy',
          progress: 0,
          pages: [
            {
              image: '',
              sentences: [
                { text: 'I am Sam. Sam I am.', audio: '' },
                { text: 'I do not like green eggs and ham.', audio: '' }
              ],
              parentTip: '可以讨论食物的喜好，问孩子："你喜欢吃什么？"'
            }
          ]
        }
      ],
      monthlyReadCount: 8,
      averageAccuracy: 85,
      readingRecords: [
        {
          id: 1,
          bookTitle: 'The Very Hungry Caterpillar',
          bookCover: '',
          readDate: '2024-01-15',
          scores: [90, 95, 88]
        },
        {
          id: 2,
          bookTitle: 'Brown Bear, Brown Bear',
          bookCover: '',
          readDate: '2024-01-14',
          scores: [85, 90]
        },
        {
          id: 3,
          bookTitle: 'Goodnight Moon',
          bookCover: '',
          readDate: '2024-01-13',
          scores: [80]
        }
      ]
    };
  },
  methods: {
    goBack() {
      this.$router.push('/');
    },
    openBook(book) {
      this.currentBook = { ...book };
      this.currentPage = 0;
      this.currentSentenceIndex = -1;
      this.readingMode = null; // 显示模式选择浮窗
      this.currentTab = 'reader';
    },
    startReading(mode) {
      this.readingMode = mode;
      if (mode === 'auto') {
        this.autoPlay();
      }
    },
    closeModeSelector() {
      // 点击遮罩层不关闭，必须选择模式
    },
    exitReader() {
      this.currentTab = 'bookshelf';
      this.currentBook = null;
      this.readingMode = null;
      this.currentPage = 0;
      this.currentSentenceIndex = -1;
    },
    playSentence(index) {
      this.currentSentenceIndex = index;
      const sentence = this.currentBook.pages[this.currentPage].sentences[index];
      if (sentence.audio && this.$refs.audioPlayer) {
        this.$refs.audioPlayer.src = sentence.audio;
        this.$refs.audioPlayer.play();
      } else {
        // 模拟播放，3秒后自动结束
        setTimeout(() => {
          this.onAudioEnded();
        }, 2000);
      }
    },
    startFollowRead(index) {
      this.currentSentenceIndex = index;
      // 模拟跟读功能
      alert('跟读功能：请跟读这句话 "' + this.currentBook.pages[this.currentPage].sentences[index].text + '"');
    },
    autoPlay() {
      if (this.readingMode !== 'auto') return;
      let sentenceIndex = 0;
      const playNext = () => {
        if (sentenceIndex < this.currentBook.pages[this.currentPage].sentences.length) {
          this.playSentence(sentenceIndex);
          sentenceIndex++;
          setTimeout(playNext, 3000);
        } else {
          // 自动播放完当前页所有句子
          setTimeout(() => {
            if (this.currentPage < this.currentBook.pages.length - 1) {
              this.nextPage();
              sentenceIndex = 0;
              setTimeout(playNext, 1000);
            }
          }, 2000);
        }
      };
      playNext();
    },
    onAudioEnded() {
      this.currentSentenceIndex = -1;
      if (this.readingMode === 'auto') {
        // 自动播放模式下继续下一句
        this.autoPlay();
      }
    },
    previousPage() {
      if (this.currentPage > 0) {
        this.currentPage--;
        this.currentSentenceIndex = -1;
      }
    },
    nextPage() {
      if (this.currentPage < this.currentBook.pages.length - 1) {
        this.currentPage++;
        this.currentSentenceIndex = -1;
        // 更新进度
        const progress = Math.round(((this.currentPage + 1) / this.currentBook.pages.length) * 100);
        const book = this.books.find(b => b.id === this.currentBook.id);
        if (book) {
          book.progress = Math.max(book.progress, progress);
        }
      }
    },
    goToPage(pageIndex) {
      this.currentPage = pageIndex;
      this.currentSentenceIndex = -1;
    },
    handleImageError(event) {
      event.target.src = this.defaultImage;
    },
    getDifficultyText(difficulty) {
      const map = {
        easy: '简单',
        medium: '中等',
        hard: '困难'
      };
      return map[difficulty] || '简单';
    },
    getScoreClass(score) {
      if (score >= 90) return 'score-excellent';
      if (score >= 80) return 'score-good';
      if (score >= 70) return 'score-fair';
      return 'score-poor';
    }
  }
};
</script>

<style scoped>
.reading-learning {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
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
}

/* 标签页导航 */
.tabs-nav {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.tab-btn {
  flex: 1;
  padding: 15px 20px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: white;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.tab-btn.active {
  background: white;
  color: #667eea;
  border-color: white;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.tab-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 书架界面 */
.bookshelf-container {
  max-width: 1200px;
  margin: 0 auto;
}

.bookshelf-card {
  background: white;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  min-height: 600px;
}

.bookshelf-background {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(to bottom, #8b6914 0%, #6b5010 100%);
  border-radius: 0 0 24px 24px;
}

.shelf {
  position: absolute;
  left: 0;
  right: 0;
  height: 20px;
  background: #5a4209;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.3);
}

.shelf-1 {
  bottom: 60px;
}

.shelf-2 {
  bottom: 130px;
}

.shelf-3 {
  bottom: 200px;
}

.books-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 30px;
  position: relative;
  z-index: 1;
  padding-bottom: 220px;
}

.book-item {
  cursor: pointer;
  transition: all 0.3s ease;
}

.book-item:hover {
  transform: translateY(-10px);
}

.book-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 3/4;
  margin-bottom: 10px;
  perspective: 1000px;
}

.cover-image {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.book-item:hover .cover-image {
  transform: rotateY(-5deg) scale(1.05);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
}

.cover-icon {
  font-size: 60px;
  opacity: 0.7;
}

.difficulty-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.difficulty-easy {
  background: #d4edda;
  color: #155724;
}

.difficulty-medium {
  background: #fff3cd;
  color: #856404;
}

.difficulty-hard {
  background: #f8d7da;
  color: #721c24;
}

.progress-sticker {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  padding: 6px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  white-space: nowrap;
}

.progress-sticker.completed {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
}

.book-title {
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
  margin-top: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 阅读器界面 */
.reader-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* 模式选择浮窗 */
.mode-selector-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.mode-selector-modal {
  background: white;
  border-radius: 24px;
  padding: 40px;
  max-width: 800px;
  width: 90%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.mode-selector-modal h2 {
  text-align: center;
  font-size: 28px;
  color: #2c3e50;
  margin: 0 0 30px 0;
}

.mode-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.mode-btn {
  padding: 30px 20px;
  background: #f8f9fa;
  border: 3px solid #e0e0e0;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.mode-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.2);
}

.mode-icon {
  font-size: 48px;
}

.mode-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.mode-desc {
  font-size: 14px;
  color: #7f8c8d;
  text-align: center;
}

.reader-card {
  background: white;
  border-radius: 24px;
  padding: 30px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.reader-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e0e0e0;
}

.reader-back-btn {
  padding: 10px 20px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  color: #2c3e50;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.reader-back-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.reader-title {
  flex: 1;
  text-align: center;
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
}

.reader-progress {
  font-size: 16px;
  color: #7f8c8d;
}

.reader-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 30px;
  min-height: 500px;
}

.reader-image-section {
  display: flex;
  align-items: center;
  justify-content: center;
}

.book-image {
  width: 100%;
  max-width: 500px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.book-image img {
  width: 100%;
  height: auto;
  display: block;
}

.reader-text-section {
  display: flex;
  flex-direction: column;
}

.text-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sentence-item {
  padding: 20px;
  background: #f8f9fa;
  border: 2px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
}

.sentence-item:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.sentence-item.highlighted {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.sentence-text {
  flex: 1;
  font-size: 18px;
  line-height: 1.6;
  color: #2c3e50;
  font-weight: 500;
}

.sentence-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: none;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.play-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.play-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.follow-btn {
  background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%);
  color: white;
}

.follow-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(46, 204, 113, 0.4);
}

.parent-tip {
  display: flex;
  gap: 15px;
  padding: 20px;
  background: linear-gradient(135deg, #fff3cd 0%, #ffe69c 100%);
  border-radius: 16px;
  margin-bottom: 30px;
  border-left: 4px solid #ffc107;
}

.tip-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.tip-content {
  flex: 1;
}

.tip-title {
  font-size: 18px;
  font-weight: 600;
  color: #856404;
  margin-bottom: 8px;
}

.tip-text {
  font-size: 16px;
  color: #856404;
  line-height: 1.6;
}

.reader-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding-top: 20px;
  border-top: 2px solid #e0e0e0;
}

.control-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.control-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.control-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-indicator {
  display: flex;
  gap: 8px;
  align-items: center;
}

.page-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #e0e0e0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-dot:hover {
  background: #667eea;
  transform: scale(1.2);
}

.page-dot.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  width: 16px;
  height: 16px;
}

/* 阅读报告界面 */
.report-container {
  max-width: 1200px;
  margin: 0 auto;
}

.report-card {
  background: white;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.report-overview {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 40px;
}

.stat-badge {
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  border-radius: 20px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 8px 20px rgba(255, 215, 0, 0.3);
}

.badge-icon {
  font-size: 64px;
  flex-shrink: 0;
}

.badge-content {
  flex: 1;
}

.badge-value {
  font-size: 48px;
  font-weight: 700;
  color: #856404;
  margin-bottom: 5px;
}

.badge-label {
  font-size: 18px;
  color: #856404;
  font-weight: 600;
}

.stat-gauge {
  background: #f8f9fa;
  border-radius: 20px;
  padding: 30px;
  border: 2px solid #e0e0e0;
}

.gauge-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.gauge-icon {
  font-size: 24px;
}

.gauge-container {
  display: flex;
  justify-content: center;
  align-items: center;
}

.gauge-circle {
  position: relative;
  width: 200px;
  height: 200px;
}

.gauge-svg {
  width: 100%;
  height: 100%;
}

.gauge-bg {
  stroke: #e0e0e0;
}

.gauge-fill {
  stroke: #667eea;
  transition: stroke-dasharray 0.5s ease;
}

.gauge-value {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 36px;
  font-weight: 700;
  color: #667eea;
}

.report-details {
  margin-top: 40px;
}

.details-title {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 20px 0;
}

.reading-records {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 16px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
}

.record-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
}

.record-book-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.record-cover {
  width: 80px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.record-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.record-info {
  flex: 1;
}

.record-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.record-date {
  font-size: 14px;
  color: #7f8c8d;
}

.record-scores {
  display: flex;
  gap: 15px;
  align-items: center;
}

.score-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.score-label {
  font-size: 12px;
  color: #7f8c8d;
}

.score-value {
  font-size: 20px;
  font-weight: 700;
  padding: 6px 12px;
  border-radius: 8px;
}

.score-excellent {
  background: #d4edda;
  color: #155724;
}

.score-good {
  background: #d1ecf1;
  color: #0c5460;
}

.score-fair {
  background: #fff3cd;
  color: #856404;
}

.score-poor {
  background: #f8d7da;
  color: #721c24;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .reader-content {
    grid-template-columns: 1fr;
  }

  .mode-options {
    grid-template-columns: 1fr;
  }

  .report-overview {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .books-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 20px;
  }

  .reader-card {
    padding: 20px;
  }

  .record-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .record-scores {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
