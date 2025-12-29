<template>
  <div class="listening-learning">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        ← 返回
      </button>
      <h1>👂 磨耳朵听力</h1>
      <div class="header-stats">
        <div class="stat-item clickable" @click="showLeaderboard">
          <span class="stat-icon">⭐</span>
          <span class="stat-value">{{ totalStars }}</span>
        </div>
        <div class="stat-item clickable" @click="showProgressView">
          <span class="stat-icon">📊</span>
          <span class="stat-value">{{ progressPercentage }}%</span>
        </div>
      </div>
    </div>

    <!-- 主界面 -->
    <div v-if="currentView === 'main'">
      <!-- 标签页导航 -->
      <div class="tabs-nav">
      <button
        :class="['tab-btn', { active: currentTab === 'player' }]"
        @click="currentTab = 'player'"
      >
        🎵 播放
      </button>
      <button
        :class="['tab-btn', { active: currentTab === 'library' }]"
        @click="currentTab = 'library'"
      >
        📚 音频库
      </button>
      <button
        :class="['tab-btn', { active: currentTab === 'settings' }]"
        @click="currentTab = 'settings'"
      >
        ⚙️ 设置
      </button>
    </div>

    <!-- 主播放界面 -->
    <div v-if="currentTab === 'player'" class="player-container">
      <div class="player-card">
        <!-- 封面图区域（显示歌词） -->
        <div class="cover-section">
          <div class="cover-image" :style="{ backgroundImage: `url(${currentAudio.cover || defaultCover})` }">
            <div v-if="!currentAudio.cover" class="cover-placeholder">
              <div class="cover-icon">🎵</div>
            </div>
            <!-- 歌词显示区域 -->
            <div class="lyrics-container" v-if="currentAudio.id">
              <div v-if="loadingLyrics" class="lyrics-loading">
                <p>正在识别歌词...</p>
              </div>
              <div v-else-if="lyricsLines && lyricsLines.length > 0" class="lyrics-content" ref="lyricsContent">
                <div
                  v-for="(line, index) in lyricsLines"
                  :key="index"
                  :class="['lyrics-line', { active: isLyricsLineActive(line.time) }]"
                  :ref="el => { if (el) lyricsLineRefs[index] = el }"
                >
                  {{ line.text }}
                </div>
              </div>
              <div v-else-if="currentAudio.lyricsStatus === 3" class="lyrics-error">
                <p>歌词识别失败</p>
                <button class="retry-btn" @click="retryRecognizeLyrics">重试</button>
              </div>
              <div v-else class="lyrics-empty">
                <p v-if="currentAudio.lyricsStatus === 0">暂无歌词</p>
                <p v-else-if="currentAudio.lyricsStatus === 1">正在识别歌词...</p>
                <p v-else-if="currentAudio.lyricsStatus === 3">歌词识别失败</p>
                <button v-if="currentAudio.lyricsStatus === 0 || currentAudio.lyricsStatus === 3" 
                        class="recognize-btn" @click="recognizeLyrics">
                  识别歌词
                </button>
              </div>
            </div>
            <!-- 播放状态动画（仅在无歌词时显示） -->
            <div v-if="isPlaying && (!lyricsLines || lyricsLines.length === 0)" class="play-animation">
              <div class="wave wave1"></div>
              <div class="wave wave2"></div>
              <div class="wave wave3"></div>
            </div>
          </div>
        </div>

        <!-- 音频信息 -->
        <div class="audio-info">
          <h2 class="audio-title">{{ currentAudio.title || '请选择音频' }}</h2>
          <p class="audio-category">{{ getCategoryName(currentAudio.category) }}</p>
          <div class="difficulty-badge" :class="`difficulty-${currentAudio.difficulty || 'easy'}`">
            {{ getDifficultyText(currentAudio.difficulty) }}
          </div>
        </div>

        <!-- 播放控制 -->
        <div class="player-controls">
          <!-- 大型播放/暂停按钮 -->
          <button class="play-pause-btn" @click="togglePlay">
            <span v-if="isPlaying">⏸</span>
            <span v-else>▶</span>
          </button>

          <!-- 进度条 -->
          <div class="progress-section">
            <div class="progress-bar-container" @click="seekTo">
              <div class="progress-bar-bg"></div>
              <div class="progress-bar-fill" :style="{ width: progressPercent + '%' }"></div>
              <div class="progress-bar-handle" :style="{ left: progressPercent + '%' }"></div>
            </div>
            <div class="time-info">
              <span class="current-time">{{ formatTime(currentTime) }}</span>
              <span class="total-time">{{ formatTime(currentAudio.duration || 0) }}</span>
            </div>
          </div>

          <!-- 上一首/下一首按钮 -->
          <div class="nav-buttons">
            <button class="nav-btn" @click="playPrevious" :disabled="!hasPrevious">
              ⏮
            </button>
            <button class="nav-btn" @click="playNext" :disabled="!hasNext">
              ⏭
            </button>
          </div>
        </div>

        <!-- 隐藏的音频元素 -->
        <audio
          ref="audioPlayer"
          :src="currentAudio.url"
          @timeupdate="updateProgress"
          @ended="handleAudioEnded"
          @loadedmetadata="handleLoadedMetadata"
        ></audio>
      </div>
    </div>

    <!-- 音频库界面 -->
    <div v-if="currentTab === 'library'" class="library-container">
      <div class="library-card">
        <!-- 分类筛选 -->
        <div class="category-filters">
          <button
            v-for="category in categories"
            :key="category.value"
            :class="['category-btn', { active: selectedCategory === category.value }]"
            @click="selectedCategory = category.value"
          >
            {{ category.icon }} {{ category.label }}
          </button>
        </div>

        <!-- 音频列表 -->
        <div v-if="loadingAudios" class="loading-state" style="text-align: center; padding: 40px; color: #999;">
          <p>加载中...</p>
        </div>
        <div v-else-if="filteredAudios.length === 0" class="empty-state" style="text-align: center; padding: 40px; color: #999;">
          <p>暂无音频</p>
        </div>
        <div v-else class="audio-list">
          <div
            v-for="audio in filteredAudios"
            :key="audio.id"
            :class="['audio-item', { active: currentAudio.id === audio.id, playing: isPlaying && currentAudio.id === audio.id }]"
            @click="selectAudio(audio)"
          >
            <div class="audio-item-cover">
              <div class="cover-mini" :style="{ backgroundImage: `url(${audio.cover || defaultCover})` }">
                <div v-if="!audio.cover" class="cover-icon-mini">🎵</div>
              </div>
              <div v-if="isPlaying && currentAudio.id === audio.id" class="playing-indicator">
                <div class="sound-wave">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            </div>
            <div class="audio-item-info">
              <h3 class="audio-item-title">{{ audio.title }}</h3>
              <div class="audio-item-meta">
                <span class="audio-duration">{{ formatTime(audio.duration) }}</span>
                <span class="audio-difficulty" :class="`difficulty-${audio.difficulty}`">
                  {{ getDifficultyText(audio.difficulty) }}
                </span>
              </div>
            </div>
            <button class="play-item-btn" @click.stop="selectAudio(audio)">
              {{ currentAudio.id === audio.id && isPlaying ? '⏸' : '▶' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 设置界面 -->
    <div v-if="currentTab === 'settings'" class="settings-container">
      <div class="settings-card">
        <!-- 定时关闭 -->
        <div class="setting-section">
          <div class="setting-header">
            <div class="setting-icon">⏰</div>
            <h3>定时关闭</h3>
          </div>
          <div class="setting-content">
            <div class="timer-options">
              <button
                v-for="option in timerOptions"
                :key="option.value"
                :class="['timer-btn', { active: timerMinutes === option.value }]"
                @click="setTimer(option.value)"
              >
                {{ option.label }}
              </button>
            </div>
            <div v-if="timerMinutes > 0" class="timer-status">
              <span>⏰ 将在 {{ timerMinutes }} 分钟后自动关闭</span>
              <button class="cancel-timer-btn" @click="cancelTimer">取消</button>
            </div>
            <p class="setting-hint">💡 定时关闭设置会立即生效</p>
          </div>
        </div>

        <!-- 循环模式 -->
        <div class="setting-section">
          <div class="setting-header">
            <div class="setting-icon">🔁</div>
            <h3>循环模式</h3>
          </div>
          <div class="setting-content">
            <div class="loop-options">
              <button
                :class="['loop-btn', { active: tempLoopMode === 'none' }]"
                @click="tempLoopMode = 'none'"
              >
                <span class="loop-icon">⏭</span>
                <span class="loop-label">顺序播放</span>
              </button>
              <button
                :class="['loop-btn', { active: tempLoopMode === 'list' }]"
                @click="tempLoopMode = 'list'"
              >
                <span class="loop-icon">🔁</span>
                <span class="loop-label">列表循环</span>
              </button>
              <button
                :class="['loop-btn', { active: tempLoopMode === 'single' }]"
                @click="tempLoopMode = 'single'"
              >
                <span class="loop-icon">🔂</span>
                <span class="loop-label">单曲循环</span>
              </button>
            </div>
          </div>
        </div>

        <!-- 播放列表管理 -->
        <div class="setting-section">
          <div class="setting-header">
            <div class="setting-icon">📋</div>
            <h3>播放列表</h3>
          </div>
          <div class="setting-content">
            <div class="playlist-controls">
              <button class="control-btn" @click="tempSelectAllAudios">
                {{ tempAllSelected ? '取消全选' : '全选' }}
              </button>
              <button class="control-btn" @click="tempClearPlaylist">清空列表</button>
            </div>
            <div class="playlist-list">
              <div v-if="allAudios.length === 0" class="playlist-empty">
                <p>暂无音频</p>
              </div>
              <template v-else>
                <div
                  v-for="audio in allAudios"
                  :key="audio.id"
                  class="playlist-item"
                >
                <label class="playlist-checkbox">
                  <input
                    type="checkbox"
                    :checked="isInTempPlaylist(audio.id)"
                    @change="tempTogglePlaylistItem(audio.id)"
                  />
                  <span class="checkbox-custom"></span>
                </label>
                <div class="playlist-item-info">
                  <span class="playlist-item-title">{{ audio.title }}</span>
                  <span class="playlist-item-meta">{{ formatTime(audio.duration) }}</span>
                </div>
              </div>
              </template>
            </div>
          </div>
        </div>
        
        <!-- 保存按钮 -->
        <div class="settings-footer">
          <button class="settings-save-btn" @click="saveSettingsChanges">
            💾 保存设置
          </button>
          <button class="settings-cancel-btn" @click="cancelSettingsChanges">
            取消
          </button>
        </div>
      </div>
    </div>
    </div>

    <!-- 排行榜界面 -->
    <div v-if="currentView === 'leaderboard'" class="leaderboard-container">
      <div class="leaderboard-content-wrapper">
        <div class="leaderboard-header">
          <h2>🏆 磨耳朵听力 - 星星积分排行榜</h2>
          <button class="close-leaderboard-btn" @click="currentView = 'main'">×</button>
        </div>
        
        <div class="leaderboard-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: leaderboardTab === 'class' }"
            @click="leaderboardTab = 'class'; loadLeaderboard()"
          >
            本班级排名
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: leaderboardTab === 'all' }"
            @click="leaderboardTab = 'all'; loadLeaderboard()"
          >
            全部排名
          </button>
        </div>
        
        <div v-if="loadingLeaderboard" class="loading-indicator">
          <div class="spinner"></div>
          <div>加载中...</div>
        </div>
        
        <div v-else class="leaderboard-content">
          <div class="ranking-list">
            <div 
              v-for="(student, index) in currentRanking" 
              :key="student.id || index"
              class="ranking-item"
              :class="{
                'rank-1': index === 0,
                'rank-2': index === 1,
                'rank-3': index === 2,
                'current-student': currentStudent && student.id === currentStudent.id
              }"
            >
              <div class="rank-number">
                <span v-if="index < 3" class="medal">
                  {{ index === 0 ? '🥇' : index === 1 ? '🥈' : '🥉' }}
                </span>
                <span v-else class="rank-text">{{ index + 1 }}</span>
              </div>
              <div class="student-info">
                <div class="student-name">{{ student.name || student.username || '未知' }}</div>
                <div v-if="student.className" class="student-class">{{ student.className }}</div>
              </div>
              <div class="student-stars">
                <span class="stars-icon">⭐</span>
                <span class="stars-value">{{ student.totalStars || 0 }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="currentRanking.length === 0" class="empty-leaderboard">
            <div class="empty-icon">📊</div>
            <div class="empty-text">暂无排名数据</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 进度视图界面 -->
    <div v-if="currentView === 'progress'" class="progress-view-container">
      <div class="progress-content-wrapper">
        <div class="progress-view-header">
          <h2>📊 磨耳朵听力 - 学习进度</h2>
          <button class="close-progress-btn" @click="currentView = 'main'">×</button>
        </div>
        
        <div class="progress-summary">
          <div class="summary-card">
            <div class="summary-label">总进度</div>
            <div class="summary-value">{{ progressPercentage }}%</div>
            <div class="summary-detail">{{ Math.floor(todayListeningTime / 60) }}/30 分钟</div>
          </div>
          <div class="summary-card">
            <div class="summary-label">总星星</div>
            <div class="summary-value">{{ totalStars }}⭐</div>
          </div>
          <div class="summary-card">
            <div class="summary-label">今日学习</div>
            <div class="summary-value">{{ Math.floor(todayListeningTime / 60) }}分钟</div>
          </div>
          <div class="summary-card">
            <div class="summary-label">今日星星</div>
            <div class="summary-value">{{ dailyStars }}⭐</div>
          </div>
        </div>
        
        <div class="progress-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: progressTab === 'all' }"
            @click="progressTab = 'all'"
          >
            全部记录
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: progressTab === 'today' }"
            @click="progressTab = 'today'"
          >
            今日记录
          </button>
        </div>
        
        <div class="progress-records">
          <div 
            v-for="(record, index) in filteredProgressRecords" 
            :key="index"
            class="progress-record-card"
          >
            <div class="record-header">
              <div class="record-info">
                <div class="record-date">{{ formatDate(record.date) }}</div>
                <div class="record-time">{{ record.listeningTime }}分钟</div>
              </div>
              <div class="record-status">
                <span class="status-badge">{{ record.stars }}⭐</span>
              </div>
            </div>
            
            <div class="record-details">
              <div class="record-item">
                <span class="record-label">学习时长：</span>
                <span class="record-value">{{ record.listeningTime }}分钟</span>
              </div>
              <div class="record-item">
                <span class="record-label">获得星星：</span>
                <span class="record-value">{{ record.stars }}⭐</span>
              </div>
            </div>
          </div>
          
          <div v-if="filteredProgressRecords.length === 0" class="empty-records">
            <div class="empty-icon">📊</div>
            <div class="empty-text">暂无学习记录</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';
