/**
 * 学习记录同步工具
 * 用于将localStorage中的学习记录同步到后端服务器
 */
import { childEnglishApi } from '@/api/childEnglishApi';
import { userService } from '@/services/userService';

// 同步状态管理
let isSyncing = false; // 是否正在同步
let lastSyncTime = 0; // 上次同步时间
let syncDebounceTimer = null; // 防抖定时器
const SYNC_DEBOUNCE_MS = 2000; // 防抖时间：2秒内只同步一次
const MIN_SYNC_INTERVAL_MS = 5000; // 最小同步间隔：5秒

/**
 * 从localStorage读取学习记录并转换为同步格式
 */
function getLearningRecordsFromLocalStorage() {
  const records = [];
  const today = new Date().toISOString().split('T')[0]; // YYYY-MM-DD
  const todayDateString = new Date().toDateString(); // 用于匹配localStorage中的日期格式
  
  console.log('[同步] 开始读取localStorage数据，今天日期:', today, todayDateString);
  
  try {
    // 读取听力学习记录
    const listeningProgress = JSON.parse(localStorage.getItem('listening_stars_progress') || '{}');
    console.log('[同步] 听力学习记录:', listeningProgress);
    
    // 今天的数据（即使时长为0，只要有记录就同步）
    if (listeningProgress.date === todayDateString) {
      const studyTimeMinutes = Math.floor((listeningProgress.todayListeningTime || 0) / 60);
      const starsEarned = listeningProgress.dailyStars || 0;
      
      if (studyTimeMinutes > 0 || starsEarned > 0) {
        records.push({
          studyDate: today,
          moduleType: 'listening',
          studyTimeMinutes: studyTimeMinutes,
          completedCount: 0, // 可以根据实际需求计算
          starsEarned: starsEarned
        });
        console.log('[同步] 添加今天听力记录:', { studyDate: today, studyTimeMinutes, starsEarned });
      }
    }
    
    // 历史记录
    if (listeningProgress.history && Array.isArray(listeningProgress.history)) {
      listeningProgress.history.forEach(record => {
        if (record && record.date) {
          try {
            const recordDate = new Date(record.date);
            const dateStr = recordDate.toISOString().split('T')[0];
            // 排除今天（今天的数据单独处理）
            if (dateStr !== today) {
              records.push({
                studyDate: dateStr,
                moduleType: 'listening',
                studyTimeMinutes: record.listeningTime || 0,
                completedCount: 0,
                starsEarned: record.stars || 0
              });
            }
          } catch (e) {
            console.warn('解析听力历史记录日期失败:', record.date, e);
          }
        }
      });
    }
    
    // 读取阅读学习记录
    const readingProgress = JSON.parse(localStorage.getItem('reading_stars_progress') || '{}');
    console.log('[同步] 阅读学习记录:', readingProgress);
    
    // 今天的数据（即使时长为0，只要有记录就同步）
    if (readingProgress.date === todayDateString) {
      const studyTimeMinutes = Math.floor((readingProgress.todayReadingTime || 0) / 60);
      const starsEarned = readingProgress.dailyStars || 0;
      
      if (studyTimeMinutes > 0 || starsEarned > 0) {
        records.push({
          studyDate: today,
          moduleType: 'reading',
          studyTimeMinutes: studyTimeMinutes,
          completedCount: 0, // 可以根据实际需求计算
          starsEarned: starsEarned
        });
        console.log('[同步] 添加今天阅读记录:', { studyDate: today, studyTimeMinutes, starsEarned });
      }
    }
    
    // 历史记录
    if (readingProgress.history && Array.isArray(readingProgress.history)) {
      readingProgress.history.forEach(record => {
        if (record && record.date) {
          try {
            const recordDate = new Date(record.date);
            const dateStr = recordDate.toISOString().split('T')[0];
            // 排除今天（今天的数据单独处理）
            if (dateStr !== today) {
              // 检查是否已存在该日期的记录（可能从reading_records添加的）
              const existingRecord = records.find(r => r.studyDate === dateStr && r.moduleType === 'reading');
              if (existingRecord) {
                // 如果已存在，更新时长和星星数（保留completedCount）
                existingRecord.studyTimeMinutes = Math.max(existingRecord.studyTimeMinutes || 0, record.readingTime || 0);
                existingRecord.starsEarned = Math.max(existingRecord.starsEarned || 0, record.stars || 0);
              } else {
                records.push({
                  studyDate: dateStr,
                  moduleType: 'reading',
                  studyTimeMinutes: record.readingTime || 0,
                  completedCount: 0, // 稍后会从reading_records更新
                  starsEarned: record.stars || 0
                });
              }
            }
          } catch (e) {
            console.warn('[同步] 解析阅读历史记录日期失败:', record.date, e);
          }
        }
      });
    }
    
    // 读取阅读记录，计算完成内容数
    const readingRecords = JSON.parse(localStorage.getItem('reading_records') || '[]');
    const recordsByDate = {};
    
    readingRecords.forEach(record => {
      if (record && record.readDate) {
        if (!recordsByDate[record.readDate]) {
          recordsByDate[record.readDate] = [];
        }
        recordsByDate[record.readDate].push(record);
      }
    });
    
    // 更新完成内容数
    Object.keys(recordsByDate).forEach(dateStr => {
      const readingRecord = records.find(r => r.studyDate === dateStr && r.moduleType === 'reading');
      if (readingRecord) {
        readingRecord.completedCount = recordsByDate[dateStr].length;
      } else {
        // 如果该日期没有阅读时长记录，但有阅读记录，也添加一条
        records.push({
          studyDate: dateStr,
          moduleType: 'reading',
          studyTimeMinutes: 0,
          completedCount: recordsByDate[dateStr].length,
          starsEarned: 0
        });
      }
    });
    
    // 读取游戏学习记录并按日期汇总
    const gameProgressEasy = JSON.parse(localStorage.getItem('game_progress_easy') || '{}');
    const gameProgressMedium = JSON.parse(localStorage.getItem('game_progress_medium') || '{}');
    const gameProgressHard = JSON.parse(localStorage.getItem('game_progress_hard') || '{}');
    
    // 按日期汇总游戏记录
    const gameRecordsByDate = {};
    const difficulties = [
      { key: 'easy', data: gameProgressEasy },
      { key: 'medium', data: gameProgressMedium },
      { key: 'hard', data: gameProgressHard }
    ];
    
    difficulties.forEach(({ key, data }) => {
      // 遍历所有关卡记录
      Object.keys(data).forEach(levelKey => {
        if (levelKey.startsWith('level_')) {
          const levelData = data[levelKey];
          
          // 新数据格式：有 attempts 数组
          if (Array.isArray(levelData.attempts) && levelData.attempts.length > 0) {
            levelData.attempts.forEach(attempt => {
              if (attempt && (attempt.completeTime || attempt.time)) {
                try {
                  const attemptTime = attempt.completeTime || attempt.time;
                  const completeDate = new Date(attemptTime);
                  const dateStr = completeDate.toISOString().split('T')[0]; // YYYY-MM-DD
                  
                  if (!gameRecordsByDate[dateStr]) {
                    gameRecordsByDate[dateStr] = {
                      studyTimeMinutes: 0,
                      completedCount: 0,
                      starsEarned: 0
                    };
                  }
                  
                  // 使用实际记录的游戏时长（秒转分钟），如果没有则估算为5分钟
                  const durationSeconds = attempt.duration || 0;
                  const actualMinutes = durationSeconds > 0 
                    ? Math.max(1, Math.floor(durationSeconds / 60)) // 至少1分钟
                    : 5; // 如果没有记录时长，估算为5分钟
                  gameRecordsByDate[dateStr].studyTimeMinutes += actualMinutes;
                  
                  // 累加完成关卡数（只统计通过的关卡）
                  if (attempt.passed === true) {
                    gameRecordsByDate[dateStr].completedCount += 1;
                  }
                  
                  // 累加星星数
                  const stars = attempt.stars || 0;
                  gameRecordsByDate[dateStr].starsEarned += stars;
                  
                } catch (e) {
                  console.warn('[同步] 解析游戏尝试完成时间失败:', levelKey, attempt, e);
                }
              }
            });
          } 
          // 旧数据格式：只有 completeTime（兼容处理，确保旧数据也能同步）
          else if (levelData && levelData.completeTime) {
            try {
              // 解析完成时间
              const completeDate = new Date(levelData.completeTime);
              const dateStr = completeDate.toISOString().split('T')[0]; // YYYY-MM-DD
              
              if (!gameRecordsByDate[dateStr]) {
                gameRecordsByDate[dateStr] = {
                  studyTimeMinutes: 0,
                  completedCount: 0,
                  starsEarned: 0
                };
              }
              
              // 旧数据格式没有时长记录，根据关卡难度估算时长
              // 简单关卡：4分钟，中等关卡：5分钟，困难关卡：6分钟
              let estimatedMinutes = 5; // 默认5分钟
              if (key === 'easy') {
                estimatedMinutes = 4;
              } else if (key === 'medium') {
                estimatedMinutes = 5;
              } else if (key === 'hard') {
                estimatedMinutes = 6;
              }
              
              gameRecordsByDate[dateStr].studyTimeMinutes += estimatedMinutes;
              console.log('[同步] 旧数据格式游戏记录，使用估算时长:', dateStr, estimatedMinutes, '分钟');
              
              // 累加完成关卡数（只统计通过的关卡）
              if (levelData.passed === true || levelData.completed === true) {
                gameRecordsByDate[dateStr].completedCount += 1;
              }
              
              // 累加星星数（优先使用totalStars，否则使用stars，再否则根据准确率推断）
              let stars = 0;
              if (levelData.totalStars !== undefined) {
                stars = levelData.totalStars;
              } else if (levelData.stars !== undefined) {
                stars = levelData.stars;
              } else if (levelData.accuracy !== undefined) {
                // 根据准确率推断星星数
                if (levelData.accuracy === 100) {
                  stars = 3;
                } else if (levelData.accuracy >= 75) {
                  stars = 1;
                }
              }
              gameRecordsByDate[dateStr].starsEarned += stars;
              
            } catch (e) {
              console.warn('[同步] 解析游戏关卡完成时间失败:', levelKey, levelData.completeTime, e);
            }
          }
        }
      });
    });
    
    // 将游戏记录添加到同步列表
    Object.keys(gameRecordsByDate).forEach(dateStr => {
      const gameRecord = gameRecordsByDate[dateStr];
      if (gameRecord.studyTimeMinutes > 0 || gameRecord.completedCount > 0 || gameRecord.starsEarned > 0) {
        records.push({
          studyDate: dateStr,
          moduleType: 'game',
          studyTimeMinutes: gameRecord.studyTimeMinutes,
          completedCount: gameRecord.completedCount,
          starsEarned: gameRecord.starsEarned
        });
        console.log('[同步] 添加游戏记录:', { studyDate: dateStr, ...gameRecord });
      }
    });
    
  } catch (error) {
    console.error('[同步] 从localStorage读取学习记录失败:', error);
  }
  
  console.log('[同步] 总共读取到', records.length, '条记录:', records);
  return records;
}

