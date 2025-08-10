#!/bin/bash

echo "========================================"
echo "索赔结算系统 - 一键启动脚本"
echo "========================================"

# 检查环境
echo "检查运行环境..."

if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到 Java，请安装 JDK 17+"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "❌ 错误: 未找到 Maven，请安装 Maven 3.8+"
    exit 1
fi

if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未找到 Node.js，请安装 Node.js 18+"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo "❌ 错误: 未找到 npm"
    exit 1
fi

echo "✅ 环境检查通过"
echo ""

# 检查端口占用
echo "检查端口占用..."
if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo "❌ 端口 8080 已被占用，请先停止占用该端口的进程"
    lsof -i :8080
    exit 1
fi

if lsof -Pi :5173 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo "❌ 端口 5173 已被占用，请先停止占用该端口的进程"
    lsof -i :5173
    exit 1
fi

echo "✅ 端口检查通过"
echo ""

# 启动后端（后台运行）
echo "🚀 启动后端服务..."
cd services/claims
mvn spring-boot:run > ../../backend.log 2>&1 &
BACKEND_PID=$!
cd ../..

echo "后端服务启动中，PID: $BACKEND_PID"
echo "日志文件: backend.log"

# 等待后端启动
echo "等待后端服务启动..."
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "✅ 后端服务启动成功"
        break
    fi
    echo "等待中... ($i/30)"
    sleep 2
done

if ! curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "❌ 后端服务启动失败，请查看 backend.log"
    kill $BACKEND_PID 2>/dev/null
    exit 1
fi

# 安装前端依赖
echo ""
echo "🔧 检查前端依赖..."
cd apps/web
if [ ! -d "node_modules" ]; then
    echo "安装前端依赖..."
    npm install
    if [ $? -ne 0 ]; then
        echo "❌ 前端依赖安装失败"
        kill $BACKEND_PID 2>/dev/null
        exit 1
    fi
fi

# 启动前端（后台运行）
echo ""
echo "🚀 启动前端服务..."
npm run dev > ../../frontend.log 2>&1 &
FRONTEND_PID=$!
cd ../..

echo "前端服务启动中，PID: $FRONTEND_PID"
echo "日志文件: frontend.log"

# 等待前端启动
echo "等待前端服务启动..."
for i in {1..20}; do
    if curl -s http://localhost:5173 > /dev/null 2>&1; then
        echo "✅ 前端服务启动成功"
        break
    fi
    echo "等待中... ($i/20)"
    sleep 2
done

echo ""
echo "========================================"
echo "🎉 系统启动完成！"
echo "========================================"
echo ""
echo "📱 前端应用: http://localhost:5173"
echo "🔧 后端API: http://localhost:8080/api"
echo "🗄️  H2控制台: http://localhost:8080/h2-console"
echo "❤️  健康检查: http://localhost:8080/actuator/health"
echo ""
echo "📋 测试流程:"
echo "1. 访问前端页面提交索赔申请"
echo "2. 上传材料文件"
echo "3. 查看案件详情和处理进度"
echo ""
echo "📊 进程信息:"
echo "- 后端PID: $BACKEND_PID"
echo "- 前端PID: $FRONTEND_PID"
echo ""
echo "🛑 停止服务:"
echo "kill $BACKEND_PID $FRONTEND_PID"
echo "或运行: ./stop-all.sh"
echo ""
echo "📝 日志文件:"
echo "- 后端: backend.log"
echo "- 前端: frontend.log"
echo ""
echo "按 Ctrl+C 退出此脚本（服务将继续运行）"

# 保存PID到文件，方便停止
echo "$BACKEND_PID" > .backend.pid
echo "$FRONTEND_PID" > .frontend.pid

# 等待用户中断
trap 'echo ""; echo "服务仍在后台运行，使用 ./stop-all.sh 停止"; exit 0' INT
while true; do
    sleep 1
done