// 为sockjs-client提供global polyfill
if (typeof global === 'undefined') {
  var global = globalThis;
}

import SockJS from 'sockjs-client';
import { Stomp } from '@stomp/stompjs';

class WebSocketService {
  constructor() {
    this.stompClient = null;
    this.connected = false;
    this.subscriptions = new Map();
    this.reconnectAttempts = 0;
    this.maxReconnectAttempts = 5;
    this.reconnectDelay = 3000;
    this.userId = null; // 保存当前连接的用户ID
  }

  /**
   * 连接到WebSocket服务器
   */
  connect(userId, onMessage, onError) {
    if (!userId) {
      console.warn('用户ID为空，无法连接WebSocket');
      return;
    }

    // 保存用户ID
    this.userId = userId;

    if (this.connected && this.stompClient && this.stompClient.connected) {
      console.log('WebSocket已连接');
      return;
    }

    try {
      // 先断开旧连接
      if (this.stompClient) {
        this.disconnect();
      }

      const socket = new SockJS('/ws');
      this.stompClient = Stomp.over(socket);
      
      // 禁用调试日志（生产环境）
      if (process.env.NODE_ENV === 'production') {
        this.stompClient.debug = () => {};
      } else {
        // 开发环境保留部分日志
        this.stompClient.debug = (str) => {
          if (str && !str.includes('HEARTBEAT')) {
            console.log('[STOMP]', str);
          }
        };
      }

      this.stompClient.connect(
        {},
        (frame) => {
          console.log('WebSocket连接成功:', frame);
          this.connected = true;
          this.reconnectAttempts = 0;
          // 确保userId已保存（防止在连接过程中被清空）
          if (!this.userId && userId) {
            this.userId = userId;
            console.log('✅ 在连接成功时保存userId:', this.userId);
          }

          // 订阅个人消息队列
          try {
            const subscription = this.stompClient.subscribe(
              `/user/${userId}/queue/messages`,
              (message) => {
                try {
                  const data = JSON.parse(message.body);
                  if (onMessage) {
                    onMessage(data);
                  }
                } catch (e) {
                  console.error('解析WebSocket消息失败:', e, message.body);
                }
              }
            );
            this.subscriptions.set('messages', subscription);
            console.log(`已订阅消息队列: /user/${userId}/queue/messages, userId=${this.userId}`);
          } catch (e) {
            console.error('订阅消息队列失败:', e);
          }
        },
        (error) => {
          console.error('WebSocket连接失败:', error);
          this.connected = false;
          if (onError) {
            onError(error);
          }
          // 延迟重连，避免频繁重试
          setTimeout(() => {
            this.attemptReconnect(userId, onMessage, onError);
          }, this.reconnectDelay);
        }
      );
    } catch (error) {
      console.error('创建WebSocket连接异常:', error);
      this.connected = false;
      if (onError) {
        onError(error);
      }
    }
  }

  /**
   * 尝试重连
   */
  attemptReconnect(userId, onMessage, onError) {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++;
      console.log(`尝试重连 WebSocket (${this.reconnectAttempts}/${this.maxReconnectAttempts})...`);
      this.connect(userId, onMessage, onError);
    } else {
      console.error('WebSocket重连失败，已达到最大重试次数。将使用HTTP API作为降级方案。');
      // 重置重连次数，允许用户手动重连
      this.reconnectAttempts = 0;
    }
  }

  /**
   * 手动重连
   */
  reconnect(userId, onMessage, onError) {
    this.reconnectAttempts = 0;
    this.disconnect();
    setTimeout(() => {
      this.connect(userId, onMessage, onError);
    }, 1000);
  }

  /**
   * 发送消息
   */
  sendMessage(receiverId, content, messageType = 'text', attachments = null) {
    if (!this.connected || !this.stompClient || !this.stompClient.connected) {
      console.error('WebSocket未连接，无法发送消息');
      return false;
    }

    // 获取当前用户ID（从连接时传入的userId，用于解决同一浏览器多账号登录的session混淆问题）
    const senderId = this.userId;
    
    if (!senderId) {
      console.error('❌ 无法发送消息：未设置userId，请先调用connect()方法', {
        connected: this.connected,
        stompConnected: this.stompClient && this.stompClient.connected,
        userId: this.userId
      });
      return false;
    }
    
    console.log('✅ WebSocket发送消息: senderId=', senderId, 'receiverId=', receiverId);
    
    const message = {
      receiverId: receiverId,
      content: content,
      messageType: messageType,
      attachments: attachments,
      senderId: senderId  // 总是包含senderId，帮助后端识别正确的发送者（解决session混淆）
    };

    console.log('📤 发送WebSocket消息:', {
      receiverId: receiverId,
      senderId: senderId,
      content: content,
      messageType: messageType,
      connected: this.connected,
      stompConnected: this.stompClient && this.stompClient.connected
    });

    this.stompClient.send('/app/message/send', {}, JSON.stringify(message));
    return true;
  }

  /**
   * 断开连接
   */
  disconnect() {
    if (this.stompClient) {
      // 取消所有订阅
      this.subscriptions.forEach((subscription) => {
        subscription.unsubscribe();
      });
      this.subscriptions.clear();

      // 断开连接
      if (this.stompClient.connected) {
        this.stompClient.disconnect();
      }
      this.stompClient = null;
    }
    this.connected = false;
    this.userId = null; // 清除用户ID
    console.log('WebSocket已断开');
  }

  /**
   * 检查连接状态
   */
  isConnected() {
    return this.connected && this.stompClient && this.stompClient.connected;
  }
}

// 导出单例
export default new WebSocketService();