import { userService } from '@/services/userService';
import { showAlert, showConfirm } from '@/services/dialogService';

export default {
  name: 'ListeningLearning',
  data() {
    return {
      currentTab: 'player',
      isPlaying: false,
      currentTime: 0,
      currentAudio: {
        id: null,
        title: '',
        url: '',
        cover: '',
        category: '',
        difficulty: 'easy',
        duration: 0
      },
      selectedCategory: 'all',
      timerMinutes: 0,
      timerId: null,
      loopMode: 'list', // 'none', 'list', 'single' - 实际应用的循环模式
      playlist: [], // 播放列表中的音频ID - 实际应用的播放列表
      // 临时设置（用户选择但未保存）
      tempLoopMode: 'list', // 临时循环模式
      tempPlaylist: [], // 临时播放列表
      loadingAudios: false, // 加载音频库中
      loadingLyrics: false, // 加载歌词中
      lyricsLines: [], // 歌词行数组，格式：[{time: 0.0, text: "歌词内容"}]
      lyricsLineRefs: [], // 歌词行DOM引用，用于滚动
      defaultCover: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2YwZjBmMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjQ4IiBmaWxsPSIjY2NjIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+4pyFPC90ZXh0Pjwvc3ZnPg==',
      categories: [
        { value: 'all', label: '全部', icon: '📚' },
        { value: 'song', label: '儿歌', icon: '🎵' },
        { value: 'story', label: '故事', icon: '📖' },
        { value: 'rhyme', label: '歌谣', icon: '🎶' }
      ],
      timerOptions: [
        { value: 0, label: '关闭' },
        { value: 5, label: '5分钟' },
        { value: 10, label: '10分钟' },
        { value: 15, label: '15分钟' },
        { value: 30, label: '30分钟' },
        { value: 60, label: '1小时' }
      ],
      allAudios: [], // 从后端加载的音频列表
      // 星星和进度相关
      totalStars: 0, // 总星星数
      progressPercentage: 0, // 进度百分比
      todayListeningTime: 0, // 今天累计听力时间（秒）
      dailyStars: 0, // 今天获得的星星数
      listeningTimer: null, // 听力计时器
      hasGivenEntryStar: false, // 今天是否已经给过进入的1颗星
      // 排行榜和进度视图
      currentView: 'main', // main, leaderboard, progress
      leaderboardTab: 'class', // class, all
      classRanking: [], // 本班级排名
      allRanking: [], // 全部排名
      currentStudent: null, // 当前学生信息
      loadingLeaderboard: false, // 加载排行榜中
      progressTab: 'all', // all, today
      progressRecords: [] // 学习记录
    };
  },
  computed: {
    currentRanking() {
      return this.leaderboardTab === 'class' ? this.classRanking : this.allRanking;
    },
    filteredProgressRecords() {
      if (this.progressTab === 'today') {
        const today = new Date().toDateString();
        return this.progressRecords.filter(record => record.date === today);
      }
      return this.progressRecords;
    },
    progressPercent() {
      if (!this.currentAudio.duration) return 0;
      return (this.currentTime / this.currentAudio.duration) * 100;
    },
    filteredAudios() {
      if (this.selectedCategory === 'all') {
        return this.allAudios;
      }
      // 映射分类值：song -> children_song, story -> story, rhyme -> nursery_rhyme
      const categoryMap = {
        'song': 'children_song',
        'story': 'story',
        'rhyme': 'nursery_rhyme'
      };
      const targetCategory = categoryMap[this.selectedCategory];
      return this.allAudios.filter(audio => audio.audioType === targetCategory);
    },
    playlistAudios() {
      return this.allAudios.filter(audio => this.playlist.includes(audio.id));
    },
    currentIndex() {
      if (!this.currentAudio.id) return -1;
      return this.playlistAudios.findIndex(audio => audio.id === this.currentAudio.id);
    },
    hasPrevious() {
      return this.currentIndex > 0 || this.loopMode === 'list';
    },
    hasNext() {
      return this.currentIndex < this.playlistAudios.length - 1 || this.loopMode === 'list';
    },
    allSelected() {
      return this.playlist.length === this.allAudios.length && this.allAudios.length > 0;
    },
    tempAllSelected() {
      return this.tempPlaylist.length === this.allAudios.length && this.allAudios.length > 0;
    }
  },
  watch: {
    // 当切换到设置标签时，初始化临时设置
    currentTab(newTab) {
      if (newTab === 'settings') {
        this.tempLoopMode = this.loopMode;
        this.tempPlaylist = [...this.playlist];
      }
    }
  },
  async mounted() {
    // 加载音频库数据
    await this.loadAudioLibrary();
    // 加载设置（循环模式、播放列表）
    this.loadSettings();
    // 如果播放列表为空，初始化播放列表为全部音频
    if (this.playlist.length === 0 && this.allAudios.length > 0) {
      this.playlist = this.allAudios.map(audio => audio.id);
      this.saveSettings();
    }
    // 默认选择第一首
    if (this.allAudios.length > 0) {
      this.selectAudio(this.allAudios[0]);
    }
    // 加载星星和进度数据
    this.loadStarsAndProgress();
    // 开始监听学习时间
    this.startListeningSession();
  },
  beforeUnmount() {
    this.cancelTimer();
    // 停止听力计时
    this.stopListeningSession();
  },
  methods: {
    // 加载星星和进度数据
    loadStarsAndProgress() {
      const storageKey = 'listening_stars_progress';
      const data = JSON.parse(localStorage.getItem(storageKey) || '{}');
      
      // 检查是否是今天的数据
      const today = new Date().toDateString();
      
      // 如果日期变化了，需要将昨天的数据保存到历史记录
      if (data.date && data.date !== today) {
        // 初始化历史记录数组（如果不存在）
        if (!data.history) {
          data.history = [];
        }
        
        // 检查历史记录中是否已有昨天的记录
        const yesterdayRecord = data.history.find(r => r.date === data.date);
        if (!yesterdayRecord && (data.todayListeningTime > 0 || data.dailyStars > 0)) {
          // 将昨天的数据添加到历史记录
          data.history.push({
            date: data.date,
            listeningTime: Math.floor((data.todayListeningTime || 0) / 60), // 转换为分钟
            stars: data.dailyStars || 0
          });
          
          // 按日期排序（最新的在前）
          data.history.sort((a, b) => {
            const dateA = new Date(a.date);
            const dateB = new Date(b.date);
            return dateB - dateA;
          });
          
          // 保存更新后的数据（包含历史记录）
          const updatedData = {
            date: today, // 更新为今天的日期
            totalStars: data.totalStars || 0,
            todayListeningTime: 0, // 今天的学习时间重置为0
            dailyStars: 0, // 今天的星星数重置为0
            hasGivenEntryStar: false, // 今天还没有给过进入的1颗星
            history: data.history // 保存历史记录
          };
          localStorage.setItem(storageKey, JSON.stringify(updatedData));
        }
        
        // 重置今天的记录
        this.totalStars = data.totalStars || 0; // 保留历史总星星数
        this.todayListeningTime = 0;
        this.dailyStars = 0;
        this.hasGivenEntryStar = false; // 今天还没有给过进入的1颗星
      } else {
        // 是今天的数据，恢复今天的记录
        this.totalStars = data.totalStars || 0;
        this.todayListeningTime = data.todayListeningTime || 0;
        this.dailyStars = data.dailyStars || 0;
        this.hasGivenEntryStar = data.hasGivenEntryStar || false; // 是否已经给过进入的1颗星
      }
      
      // 计算进度百分比（基于今天的学习时间，30分钟为100%）
      const targetMinutes = 30;
      const currentMinutes = this.todayListeningTime / 60;
      this.progressPercentage = Math.min(100, Math.round((currentMinutes / targetMinutes) * 100));
    },
    
    // 保存星星和进度数据
    saveStarsAndProgress() {
      const storageKey = 'listening_stars_progress';
      const today = new Date().toDateString();
      
      // 加载现有数据
      const existingData = JSON.parse(localStorage.getItem(storageKey) || '{}');
      
      // 如果今天的数据已经存在，更新它；否则创建新数据
      let data = {
        date: today,
        totalStars: this.totalStars,
        todayListeningTime: this.todayListeningTime,
        dailyStars: this.dailyStars,
        hasGivenEntryStar: this.hasGivenEntryStar,
        // 保存历史记录数组
        history: existingData.history || []
      };
      
      // 如果日期变化了，将昨天的数据保存到历史记录中
      if (existingData.date && existingData.date !== today) {
        // 检查历史记录中是否已有昨天的记录
        const yesterdayRecord = data.history.find(r => r.date === existingData.date);
        if (!yesterdayRecord && (existingData.todayListeningTime > 0 || existingData.dailyStars > 0)) {
          // 将昨天的数据添加到历史记录
          data.history.push({
            date: existingData.date,
            listeningTime: Math.floor(existingData.todayListeningTime / 60), // 转换为分钟
            stars: existingData.dailyStars || 0
          });
        }
      }
      
      // 更新今天的记录（如果今天已有历史记录，更新它）
      const todayRecordIndex = data.history.findIndex(r => r.date === today);
      if (todayRecordIndex >= 0) {
        data.history[todayRecordIndex] = {
          date: today,
          listeningTime: Math.floor(this.todayListeningTime / 60),
          stars: this.dailyStars
        };
      } else {
        // 如果今天还没有记录，且今天有学习，添加今天的记录
        if (this.todayListeningTime > 0 || this.dailyStars > 0) {
          data.history.push({
            date: today,
            listeningTime: Math.floor(this.todayListeningTime / 60),
            stars: this.dailyStars
          });
        }
      }
      
      // 按日期排序（最新的在前）
      data.history.sort((a, b) => {
        const dateA = new Date(a.date);
        const dateB = new Date(b.date);
        return dateB - dateA;
      });
      
      localStorage.setItem(storageKey, JSON.stringify(data));
      
      // 触发数据同步到服务器
      this.syncLearningRecords();
    },
    
    // 同步学习记录到服务器
    async syncLearningRecords() {
      try {
        const { autoSyncLearningRecords } = await import('@/utils/learningRecordSync');
        await autoSyncLearningRecords();
      } catch (error) {
        // 静默失败，不影响用户体验
        console.debug('同步学习记录失败:', error);
      }
    },
    
    // 开始听力会话
    startListeningSession() {
      // 如果今天还没有给过进入的1颗星，给1颗星
      if (!this.hasGivenEntryStar) {
        // 今天第一次进入，给1颗星
        this.totalStars += 1;
        this.dailyStars = 1;
        this.hasGivenEntryStar = true;
        this.saveStarsAndProgress();
      }
      
      // 开始计时器，每秒更新一次
      this.listeningTimer = setInterval(() => {
        if (this.isPlaying) {
          // 只有在播放时才累计时间
          this.todayListeningTime += 1; // 每秒增加1秒
          
          // 根据学习时长计算应该获得的星星数（包括进入的1颗星）
          const minutes = this.todayListeningTime / 60;
          let newDailyStars = 1; // 至少1颗星（进入时已给）
          
          if (minutes >= 30) {
            newDailyStars = 10; // 进入1颗 + 学习9颗
          } else if (minutes >= 10) {
            newDailyStars = 5; // 进入1颗 + 学习4颗
          } else if (minutes >= 5) {
            newDailyStars = 3; // 进入1颗 + 学习2颗
          }
          // 如果 < 5分钟，保持1颗星（只有进入的1颗）
          
          // 如果星星数增加了，更新总星星数
          if (newDailyStars > this.dailyStars) {
            const starsToAdd = newDailyStars - this.dailyStars;
            this.totalStars += starsToAdd;
            this.dailyStars = newDailyStars;
            this.saveStarsAndProgress();
          }
          
          // 更新进度百分比
          const targetMinutes = 30;
          this.progressPercentage = Math.min(100, Math.round((minutes / targetMinutes) * 100));
          
          // 保存数据
          this.saveStarsAndProgress();
        }
      }, 1000); // 每秒更新一次
    },
    
    // 停止听力会话
    stopListeningSession() {
      if (this.listeningTimer) {
        clearInterval(this.listeningTimer);
        this.listeningTimer = null;
      }
      this.sessionStartTime = null;
    },
    // 加载音频库数据
    async loadAudioLibrary() {
      this.loadingAudios = true;
      try {
        const response = await childEnglishApi.getAudioLibraryAudios();
        console.log('音频库API响应:', response);
        
        if (response && response.code === 200 && response.data) {
          // 将后端数据映射到前端需要的格式
          this.allAudios = response.data.map(audio => {
            // 映射音频类型：children_song -> song, story -> story, nursery_rhyme -> rhyme
            const categoryMap = {
              'children_song': 'song',
              'story': 'story',
              'nursery_rhyme': 'rhyme'
            };
            
            // 映射难度：simple -> easy, medium -> medium, hard -> hard
            const difficultyMap = {
              'simple': 'easy',
              'medium': 'medium',
              'hard': 'hard'
            };
            
            // 构建完整的音频URL
            let audioUrl = audio.audioUrl || '';
            if (audioUrl && !audioUrl.startsWith('http')) {
              const { protocol, hostname, port, origin } = window.location;
              const baseUrl = (hostname === 'localhost' || hostname === '127.0.0.1') && port && port !== '8080'
                ? `${protocol}//${hostname}:8080`
                : origin;
              if (audioUrl.startsWith('/')) {
                audioUrl = baseUrl + audioUrl;
              } else {
                audioUrl = baseUrl + '/' + audioUrl;
              }
            }
            
            return {
              id: audio.id,
              title: audio.title || '未命名音频',
              url: audioUrl,
              cover: '', // 音频库暂时没有封面图
              category: categoryMap[audio.audioType] || 'song',
              audioType: audio.audioType, // 保留原始类型用于筛选
              difficulty: difficultyMap[audio.difficulty] || 'easy',
              duration: audio.duration || 0,
              lyrics: (audio.lyrics && audio.lyrics.trim() !== '') ? audio.lyrics : null, // 歌词内容（确保null而不是空字符串）
              lyricsStatus: audio.lyricsStatus != null ? audio.lyricsStatus : 0 // 歌词状态
            };
          });
          
          console.log('加载到的音频库列表，数量:', this.allAudios.length);
        } else {
          console.warn('音频库API响应异常:', response);
          this.allAudios = [];
        }
      } catch (error) {
        console.error('加载音频库失败:', error);
        this.allAudios = [];
      } finally {
        this.loadingAudios = false;
      }
    },
    goBack() {
      if (this.currentView === 'leaderboard' || this.currentView === 'progress') {
        this.currentView = 'main';
      } else {
        this.$router.push('/');
      }
    },
    selectAudio(audio) {
      console.log('=== 选择音频 ===');
      console.log('音频ID:', audio.id);
      console.log('音频标题:', audio.title);
      console.log('音频对象中的lyrics:', audio.lyrics ? audio.lyrics.substring(0, 50) + '...' : 'null');
      console.log('音频对象中的lyricsStatus:', audio.lyricsStatus);
      
      // 切换到播放界面
      this.currentTab = 'player';
      
      // 先清空之前的歌词和引用（强制清空）
      this.lyricsLines = [];
      this.lyricsLineRefs = [];
      console.log('已清空之前的歌词');
      
      // 选择音频（不包含lyrics，强制从API获取）
      this.currentAudio = { 
        id: audio.id,
        title: audio.title,
        url: audio.url,
        cover: audio.cover,
        category: audio.category,
        audioType: audio.audioType,
        difficulty: audio.difficulty,
        duration: audio.duration,
        lyrics: null, // 强制设为null，不从缓存获取
        lyricsStatus: audio.lyricsStatus != null ? audio.lyricsStatus : 0
      };
      this.isPlaying = false;
      this.currentTime = 0;
      
      // 确保音频在播放列表中
      if (!this.playlist.includes(audio.id)) {
        this.playlist.push(audio.id);
      }
      
      // 加载歌词（总是从API获取最新数据）
      this.loadLyrics({ id: audio.id, title: audio.title });
      
      this.$nextTick(() => {
        if (this.$refs.audioPlayer) {
          this.$refs.audioPlayer.load();
          
          // 监听loadedmetadata事件，更新时长
          const updateDuration = () => {
            if (this.$refs.audioPlayer && this.$refs.audioPlayer.duration) {
              const duration = this.$refs.audioPlayer.duration;
              this.currentAudio.duration = duration;
              
              // 更新allAudios数组中对应音频的duration
              const audioIndex = this.allAudios.findIndex(a => a.id === audio.id);
              if (audioIndex >= 0 && duration > 0) {
                this.allAudios[audioIndex].duration = duration;
              }
              
              // 移除事件监听器
              this.$refs.audioPlayer.removeEventListener('loadedmetadata', updateDuration);
            }
          };
          
          this.$refs.audioPlayer.addEventListener('loadedmetadata', updateDuration);
          
          // 不再自动播放，用户需要手动点击播放按钮
        }
      });
    },
    // 加载歌词
    async loadLyrics(audio) {
      if (!audio || !audio.id) {
        this.lyricsLines = [];
        return;
      }
      
      console.log('加载歌词，音频ID:', audio.id, '音频标题:', audio.title);
      
      // 先清空之前的歌词
      this.lyricsLines = [];
      
      // 总是从API获取最新的音频信息，确保获取到正确的歌词
      try {
        console.log('从API获取音频信息，ID:', audio.id, '标题:', audio.title);
        const response = await childEnglishApi.getAudioLibraryAudioById(audio.id);
        if (response && response.code === 200 && response.data) {
          const audioData = response.data;
          console.log('获取到的音频数据:', {
            id: audioData.id,
            title: audioData.title,
            hasLyrics: !!audioData.lyrics,
            lyricsStatus: audioData.lyricsStatus,
            lyricsPreview: audioData.lyrics ? audioData.lyrics.substring(0, 50) + '...' : 'null'
          });

          // 如果当前音频没有URL，从后端详情兜底补全（优先 audioUrl，其次 audioFileName）
          if (!this.currentAudio.url) {
            let audioUrl = audioData.audioUrl || '';
            if (!audioUrl && audioData.audioFileName) {
              audioUrl = `/file/preview/${audioData.audioFileName}`;
            }

            if (audioUrl && !audioUrl.startsWith('http')) {
              const { protocol, hostname, port, origin } = window.location;
              const baseUrl = (hostname === 'localhost' || hostname === '127.0.0.1') && port && port !== '8080'
                ? `${protocol}//${hostname}:8080`
                : origin;
              if (audioUrl.startsWith('/')) {
                audioUrl = baseUrl + audioUrl;
              } else {
                audioUrl = baseUrl + '/' + audioUrl;
              }
            }

            this.currentAudio.url = audioUrl;
          }
          
          // 更新当前音频对象的歌词信息
          // 确保lyrics为null而不是空字符串
          const hasValidLyrics = audioData.lyrics && audioData.lyrics.trim() !== '';
          this.currentAudio.lyrics = hasValidLyrics ? audioData.lyrics : null;
          this.currentAudio.lyricsStatus = audioData.lyricsStatus != null ? audioData.lyricsStatus : 0;
          
          console.log('更新currentAudio:');
          console.log('  lyrics:', hasValidLyrics ? '有歌词（' + audioData.lyrics.length + '字符）' : 'null');
          console.log('  lyricsStatus:', this.currentAudio.lyricsStatus);
          
          // 如果有歌词，解析并显示
          if (hasValidLyrics) {
            try {
              const parsed = JSON.parse(audioData.lyrics);
              console.log('解析歌词: isArray=', Array.isArray(parsed), 'length=', Array.isArray(parsed) ? parsed.length : 0);
              
              if (Array.isArray(parsed) && parsed.length > 0) {
                // 强制清空并设置新歌词
                this.lyricsLines = [];
                this.lyricsLines = parsed;
                console.log('✓ 歌词加载成功！');
                console.log('  音频ID:', audioData.id);
                console.log('  音频标题:', audioData.title);
                console.log('  歌词行数:', this.lyricsLines.length);
                console.log('  第一行:', parsed[0]?.text);
                console.log('  完整歌词预览:', JSON.stringify(parsed).substring(0, 200));
                this.$nextTick(() => {
                  this.updateLyricsRefs();
                });
                return;
              } else {
                console.warn('✗ 歌词数据格式错误，不是数组或为空');
                this.lyricsLines = [];
              }
            } catch (error) {
              console.error('✗ 解析歌词失败:', error);
              console.error('歌词内容预览:', audioData.lyrics?.substring(0, 200));
              this.lyricsLines = [];
            }
          } else {
            // 如果没有歌词，根据状态显示相应提示
            console.log('✗ 音频没有歌词，状态:', audioData.lyricsStatus, '标题:', audioData.title);
            this.lyricsLines = [];
          }
        } else {
          console.warn('获取音频信息失败:', response);
          this.lyricsLines = [];
        }
      } catch (error) {
        console.error('获取音频信息异常:', error);
        this.lyricsLines = [];
      }
    },
    // 更新歌词行引用
    updateLyricsRefs() {
      this.$nextTick(() => {
        if (this.$refs.lyricsContent) {
          const lines = this.$refs.lyricsContent.querySelectorAll('.lyrics-line');
          this.lyricsLineRefs = Array.from(lines);
        }
      });
    },
    // 判断歌词行是否激活（当前播放时间）
    isLyricsLineActive(lineTime) {
      if (!this.isPlaying || !this.currentAudio.duration) return false;
      const currentTime = this.currentTime;
      const lineIndex = this.lyricsLines.findIndex(line => line.time === lineTime);
      if (lineIndex < 0) return false;
      
      const nextLine = this.lyricsLines[lineIndex + 1];
      const endTime = nextLine ? nextLine.time : this.currentAudio.duration;
      return currentTime >= lineTime && currentTime < endTime;
    },
    // 识别歌词
    async recognizeLyrics() {
      if (!this.currentAudio || !this.currentAudio.id) return;

      this.loadingLyrics = true;
      try {
        console.log('开始识别歌词，音频ID:', this.currentAudio.id);
        const response = await childEnglishApi.recognizeAudioLyrics(this.currentAudio.id);
        if (response && response.code === 200) {
          console.log('识别请求已发送，开始轮询状态...');
          // 轮询检查识别状态（最多等待5分钟）
          let pollCount = 0;
          const maxPolls = 60; // 60次 * 5秒 = 5分钟
          const pollInterval = setInterval(async () => {
            pollCount++;
            console.log(`轮询识别状态 (${pollCount}/${maxPolls})...`);
            
            try {
              const audioResponse = await childEnglishApi.getAudioLibraryAudioById(this.currentAudio.id);
              if (audioResponse && audioResponse.code === 200 && audioResponse.data) {
                const audioData = audioResponse.data;
                console.log('识别状态:', {
                  lyricsStatus: audioData.lyricsStatus,
                  hasLyrics: !!audioData.lyrics
                });
                
                // 如果识别完成（成功或失败）
                if (audioData.lyricsStatus === 2 || audioData.lyricsStatus === 3) {
                  clearInterval(pollInterval);
                  this.currentAudio.lyrics = audioData.lyrics;
                  this.currentAudio.lyricsStatus = audioData.lyricsStatus;
                  await this.loadLyrics(this.currentAudio);
                  this.loadingLyrics = false;
                  
                  if (audioData.lyricsStatus === 2) {
                    showAlert({ title: '成功', message: '歌词识别成功！', variant: 'success' });
                  } else {
                    showAlert({
                      title: '识别失败',
                      message: '歌词识别失败，请检查Whisper服务是否正常运行（http://localhost:5000）',
                      variant: 'error'
                    });
                  }
                  return;
                }
                
                // 如果还在识别中，继续等待
                if (audioData.lyricsStatus === 1) {
                  console.log('识别中，继续等待...');
                  return;
                }
              }
            } catch (error) {
              console.error('轮询状态失败:', error);
            }
            
            // 如果超过最大轮询次数，停止轮询
            if (pollCount >= maxPolls) {
              clearInterval(pollInterval);
              this.loadingLyrics = false;
              showAlert({ title: '提示', message: '识别超时，请稍后手动刷新查看结果', variant: 'warning' });
            }
          }, 5000); // 每5秒轮询一次
        } else {
          this.loadingLyrics = false;
          showAlert({
            title: '识别失败',
            message: '识别失败: ' + (response?.message || '未知错误'),
            variant: 'error'
          });
        }
      } catch (error) {
        console.error('识别歌词失败:', error);
        this.loadingLyrics = false;
        showAlert({
          title: '识别失败',
          message: '识别歌词失败: ' + (error.message || '请检查Whisper服务是否运行'),
          variant: 'error'
        });
      }
    },
    // 重试识别歌词
    retryRecognizeLyrics() {
      this.recognizeLyrics();
    },
    togglePlay() {
      if (!this.currentAudio.url) {
        // 如果没有音频URL，提示用户
        showAlert({ title: '提示', message: '请从音频库中选择音频', variant: 'warning' });
        return;
      }
      if (this.isPlaying) {
        this.$refs.audioPlayer.pause();
        this.isPlaying = false;
      } else {
        this.$refs.audioPlayer.play().then(() => {
          this.isPlaying = true;
        }).catch(error => {
          console.error('播放失败:', error);
          showAlert({ title: '播放失败', message: '播放失败，请检查音频文件', variant: 'error' });
        });
      }
    },
    playPrevious() {
      if (this.playlistAudios.length === 0) {
        // 如果播放列表为空，停止播放
        this.stopPlayback();
        return;
      }
      let newIndex;
      if (this.currentIndex <= 0) {
        if (this.loopMode === 'list') {
          newIndex = this.playlistAudios.length - 1;
        } else {
          // 顺序播放模式下，已经是第一首，停止播放
          this.stopPlayback();
          return;
        }
      } else {
        newIndex = this.currentIndex - 1;
      }
      const wasPlaying = this.isPlaying;
      this.selectAudio(this.playlistAudios[newIndex]);
      // 如果之前正在播放，继续播放
      if (wasPlaying) {
        this.$nextTick(() => {
          if (this.$refs.audioPlayer) {
            this.$refs.audioPlayer.play().then(() => {
              this.isPlaying = true;
            }).catch(error => {
              console.error('播放失败:', error);
            });
          }
        });
      }
    },
    playNext() {
      if (this.playlistAudios.length === 0) {
        // 如果播放列表为空，停止播放
        this.stopPlayback();
        return;
      }
      let newIndex;
      if (this.currentIndex >= this.playlistAudios.length - 1) {
        if (this.loopMode === 'list') {
          newIndex = 0;
        } else {
          // 顺序播放模式下，已经是最后一首，停止播放
          this.stopPlayback();
          return;
        }
      } else {
        newIndex = this.currentIndex + 1;
      }
      const wasPlaying = this.isPlaying;
      this.selectAudio(this.playlistAudios[newIndex]);
      // 如果之前正在播放，继续播放
      if (wasPlaying) {
        this.$nextTick(() => {
          if (this.$refs.audioPlayer) {
            this.$refs.audioPlayer.play().then(() => {
              this.isPlaying = true;
            }).catch(error => {
              console.error('播放失败:', error);
            });
          }
        });
      }
    },
    seekTo(event) {
      if (!this.$refs.audioPlayer || !this.currentAudio.duration) return;
      const rect = event.currentTarget.getBoundingClientRect();
      const percent = (event.clientX - rect.left) / rect.width;
      const newTime = percent * this.currentAudio.duration;
      this.$refs.audioPlayer.currentTime = newTime;
      this.currentTime = newTime;
    },
    updateProgress() {
      if (this.$refs.audioPlayer) {
        this.currentTime = this.$refs.audioPlayer.currentTime;
        // 滚动到当前播放的歌词行
        this.scrollToActiveLyrics();
      }
    },
    // 滚动到当前激活的歌词行
    scrollToActiveLyrics() {
      if (!this.lyricsLines || this.lyricsLines.length === 0) return;
      
      // 找到当前激活的歌词行索引
      const activeIndex = this.lyricsLines.findIndex((line, index) => {
        const nextLine = this.lyricsLines[index + 1];
        const endTime = nextLine ? nextLine.time : this.currentAudio.duration;
        return this.currentTime >= line.time && this.currentTime < endTime;
      });
      
      if (activeIndex >= 0 && this.lyricsLineRefs[activeIndex]) {
        const activeLine = this.lyricsLineRefs[activeIndex];
        const container = this.$refs.lyricsContent;
        if (container && activeLine) {
          // 计算需要滚动的距离，使当前行居中显示
          const containerHeight = container.clientHeight;
          const lineTop = activeLine.offsetTop;
          const lineHeight = activeLine.clientHeight;
          const scrollTop = lineTop - (containerHeight / 2) + (lineHeight / 2);
          
          container.scrollTo({
            top: Math.max(0, scrollTop),
            behavior: 'smooth'
          });
        }
      }
    },
    handleAudioEnded() {
      // 先保存当前播放状态，因为playNext需要知道之前是否在播放
      const wasPlaying = this.isPlaying;
      this.isPlaying = false;
      
      if (this.loopMode === 'single') {
        // 单曲循环
        if (this.$refs.audioPlayer) {
          this.$refs.audioPlayer.currentTime = 0;
          this.$refs.audioPlayer.play().then(() => {
            this.isPlaying = true;
          }).catch(error => {
            console.error('单曲循环播放失败:', error);
          });
        }
      } else if (this.loopMode === 'list') {
        // 列表循环模式：自动播放下一首
        if (this.playlistAudios.length > 0) {
          let newIndex;
          if (this.currentIndex >= this.playlistAudios.length - 1) {
            // 如果是最后一首，循环到第一首
            newIndex = 0;
          } else {
            // 否则播放下一首
            newIndex = this.currentIndex + 1;
          }
          
          // 选择下一首并自动播放
          this.selectAudio(this.playlistAudios[newIndex]);
          this.$nextTick(() => {
            if (this.$refs.audioPlayer) {
              this.$refs.audioPlayer.play().then(() => {
                this.isPlaying = true;
              }).catch(error => {
                console.error('播放下一首失败:', error);
              });
            }
          });
        }
      } else {
        // 顺序播放模式（none）：播放下一首，如果已经是最后一首则停止
        if (wasPlaying) {
          this.playNext();
        }
      }
    },
    handleLoadedMetadata() {
      if (this.$refs.audioPlayer && this.currentAudio.id) {
        const duration = this.$refs.audioPlayer.duration;
        this.currentAudio.duration = duration;
        
        // 同时更新allAudios数组中对应音频的duration
        const audioIndex = this.allAudios.findIndex(a => a.id === this.currentAudio.id);
        if (audioIndex >= 0 && duration > 0) {
          this.allAudios[audioIndex].duration = duration;
        }
      }
    },
    formatTime(seconds) {
      if (!seconds || isNaN(seconds) || seconds === 0) return '--:--';
      const mins = Math.floor(seconds / 60);
      const secs = Math.floor(seconds % 60);
      return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    },
    getCategoryName(category) {
      const cat = this.categories.find(c => c.value === category);
      return cat ? cat.label : '';
    },
    getDifficultyText(difficulty) {
      const map = {
        easy: '简单',
        medium: '中等',
        hard: '困难'
      };
      return map[difficulty] || '简单';
    },
    setTimer(minutes) {
      this.cancelTimer();
      if (minutes === 0) return;
      this.timerMinutes = minutes;
      this.timerId = setTimeout(() => {
        this.stopPlayback();
        showAlert({ title: '提示', message: '定时关闭时间到，已停止播放', variant: 'info' });
        this.timerMinutes = 0;
      }, minutes * 60 * 1000);
    },
    cancelTimer() {
      if (this.timerId) {
        clearTimeout(this.timerId);
        this.timerId = null;
      }
      this.timerMinutes = 0;
    },
    stopPlayback() {
      if (this.$refs.audioPlayer) {
        this.$refs.audioPlayer.pause();
        this.$refs.audioPlayer.currentTime = 0;
      }
      this.isPlaying = false;
      this.currentTime = 0;
    },
    togglePlaylistItem(audioId) {
      const index = this.playlist.indexOf(audioId);
      if (index > -1) {
        this.playlist.splice(index, 1);
        // 如果当前播放的音频被移除，尝试播放下一首
        if (this.currentAudio.id === audioId) {
          if (this.playlistAudios.length > 0) {
            // 如果播放列表中还有音频，播放下一首
            this.playNext();
          } else {
            // 如果播放列表为空，停止播放
            this.stopPlayback();
            this.currentAudio = {
              id: null,
              title: '',
              url: '',
              cover: '',
              category: '',
              difficulty: 'easy',
              duration: 0
            };
          }
        }
      } else {
        this.playlist.push(audioId);
      }
      this.saveSettings();
    },
    // 设置循环模式
    setLoopMode(mode) {
      this.loopMode = mode;
      this.saveSettings();
    },
    isInPlaylist(audioId) {
      return this.playlist.includes(audioId);
    },
    selectAllAudios() {
      if (this.allSelected) {
        this.playlist = [];
      } else {
        this.playlist = this.allAudios.map(audio => audio.id);
      }
      this.saveSettings();
    },
    clearPlaylist() {
      showConfirm({
        title: '清空播放列表',
        message: '确定要清空播放列表吗？',
        confirmText: '清空',
        cancelText: '取消',
        variant: 'warning'
      }).then((ok) => {
        if (!ok) return;
        this.playlist = [];
        this.stopPlayback();
        this.currentAudio = {
          id: null,
          title: '',
          url: '',
          cover: '',
          category: '',
          difficulty: 'easy',
          duration: 0
        };
        this.isPlaying = false;
        this.currentTime = 0;
        this.saveSettings();
      });
    },
    // 保存设置到localStorage
    saveSettings() {
      try {
        const settings = {
          loopMode: this.loopMode,
          playlist: this.playlist
        };
        localStorage.setItem('listening_settings', JSON.stringify(settings));
      } catch (error) {
        console.warn('保存设置失败:', error);
      }
    },
    // 从localStorage加载设置
    loadSettings() {
      try {
        const settingsStr = localStorage.getItem('listening_settings');
        if (settingsStr) {
          const settings = JSON.parse(settingsStr);
          if (settings.loopMode) {
            this.loopMode = settings.loopMode;
          }
          if (settings.playlist && Array.isArray(settings.playlist)) {
            // 过滤掉不存在的音频ID（防止音频被删除后导致的问题）
            const validPlaylist = settings.playlist.filter(audioId => 
              this.allAudios.some(audio => audio.id === audioId)
            );
            this.playlist = validPlaylist;
            // 如果过滤后的列表与原始列表不同，保存更新后的列表
            if (validPlaylist.length !== settings.playlist.length) {
              this.saveSettings();
            }
          }
        }
        // 初始化临时设置
        this.tempLoopMode = this.loopMode;
        this.tempPlaylist = [...this.playlist];
      } catch (error) {
        console.warn('加载设置失败:', error);
        // 初始化临时设置
        this.tempLoopMode = this.loopMode;
        this.tempPlaylist = [...this.playlist];
      }
    },
    // 临时切换播放列表项
    tempTogglePlaylistItem(audioId) {
      const index = this.tempPlaylist.indexOf(audioId);
      if (index > -1) {
        this.tempPlaylist.splice(index, 1);
      } else {
        this.tempPlaylist.push(audioId);
      }
    },
    // 临时全选/取消全选
    tempSelectAllAudios() {
      if (this.tempAllSelected) {
        this.tempPlaylist = [];
      } else {
        this.tempPlaylist = this.allAudios.map(audio => audio.id);
      }
    },
    // 临时清空播放列表
    tempClearPlaylist() {
      this.tempPlaylist = [];
    },
    // 检查是否在临时播放列表中
    isInTempPlaylist(audioId) {
      return this.tempPlaylist.includes(audioId);
    },
    // 保存设置更改
    saveSettingsChanges() {
      // 应用循环模式
      this.loopMode = this.tempLoopMode;
      
      // 应用播放列表
      const oldPlaylist = [...this.playlist];
      this.playlist = [...this.tempPlaylist];
      
      // 如果当前播放的音频不在新播放列表中，需要处理
      if (this.currentAudio.id && !this.tempPlaylist.includes(this.currentAudio.id)) {
        if (this.playlistAudios.length > 0) {
          // 如果播放列表中还有音频，播放第一首
          this.selectAudio(this.playlistAudios[0]);
        } else {
          // 如果播放列表为空，停止播放
          this.stopPlayback();
          this.currentAudio = {
            id: null,
            title: '',
            url: '',
            cover: '',
            category: '',
            difficulty: 'easy',
            duration: 0
          };
        }
      }
      
      // 保存到localStorage
      this.saveSettings();
      
      // 提示保存成功
      showAlert({ title: '成功', message: '设置已保存！', variant: 'success' });
    },
    // 取消设置更改
    cancelSettingsChanges() {
      // 恢复临时设置为当前设置
      this.tempLoopMode = this.loopMode;
      this.tempPlaylist = [...this.playlist];
    },
    // 显示排行榜
    showLeaderboard() {
      console.log('点击了星星积分按钮');
      this.currentView = 'leaderboard';
      this.loadLeaderboard();
    },
    // 显示进度视图
    showProgressView() {
      console.log('点击了进度按钮');
      this.currentView = 'progress';
      this.loadProgressRecords();
    },
    // 加载排行榜
    async loadLeaderboard() {
      this.loadingLeaderboard = true;
      try {
        // 获取当前学生信息
        let user = userService.getCurrentUser();
        this.currentStudent = user;
        
        // 获取当前学生的班级信息
        let classId = null;
        
        // 如果是本班级排名，必须获取classId
        if (this.leaderboardTab === 'class') {
          if (user) {
            classId = user.classId || 
                     user.class_id || 
                     user.assignedClassId || 
                     (user.childInfo && user.childInfo.assignedClassId) ||
                     null;
            
            // 如果前端没有classId，从后端获取用户信息
            if (!classId) {
              try {
                const userInfoResponse = await childEnglishApi.getUserInfo();
                if (userInfoResponse && userInfoResponse.code === 200 && userInfoResponse.data) {
                  const updatedUser = userInfoResponse.data.user;
                  classId = updatedUser.classId || updatedUser.class_id || null;
                  if (classId) {
                    user.classId = classId;
                    user.className = updatedUser.className || user.className;
                    userService.setUser(user);
                    this.currentStudent = user;
                  }
                }
              } catch (error) {
                console.warn('获取用户信息失败:', error);
              }
            }
          }
          
          if (!classId) {
            console.warn('无法获取班级ID，将显示全部排名');
            this.leaderboardTab = 'all';
          }
        }
        
        // 如果是本班级排名，传递classId；如果是全部排名，传递null
        const requestClassId = this.leaderboardTab === 'class' ? classId : null;
        
        // 从后端获取排行榜数据
        try {
          const response = await childEnglishApi.getLeaderboard(requestClassId);
          if (response && response.code === 200 && response.data) {
            // 处理后端返回的数据
            let ranking = response.data.ranking || [];
            
            // 从localStorage获取当前用户的星星积分（磨耳朵听力）
            const storageKey = 'listening_stars_progress';
            const data = JSON.parse(localStorage.getItem(storageKey) || '{}');
            const currentUserStars = data.totalStars || 0;
            
            // 合并星星积分到学生数据，没有星星积分的默认为0
            ranking = ranking.map(student => {
              // 如果是当前用户，使用实际的星星积分
              if (user && student.id === user.id) {
                return {
                  ...student,
                  totalStars: currentUserStars
                };
              }
              // 其他学生默认为0（因为星星积分存储在localStorage，只能获取当前用户的）
              return {
                ...student,
                totalStars: 0
              };
            });
            
            // 按星星积分排序（积分高的在前）
            ranking.sort((a, b) => (b.totalStars || 0) - (a.totalStars || 0));
            
            if (this.leaderboardTab === 'class') {
              this.classRanking = ranking;
            } else {
              this.allRanking = ranking;
            }
          } else {
            // 如果后端没有数据，使用本地数据（至少显示当前用户）
            this.loadLocalLeaderboard();
          }
        } catch (error) {
          console.warn('获取排行榜失败，使用本地数据:', error);
          // 使用本地数据（至少显示当前用户）
          this.loadLocalLeaderboard();
        }
      } catch (error) {
        console.error('加载排行榜失败:', error);
        this.loadLocalLeaderboard();
      } finally {
        this.loadingLeaderboard = false;
      }
    },
    // 加载本地排行榜数据（备用方案）
    loadLocalLeaderboard() {
      const user = userService.getCurrentUser();
      const storageKey = 'listening_stars_progress';
      const data = JSON.parse(localStorage.getItem(storageKey) || '{}');
      const currentUserStars = data.totalStars || 0;
      
      const ranking = [];
      if (user) {
        ranking.push({
          id: user.id,
          name: user.name || user.username || '我',
          className: user.className || '未知班级',
          totalStars: currentUserStars
        });
      }
      
      // 按星星积分排序
      ranking.sort((a, b) => (b.totalStars || 0) - (a.totalStars || 0));
      
      if (this.leaderboardTab === 'class') {
        this.classRanking = ranking;
      } else {
        this.allRanking = ranking;
      }
    },
    // 加载进度记录
    loadProgressRecords() {
      // 从localStorage读取所有学习记录
      const storageKey = 'listening_stars_progress';
      const data = JSON.parse(localStorage.getItem(storageKey) || '{}');
      
      // 构建记录列表
      this.progressRecords = [];
      
      // 加载历史记录
      if (data.history && Array.isArray(data.history)) {
        this.progressRecords = data.history.map(record => ({
          date: record.date,
          listeningTime: record.listeningTime || 0,
          stars: record.stars || 0
        }));
      }
      
      // 添加今天的记录（如果今天有学习但历史记录中没有）
      const today = new Date().toDateString();
      const todayRecord = this.progressRecords.find(r => r.date === today);
      if (!todayRecord && (this.todayListeningTime > 0 || this.dailyStars > 0)) {
        this.progressRecords.unshift({
          date: today,
          listeningTime: Math.floor(this.todayListeningTime / 60),
          stars: this.dailyStars
        });
      } else if (todayRecord) {
        // 如果今天已有记录，更新它
        todayRecord.listeningTime = Math.floor(this.todayListeningTime / 60);
        todayRecord.stars = this.dailyStars;
      }
      
      // 按日期排序（最新的在前）
      this.progressRecords.sort((a, b) => {
        const dateA = new Date(a.date);
        const dateB = new Date(b.date);
        return dateB - dateA;
      });
    },
    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      const today = new Date();
      const yesterday = new Date(today);
      yesterday.setDate(yesterday.getDate() - 1);
      
      if (date.toDateString() === today.toDateString()) {
        return '今天';
      } else if (date.toDateString() === yesterday.toDateString()) {
        return '昨天';
      } else {
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit'
        });
      }
    }
  }
};
</script>