/**
 * 同步学习记录到服务器
 */
export async function syncLearningRecords() {
  // 防止重复同步
  const now = Date.now();
  if (isSyncing) {
    console.log('[同步] 同步正在进行中，跳过本次请求');
    return { success: false, message: '同步正在进行中' };
  }
  
  if (now - lastSyncTime < MIN_SYNC_INTERVAL_MS) {
    console.log('[同步] 距离上次同步不足', MIN_SYNC_INTERVAL_MS / 1000, '秒，跳过本次请求');
    return { success: false, message: '同步过于频繁，请稍后再试' };
  }
  
  isSyncing = true;
  lastSyncTime = now;
  
  try {
    // 检查用户是否登录
    const user = userService.getCurrentUser();
    if (!user) {
      console.warn('[同步] 用户未登录，无法同步学习记录');
      return { success: false, message: '用户未登录' };
    }
    
    // 检查用户角色
    if (user.role !== 'child' && user.userType !== '02') {
      console.warn('[同步] 只有学生可以同步学习记录');
      return { success: false, message: '只有学生可以同步学习记录' };
    }
    
    // 从localStorage读取学习记录
    const records = getLearningRecordsFromLocalStorage();
    
    if (records.length === 0) {
      console.log('[同步] 没有需要同步的学习记录');
      return { success: true, message: '没有需要同步的记录', count: 0 };
    }
    
    console.log('[同步] 准备同步', records.length, '条记录到服务器');
    console.log('[同步] 记录详情:', JSON.stringify(records, null, 2));
    
    // 调用API同步
    const response = await childEnglishApi.syncLearningRecords(records);
    
    console.log('[同步] 服务器响应:', response);
    
    if (response && response.code === 200) {
      console.log('[同步] 学习记录同步成功:', response);
      return { 
        success: true, 
        message: response.message || '同步成功',
        count: response.data?.count || records.length
      };
    } else {
      console.error('[同步] 学习记录同步失败:', response);
      return { 
        success: false, 
        message: response?.message || '同步失败'
      };
    }
    
  } catch (error) {
    console.error('[同步] 同步学习记录异常:', error);
    return { 
      success: false, 
      message: '同步失败: ' + (error.message || '未知错误')
    };
  } finally {
    isSyncing = false;
  }
}

