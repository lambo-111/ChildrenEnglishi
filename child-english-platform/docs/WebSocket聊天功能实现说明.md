# WebSocket聊天功能实现说明

## 功能概述

实现了基于WebSocket长连接的实时聊天功能，支持：
- 老师和家长之间的实时消息通信
- 基于数据库关系的联系人列表（老师显示管理的班级学生的家长，家长显示孩子的老师）
- 自动重连机制
- 消息发送确认

## 技术架构

### 后端

1. **WebSocket配置** (`WebSocketConfig.java`)
   - 使用STOMP协议
   - 消息代理：`/topic`, `/queue`, `/user`
   - 应用前缀：`/app`
   - WebSocket端点：`/ws`

2. **WebSocket安全拦截器** (`WebSocketSecurityConfig.java`)
   - 在握手时验证用户身份
   - 从Shiro Session获取用户信息

3. **WebSocket消息控制器** (`WebSocketMessageController.java`)
   - 处理消息发送：`/app/message/send`
   - 推送到用户队列：`/user/{userId}/queue/messages`

4. **MessageService更新**
   - `getConversationList()` 方法根据用户类型获取联系人：
     - **老师**：获取管理的班级 → 班级中的学生 → 学生的家长
     - **家长**：获取自己的孩子 → 孩子的班级 → 班级的老师

### 前端

1. **WebSocket工具类** (`utils/websocket.js`)
   - 封装WebSocket连接管理
   - 自动重连机制（最多5次）
   - 消息发送和接收处理

2. **前端组件更新**
   - `ContactParent.vue`（老师端）
   - `ContactTeacher.vue`（家长端）
   - 移除轮询机制，使用WebSocket实时接收消息

## 依赖安装

前端需要安装WebSocket相关依赖：

```bash
cd frontend/child-english-frontend
npm install sockjs-client@^1.6.1 @stomp/stompjs@^7.0.0
```

## 使用流程

### 1. 连接WebSocket

页面加载时自动连接：

```javascript
// 获取用户ID
const userInfo = await childEnglishApi.getUserInfo();
const userId = userInfo.data.user.id;

// 连接WebSocket
websocketService.connect(userId, onMessage, onError);
```

### 2. 发送消息

优先使用WebSocket发送，失败时降级到HTTP API：

```javascript
if (websocketService.isConnected()) {
  websocketService.sendMessage(receiverId, content, messageType, attachments);
} else {
  // 降级到HTTP API
  await childEnglishApi.sendMessage({...});
}
```

### 3. 接收消息

通过WebSocket实时接收：

```javascript
websocketService.connect(userId, (message) => {
  if (message.type === 'message') {
    // 处理新消息
  } else if (message.type === 'ack') {
    // 消息发送确认
  }
});
```

## 联系人列表逻辑

### 老师端联系人

1. 查询老师管理的所有班级：`sysClassMapper.findByTeacherId(teacherId)`
2. 查询每个班级的学生：`sysStudentClassMapper.findByClassId(classId)`
3. 查询每个学生的家长：`parentChildRelationMapper.findByChildId(studentId)`
4. 返回去重后的家长列表

### 家长端联系人

1. 查询家长的孩子：`parentChildRelationMapper.selectChildIdsByParentId(parentId)`
2. 查询每个孩子的班级：`sysStudentClassMapper.findByStudentId(childId)`
3. 查询每个班级的老师：`sysClassMapper.findById(classId).getTeacherId()`
4. 返回去重后的老师列表

## 消息格式

### 发送消息格式

```json
{
  "receiverId": 123,
  "content": "消息内容",
  "messageType": "text",
  "attachments": null
}
```

### 接收消息格式

```json
{
  "type": "message",
  "messageId": 456,
  "senderId": 123,
  "receiverId": 789,
  "content": "消息内容",
  "messageType": "text",
  "createTime": 1234567890
}
```

### 确认消息格式

```json
{
  "type": "ack",
  "messageId": 456,
  "status": "sent"
}
```

## 注意事项

1. **WebSocket连接**
   - 页面加载时自动连接
   - 页面卸载时自动断开
   - 连接失败时自动重试（最多5次）

2. **降级策略**
   - WebSocket不可用时，自动降级到HTTP API
   - 确保消息能够正常发送

3. **用户认证**
   - WebSocket连接需要用户已登录
   - 通过Shiro Session验证用户身份

4. **消息持久化**
   - 所有消息都保存到数据库
   - WebSocket仅用于实时推送

## 故障排查

1. **WebSocket连接失败**
   - 检查用户是否已登录
   - 检查服务器WebSocket配置
   - 检查网络连接

2. **消息发送失败**
   - 检查WebSocket连接状态
   - 查看浏览器控制台错误信息
   - 检查后端日志

3. **联系人列表为空**
   - 检查数据库中的班级和学生关系
   - 检查家长和孩子的关系
   - 确认用户类型正确（老师=03，家长=01）