<style scoped>
.listening-learning {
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
  flex-wrap: wrap;
  justify-content: space-between;
  position: relative;
  z-index: 100;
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

.stat-value {
  font-size: 16px;
}

.stat-item.clickable {
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  z-index: 101;
  user-select: none;
}

.stat-item.clickable:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.stat-item.clickable:active {
  transform: scale(0.95);
}

/* 排行榜和进度视图容器样式 */
.leaderboard-container,
.progress-view-container {
  max-width: 1200px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.leaderboard-content-wrapper,
.progress-content-wrapper {
  width: 100%;
}

.leaderboard-header,
.progress-view-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.leaderboard-header h2,
.progress-view-header h2 {
  color: #2c3e50;
  font-size: 24px;
  margin: 0;
}

.close-leaderboard-btn,
.close-progress-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: #ecf0f1;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #7f8c8d;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-leaderboard-btn:hover,
.close-progress-btn:hover {
  background: #e74c3c;
  color: white;
  transform: rotate(90deg);
}

.leaderboard-tabs,
.progress-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  border-bottom: 2px solid #ecf0f1;
}

.leaderboard-tabs .tab-btn,
.progress-tabs .tab-btn {
  padding: 12px 24px;
  border: none;
  background: transparent;
  color: #7f8c8d;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  border-bottom: 3px solid transparent;
  transition: all 0.3s ease;
  margin-bottom: -2px;
}

.leaderboard-tabs .tab-btn:hover,
.progress-tabs .tab-btn:hover {
  color: #667eea;
}

.leaderboard-tabs .tab-btn.active,
.progress-tabs .tab-btn.active {
  color: #667eea;
  border-bottom-color: #667eea;
}

.loading-indicator {
  text-align: center;
  padding: 40px;
  color: #7f8c8d;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #ecf0f1;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.ranking-item.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
}

.ranking-item.rank-2 {
  background: linear-gradient(135deg, #c0c0c0 0%, #e8e8e8 100%);
}

.ranking-item.rank-3 {
  background: linear-gradient(135deg, #cd7f32 0%, #e6a85c 100%);
}

.ranking-item.current-student {
  border: 2px solid #667eea;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.3);
}

.rank-number {
  width: 50px;
  text-align: center;
  font-size: 20px;
  font-weight: 700;
}

.medal {
  font-size: 32px;
}

.student-info {
  flex: 1;
}

.student-name {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.student-class {
  font-size: 14px;
  color: #7f8c8d;
}

.student-stars {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 18px;
  font-weight: 700;
  color: #667eea;
}

.empty-leaderboard,
.empty-records {
  text-align: center;
  padding: 60px 20px;
  color: #7f8c8d;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 18px;
}

.progress-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
  margin-bottom: 30px;
}

.summary-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.summary-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 5px;
}

.summary-detail {
  font-size: 12px;
  opacity: 0.8;
}

.progress-records {
  max-height: 400px;
  overflow-y: auto;
}

.progress-record-card {
  background: white;
  border-radius: 12px;
  padding: 15px;
  margin-bottom: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-left: 4px solid #667eea;
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.record-date {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 5px;
}

.record-time {
  font-size: 14px;
  color: #7f8c8d;
}

.status-badge {
  padding: 6px 12px;
  background: #667eea;
  color: white;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.record-details {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 10px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.record-label {
  color: #7f8c8d;
  font-weight: 500;
}

.record-value {
  color: #2c3e50;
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

.tab-btn:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.tab-btn.active {
  background: white;
  color: #667eea;
  border-color: white;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

/* 播放器容器 */
.player-container {
  max-width: 1200px;
  margin: 0 auto;
}

.player-card {
  background: white;
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.cover-section {
  margin-bottom: 30px;
}

.cover-image {
  width: 100%;
  max-width: 800px;
  min-height: 600px;
  aspect-ratio: 4/3;
  margin: 0 auto;
  border-radius: 20px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  position: relative;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.cover-icon {
  font-size: 120px;
  opacity: 0.7;
}

/* 歌词容器样式 */
.lyrics-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  padding: 40px 50px;
  z-index: 10;
}

.lyrics-content {
  width: 100%;
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  scroll-behavior: smooth;
  padding: 30px 20px;
  gap: 8px;
}

.lyrics-content::-webkit-scrollbar {
  width: 6px;
}

.lyrics-content::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.lyrics-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.lyrics-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.5);
}

.lyrics-line {
  color: rgba(255, 255, 255, 0.7);
  font-size: 18px;
  line-height: 1.8;
  text-align: center;
  padding: 12px 25px;
  margin: 6px 0;
  transition: all 0.3s ease;
  border-radius: 8px;
  min-height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  word-wrap: break-word;
  word-break: break-word;
  max-width: 100%;
  box-sizing: border-box;
}

.lyrics-line.active {
  color: white;
  font-size: 24px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.25);
  transform: scale(1.08);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
  min-height: 56px;
  padding: 14px 30px;
  z-index: 1;
  position: relative;
}

.lyrics-loading,
.lyrics-empty,
.lyrics-error {
  color: rgba(255, 255, 255, 0.9);
  text-align: center;
  padding: 20px;
}

.lyrics-loading p,
.lyrics-empty p,
.lyrics-error p {
  margin: 0 0 15px 0;
  font-size: 16px;
}

.recognize-btn,
.retry-btn {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.recognize-btn:hover,
.retry-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
  transform: translateY(-2px);
}

.play-animation {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  align-items: flex-end;
  z-index: 5;
}

.wave {
  width: 8px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 4px;
  animation: wave-animation 1.2s ease-in-out infinite;
}

.wave1 {
  height: 20px;
  animation-delay: 0s;
}

.wave2 {
  height: 30px;
  animation-delay: 0.2s;
}

.wave3 {
  height: 20px;
  animation-delay: 0.4s;
}

@keyframes wave-animation {
  0%, 100% {
    transform: scaleY(0.5);
  }
  50% {
    transform: scaleY(1);
  }
}

.audio-info {
  text-align: center;
  margin-bottom: 30px;
}

.audio-title {
  font-size: 32px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 10px 0;
}

.audio-category {
  font-size: 18px;
  color: #7f8c8d;
  margin: 0 0 15px 0;
}

.difficulty-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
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

.player-controls {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 25px;
}

.play-pause-btn {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  font-size: 48px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.play-pause-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 12px 35px rgba(102, 126, 234, 0.6);
}

.play-pause-btn:active {
  transform: scale(0.95);
}

.progress-section {
  width: 100%;
  max-width: 600px;
}

.progress-bar-container {
  position: relative;
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  margin-bottom: 10px;
}

.progress-bar-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: #e0e0e0;
  border-radius: 4px;
}

.progress-bar-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: width 0.1s linear;
}

.progress-bar-handle {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 18px;
  height: 18px;
  background: white;
  border: 3px solid #667eea;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.time-info {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #7f8c8d;
}

.nav-buttons {
  display: flex;
  gap: 20px;
}

.nav-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.1);
  border: 2px solid rgba(102, 126, 234, 0.3);
  color: #667eea;
  font-size: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover:not(:disabled) {
  background: rgba(102, 126, 234, 0.2);
  transform: scale(1.1);
}

.nav-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

/* 音频库样式 */
.library-container {
  max-width: 1200px;
  margin: 0 auto;
}

.library-card {
  background: white;
  border-radius: 24px;
  padding: 30px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.category-filters {
  display: flex;
  gap: 10px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.category-btn {
  padding: 12px 24px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #5d6d7e;
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.category-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
}

.audio-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.audio-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border: 2px solid transparent;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.audio-item:hover {
  background: #e9ecef;
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.audio-item.active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-color: #667eea;
}

.audio-item-cover {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
}

.cover-mini {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  background-color: #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-icon-mini {
  font-size: 40px;
  opacity: 0.5;
}

.playing-indicator {
  position: absolute;
  bottom: 5px;
  right: 5px;
  width: 24px;
  height: 24px;
  background: rgba(102, 126, 234, 0.9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sound-wave {
  display: flex;
  gap: 2px;
  align-items: center;
}

.sound-wave span {
  width: 3px;
  background: white;
  border-radius: 2px;
  animation: sound-wave-animation 1s ease-in-out infinite;
}

.sound-wave span:nth-child(1) {
  height: 8px;
  animation-delay: 0s;
}

.sound-wave span:nth-child(2) {
  height: 12px;
  animation-delay: 0.2s;
}

.sound-wave span:nth-child(3) {
  height: 8px;
  animation-delay: 0.4s;
}

@keyframes sound-wave-animation {
  0%, 100% {
    transform: scaleY(0.5);
  }
  50% {
    transform: scaleY(1);
  }
}

.audio-item-info {
  flex: 1;
  min-width: 0;
}

.audio-item-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.audio-item-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 14px;
  color: #7f8c8d;
}

.audio-difficulty {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.play-item-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.play-item-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 设置界面样式 */
.settings-container {
  max-width: 1200px;
  margin: 0 auto;
}

.settings-card {
  background: white;
  border-radius: 24px;
  padding: 30px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.setting-section {
  margin-bottom: 40px;
}

.setting-section:last-child {
  margin-bottom: 0;
}

.setting-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.setting-icon {
  font-size: 32px;
}

.setting-header h3 {
  margin: 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.setting-content {
  padding-left: 50px;
}

.setting-hint {
  margin-top: 10px;
  font-size: 12px;
  color: #7f8c8d;
  font-style: italic;
}

.timer-options {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.timer-btn {
  padding: 12px 24px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #5d6d7e;
  cursor: pointer;
  transition: all 0.3s ease;
}

.timer-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.timer-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
}

.timer-status {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #fff3cd;
  border-radius: 12px;
  color: #856404;
  font-weight: 600;
}

.cancel-timer-btn {
  padding: 6px 16px;
  background: #f8d7da;
  border: none;
  border-radius: 8px;
  color: #721c24;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-timer-btn:hover {
  background: #f5c6cb;
}

.loop-options {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.loop-btn {
  flex: 1;
  min-width: 150px;
  padding: 20px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.loop-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
  transform: translateY(-2px);
}

.loop-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
}

.loop-icon {
  font-size: 32px;
}

.loop-label {
  font-size: 16px;
  font-weight: 600;
}

.playlist-controls {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.control-btn {
  padding: 10px 20px;
  background: #f8f9fa;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #5d6d7e;
  cursor: pointer;
  transition: all 0.3s ease;
}

.control-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
}

.playlist-list {
  max-height: 400px;
  overflow-y: auto;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 10px;
}

.playlist-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.playlist-item:hover {
  background: #f8f9fa;
}

.playlist-empty {
  text-align: center;
  padding: 40px 20px;
  color: #7f8c8d;
}

.playlist-empty p {
  margin: 0;
  font-size: 14px;
}

.playlist-checkbox {
  position: relative;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.playlist-checkbox input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  cursor: pointer;
}

.checkbox-custom {
  width: 24px;
  height: 24px;
  border: 2px solid #667eea;
  border-radius: 6px;
  background: white;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.playlist-checkbox input[type="checkbox"]:checked + .checkbox-custom {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
}

.playlist-checkbox input[type="checkbox"]:checked + .checkbox-custom::after {
  content: '✓';
  color: white;
  font-size: 16px;
  font-weight: bold;
}

.playlist-item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.playlist-item-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.playlist-item-meta {
  font-size: 14px;
  color: #7f8c8d;
}

/* 设置底部按钮 */
.settings-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 2px solid #e9ecef;
}

.settings-save-btn {
  padding: 12px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.settings-save-btn:hover {
  background: linear-gradient(135deg, #5568d3 0%, #653a8f 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.settings-save-btn:active {
  transform: translateY(0);
}

.settings-cancel-btn {
  padding: 12px 30px;
  background: #f8f9fa;
  color: #5d6d7e;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.settings-cancel-btn:hover {
  background: #e9ecef;
  border-color: #667eea;
  color: #667eea;
}

.settings-cancel-btn:active {
  transform: scale(0.98);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .player-card,
  .library-card,
  .settings-card {
    padding: 20px;
  }

  .audio-title {
    font-size: 24px;
  }

  .play-pause-btn {
    width: 80px;
    height: 80px;
    font-size: 40px;
  }

  .audio-list {
    grid-template-columns: 1fr;
  }

  .loop-options {
    flex-direction: column;
  }

  .loop-btn {
    min-width: 100%;
  }

  .cover-image {
    max-width: 100%;
    min-height: 500px;
    aspect-ratio: 3/4;
  }

  .lyrics-container {
    padding: 30px 20px;
  }

  .lyrics-line {
    font-size: 16px;
    padding: 10px 20px;
    min-height: 40px;
  }

  .lyrics-line.active {
    font-size: 20px;
    padding: 12px 25px;
    min-height: 48px;
  }
}
</style>
