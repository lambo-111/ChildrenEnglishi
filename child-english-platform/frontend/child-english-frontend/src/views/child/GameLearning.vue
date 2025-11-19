<template>
  <div class="game-learning">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>🎮 单词游戏</h1>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-icon">⭐</span>
          <span class="stat-value">{{ totalStars }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-icon">🏆</span>
          <span class="stat-value">{{ completedLevels }}/{{ totalLevels }}</span>
        </div>
      </div>
    </div>

    <!-- 游戏地图界面 -->
    <div v-if="currentView === 'map'" class="game-map-container">
      <div class="map-title">
        <h2>🎯 冒险地图</h2>
        <p>选择关卡开始挑战吧！</p>
      </div>
      
      <div class="map-wrapper">
        <div class="map-path"></div>
        <div class="levels-container">
          <div
            v-for="(level, index) in gameLevels"
            :key="level.id"
            class="level-node"
            :class="{
              'completed': level.completed,
              'current': level.unlocked && !level.completed,
              'locked': !level.unlocked
            }"
            @click="selectLevel(level)"
          >
            <!-- 关卡图标 -->
            <div class="level-icon">
              <span v-if="level.completed" class="medal">🏅</span>
              <span v-else-if="level.unlocked" class="unlock-icon">{{ level.icon }}</span>
              <span v-else class="lock-icon">🔒</span>
            </div>
            
            <!-- 关卡信息 -->
            <div class="level-info">
              <div class="level-number">第{{ level.level }}关</div>
              <div class="level-name">{{ level.name }}</div>
              <div v-if="level.completed" class="level-stars">
                <span v-for="i in level.stars" :key="i" class="star">⭐</span>
              </div>
            </div>
            
            <!-- 闪烁效果 -->
            <div v-if="level.unlocked && !level.completed" class="pulse-ring"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- 游戏任务界面 -->
    <div v-if="currentView === 'game'" class="game-task-container">
      <div class="task-header">
        <div class="level-info-header">
          <h2>{{ currentLevel.name }}</h2>
          <p>第{{ currentLevel.level }}关</p>
        </div>
        <div class="progress-info">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: `${(currentQuestionIndex / questions.length) * 100}%` }"></div>
          </div>
          <span class="progress-text">{{ currentQuestionIndex + 1 }}/{{ questions.length }}</span>
        </div>
      </div>

      <div class="task-content">
        <!-- 单词显示区域 -->
        <div class="word-display">
          <div class="word-text">{{ currentQuestion.word }}</div>
          <button class="play-sound-btn" @click="playWordSound">
            <span class="sound-icon">🔊</span>
            <span>播放发音</span>
          </button>
        </div>

        <!-- 图片选项区域 -->
        <div class="options-grid">
          <div
            v-for="(option, index) in currentQuestion.options"
            :key="index"
            class="option-card"
            :class="{
              'correct': selectedAnswer === index && option.isCorrect,
              'wrong': selectedAnswer === index && !option.isCorrect,
              'highlight-correct': showAnswer && option.isCorrect,
              'shake': selectedAnswer === index && !option.isCorrect
            }"
            @click="selectAnswer(index)"
          >
            <div class="option-image">
              <img :src="option.image" :alt="option.text" />
            </div>
            <div class="option-text">{{ option.text }}</div>
            <div v-if="showAnswer && option.isCorrect" class="correct-mark">✓</div>
          </div>
        </div>

        <!-- 反馈提示 -->
        <div v-if="showFeedback" class="feedback-message" :class="feedbackType">
          <span class="feedback-icon">{{ feedbackType === 'correct' ? '🎉' : '😢' }}</span>
          <span class="feedback-text">{{ feedbackMessage }}</span>
        </div>

        <!-- 下一题按钮 -->
        <button
          v-if="showNextButton"
          class="next-btn"
          @click="nextQuestion"
        >
          {{ currentQuestionIndex < questions.length - 1 ? '下一题' : '查看结果' }}
        </button>
      </div>
    </div>

    <!-- 通关奖励界面 -->
    <div v-if="currentView === 'reward'" class="reward-container">
      <div class="reward-content">
        <div class="reward-animation">
          <div class="confetti"></div>
          <div class="confetti"></div>
          <div class="confetti"></div>
          <div class="confetti"></div>
          <div class="confetti"></div>
        </div>
        <div class="reward-icon">🎉</div>
        <h2>恭喜通关！</h2>
        <p class="reward-message">你成功完成了第{{ currentLevel.level }}关</p>
        
        <div class="reward-stats">
          <div class="stat-card">
            <div class="stat-label">正确率</div>
            <div class="stat-value">{{ Math.round((correctCount / questions.length) * 100) }}%</div>
          </div>
          <div class="stat-card">
            <div class="stat-label">获得星星</div>
            <div class="stat-value">{{ earnedStars }}⭐</div>
          </div>
        </div>

        <div class="reward-actions">
          <button class="action-btn primary" @click="backToMap">返回地图</button>
          <button v-if="hasNextLevel" class="action-btn secondary" @click="nextLevel">下一关</button>
        </div>
      </div>
    </div>

    <!-- 成就墙界面 -->
    <div v-if="currentView === 'achievements'" class="achievements-container">
      <div class="achievements-header">
        <h2>🏆 我的成就</h2>
        <button class="close-achievements-btn" @click="currentView = 'map'">×</button>
      </div>
      <div class="achievements-grid">
        <div
          v-for="achievement in achievements"
          :key="achievement.id"
          class="achievement-card"
          :class="{ 'unlocked': achievement.unlocked }"
        >
          <div class="achievement-icon">{{ achievement.icon }}</div>
          <div class="achievement-name">{{ achievement.name }}</div>
          <div class="achievement-desc">{{ achievement.description }}</div>
          <div v-if="achievement.unlocked" class="achievement-date">
            获得时间: {{ achievement.unlockDate }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'GameLearning',
  data() {
    return {
      currentView: 'map', // map, game, reward, achievements
      gameLevels: [],
      currentLevel: null,
      currentQuestionIndex: 0,
      questions: [],
      selectedAnswer: null,
      showAnswer: false,
      showFeedback: false,
      feedbackType: '',
      feedbackMessage: '',
      showNextButton: false,
      correctCount: 0,
      earnedStars: 0,
      totalStars: 0,
      completedLevels: 0,
      totalLevels: 0,
      achievements: [
        {
          id: 1,
          name: '初出茅庐',
          description: '完成第一关',
          icon: '🌱',
          unlocked: false,
          unlockDate: ''
        },
        {
          id: 2,
          name: '单词小达人',
          description: '连续答对10题',
          icon: '⭐',
          unlocked: false,
          unlockDate: ''
        },
        {
          id: 3,
          name: '完美通关',
          description: '单关正确率100%',
          icon: '💯',
          unlocked: false,
          unlockDate: ''
        },
        {
          id: 4,
          name: '坚持不懈',
          description: '完成所有关卡',
          icon: '🏆',
          unlocked: false,
          unlockDate: ''
        }
      ]
    };
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentQuestionIndex] || {};
    },
    hasNextLevel() {
      if (!this.currentLevel) return false;
      const nextLevel = this.gameLevels.find(l => l.level === this.currentLevel.level + 1);
      return nextLevel && nextLevel.unlocked;
    }
  },
  async mounted() {
    await this.loadGameLevels();
  },
  methods: {
    async loadGameLevels() {
      try {
        const response = await childEnglishApi.getGameLevels();
        if (response.code === 200 && response.data) {
          // 处理关卡数据
          const levels = response.data.levels || [];
          this.gameLevels = levels.map((level, index) => ({
            id: level.level || index + 1,
            level: level.level || index + 1,
            name: level.name || `关卡${index + 1}`,
            completed: level.completed || false,
            stars: level.stars || 0,
            unlocked: index === 0 || levels[index - 1]?.completed || false,
            icon: this.getLevelIcon(index + 1),
            theme: level.theme || '基础单词',
            taskType: level.taskType || '图片选择',
            knowledgeTags: level.knowledgeTags || [],
            passCondition: level.passCondition || '准确率≥80%'
          }));
          
          this.totalLevels = this.gameLevels.length;
          this.completedLevels = this.gameLevels.filter(l => l.completed).length;
          this.totalStars = this.gameLevels.reduce((sum, l) => sum + (l.stars || 0), 0);
        } else {
          // 使用模拟数据
          this.initMockLevels();
        }
      } catch (error) {
        console.error('加载关卡失败:', error);
        this.initMockLevels();
      }
    },
    
    initMockLevels() {
      // 模拟关卡数据
      this.gameLevels = [
        {
          id: 1,
          level: 1,
          name: '字母认知',
          completed: true,
          stars: 3,
          unlocked: true,
          icon: '🔤',
          theme: '基础字母',
          taskType: '图片选择',
          knowledgeTags: ['字母', '基础'],
          passCondition: '准确率≥80%'
        },
        {
          id: 2,
          level: 2,
          name: '单词配对',
          completed: true,
          stars: 2,
          unlocked: true,
          icon: '🔗',
          theme: '单词记忆',
          taskType: '图片选择',
          knowledgeTags: ['单词', '记忆'],
          passCondition: '准确率≥80%'
        },
        {
          id: 3,
          level: 3,
          name: '句子构造',
          completed: false,
          stars: 0,
          unlocked: true,
          icon: '📝',
          theme: '句子学习',
          taskType: '图片选择',
          knowledgeTags: ['句子', '语法'],
          passCondition: '准确率≥80%'
        },
        {
          id: 4,
          level: 4,
          name: '动物世界',
          completed: false,
          stars: 0,
          unlocked: false,
          icon: '🐾',
          theme: '动物单词',
          taskType: '图片选择',
          knowledgeTags: ['动物', '单词'],
          passCondition: '准确率≥80%'
        },
        {
          id: 5,
          level: 5,
          name: '水果乐园',
          completed: false,
          stars: 0,
          unlocked: false,
          icon: '🍎',
          theme: '水果单词',
          taskType: '图片选择',
          knowledgeTags: ['水果', '单词'],
          passCondition: '准确率≥80%'
        }
      ];
      
      this.totalLevels = this.gameLevels.length;
      this.completedLevels = this.gameLevels.filter(l => l.completed).length;
      this.totalStars = this.gameLevels.reduce((sum, l) => sum + (l.stars || 0), 0);
    },
    
    getLevelIcon(levelNum) {
      const icons = ['🔤', '🔗', '📝', '🐾', '🍎', '🚗', '🏠', '👕', '🎨', '🎵'];
      return icons[(levelNum - 1) % icons.length];
    },
    
    selectLevel(level) {
      if (!level.unlocked) {
        alert('该关卡尚未解锁，请先完成前面的关卡！');
        return;
      }
      
      this.currentLevel = level;
      this.initGameQuestions();
      this.currentView = 'game';
    },
    
    initGameQuestions() {
      // 根据关卡生成题目（模拟数据）
      const questionTemplates = {
        1: [
          { word: 'Apple', options: [
            { text: '苹果', image: 'https://via.placeholder.com/150/FF6B6B/FFFFFF?text=Apple', isCorrect: true },
            { text: '香蕉', image: 'https://via.placeholder.com/150/FFD93D/FFFFFF?text=Banana', isCorrect: false },
            { text: '橙子', image: 'https://via.placeholder.com/150/FF8C42/FFFFFF?text=Orange', isCorrect: false },
            { text: '葡萄', image: 'https://via.placeholder.com/150/9B59B6/FFFFFF?text=Grape', isCorrect: false }
          ]},
          { word: 'Cat', options: [
            { text: '猫', image: 'https://via.placeholder.com/150/95A5A6/FFFFFF?text=Cat', isCorrect: true },
            { text: '狗', image: 'https://via.placeholder.com/150/34495E/FFFFFF?text=Dog', isCorrect: false },
            { text: '鸟', image: 'https://via.placeholder.com/150/3498DB/FFFFFF?text=Bird', isCorrect: false },
            { text: '鱼', image: 'https://via.placeholder.com/150/1ABC9C/FFFFFF?text=Fish', isCorrect: false }
          ]},
          { word: 'Book', options: [
            { text: '书', image: 'https://via.placeholder.com/150/E74C3C/FFFFFF?text=Book', isCorrect: true },
            { text: '笔', image: 'https://via.placeholder.com/150/2ECC71/FFFFFF?text=Pen', isCorrect: false },
            { text: '桌子', image: 'https://via.placeholder.com/150/F39C12/FFFFFF?text=Table', isCorrect: false },
            { text: '椅子', image: 'https://via.placeholder.com/150/16A085/FFFFFF?text=Chair', isCorrect: false }
          ]}
        ],
        2: [
          { word: 'Dog', options: [
            { text: '狗', image: 'https://via.placeholder.com/150/34495E/FFFFFF?text=Dog', isCorrect: true },
            { text: '猫', image: 'https://via.placeholder.com/150/95A5A6/FFFFFF?text=Cat', isCorrect: false },
            { text: '鸟', image: 'https://via.placeholder.com/150/3498DB/FFFFFF?text=Bird', isCorrect: false },
            { text: '鱼', image: 'https://via.placeholder.com/150/1ABC9C/FFFFFF?text=Fish', isCorrect: false }
          ]},
          { word: 'Sun', options: [
            { text: '太阳', image: 'https://via.placeholder.com/150/FFD93D/FFFFFF?text=Sun', isCorrect: true },
            { text: '月亮', image: 'https://via.placeholder.com/150/BDC3C7/FFFFFF?text=Moon', isCorrect: false },
            { text: '星星', image: 'https://via.placeholder.com/150/ECF0F1/FFFFFF?text=Star', isCorrect: false },
            { text: '云', image: 'https://via.placeholder.com/150/95A5A6/FFFFFF?text=Cloud', isCorrect: false }
          ]}
        ],
        3: [
          { word: 'Car', options: [
            { text: '汽车', image: 'https://via.placeholder.com/150/E74C3C/FFFFFF?text=Car', isCorrect: true },
            { text: '自行车', image: 'https://via.placeholder.com/150/3498DB/FFFFFF?text=Bike', isCorrect: false },
            { text: '飞机', image: 'https://via.placeholder.com/150/9B59B6/FFFFFF?text=Plane', isCorrect: false },
            { text: '船', image: 'https://via.placeholder.com/150/1ABC9C/FFFFFF?text=Boat', isCorrect: false }
          ]},
          { word: 'House', options: [
            { text: '房子', image: 'https://via.placeholder.com/150/F39C12/FFFFFF?text=House', isCorrect: true },
            { text: '学校', image: 'https://via.placeholder.com/150/2ECC71/FFFFFF?text=School', isCorrect: false },
            { text: '医院', image: 'https://via.placeholder.com/150/E74C3C/FFFFFF?text=Hospital', isCorrect: false },
            { text: '商店', image: 'https://via.placeholder.com/150/3498DB/FFFFFF?text=Shop', isCorrect: false }
          ]}
        ]
      };
      
      this.questions = questionTemplates[this.currentLevel.level] || questionTemplates[1];
      this.currentQuestionIndex = 0;
      this.selectedAnswer = null;
      this.showAnswer = false;
      this.showFeedback = false;
      this.showNextButton = false;
      this.correctCount = 0;
    },
    
    selectAnswer(index) {
      if (this.showAnswer) return;
      
      this.selectedAnswer = index;
      const isCorrect = this.currentQuestion.options[index].isCorrect;
      this.showAnswer = true;
      
      if (isCorrect) {
        this.correctCount++;
        this.feedbackType = 'correct';
        this.feedbackMessage = '太棒了！答对了！';
        // 播放正确音效（可以后续添加）
      } else {
        this.feedbackType = 'wrong';
        this.feedbackMessage = '再想想吧！';
        // 播放错误音效（可以后续添加）
      }
      
      this.showFeedback = true;
      this.showNextButton = true;
    },
    
    playWordSound() {
      // 播放单词发音（可以后续对接真实语音API）
      const utterance = new SpeechSynthesisUtterance(this.currentQuestion.word);
      utterance.lang = 'en-US';
      utterance.rate = 0.8;
      window.speechSynthesis.speak(utterance);
    },
    
    nextQuestion() {
      if (this.currentQuestionIndex < this.questions.length - 1) {
        this.currentQuestionIndex++;
        this.selectedAnswer = null;
        this.showAnswer = false;
        this.showFeedback = false;
        this.showNextButton = false;
      } else {
        this.showLevelReward();
      }
    },
    
    showLevelReward() {
      const accuracy = (this.correctCount / this.questions.length) * 100;
      
      // 计算获得的星星
      if (accuracy >= 90) {
        this.earnedStars = 3;
      } else if (accuracy >= 80) {
        this.earnedStars = 2;
      } else if (accuracy >= 60) {
        this.earnedStars = 1;
      } else {
        this.earnedStars = 0;
      }
      
      // 更新关卡状态
      if (accuracy >= 80) {
        const levelIndex = this.gameLevels.findIndex(l => l.id === this.currentLevel.id);
        if (levelIndex !== -1) {
          this.gameLevels[levelIndex].completed = true;
          this.gameLevels[levelIndex].stars = this.earnedStars;
          
          // 解锁下一关
          if (levelIndex < this.gameLevels.length - 1) {
            this.gameLevels[levelIndex + 1].unlocked = true;
          }
          
          this.completedLevels = this.gameLevels.filter(l => l.completed).length;
          this.totalStars = this.gameLevels.reduce((sum, l) => sum + (l.stars || 0), 0);
        }
      }
      
      // 检查成就
      this.checkAchievements();
      
      this.currentView = 'reward';
    },
    
    checkAchievements() {
      // 检查成就解锁条件
      if (this.completedLevels >= 1 && !this.achievements[0].unlocked) {
        this.achievements[0].unlocked = true;
        this.achievements[0].unlockDate = new Date().toLocaleDateString('zh-CN');
      }
      
      const accuracy = (this.correctCount / this.questions.length) * 100;
      if (accuracy === 100 && !this.achievements[2].unlocked) {
        this.achievements[2].unlocked = true;
        this.achievements[2].unlockDate = new Date().toLocaleDateString('zh-CN');
      }
      
      if (this.completedLevels === this.totalLevels && !this.achievements[3].unlocked) {
        this.achievements[3].unlocked = true;
        this.achievements[3].unlockDate = new Date().toLocaleDateString('zh-CN');
      }
    },
    
    backToMap() {
      this.currentView = 'map';
      this.currentLevel = null;
    },
    
    nextLevel() {
      const nextLevel = this.gameLevels.find(l => l.level === this.currentLevel.level + 1);
      if (nextLevel && nextLevel.unlocked) {
        this.selectLevel(nextLevel);
      } else {
        this.backToMap();
      }
    },
    
    goBack() {
      if (this.currentView === 'map') {
        this.$router.push('/');
      } else {
        this.currentView = 'map';
      }
    }
  }
};
</script>

