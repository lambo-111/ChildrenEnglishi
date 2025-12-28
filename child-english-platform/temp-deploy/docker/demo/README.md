# 演示资源文件说明

本目录用于存放演示用的静态资源文件。

## 目录结构

```
demo/
├── carousel/          # 轮播图图片
│   ├── welcome.jpg    # 欢迎图片
│   ├── listening.jpg  # 听力模块图片
│   ├── reading.jpg    # 阅读模块图片
│   ├── game.jpg       # 游戏模块图片
│   └── plan.jpg       # 学习计划图片
├── audio/             # 演示音频文件
└── books/             # 绘本封面图片
```

## 图片要求

### 轮播图 (carousel/)
- 尺寸建议：1920x600 或 16:5 比例
- 格式：JPG/PNG
- 大小：< 500KB

### 绘本封面 (books/)
- 尺寸建议：400x500 或 4:5 比例
- 格式：JPG/PNG
- 大小：< 200KB

## 使用方式

1. 将图片文件放入对应目录
2. 运行 `docker-compose up -d --build` 重建容器
3. 图片将自动加载到系统中
