#!/bin/bash

# 测试索赔创建功能

BASE_URL="http://localhost:8080"

echo "🧪 测试索赔创建功能..."

# 1. 用户登录获取 Token
echo "🔐 用户登录..."
login_response=$(curl -s -X POST \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}' \
    "$BASE_URL/api/auth/login")

if echo "$login_response" | jq -e '.token' > /dev/null 2>&1; then
    TOKEN=$(echo "$login_response" | jq -r '.token')
    echo "✅ 登录成功"
else
    echo "❌ 登录失败: $login_response"
    exit 1
fi

# 2. 创建索赔案件
echo "📝 创建索赔案件..."
claim_data='{
    "policyNo": "POL-2024-TEST-001",
    "description": "测试案件 - 车辆碰撞",
    "accidentAt": "2024-01-15T14:30:00",
    "channel": "WEB"
}'

claim_response=$(curl -s -w "\n%{http_code}" -X POST \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer $TOKEN" \
    -d "$claim_data" \
    "$BASE_URL/api/claims")

http_code=$(echo "$claim_response" | tail -n1)
body=$(echo "$claim_response" | head -n -1)

if [ "$http_code" = "201" ]; then
    echo "✅ 索赔案件创建成功"
    echo "$body" | jq .
    CLAIM_ID=$(echo "$body" | jq -r '.id // .claimId // empty')
    
    if [ -n "$CLAIM_ID" ] && [ "$CLAIM_ID" != "null" ]; then
        echo "📋 案件ID: $CLAIM_ID"
        
        # 3. 查询案件详情
        echo "🔍 查询案件详情..."
        detail_response=$(curl -s -H "Authorization: Bearer $TOKEN" \
            "$BASE_URL/api/claims/$CLAIM_ID")
        
        if echo "$detail_response" | jq -e '.id' > /dev/null 2>&1; then
            echo "✅ 案件详情查询成功"
            echo "$detail_response" | jq .
        else
            echo "❌ 案件详情查询失败: $detail_response"
        fi
    else
        echo "⚠️  无法获取案件ID"
    fi
else
    echo "❌ 索赔案件创建失败 (HTTP $http_code)"
    echo "$body"
fi

echo ""
echo "🏁 测试完成"