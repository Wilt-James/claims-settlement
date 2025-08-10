#!/bin/bash

echo "========================================"
echo "测试索赔查询接口"
echo "========================================"

BASE_URL="http://localhost:8080/api"

echo "🔍 检查后端服务状态..."
if ! curl -s $BASE_URL/../actuator/health > /dev/null; then
    echo "❌ 后端服务未启动，请先运行后端服务"
    exit 1
fi

echo "✅ 后端服务正常"
echo ""

echo "📝 创建测试数据..."
echo "1. 创建第一个索赔案件..."
CLAIM1_RESPONSE=$(curl -s -X POST $BASE_URL/claims \
  -H "Content-Type: application/json" \
  -d '{
    "policyNo": "POL-TEST-001",
    "channel": "WEB",
    "description": "测试案件1 - 车辆追尾"
  }')

CLAIM1_ID=$(echo $CLAIM1_RESPONSE | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
echo "案件1 ID: $CLAIM1_ID"

echo ""
echo "2. 创建第二个索赔案件..."
CLAIM2_RESPONSE=$(curl -s -X POST $BASE_URL/claims \
  -H "Content-Type: application/json" \
  -d '{
    "policyNo": "POL-TEST-001",
    "channel": "APP",
    "description": "测试案件2 - 玻璃破损"
  }')

CLAIM2_ID=$(echo $CLAIM2_RESPONSE | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
echo "案件2 ID: $CLAIM2_ID"

echo ""
echo "3. 创建第三个索赔案件（不同保单）..."
CLAIM3_RESPONSE=$(curl -s -X POST $BASE_URL/claims \
  -H "Content-Type: application/json" \
  -d '{
    "policyNo": "POL-TEST-002",
    "channel": "CALL",
    "description": "测试案件3 - 盗抢险"
  }')

CLAIM3_ID=$(echo $CLAIM3_RESPONSE | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
echo "案件3 ID: $CLAIM3_ID"

echo ""
echo "🧪 测试查询接口..."

echo ""
echo "1. 测试按保单号查询 (POL-TEST-001)..."
curl -s "$BASE_URL/claims/policy/POL-TEST-001" | jq '.[].policyNo' 2>/dev/null || echo "返回数据（原始）:"
curl -s "$BASE_URL/claims/policy/POL-TEST-001"

echo ""
echo ""
echo "2. 测试搜索接口 - 按保单号..."
curl -s "$BASE_URL/claims/search?policyNo=POL-TEST-001" | jq 'length' 2>/dev/null || echo "返回数据（原始）:"
curl -s "$BASE_URL/claims/search?policyNo=POL-TEST-001"

echo ""
echo ""
echo "3. 测试搜索接口 - 按状态..."
curl -s "$BASE_URL/claims/search?status=NEW" | jq 'length' 2>/dev/null || echo "返回数据（原始）:"
curl -s "$BASE_URL/claims/search?status=NEW"

echo ""
echo ""
echo "4. 测试获取所有案件..."
curl -s "$BASE_URL/claims?page=0&size=5" | jq 'length' 2>/dev/null || echo "返回数据（原始）:"
curl -s "$BASE_URL/claims?page=0&size=5"

echo ""
echo ""
echo "5. 测试单个案件查询..."
if [ ! -z "$CLAIM1_ID" ]; then
    echo "查询案件 $CLAIM1_ID:"
    curl -s "$BASE_URL/claims/$CLAIM1_ID" | jq '.policyNo' 2>/dev/null || echo "返回数据（原始）:"
    curl -s "$BASE_URL/claims/$CLAIM1_ID"
fi

echo ""
echo ""
echo "========================================"
echo "🎉 查询接口测试完成"
echo "========================================"
echo ""
echo "📊 API 端点总结:"
echo "- GET /api/claims                    - 获取所有案件（分页）"
echo "- GET /api/claims/search             - 搜索案件（按保单号/状态）"
echo "- GET /api/claims/policy/{policyNo}  - 按保单号查询"
echo "- GET /api/claims/{id}               - 获取单个案件详情"
echo ""
echo "🌐 前端测试:"
echo "1. 启动前端: ./fix-frontend.sh"
echo "2. 访问: http://localhost:5173/claims"
echo "3. 输入保单号: POL-TEST-001"
echo "4. 点击查询按钮"