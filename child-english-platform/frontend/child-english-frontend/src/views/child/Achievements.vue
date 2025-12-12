<template>
  <div class="achievements-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>🏆 成就墙</h1>
      <div class="header-actions">
        <button class="action-btn refresh-btn" @click="refreshAchievements">
          🔄 刷新
        </button>
      </div>
    </div>

    <!-- 成就统计 -->
    <div class="achievement-stats">
      <div class="stat-item">
        <div class="stat-value">{{ unlockedCount }}/{{ allAchievements.length }}</div>
        <div class="stat-label">已解锁</div>
      </div>
      <div class="stat-item">
        <div class="stat-value">{{ Math.round((unlockedCount / allAchievements.length) * 100) }}%</div>
        <div class="stat-label">完成度</div>
      </div>
    </div>

    <!-- 成就网格 -->
    <div class="achievements-container">
      <div class="achievements-grid">
        <div 
          v-for="achievement in allAchievements" 
          :key="achievement.id"
          class="achievement-card"
          :class="{ unlocked: achievement.unlocked, locked: !achievement.unlocked }"
        >
          <div class="achievement-icon-wrapper">
            <div class="achievement-icon" :class="{ 'icon-unlocked': achievement.unlocked, 'icon-locked': !achievement.unlocked }">
              {{ achievement.icon }}
            </div>
            <div v-if="achievement.unlocked" class="unlock-badge">✓</div>
          </div>
          <div class="achievement-info">
            <h3 class="achievement-title">{{ achievement.title }}</h3>
            <p class="achievement-description">{{ achievement.description }}</p>
            <div v-if="achievement.unlocked && achievement.unlockDate" class="achievement-date">
              解锁时间: {{ formatDate(achievement.unlockDate) }}
            </div>
            <div v-else class="achievement-progress">
              {{ achievement.progressText }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Achievements',
  data() {
    return {
      allAchievements: []
    };
  },
  computed: {
    unlockedCount() {
      return this.allAchievements.filter(a => a.unlocked).length;
    }
  },
  mounted() {
    this.loadAchievements();
  },
  methods: {
    goBack() {
      this.$router.back();
    },
    
    refreshAchievements() {
      this.loadAchievements();
    },
    
    loadAchievements() {
      // 获取统计数据
      const statistics = this.getStatistics();
      
      // 定义所有成就
      const achievements = [
        {
          id: 'streak_7',
          icon: '🔥',
          title: '连续学习7天',
          description: '坚持就是胜利！连续学习7天',
          condition: () => statistics.currentStreak >= 7,
          progressText: `当前连续: ${statistics.currentStreak}天 / 7天`
        },
        {
          id: 'streak_30',
          icon: '💪',
          title: '学习达人',
          description: '连续学习30天，成为学习达人！',
          condition: () => statistics.currentStreak >= 30,
          progressText: `当前连续: ${statistics.currentStreak}天 / 30天`
        },
        {
          id: 'total_days_7',
          icon: '📅',
          title: '一周坚持',
          description: '累计学习7天',
          condition: () => statistics.totalDays >= 7,
          progressText: `已学习: ${statistics.totalDays}天 / 7天`
        },
        {
          id: 'total_days_30',
          icon: '📆',
          title: '月度坚持',
          description: '累计学习30天',
          condition: () => statistics.totalDays >= 30,
          progressText: `已学习: ${statistics.totalDays}天 / 30天`
        },
        {
          id: 'stars_50',
          icon: '⭐',
          title: '星星收集者',
          description: '获得50颗星星',
          condition: () => statistics.totalStars >= 50,
          progressText: `已获得: ${statistics.totalStars}颗 / 50颗`
        },
        {
          id: 'stars_100',
          icon: '🌟',
          title: '星星大师',
          description: '获得100颗星星',
          condition: () => statistics.totalStars >= 100,
          progressText: `已获得: ${statistics.totalStars}颗 / 100颗`
        },
        {
          id: 'reading_5',
          icon: '📚',
          title: '阅读小达人',
          description: '完成5本绘本阅读',
          condition: () => statistics.readingBooks >= 5,
          progressText: `已阅读: ${statistics.readingBooks}本 / 5本`
        },
        {
          id: 'reading_10',
          icon: '📖',
          title: '阅读爱好者',
          description: '完成10本绘本阅读',
          condition: () => statistics.readingBooks >= 10,
          progressText: `已阅读: ${statistics.readingBooks}本 / 10本`
        },
        {
          id: 'listening_30',
          icon: '🎧',
          title: '听力小能手',
          description: '累计听力30分钟',
          condition: () => statistics.listeningTime >= 30,
          progressText: `已听力: ${statistics.listeningTime}分钟 / 30分钟`
        },
        {
          id: 'listening_100',
          icon: '🎵',
          title: '听力达人',
          description: '累计听力100分钟',
          condition: () => statistics.listeningTime >= 100,
          progressText: `已听力: ${statistics.listeningTime}分钟 / 100分钟`
        },
        {
          id: 'game_10',
          icon: '🎮',
          title: '游戏小玩家',
          description: '完成10次单词游戏',
          condition: () => statistics.gameCount >= 10,
          progressText: `已完成: ${statistics.gameCount}次 / 10次`
        },
        {
          id: 'game_50',
          icon: '🎯',
          title: '游戏高手',
          description: '完成50次单词游戏',
          condition: () => statistics.gameCount >= 50,
          progressText: `已完成: ${statistics.gameCount}次 / 50次`
        },
        {
          id: 'today_perfect',
          icon: '✨',
          title: '今日完美',
          description: '一天内完成所有三个模块的学习',
          condition: () => statistics.todayCompleted >= 3,
          progressText: `今日完成: ${statistics.todayCompleted}个模块 / 3个`
        },
        {
          id: 'total_time_60',
          icon: '⏱️',
          title: '时间积累',
          description: '累计学习60分钟',
          condition: () => statistics.totalTime >= 60,
          progressText: `已学习: ${statistics.totalTime}分钟 / 60分钟`
        },
        {
          id: 'total_time_300',
          icon: '⏰',
          title: '时间大师',
          description: '累计学习300分钟',
          condition: () => statistics.totalTime >= 300,
          progressText: `已学习: ${statistics.totalTime}分钟 / 300分钟`
        }
      ];
      
      // 检查每个成就的解锁状态
      const unlockedAchievements = JSON.parse(localStorage.getItem('unlocked_achievements') || '{}');
      
      this.allAchievements = achievements.map(achievement => {
        const isUnlocked = achievement.condition();
        const unlockDate = unlockedAchievements[achievement.id];
        
        // 如果刚解锁，保存解锁时间
        if (isUnlocked && !unlockDate) {
          unlockedAchievements[achievement.id] = new Date().toISOString();
          localStorage.setItem('unlocked_achievements', JSON.stringify(unlockedAchievements));
        }
        
        return {
          ...achievement,
          unlocked: isUnlocked,
          unlockDate: unlockDate || (isUnlocked ? new Date().toISOString() : null)
        };
      });
    },
    
    getStatistics() {
      // 获取总学习天数
      const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
      const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
      const gameProgressEasy = JSON.parse(localStorage.getItem('game_progress_easy') || '{}');
      const gameProgressMedium = JSON.parse(localStorage.getItem('game_progress_medium') || '{}');
      const gameProgressHard = JSON.parse(localStorage.getItem('game_progress_hard') || '{}');
      
      // 计算总学习天数
      const allDates = new Set();
      if (listeningProgress.history) {
        listeningProgress.history.forEach(r => {
          if (r && r.date) allDates.add(new Date(r.date).toDateString());
        });
      }
      if (readingProgress.history) {
        readingProgress.history.forEach(r => {
          if (r && r.date) allDates.add(new Date(r.date).toDateString());
        });
      }
      [gameProgressEasy, gameProgressMedium, gameProgressHard].forEach(progress => {
        if (progress.history) {
          progress.history.forEach(r => {
            if (r && r.date) allDates.add(new Date(r.date).toDateString());
          });
        }
      });
      const totalDays = allDates.size;
      
      // 计算连续学习天数
      const sortedDates = Array.from(allDates).sort().reverse();
      let currentStreak = 0;
      const todayDateString = new Date().toDateString();
      const yesterday = new Date();
      yesterday.setDate(yesterday.getDate() - 1);
      const yesterdayStr = yesterday.toDateString();
      
      if (sortedDates.includes(todayDateString) || sortedDates.includes(yesterdayStr)) {
        currentStreak = 1;
        let currentDate = new Date(sortedDates[0]);
        for (let i = 1; i < sortedDates.length; i++) {
          const prevDate = new Date(sortedDates[i - 1]);
          const currDate = new Date(sortedDates[i]);
          const diffDays = Math.floor((prevDate - currDate) / (1000 * 60 * 60 * 24));
          if (diffDays === 1) {
            currentStreak++;
          } else {
            break;
          }
        }
      }
      
      // 计算总星星数
      let totalStars = 0;
      if (listeningProgress.history) {
        listeningProgress.history.forEach(r => {
          if (r && r.stars) totalStars += r.stars;
        });
      }
      if (readingProgress.history) {
        readingProgress.history.forEach(r => {
          if (r && r.stars) totalStars += r.stars;
        });
      }
      [gameProgressEasy, gameProgressMedium, gameProgressHard].forEach(progress => {
        if (progress.history) {
          progress.history.forEach(r => {
            if (r && r.stars) totalStars += r.stars;
          });
        }
      });
      
      // 计算阅读本数
      const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
      const uniqueBooks = new Set(readingRecords.map(r => r.bookId || r.bookName).filter(Boolean));
      const readingBooks = uniqueBooks.size;
      
      // 计算听力时长（分钟）
      let listeningTime = 0;
      if (listeningProgress.history) {
        listeningProgress.history.forEach(r => {
          if (r && r.listeningTime) listeningTime += r.listeningTime;
        });
      }
      
      // 计算游戏次数
      let gameCount = 0;
      [gameProgressEasy, gameProgressMedium, gameProgressHard].forEach(progress => {
        if (progress.history) {
          gameCount += progress.history.length;
        }
      });
      
      // 计算总学习时长（分钟）
      let totalTime = listeningTime;
      if (readingProgress.history) {
        readingProgress.history.forEach(r => {
          if (r && r.readingTime) totalTime += r.readingTime;
        });
      }
      
      // 今日完成内容数
      const todayISO = new Date().toISOString().split('T')[0];
      const todayDateStringForCompleted = new Date().toDateString();
      let todayCompleted = 0;
      if (listeningProgress.date === todayDateStringForCompleted && listeningProgress.todayListeningTime > 0) {
        todayCompleted++;
      }
      if (readingProgress.date === todayDateStringForCompleted && readingProgress.todayReadingTime > 0) {
        todayCompleted++;
      }
      [gameProgressEasy, gameProgressMedium, gameProgressHard].forEach(progress => {
        if (progress.date === todayDateStringForCompleted && progress.todayGameCount > 0) {
          todayCompleted++;
        }
      });
      
      return {
        totalDays,
        currentStreak,
        totalStars,
        readingBooks,
        listeningTime,
        gameCount,
        totalTime,
        todayCompleted
      };
    },
    
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    }
  }
};
</script>

