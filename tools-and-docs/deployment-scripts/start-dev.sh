#!/bin/bash

# 开发环境启动脚本

set -e

echo "🚀 启动开发环境..."

# 检查 Java 和 Node.js
if ! command -v java &> /dev/null; then
    echo "❌ Java 未安装，请先安装 Java 21+"
    exit 1
fi

if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装，请先安装 Node.js 18+"
    exit 1
fi

# 创建必要目录
mkdir -p uploads logs

# 启动后端服务
echo "🔧 启动后端服务..."
cd services/claims

# 安装依赖并启动
if [ ! -d "target" ]; then
    echo "📦 首次运行，安装依赖..."
    ./mvnw clean compile
fi

echo "🚀 启动 Spring Boot 应用..."
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev &
BACKEND_PID=$!

cd ../..

# 等待后端启动
echo "⏳ 等待后端服务启动..."
for i in {1..30}; do
    if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "✅ 后端服务已启动"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ 后端服务启动超时"
        kill $BACKEND_PID 2>/dev/null || true
        exit 1
    fi
    sleep 2
done

# 启动前端服务
echo "🎨 启动前端服务..."
cd apps/web

# 安装依赖
if [ ! -d "node_modules" ]; then
    echo "📦 安装前端依赖..."
    npm install
fi

echo "🚀 启动 Vue 开发服务器..."
npm run dev &
FRONTEND_PID=$!

cd ../..

# 等待前端启动
echo "⏳ 等待前端服务启动..."
sleep 10

echo ""
echo "🎉 开发环境启动完成！"
echo ""
echo "📋 服务访问地址："
echo "  前端应用: http://localhost:5173"
echo "  后端API:  http://localhost:8080"
echo "  H2控制台: http://localhost:8080/h2-console"
echo ""
echo "🔑 H2数据库连接："
echo "  JDBC URL: jdbc:h2:mem:testdb"
echo "  用户名: sa"
echo "  密码: password"
echo ""
echo "🛑 停止服务: Ctrl+C 或运行 ./stop-dev.sh"
echo ""

# 等待用户中断
trap 'echo "🛑 停止开发环境..."; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null || true; exit 0' INT

# 保持脚本运行
wait