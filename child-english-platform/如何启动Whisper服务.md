# 如何启动Whisper服务

## 方法一：双击运行（最简单）

### 步骤1：找到文件

1. 打开文件资源管理器（Windows键 + E）
2. 导航到项目目录：`D:\lambo-vice\child-english-platform`
3. 找到文件：`启动Whisper服务.bat`

### 步骤2：双击运行

1. **直接双击** `启动Whisper服务.bat` 文件
2. 会弹出一个黑色命令行窗口
3. 等待服务启动完成

### 如果双击没反应？

**可能的原因和解决方法：**

1. **文件被阻止**
   - 右键点击文件 → 属性
   - 如果看到"解除锁定"或"安全"警告，点击"解除锁定"
   - 点击"确定"

2. **默认程序不是命令提示符**
   - 右键点击文件 → 打开方式 → 选择"命令提示符"或"cmd"

3. **权限问题**
   - 右键点击文件 → 以管理员身份运行

## 方法二：命令行运行

### 步骤1：打开命令提示符

**方法A：**
- 按 `Windows键 + R`
- 输入 `cmd`
- 按回车

**方法B：**
- 在文件资源管理器中，按住 `Shift` 键
- 右键点击 `child-english-platform` 文件夹
- 选择"在此处打开PowerShell窗口"或"在此处打开命令提示符窗口"

### 步骤2：运行脚本

```cmd
cd D:\lambo-vice\child-english-platform
启动Whisper服务.bat
```

或者：

```cmd
cd D:\lambo-vice\child-english-platform
.\启动Whisper服务.bat
```

## 方法三：PowerShell运行

```powershell
cd D:\lambo-vice\child-english-platform
.\启动Whisper服务.bat
```

## 运行后应该看到什么？

正常启动后，你会看到类似这样的输出：

```
========================================
Whisper本地服务启动脚本
========================================

[1/3] 检查Python环境...
Python 3.x.x

[2/3] 检查依赖包...
正在安装依赖包（首次运行需要一些时间）...
或
依赖包已安装

[3/3] 启动Whisper服务...
服务地址: http://localhost:5000
按 Ctrl+C 停止服务

==================================================
Whisper本地服务
==================================================
服务地址: http://localhost:5000
健康检查: http://localhost:5000/health
==================================================

正在加载Whisper模型（首次运行会下载模型，请耐心等待）...
✓ Whisper模型加载完成！

服务已启动，等待请求...
```

## 常见问题

### Q1: 提示"未检测到Python"？

**解决方法：**
1. 下载安装Python：https://www.python.org/downloads/
2. **重要**：安装时勾选 "Add Python to PATH"
3. 安装完成后，重启命令提示符
4. 再次运行脚本

### Q2: 提示"pip不是内部或外部命令"？

**解决方法：**
1. 确保Python已正确安装
2. 在安装Python时勾选了"Add Python to PATH"
3. 如果还是不行，手动添加Python到PATH：
   - 右键"此电脑" → 属性 → 高级系统设置
   - 环境变量 → 系统变量 → Path
   - 添加Python安装路径（如：`C:\Python3x\` 和 `C:\Python3x\Scripts\`）

### Q3: 窗口一闪就关闭？

**解决方法：**
1. 右键点击bat文件 → 编辑
2. 在最后一行 `pause` 之前添加：
   ```bat
   echo.
   echo 如果看到这条消息，说明脚本运行完成
   pause
   ```
3. 保存后再次运行

### Q4: 提示"找不到whisper-service.py"？

**解决方法：**
1. 确保 `whisper-service.py` 文件在同一个目录
2. 检查文件路径是否正确

## 验证服务是否启动成功

打开浏览器，访问：
```
http://localhost:5000/health
```

如果看到：
```json
{"status":"ok","model":"whisper-base","loaded":true}
```

说明服务启动成功！

## 停止服务

在运行服务的命令行窗口中，按 `Ctrl + C` 停止服务。

## 下一步

服务启动后：
1. 保持命令行窗口打开（不要关闭）
2. 重启你的Spring Boot应用
3. 上传音频测试歌词识别功能