<style scoped>
.achievements-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 30px;
  background: white;
  padding: 20px 30px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  flex: 1;
  text-align: center;
}

.back-btn {
  background: #f8f9fa;
  border: none;
  padding: 10px 20px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 16px;
  color: #2c3e50;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: #e9ecef;
  transform: translateX(-3px);
}

.header-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 2px 10px rgba(102, 126, 234, 0.3);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.achievement-stats {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.stat-item {
  background: white;
  padding: 24px 32px;
  border-radius: 15px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  flex: 1;
  max-width: 200px;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.stat-value {
  font-size: 36px;
  font-weight: 800;
  color: #667eea;
  margin-bottom: 8px;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 600;
  line-height: 1.2;
}

.achievements-container {
  max-width: 1200px;
  margin: 0 auto;
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.achievement-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.achievement-card.unlocked {
  background: linear-gradient(135deg, #fff9e6 0%, #fff5d6 100%);
  border-color: #FFD700;
  box-shadow: 0 4px 15px rgba(255, 215, 0, 0.3);
}

.achievement-card.locked {
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
  opacity: 0.8;
  filter: grayscale(0.3) brightness(0.95);
  border-color: #d0d0d0;
}

.achievement-card.unlocked:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(255, 215, 0, 0.4);
}

.achievement-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 16px;
}

.achievement-icon {
  font-size: 40px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  margin: 0 auto 12px;
  transition: all 0.3s ease;
}

.icon-unlocked {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  box-shadow: 0 4px 15px rgba(255, 215, 0, 0.4);
  animation: iconGlow 2s ease-in-out infinite;
}

.icon-locked {
  background: linear-gradient(135deg, #e0e0e0 0%, #c0c0c0 100%);
  filter: grayscale(0.4) brightness(0.9);
  opacity: 0.7;
}

.unlock-badge {
  position: absolute;
  top: -3px;
  right: -3px;
  width: 24px;
  height: 24px;
  background: #4CAF50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.4);
  animation: badgePop 0.5s ease-out;
}

.achievement-info {
  text-align: center;
}

.achievement-title {
  font-size: 14px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 6px 0;
  line-height: 1.3;
}

.achievement-card.locked .achievement-title {
  color: #7f8c8d;
  opacity: 0.8;
}

.achievement-description {
  font-size: 11px;
  color: #7f8c8d;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.achievement-date {
  font-size: 10px;
  color: #4CAF50;
  font-weight: 600;
}

.achievement-progress {
  font-size: 10px;
  color: #95a5a6;
  font-weight: 500;
  line-height: 1.3;
}

@keyframes iconGlow {
  0%, 100% {
    box-shadow: 0 4px 15px rgba(255, 215, 0, 0.4);
  }
  50% {
    box-shadow: 0 4px 25px rgba(255, 215, 0, 0.6);
  }
}

@keyframes badgePop {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

@media (max-width: 1400px) {
  .achievements-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1100px) {
  .achievements-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .achievements-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

