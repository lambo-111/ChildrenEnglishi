<template>
  <div class="carousel-container">
    <div class="carousel-wrapper" ref="carouselWrapper">
      <div 
        class="carousel-slides" 
        :style="{ transform: `translateX(-${currentIndex * 100}%)` }"
      >
        <div 
          v-for="(slide, index) in slides" 
          :key="slide.id || index"
          class="carousel-slide"
          :class="{ active: index === currentIndex }"
          :style="slide.imageUrl ? { backgroundImage: `url(${getImageUrl(slide.imageUrl)})` } : {}"
        >
          <div v-if="slide.imageUrl" class="slide-overlay"></div>
          <div class="slide-content">
            <h1 v-if="slide.title" class="slide-title">{{ slide.title }}</h1>
            <p v-if="slide.subtitle" class="slide-subtitle">{{ slide.subtitle }}</p>
          </div>
        </div>
      </div>
      
      <!-- 左右箭头 -->
      <button 
        class="carousel-btn carousel-btn-prev" 
        @click="prevSlide"
        aria-label="上一张"
      >
        ‹
      </button>
      <button 
        class="carousel-btn carousel-btn-next" 
        @click="nextSlide"
        aria-label="下一张"
      >
        ›
      </button>
      
      <!-- 指示器 -->
      <div class="carousel-indicators">
        <button
          v-for="(slide, index) in slides"
          :key="index"
          class="indicator"
          :class="{ active: index === currentIndex }"
          @click="goToSlide(index)"
          :aria-label="`切换到第${index + 1}张`"
        ></button>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'Carousel',
  data() {
    return {
      currentIndex: 0,
      autoPlayTimer: null,
      slides: [],
      loading: false
    };
  },
  mounted() {
    this.loadSlides();
    // 监听轮播图更新事件
    window.addEventListener('carouselUpdated', this.loadSlides);
  },
  beforeUnmount() {
    this.stopAutoPlay();
    window.removeEventListener('carouselUpdated', this.loadSlides);
  },
  methods: {
    async loadSlides() {
      this.loading = true;
      try {
        const response = await childEnglishApi.getCarouselSlides();
        console.log('轮播图响应:', response);
        
        // api的响应拦截器已经返回了response.data，所以response直接就是R对象
        if (response && response.code === 200 && response.data) {
          this.slides = response.data;
          console.log('加载的轮播图数据:', this.slides);
          // 如果没有数据，使用默认数据
          if (this.slides.length === 0) {
            console.log('没有轮播图数据，使用默认数据');
            this.loadDefaultSlides();
          }
        } else {
          console.log('响应格式不正确，使用默认数据');
          this.loadDefaultSlides();
        }
      } catch (error) {
        console.error('加载轮播图失败:', error);
        this.loadDefaultSlides();
      } finally {
        this.loading = false;
        if (this.slides.length > 0) {
          this.startAutoPlay();
        }
      }
    },
    loadDefaultSlides() {
      // 默认幻灯片（如果数据库中没有数据）
      this.slides = [
        {
          id: 1,
          title: '让英语学习变得有趣而高效',
          subtitle: '智能语音识别 · 语言学协助工具 · 过关式游戏体验'
        },
        {
          id: 2,
          title: '磨耳朵听力训练',
          subtitle: '通过听力训练提升英语语感，适合3-8岁孩子'
        },
        {
          id: 3,
          title: '游戏化学习体验',
          subtitle: '在游戏中学习英语单词和语法，寓教于乐'
        },
        {
          id: 4,
          title: '家长实时监控',
          subtitle: '实时查看孩子学习进度，零压力陪伴'
        }
      ];
    },
    getImageUrl(imageUrl) {
      if (!imageUrl) return '';
      // 如果是完整URL，直接返回
      if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        return imageUrl;
      }
      // 如果是相对路径，添加API基础URL
      if (imageUrl.startsWith('/file/download/')) {
        const apiBaseUrl = window.location.origin.replace(':5173', ':8080').replace(':3000', ':8080');
        return `${apiBaseUrl}${imageUrl}`;
      }
      return imageUrl;
    },
    nextSlide() {
      if (this.slides.length === 0) return;
      this.currentIndex = (this.currentIndex + 1) % this.slides.length;
      this.restartAutoPlay();
    },
    prevSlide() {
      if (this.slides.length === 0) return;
      this.currentIndex = (this.currentIndex - 1 + this.slides.length) % this.slides.length;
      this.restartAutoPlay();
    },
    goToSlide(index) {
      if (index >= 0 && index < this.slides.length) {
        this.currentIndex = index;
        this.restartAutoPlay();
      }
    },
    startAutoPlay() {
      if (this.slides.length <= 1) return;
      this.stopAutoPlay();
      this.autoPlayTimer = setInterval(() => {
        this.nextSlide();
      }, 4000); // 每4秒自动切换
    },
    stopAutoPlay() {
      if (this.autoPlayTimer) {
        clearInterval(this.autoPlayTimer);
        this.autoPlayTimer = null;
      }
    },
    restartAutoPlay() {
      this.stopAutoPlay();
      this.startAutoPlay();
    }
  }
};
</script>

<style scoped>
.carousel-container {
  width: 100%;
  height: 100%;
  position: relative;
  overflow: hidden;
  border-radius: 12px;
}

.carousel-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.carousel-slides {
  display: flex;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  height: 100%;
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  padding: 60px 20px;
}

.slide-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 0;
}

.carousel-slide:nth-child(2) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.carousel-slide:nth-child(3) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.carousel-slide:nth-child(4) {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.carousel-slide:nth-child(5) {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.carousel-slide:nth-child(6) {
  background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
}

.carousel-slide:nth-child(7) {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.carousel-slide:nth-child(8) {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.slide-content {
  text-align: center;
  color: white;
  z-index: 1;
  max-width: 800px;
  padding: 0 20px;
  position: relative;
}

.slide-title {
  font-size: 2.5em;
  font-weight: bold;
  margin-bottom: 20px;
  text-shadow: 2px 2px 8px rgba(0, 0, 0, 0.3);
  animation: fadeInUp 0.8s ease-out;
}

.slide-subtitle {
  font-size: 1.2em;
  font-style: italic;
  opacity: 0.95;
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.2);
  animation: fadeInUp 0.8s ease-out 0.2s both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 左右箭头按钮 */
.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  color: white;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  font-size: 28px;
  cursor: pointer;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  user-select: none;
}

.carousel-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
  transform: translateY(-50%) scale(1.1);
}

.carousel-btn:active {
  transform: translateY(-50%) scale(0.95);
}

.carousel-btn-prev {
  left: 20px;
}

.carousel-btn-next {
  right: 20px;
}

/* 指示器 */
.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
  z-index: 10;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 0;
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.5);
  transform: scale(1.2);
}

.indicator.active {
  background: white;
  border-color: white;
  width: 32px;
  border-radius: 6px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .carousel-slide {
    padding: 40px 15px;
  }

  .slide-title {
    font-size: 1.8em;
    margin-bottom: 15px;
  }

  .slide-subtitle {
    font-size: 1em;
  }

  .carousel-btn {
    width: 40px;
    height: 40px;
    font-size: 24px;
  }

  .carousel-btn-prev {
    left: 10px;
  }

  .carousel-btn-next {
    right: 10px;
  }

  .carousel-indicators {
    bottom: 15px;
  }

  .indicator {
    width: 10px;
    height: 10px;
  }

  .indicator.active {
    width: 24px;
  }
}
</style>

