# 安装 ffmpeg 指南

## 问题说明

Whisper 需要 `ffmpeg` 来处理音频文件。如果系统中没有安装 `ffmpeg` 或 `ffmpeg` 不在 PATH 环境变量中，会出现以下错误：

```
[WinError 2] 系统找不到指定的文件
```

## 安装方法

### 方法1：使用 Chocolatey（推荐，最简单）

1. **以管理员身份打开 PowerShell**
   - 按 `Win + X`，选择"Windows PowerShell (管理员)"

2. **安装 Chocolatey**（如果还没有安装）
   ```powershell
   Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
   ```

3. **安装 ffmpeg**
   ```powershell
   choco install ffmpeg
   ```

4. **验证安装**
   ```powershell
   ffmpeg -version
   ```

### 方法2：手动安装

1. **下载 ffmpeg**
   - 访问：https://www.gyan.dev/ffmpeg/builds/
   - 下载 "ffmpeg-release-essentials.zip"（推荐）或完整版

2. **解压文件**
   - 解压到任意目录，例如：`C:\ffmpeg`

3. **添加到 PATH 环境变量**
   - 按 `Win + R`，输入 `sysdm.cpl`，回车
   - 点击"高级"选项卡
   - 点击"环境变量"
   - 在"系统变量"中找到 `Path`，点击"编辑"
   - 点击"新建"，添加：`C:\ffmpeg\bin`（根据你的实际安装路径）
   - 点击"确定"保存

4. **验证安装**
   - 关闭所有命令提示符窗口
   - 重新打开命令提示符
   - 运行：`ffmpeg -version`

### 方法3：使用 Conda（如果已安装 Anaconda/Miniconda）

```bash
conda install -c conda-forge ffmpeg
```

### 方法4：使用 winget（Windows 10/11）

```powershell
winget install ffmpeg
```

## 验证安装

安装完成后，在命令提示符中运行：

```bash
ffmpeg -version
```

如果看到版本信息，说明安装成功。

## 常见问题

### Q: 安装后仍然提示找不到 ffmpeg

**A:** 请确保：
1. 已将 `ffmpeg\bin` 目录添加到系统 PATH
2. 已关闭并重新打开所有命令提示符窗口
3. 在命令提示符中运行 `ffmpeg -version` 验证

### Q: 如何检查 PATH 环境变量？

**A:** 在命令提示符中运行：
```bash
echo %PATH%
```

查看输出中是否包含 `ffmpeg` 的路径。

### Q: 安装后需要重启电脑吗？

**A:** 通常不需要，只需关闭并重新打开命令提示符窗口即可。

## 下一步

安装完成后：
1. 关闭当前的 Whisper 服务窗口（如果正在运行）
2. 重新运行 `启动Whisper服务.bat`
3. 应该看到：`✓ ffmpeg已安装`
4. 然后可以正常使用歌词识别功能