<style scoped>
.game-learning {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  position: relative;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  max-width: 1200px;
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

.header-stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  padding: 8px 15px;
  border-radius: 20px;
  color: white;
  font-weight: 600;
}

.stat-icon {
  font-size: 18px;
}

/* 游戏地图界面 */
.game-map-container {
  max-width: 1200px;
  margin: 0 auto;
}

.map-title {
  text-align: center;
  margin-bottom: 40px;
  color: white;
}

.map-title h2 {
  font-size: 32px;
  margin-bottom: 10px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.map-title p {
  font-size: 18px;
  opacity: 0.9;
}

.map-wrapper {
  position: relative;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 60px 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  min-height: 500px;
}

.map-path {
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  transform: translateY(-50%);
  z-index: 1;
}

.levels-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 2;
  flex-wrap: wrap;
  gap: 20px;
}

.level-node {
  flex: 1;
  min-width: 150px;
  max-width: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.level-node.completed {
  opacity: 1;
}

.level-node.current {
  animation: pulse 2s infinite;
}

.level-node.locked {
  opacity: 0.5;
  cursor: not-allowed;
}

.level-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin-bottom: 15px;
  position: relative;
  z-index: 3;
  transition: all 0.3s ease;
}

.level-node.completed .level-icon {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  box-shadow: 0 8px 20px rgba(255, 215, 0, 0.4);
}

