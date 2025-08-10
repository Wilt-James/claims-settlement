#!/bin/bash

echo "========================================"
echo "索赔结算系统 - 快速启动测试"
echo "========================================"

echo "🔍 检查 Java 版本..."
java -version
echo ""

echo "🧹 清理后端编译缓存..."
cd services/claims
mvn clean

echo ""
echo "📦 编译后端项目..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo "❌ 编译失败，请检查 Java 版本是否 >= 17"
    exit 1
fi

echo "✅ 编译成功"
echo ""

echo "🚀 启动后端服务..."
echo "启动成功后访问:"
echo "- API: http://localhost:8080/api"
echo "- H2控制台: http://localhost:8080/h2-console"
echo "- 健康检查: http://localhost:8080/actuator/health"
echo ""
echo "按 Ctrl+C 停止服务"
echo "========================================"

mvn spring-boot:run