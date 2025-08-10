#!/bin/bash

echo "========================================"
echo "启动索赔结算系统前端应用"
echo "========================================"

echo "检查 Node.js 版本..."
if ! command -v node &> /dev/null; then
    echo "错误: 未找到 Node.js，请安装 Node.js 18+"
    exit 1
fi

node --version

echo ""
echo "检查 npm..."
if ! command -v npm &> /dev/null; then
    echo "错误: 未找到 npm"
    exit 1
fi

npm --version

echo ""
echo "进入前端目录..."
cd apps/web

echo ""
echo "检查依赖是否已安装..."
if [ ! -d "node_modules" ]; then
    echo "安装依赖中..."
    npm install
    if [ $? -ne 0 ]; then
        echo "错误: 依赖安装失败"
        exit 1
    fi
fi

echo ""
echo "启动开发服务器..."
echo ""
echo "启动成功后访问: http://localhost:5173"
echo ""
echo "按 Ctrl+C 停止服务"
echo "========================================"

npm run dev