#!/bin/bash

echo "========================================"
echo "修复前端依赖问题"
echo "========================================"

cd apps/web

echo "🧹 清理现有依赖..."
rm -rf node_modules package-lock.json

echo "📦 重新安装依赖..."
npm install

if [ $? -eq 0 ]; then
    echo "✅ 依赖安装成功"
    echo ""
    echo "🚀 启动开发服务器..."
    npm run dev
else
    echo "❌ 依赖安装失败"
    echo ""
    echo "🔧 尝试替代方案..."
    echo "使用 yarn 安装依赖:"
    echo "npm install -g yarn"
    echo "yarn install"
    echo "yarn dev"
fi