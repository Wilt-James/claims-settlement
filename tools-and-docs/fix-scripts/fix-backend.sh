#!/bin/bash

echo "========================================"
echo "修复后端 Java 版本兼容性问题"
echo "========================================"

echo "🔍 检查当前 Java 版本..."
java -version

echo ""
echo "📋 当前系统 Java 版本信息:"
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "Java 版本: $JAVA_VERSION"

# 检查 Java 版本是否满足要求
JAVA_MAJOR_VERSION=$(echo $JAVA_VERSION | cut -d'.' -f1)
if [ "$JAVA_MAJOR_VERSION" -ge 17 ]; then
    echo "✅ Java 版本满足要求 (>= 17)"
else
    echo "❌ Java 版本过低，需要 Java 17+"
    echo ""
    echo "🔧 解决方案:"
    echo "1. 安装 Java 17 或更高版本"
    echo "2. 或者降级项目到 Java 11 (修改 pom.xml)"
    echo ""
    echo "📥 Java 17 下载地址:"
    echo "- Oracle JDK: https://www.oracle.com/java/technologies/downloads/"
    echo "- OpenJDK: https://adoptium.net/"
    echo ""
    read -p "是否继续尝试使用 Java 11 编译? (y/n): " choice
    if [ "$choice" = "y" ] || [ "$choice" = "Y" ]; then
        echo "🔄 降级到 Java 11..."
        cd services/claims
        # 临时修改 pom.xml 使用 Java 11
        sed -i.bak 's/<java.version>17<\/java.version>/<java.version>11<\/java.version>/' pom.xml
        sed -i.bak 's/<version>3.1.5<\/version>/<version>2.7.18<\/version>/' pom.xml
        echo "✅ 已临时降级到 Java 11 + Spring Boot 2.7"
    else
        exit 1
    fi
fi

echo ""
echo "🧹 清理之前的编译缓存..."
cd services/claims
mvn clean

echo ""
echo "📦 重新编译项目..."
mvn compile

if [ $? -eq 0 ]; then
    echo "✅ 编译成功!"
    echo ""
    echo "🚀 启动后端服务..."
    mvn spring-boot:run
else
    echo "❌ 编译失败"
    echo ""
    echo "🔧 可能的解决方案:"
    echo "1. 检查 JAVA_HOME 环境变量"
    echo "2. 确保使用正确的 Java 版本"
    echo "3. 清理 Maven 缓存: rm -rf ~/.m2/repository"
    echo "4. 检查网络连接（下载依赖）"
    
    echo ""
    echo "📊 环境信息:"
    echo "JAVA_HOME: $JAVA_HOME"
    echo "PATH: $PATH"
    mvn -version
fi