#!/bin/bash

echo "========================================"
echo "启动索赔结算系统后端服务"
echo "========================================"

echo "检查 Java 版本..."
if ! command -v java &> /dev/null; then
    echo "错误: 未找到 Java，请安装 JDK 17+"
    exit 1
fi

java -version

echo ""
echo "检查 Maven..."
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到 Maven，请安装 Maven 3.8+"
    exit 1
fi

mvn -version

echo ""
echo "进入后端目录..."
cd services/claims

echo ""
echo "启动 Spring Boot 应用..."
echo "首次启动可能需要下载依赖，请耐心等待..."
echo ""
echo "启动成功后访问:"
echo "- API: http://localhost:8080/api"
echo "- H2 控制台: http://localhost:8080/h2-console"
echo "- 健康检查: http://localhost:8080/actuator/health"
echo ""
echo "按 Ctrl+C 停止服务"
echo "========================================"

mvn spring-boot:run