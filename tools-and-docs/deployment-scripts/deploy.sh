#!/bin/bash

# 索赔结算系统部署脚本

set -e

echo "🚀 开始部署索赔结算系统..."

# 检查 Docker 和 Docker Compose
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

# 设置环境变量
export JWT_SECRET=${JWT_SECRET:-$(openssl rand -base64 64 | tr -d '\n')}
export POSTGRES_PASSWORD=${POSTGRES_PASSWORD:-$(openssl rand -base64 32 | tr -d '\n')}
export REDIS_PASSWORD=${REDIS_PASSWORD:-$(openssl rand -base64 32 | tr -d '\n')}

echo "🔧 环境变量已设置"

# 创建必要的目录
mkdir -p logs uploads monitoring/grafana/dashboards monitoring/grafana/datasources

# 停止现有服务
echo "🛑 停止现有服务..."
docker-compose down --remove-orphans

# 清理旧镜像（可选）
if [ "$1" = "--clean" ]; then
    echo "🧹 清理旧镜像..."
    docker system prune -f
    docker-compose build --no-cache
else
    echo "🔨 构建镜像..."
    docker-compose build
fi

# 启动服务
echo "🚀 启动服务..."
docker-compose up -d

# 等待服务启动
echo "⏳ 等待服务启动..."
sleep 30

# 检查服务状态
echo "🔍 检查服务状态..."
docker-compose ps

# 健康检查
echo "🏥 执行健康检查..."

# 检查后端服务
if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "✅ 后端服务健康"
else
    echo "❌ 后端服务不健康"
    docker-compose logs backend
    exit 1
fi

# 检查前端服务
if curl -f http://localhost/health > /dev/null 2>&1; then
    echo "✅ 前端服务健康"
else
    echo "❌ 前端服务不健康"
    docker-compose logs frontend
    exit 1
fi

# 检查数据库连接
if docker-compose exec -T postgres pg_isready -U claims_user -d claims_db > /dev/null 2>&1; then
    echo "✅ 数据库连接正常"
else
    echo "❌ 数据库连接失败"
    docker-compose logs postgres
    exit 1
fi

# 检查 Redis 连接
if docker-compose exec -T redis redis-cli ping > /dev/null 2>&1; then
    echo "✅ Redis 连接正常"
else
    echo "❌ Redis 连接失败"
    docker-compose logs redis
    exit 1
fi

echo ""
echo "🎉 部署完成！"
echo ""
echo "📋 服务访问地址："
echo "  前端应用: http://localhost"
echo "  后端API:  http://localhost:8080"
echo "  监控面板: http://localhost:3000 (admin/admin123)"
echo "  指标收集: http://localhost:9090"
echo "  数据库:   localhost:5432 (claims_user/claims_pass)"
echo "  缓存:     localhost:6379"
echo ""
echo "🔑 默认用户账号："
echo "  管理员: admin/admin123"
echo "  经理:   manager/manager123"
echo "  专员:   agent/agent123"
echo "  用户:   user/user123"
echo ""
echo "📊 查看日志: docker-compose logs -f [service-name]"
echo "🛑 停止服务: docker-compose down"
echo ""