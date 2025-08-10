#!/bin/bash

# 停止开发环境脚本

echo "🛑 停止开发环境..."

# 查找并停止 Spring Boot 进程
SPRING_PID=$(ps aux | grep 'spring-boot:run' | grep -v grep | awk '{print $2}')
if [ ! -z "$SPRING_PID" ]; then
    echo "🔧 停止后端服务 (PID: $SPRING_PID)..."
    kill $SPRING_PID
fi

# 查找并停止 Vue 开发服务器
VUE_PID=$(ps aux | grep 'vite' | grep -v grep | awk '{print $2}')
if [ ! -z "$VUE_PID" ]; then
    echo "🎨 停止前端服务 (PID: $VUE_PID)..."
    kill $VUE_PID
fi

# 停止所有相关的 Java 进程
pkill -f "claims.*jar" 2>/dev/null || true

# 停止所有相关的 Node 进程
pkill -f "node.*vite" 2>/dev/null || true

echo "✅ 开发环境已停止"