.level-node.current .level-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
  transform: scale(1.1);
}

.level-node.locked .level-icon {
  background: #95a5a6;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
}

.level-info {
  text-align: center;
  background: white;
  padding: 15px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  width: 100%;
}

.level-number {
  font-size: 12px;
  color: #7f8c8d;
  margin-bottom: 5px;
}

.level-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.level-stars {
  display: flex;
  justify-content: center;
  gap: 2px;
}

.star {
  font-size: 14px;
}

.pulse-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100px;
  height: 100px;
  border: 3px solid #667eea;
  border-radius: 50%;
  animation: pulse-ring 2s infinite;
  z-index: 1;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

@keyframes pulse-ring {
  0% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(1.5);
    opacity: 0;
  }
}

/* 游戏任务界面 */
.game-task-container {
  max-width: 900px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 20px;
}

.level-info-header h2 {
  color: #2c3e50;
  font-size: 28px;
  margin-bottom: 5px;
}

.level-info-header p {
  color: #7f8c8d;
  font-size: 14px;
}

.progress-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.progress-bar {
  width: 200px;
  height: 8px;
  background: #ecf0f1;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s ease;
}

.progress-text {
  color: #2c3e50;
  font-weight: 600;
  font-size: 14px;
}

.task-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.word-display {
  text-align: center;
  padding: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 15px;
  color: white;
}

