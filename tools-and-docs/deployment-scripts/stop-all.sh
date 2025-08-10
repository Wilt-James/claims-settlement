#!/bin/bash

echo "========================================"
echo "停止索赔结算系统所有服务"
echo "========================================"

# 从PID文件读取进程ID
if [ -f ".backend.pid" ]; then
    BACKEND_PID=$(cat .backend.pid)
    if ps -p $BACKEND_PID > /dev/null 2>&1; then
        echo "🛑 停止后端服务 (PID: $BACKEND_PID)..."
        kill $BACKEND_PID
        echo "✅ 后端服务已停止"
    else
        echo "ℹ️  后端服务未运行"
    fi
    rm -f .backend.pid
else
    echo "ℹ️  未找到后端PID文件"
fi

if [ -f ".frontend.pid" ]; then
    FRONTEND_PID=$(cat .frontend.pid)
    if ps -p $FRONTEND_PID > /dev/null 2>&1; then
        echo "🛑 停止前端服务 (PID: $FRONTEND_PID)..."
        kill $FRONTEND_PID
        echo "✅ 前端服务已停止"
    else
        echo "ℹ️  前端服务未运行"
    fi
    rm -f .frontend.pid
else
    echo "ℹ️  未找到前端PID文件"
fi

# 清理可能残留的进程
echo ""
echo "🧹 清理残留进程..."

# 查找并停止可能的Java进程（claims-service）
JAVA_PIDS=$(ps aux | grep "claims-service" | grep -v grep | awk '{print $2}')
if [ ! -z "$JAVA_PIDS" ]; then
    echo "发现残留的Java进程: $JAVA_PIDS"
    kill $JAVA_PIDS 2>/dev/null
    echo "✅ Java进程已清理"
fi

# 查找并停止可能的Node进程（vite dev server）
NODE_PIDS=$(ps aux | grep "vite" | grep -v grep | awk '{print $2}')
if [ ! -z "$NODE_PIDS" ]; then
    echo "发现残留的Node进程: $NODE_PIDS"
    kill $NODE_PIDS 2>/dev/null
    echo "✅ Node进程已清理"
fi

# 清理日志文件（可选）
echo ""
echo "🗑️  清理日志文件..."
if [ -f "backend.log" ]; then
    rm backend.log
    echo "✅ 后端日志已清理"
fi

if [ -f "frontend.log" ]; then
    rm frontend.log
    echo "✅ 前端日志已清理"
fi

echo ""
echo "========================================"
echo "🎉 所有服务已停止"
echo "========================================"