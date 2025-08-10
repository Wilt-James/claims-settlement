#!/bin/bash

echo "========================================"
echo "测试 Spring Security 配置修复"
echo "========================================"

cd services/claims

echo "🧹 清理编译缓存..."
mvn clean -q

echo "📦 编译项目..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo "❌ 编译失败"
    exit 1
fi

echo "✅ 编译成功"
echo ""

echo "🚀 启动应用（使用简化安全配置）..."
echo "如果启动成功，将看到 'Started ClaimsServiceApplication'"
echo ""
echo "测试地址:"
echo "- 健康检查: http://localhost:8080/actuator/health"
echo "- H2控制台: http://localhost:8080/h2-console"
echo "- API测试: http://localhost:8080/api/claims"
echo ""
echo "按 Ctrl+C 停止服务"
echo "========================================"

# 使用开发配置启动，会自动使用 SimpleSecurityConfig
mvn spring-boot:run -Dspring-boot.run.profiles=dev