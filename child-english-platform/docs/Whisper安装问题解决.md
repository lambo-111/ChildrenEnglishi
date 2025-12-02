# Whisper安装问题解决方案

## 问题：flask-cors==4.0.0 找不到匹配的版本

### 原因
- `flask-cors==4.0.0` 版本不存在或与当前Python版本不兼容
- pip版本可能较旧

### 解决方案

## 方案一：使用快速安装脚本（推荐）

1. **双击运行** `快速安装Whisper.bat`
   - 这个脚本会自动处理所有依赖
   - 会先升级pip，然后安装所有需要的包

2. **如果网络慢，使用国内镜像**：
   - 双击运行 `使用国内镜像安装.bat`
   - 使用清华镜像源，速度更快

## 方案二：手动安装（逐步解决）

### 步骤1：升级pip

打开命令提示符，运行：
```cmd
python -m pip install --upgrade pip
```

### 步骤2：安装Flask和Flask-CORS（不指定版本）

```cmd
pip install flask flask-cors
```

### 步骤3：安装Whisper

```cmd
pip install openai-whisper
```

**如果网络慢，使用国内镜像：**
```cmd
pip install openai-whisper -i https://pypi.tuna.tsinghua.edu.cn/simple
```

## 方案三：使用国内镜像源（推荐国内用户）

### 清华镜像源（推荐）
```cmd
pip install flask flask-cors openai-whisper -i https://pypi.tuna.tsinghua.edu.cn/simple
```

### 豆瓣镜像源（备选）
```cmd
pip install flask flask-cors openai-whisper -i https://pypi.douban.com/simple
```

### 阿里云镜像源（备选）
```cmd
pip install flask flask-cors openai-whisper -i https://mirrors.aliyun.com/pypi/simple
```

## 方案四：分步安装（最稳定）

```cmd
# 1. 升级pip
python -m pip install --upgrade pip

# 2. 安装Flask
pip install flask

# 3. 安装Flask-CORS（不指定版本，让pip自动选择兼容版本）
pip install flask-cors

# 4. 安装Whisper
pip install openai-whisper
```

## 验证安装

安装完成后，验证是否成功：

```cmd
python -c "import flask; import flask_cors; import whisper; print('所有依赖已安装成功！')"
```

如果看到"所有依赖已安装成功！"，说明安装完成。

## 常见错误及解决

### 错误1：pip版本太旧

**解决方法：**
```cmd
python -m pip install --upgrade pip
```

### 错误2：网络超时

**解决方法：使用国内镜像**
```cmd
pip install openai-whisper -i https://pypi.tuna.tsinghua.edu.cn/simple
```

### 错误3：权限不足

**解决方法：以管理员身份运行命令提示符**
- 右键"命令提示符" → 以管理员身份运行

### 错误4：找不到whisper模块

**解决方法：**
```cmd
# 重新安装whisper
pip uninstall openai-whisper
pip install openai-whisper
```

## 安装完成后

1. 运行 `启动Whisper服务.bat` 启动服务
2. 等待模型加载完成（首次运行会下载模型）
3. 看到"服务已启动，等待请求..."说明成功

## 推荐安装顺序

1. **首次使用**：运行 `使用国内镜像安装.bat`（最快）
2. **如果失败**：运行 `快速安装Whisper.bat`
3. **还是失败**：按照"方案四：分步安装"手动安装

## 需要帮助？

如果以上方法都不行，请提供具体的错误信息，我会帮你解决。