/**
 * 自动同步学习记录（在后台静默同步，不显示错误提示）
 * 带防抖和并发控制
 */
export async function autoSyncLearningRecords() {
  // 如果正在同步，直接返回（不报错，静默跳过）
  if (isSyncing) {
    return { success: false, message: '正在同步中', skipped: true };
  }
  
  // 检查是否在最小同步间隔内
  const now = Date.now();
  if (now - lastSyncTime < MIN_SYNC_INTERVAL_MS) {
    // 静默跳过，不输出警告日志
    return { success: false, message: '同步过于频繁', skipped: true };
  }
  
  // 清除之前的防抖定时器
  if (syncDebounceTimer) {
    clearTimeout(syncDebounceTimer);
    syncDebounceTimer = null;
  }
  
  // 使用防抖：延迟执行同步
  return new Promise((resolve) => {
    syncDebounceTimer = setTimeout(async () => {
      syncDebounceTimer = null;
      
      // 再次检查是否正在同步（防止并发）
      if (isSyncing) {
        resolve({ success: false, message: '同步已在进行中', skipped: true });
        return;
      }
      
      // 直接调用同步逻辑，不通过 syncLearningRecords（避免重复的并发检查）
      isSyncing = true;
      lastSyncTime = Date.now();
      
      try {
        // 检查用户是否登录
        const user = userService.getCurrentUser();
        if (!user) {
          console.warn('[同步] 用户未登录，无法同步学习记录');
          resolve({ success: false, message: '用户未登录' });
          return;
        }
        
        // 检查用户角色
        if (user.role !== 'child' && user.userType !== '02') {
          console.warn('[同步] 只有学生可以同步学习记录');
          resolve({ success: false, message: '只有学生可以同步学习记录' });
          return;
        }
        
        // 从localStorage读取学习记录
        const records = getLearningRecordsFromLocalStorage();
        
        if (records.length === 0) {
          console.log('[同步] 没有需要同步的学习记录');
          resolve({ success: true, message: '没有需要同步的记录', count: 0 });
          return;
        }
        
        console.log('[同步] 准备同步', records.length, '条记录到服务器');
        
        // 调用API同步
        const response = await childEnglishApi.syncLearningRecords(records);
        
        if (response && response.code === 200) {
          console.log('[同步] 自动同步学习记录成功:', response.data?.count || records.length, '条记录');
          resolve({ 
            success: true, 
            message: response.message || '同步成功',
            count: response.data?.count || records.length
          });
        } else {
          console.warn('[同步] 自动同步学习记录失败:', response?.message || '未知错误');
          resolve({ 
            success: false, 
            message: response?.message || '同步失败'
          });
        }
      } catch (error) {
        console.error('[同步] 自动同步学习记录异常:', error);
        resolve({ 
          success: false, 
          message: '同步失败: ' + (error.message || '未知错误')
        });
      } finally {
        // 重置同步状态
        isSyncing = false;
      }
    }, SYNC_DEBOUNCE_MS);
  });
}

