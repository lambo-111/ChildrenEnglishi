#!/bin/bash
# ============================================
# 少儿英语学习平台 - Docker 一键部署脚本
# ============================================

set -e

echo "============================================"
echo " 少儿英语学习平台 - Docker 一键部署脚本"
echo "============================================"
echo ""

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo "[错误] Docker 未运行，请先启动 Docker"
    exit 1
fi

echo "[信息] Docker 运行正常"
echo ""

# 选择 Docker Compose 命令（优先 v2: docker compose，其次 v1: docker-compose）
COMPOSE=""
if docker compose version > /dev/null 2>&1; then
    COMPOSE="docker compose"
elif docker-compose --version > /dev/null 2>&1; then
    COMPOSE="docker-compose"
fi

if [ -z "$COMPOSE" ]; then
    echo "[错误] Docker Compose 不可用（未找到 docker compose / docker-compose）"
    exit 1
fi

echo "[信息] 使用 Compose 命令：$COMPOSE"
echo ""

# 设置环境变量（可选）
export JASYPT_ENCRYPTOR_PASSWORD=${JASYPT_ENCRYPTOR_PASSWORD:-defaultEncryptKey}

USE_BUILD=1
if [ -f "offline-images.tar" ]; then
    echo ""
    read -p "[询问] 发现 offline-images.tar，是否加载离线镜像？(推荐，可加速启动) (y/N) " load_choice
    if [[ "$load_choice" =~ ^[Yy]$ ]]; then
        echo "[信息] 正在加载离线镜像（可能需要几分钟）..."
        docker load -i "offline-images.tar"
        USE_BUILD=0
        echo "[信息] 离线镜像加载完成"
    fi
fi

# 重置项目数据（可选）：仅影响本项目 volumes
read -p "[询问] 是否重置项目数据？(将执行 'docker compose down -v' 删除本项目数据) (y/N) " reset_choice
if [[ "$reset_choice" =~ ^[Yy]$ ]]; then
    echo "[信息] 正在重置项目数据..."
    $COMPOSE down -v || true
    echo "[信息] 项目数据重置完成"
    echo ""

    read -p "[询问] 是否执行全局清理 'docker system prune -f'？(可能影响其他项目) (y/N) " prune_choice
    if [[ "$prune_choice" =~ ^[Yy]$ ]]; then
        echo "[信息] 正在执行 docker system prune..."
        docker system prune -f
        echo "[信息] 全局清理完成"
    fi
fi

echo ""
echo "[信息] 开始构建和启动服务..."
echo "[信息] 这可能需要几分钟时间，请耐心等待..."
echo ""

# 构建并启动所有服务
if [ "$USE_BUILD" -eq 0 ]; then
    echo "[信息] 离线模式启动（不执行构建）..."
    $COMPOSE up -d
else
    $COMPOSE up -d --build
fi

echo ""
echo "[信息] 等待服务启动..."
echo ""

# 等待服务健康
wait_for_healthy() {
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        echo "[信息] 检查服务状态 (尝试 $attempt/$max_attempts)..."
        
        # 检查所有服务是否健康
        unhealthy=$($COMPOSE ps | grep -E "(starting|unhealthy)" || true)
        if [ -z "$unhealthy" ]; then
            return 0
        fi
        
        $COMPOSE ps
        sleep 10
        attempt=$((attempt + 1))
    done
    
    echo "[警告] 部分服务可能仍在启动中"
    return 0
}

wait_for_healthy

echo ""
echo "============================================"
echo " 部署完成！"
echo "============================================"
echo ""
echo " 服务访问地址："
echo " - 前端界面：http://localhost:8088"
echo " - 后端API：http://localhost:8080"
echo " - MySQL：localhost:3308 (用户: root, 密码: root)"
echo " - Redis：localhost:6379"
echo " - Whisper语音服务：http://localhost:5000"
echo ""
echo " 默认管理员账号：admin / 123456"
echo ""
echo " 查看日志：$COMPOSE logs -f"
echo " 停止服务：$COMPOSE down"
echo ""
echo "============================================"
