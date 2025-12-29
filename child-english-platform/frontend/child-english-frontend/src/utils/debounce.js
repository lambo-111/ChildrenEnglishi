/**
 * 防抖工具函数
 防抖和节流：防抖是触发后延迟执行，连续触发重置延迟；节流是固定间隔执行，控制触发频率，二者均优化高频事件。
 * ！！用于限制函数执行频率，防止频繁请求
 *实现原理：防抖（Debounce）原理：延迟执行：每次触发都重新计时清除重置：新触发会清除之前的定时器最终执行：只有在停止触发等待时间后才执行
 节流（Throttle）原理：状态控制：使用布尔值控制执行状态定时重置：执行后设置定时器重置状态间隔执行：确保函数按固定间隔执行
 */

/**
 * 防抖函数
 * @param {Function} func - 要防抖的函数
 * @param {number} wait - 等待时间（毫秒）
 * @param {boolean} immediate - 是否立即执行
 * @returns {Function} 防抖后的函数
 */
export function debounce(func, wait = 300, immediate = false) {
  let timeout;
  return function executedFunction(...args) {
    const context = this;

    const later = function() {
      timeout = null;
      if (!immediate) func.apply(context, args);
    };

    const callNow = immediate && !timeout;
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);

    if (callNow) func.apply(context, args);
  };
}

/**
 * 节流函数
 * @param {Function} func - 要节流的函数
 * @param {number} limit - 时间限制（毫秒）
 * @returns {Function} 节流后的函数
 */
export function throttle(func, limit = 300) {
  let inThrottle;
  return function executedFunction(...args) {
    const context = this;
    if (!inThrottle) {
      func.apply(context, args);
      inThrottle = true;
      setTimeout(() => inThrottle = false, limit);
    }
  };
}

/**
 * Vue组合式API防抖Hook
 */
export function useDebounce(fn, delay = 300) {
  let timeoutId = null;

  return function(...args) {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
}

/**
 * Vue组合式API节流Hook
 */
export function useThrottle(fn, limit = 300) {
  let inThrottle = false;

  return function(...args) {
    if (!inThrottle) {
      fn.apply(this, args);
      inThrottle = true;
      setTimeout(() => {
        inThrottle = false;
      }, limit);
    }
  };
}
/**
 * 技术特点
   防抖技术：
   闭包应用：使用闭包保存定时器状态
   函数柯里化：返回新函数包装原函数
   上下文保持：使用apply保持this指向
   参数传递：使用扩展运算符传递参数
   节流技术：
   状态管理：布尔值控制执行时机
   定时器机制：setTimeout控制重置时机
   性能优化：减少高频函数调用
 */