.word-text {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.play-sound-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 auto;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 25px;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.play-sound-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.sound-icon {
  font-size: 20px;
}

.options-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.option-card {
  position: relative;
  background: white;
  border-radius: 15px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 3px solid transparent;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.option-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.option-card.correct {
  border-color: #27ae60;
  background: #d4edda;
  animation: correct-bounce 0.5s ease;
}

.option-card.wrong {
  border-color: #e74c3c;
  background: #f8d7da;
}

.option-card.highlight-correct {
  border-color: #27ae60;
  background: #d4edda;
  animation: highlight-pulse 0.5s ease;
}

.option-card.shake {
  animation: shake 0.5s ease;
}

.option-image {
  width: 100%;
  height: 150px;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 15px;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.option-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.option-text {
  text-align: center;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.correct-mark {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 40px;
  height: 40px;
  background: #27ae60;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
}

.feedback-message {
  text-align: center;
  padding: 20px;
  border-radius: 12px;
  font-size: 20px;
  font-weight: 600;
  animation: fadeIn 0.3s ease;
}

.feedback-message.correct {
  background: #d4edda;
  color: #155724;
}

.feedback-message.wrong {
  background: #f8d7da;
  color: #721c24;
}

.feedback-icon {
  font-size: 28px;
  margin-right: 10px;
}

.next-btn {
  padding: 15px 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin: 0 auto;
  display: block;
}

.next-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

/* 通关奖励界面 */
.reward-container {
  max-width: 600px;
  margin: 0 auto;
  position: relative;
}

.reward-content {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 60px 40px;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  overflow: hidden;
}

.reward-animation {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.confetti {
  position: absolute;
  width: 10px;
  height: 10px;
  background: #FFD700;
  animation: confetti-fall 3s infinite;
}

.confetti:nth-child(1) { left: 10%; animation-delay: 0s; background: #FF6B6B; }
.confetti:nth-child(2) { left: 30%; animation-delay: 0.5s; background: #4ECDC4; }
.confetti:nth-child(3) { left: 50%; animation-delay: 1s; background: #45B7D1; }
.confetti:nth-child(4) { left: 70%; animation-delay: 1.5s; background: #FFA07A; }
.confetti:nth-child(5) { left: 90%; animation-delay: 2s; background: #98D8C8; }

@keyframes confetti-fall {
  0% {
    transform: translateY(-100px) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(600px) rotate(720deg);
    opacity: 0;
  }
}

.reward-icon {
  font-size: 80px;
  margin-bottom: 20px;
  animation: bounce 1s ease infinite;
}

.reward-content h2 {
  color: #2c3e50;
  font-size: 32px;
  margin-bottom: 10px;
}

.reward-message {
  color: #7f8c8d;
  font-size: 18px;
  margin-bottom: 30px;
}

.reward-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 30px;
  border-radius: 15px;
  min-width: 150px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
}

.reward-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.action-btn {
  padding: 12px 30px;
  border: none;
  border-radius: 25px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.action-btn.secondary {
  background: white;
  color: #667eea;
  border: 2px solid #667eea;
}

.action-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

/* 成就墙界面 */
.achievements-container {
  max-width: 1000px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.achievements-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.achievements-header h2 {
  color: #2c3e50;
  font-size: 28px;
}

.close-achievements-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: #ecf0f1;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
}

.close-achievements-btn:hover {
  background: #e74c3c;
  color: white;
  transform: rotate(90deg);
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.achievement-card {
  background: white;
  border-radius: 15px;
  padding: 25px;
  text-align: center;
  border: 3px solid #ecf0f1;
  transition: all 0.3s ease;
  opacity: 0.5;
}

.achievement-card.unlocked {
  border-color: #FFD700;
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  opacity: 1;
  box-shadow: 0 8px 20px rgba(255, 215, 0, 0.3);
}

.achievement-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.achievement-name {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 10px;
}

.achievement-desc {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 10px;
}

.achievement-date {
  font-size: 12px;
  color: #95a5a6;
  font-style: italic;
}

/* 动画效果 */
@keyframes correct-bounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

@keyframes highlight-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-stats {
    width: 100%;
    justify-content: space-around;
  }

  .levels-container {
    flex-direction: column;
  }

  .map-path {
    display: none;
  }

  .options-grid {
    grid-template-columns: 1fr;
  }

  .task-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .progress-info {
    width: 100%;
  }

  .progress-bar {
    flex: 1;
  }

  .reward-stats {
    flex-direction: column;
  }

  .achievements-grid {
    grid-template-columns: 1fr;
  }
}
</style>
