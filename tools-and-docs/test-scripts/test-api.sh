#!/bin/bash

echo "========================================"
echo "索赔结算系统 API 测试脚本"
echo "========================================"

echo "测试后端服务是否启动..."
if ! curl -s http://localhost:8080/actuator/health > /dev/null; then
    echo "错误: 后端服务未启动，请先运行 ./start-backend.sh"
    exit 1
fi

echo "后端服务正常运行"
echo ""

echo "1. 测试创建索赔..."
curl -X POST http://localhost:8080/api/claims \
  -H "Content-Type: application/json" \
  -d '{"policyNo":"POL-TEST-001","channel":"WEB","description":"API测试案件"}'

echo ""
echo ""

echo "2. 测试健康检查..."
curl -s http://localhost:8080/actuator/health

echo ""
echo ""

echo "3. 查看 H2 数据库..."
echo "请访问: http://localhost:8080/h2-console"
echo "JDBC URL: jdbc:h2:file:./.localdb/claims;AUTO_SERVER=TRUE;MODE=PostgreSQL"
echo "用户名: sa"
echo "密码: (空)"

echo ""
echo "测试完成！"