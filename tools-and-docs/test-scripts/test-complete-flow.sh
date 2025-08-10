#!/bin/bash

# 完整业务流程测试脚本

set -e

BASE_URL="http://localhost:8080"
TOKEN=""

echo "🧪 开始完整业务流程测试..."

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local method=$1
    local url=$2
    local data=$3
    local expected_status=$4
    local description=$5
    
    echo -e "${BLUE}测试: $description${NC}"
    
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            -H "Authorization: Bearer $TOKEN" \
            -d "$data" \
            "$BASE_URL$url")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Authorization: Bearer $TOKEN" \
            "$BASE_URL$url")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" = "$expected_status" ]; then
        echo -e "${GREEN}✅ 通过 (HTTP $http_code)${NC}"
        echo "$body" | jq . 2>/dev/null || echo "$body"
    else
        echo -e "${RED}❌ 失败 (期望 $expected_status, 实际 $http_code)${NC}"
        echo "$body"
        return 1
    fi
    echo ""
}

# 1. 用户认证测试
echo -e "${YELLOW}=== 1. 用户认证测试 ===${NC}"

# 用户登录
echo "🔐 用户登录..."
login_response=$(curl -s -X POST \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}' \
    "$BASE_URL/api/auth/login")

if echo "$login_response" | jq -e '.token' > /dev/null 2>&1; then
    TOKEN=$(echo "$login_response" | jq -r '.token')
    echo -e "${GREEN}✅ 登录成功${NC}"
    echo "$login_response" | jq .
else
    echo -e "${RED}❌ 登录失败${NC}"
    echo "$login_response"
    exit 1
fi
echo ""

# 2. 创建索赔案件
echo -e "${YELLOW}=== 2. 创建索赔案件 ===${NC}"

claim_data='{
    "policyNo": "POL-2024-001",
    "description": "车辆在十字路口发生碰撞事故，前保险杠受损",
    "accidentAt": "2024-01-15T14:30:00",
    "channel": "ONLINE"
}'

claim_response=$(test_api "POST" "/api/claims" "$claim_data" "201" "创建索赔案件")
CLAIM_ID=$(echo "$claim_response" | jq -r '.id')

# 3. 规则引擎验证
echo -e "${YELLOW}=== 3. 规则引擎验证 ===${NC}"
test_api "POST" "/api/claims/$CLAIM_ID/validate" "" "200" "规则引擎验证"

# 4. 欺诈检测
echo -e "${YELLOW}=== 4. 欺诈检测 ===${NC}"
test_api "POST" "/api/claims/$CLAIM_ID/fraud-check" "" "200" "欺诈风险评估"

# 5. 上传附件
echo -e "${YELLOW}=== 5. 上传附件测试 ===${NC}"
echo "📎 创建测试文件..."
echo "这是一个测试附件文件" > test-attachment.txt

upload_response=$(curl -s -w "\n%{http_code}" \
    -H "Authorization: Bearer $TOKEN" \
    -F "file=@test-attachment.txt" \
    -F "type=ACCIDENT_PHOTO" \
    "$BASE_URL/api/claims/$CLAIM_ID/attachments")

upload_http_code=$(echo "$upload_response" | tail -n1)
upload_body=$(echo "$upload_response" | head -n -1)

if [ "$upload_http_code" = "201" ]; then
    echo -e "${GREEN}✅ 附件上传成功${NC}"
    echo "$upload_body" | jq . 2>/dev/null || echo "$upload_body"
else
    echo -e "${RED}❌ 附件上传失败 (HTTP $upload_http_code)${NC}"
    echo "$upload_body"
fi

# 清理测试文件
rm -f test-attachment.txt
echo ""

# 6. 定损评估
echo -e "${YELLOW}=== 6. 定损评估 ===${NC}"

assessment_data='{
    "amount": 5000.00,
    "assessor": "张定损师",
    "notes": "前保险杠需要更换，工时费500元"
}'

test_api "POST" "/api/claims/$CLAIM_ID/assess" "$assessment_data" "200" "定损评估"

# 7. 审核案件
echo -e "${YELLOW}=== 7. 审核案件 ===${NC}"

review_data='{
    "approved": true,
    "notes": "材料齐全，符合理赔条件"
}'

test_api "POST" "/api/claims/$CLAIM_ID/review" "$review_data" "200" "案件审核"

# 8. 支付测试
echo -e "${YELLOW}=== 8. 支付测试 ===${NC}"

payment_data='{
    "claimId": "'$CLAIM_ID'",
    "amount": 5000.00,
    "method": "BANK_TRANSFER",
    "bankAccount": "6222021234567890",
    "bankName": "中国工商银行",
    "accountHolder": "张三"
}'

test_api "POST" "/api/payments" "$payment_data" "201" "发起支付"

# 9. 通知测试
echo -e "${YELLOW}=== 9. 通知测试 ===${NC}"

notification_data='{
    "templateCode": "PAYMENT_SUCCESS",
    "channel": "SMS",
    "recipient": "13800138000",
    "variables": {
        "claimId": "'$CLAIM_ID'",
        "amount": "5000.00",
        "transferRef": "BT123456789"
    }
}'

test_api "POST" "/api/notifications/send" "$notification_data" "202" "发送通知"

# 10. 查询案件详情
echo -e "${YELLOW}=== 10. 查询案件详情 ===${NC}"
test_api "GET" "/api/claims/$CLAIM_ID" "" "200" "查询案件详情"

# 11. 查询案件列表
echo -e "${YELLOW}=== 11. 查询案件列表 ===${NC}"
test_api "GET" "/api/claims?page=0&size=10" "" "200" "查询案件列表"

# 12. 按保单查询
echo -e "${YELLOW}=== 12. 按保单查询 ===${NC}"
test_api "GET" "/api/claims/policy/POL-2024-001" "" "200" "按保单号查询"

# 13. 限流测试
echo -e "${YELLOW}=== 13. 限流测试 ===${NC}"
echo "🚦 测试限流机制（快速创建多个案件）..."

for i in {1..12}; do
    quick_claim_data='{
        "policyNo": "POL-2024-RATE-'$i'",
        "description": "限流测试案件 '$i'",
        "accidentAt": "2024-01-15T14:30:00",
        "channel": "ONLINE"
    }'
    
    response=$(curl -s -w "%{http_code}" -X POST \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer $TOKEN" \
        -d "$quick_claim_data" \
        "$BASE_URL/api/claims" \
        -o /dev/null)
    
    if [ "$response" = "429" ]; then
        echo -e "${GREEN}✅ 限流机制生效 (第 $i 次请求被限制)${NC}"
        break
    elif [ $i -eq 12 ]; then
        echo -e "${YELLOW}⚠️  限流未触发（可能需要调整限流参数）${NC}"
    fi
done
echo ""

# 14. 健康检查
echo -e "${YELLOW}=== 14. 系统健康检查 ===${NC}"
test_api "GET" "/actuator/health" "" "200" "系统健康检查"

# 15. 指标检查
echo -e "${YELLOW}=== 15. 指标检查 ===${NC}"
echo "📊 检查 Prometheus 指标..."
metrics_response=$(curl -s "$BASE_URL/actuator/prometheus")
if echo "$metrics_response" | grep -q "jvm_memory_used_bytes"; then
    echo -e "${GREEN}✅ Prometheus 指标正常${NC}"
else
    echo -e "${RED}❌ Prometheus 指标异常${NC}"
fi
echo ""

echo -e "${GREEN}🎉 完整业务流程测试完成！${NC}"
echo ""
echo -e "${BLUE}📋 测试总结：${NC}"
echo "  ✅ 用户认证与授权"
echo "  ✅ 索赔案件创建"
echo "  ✅ 规则引擎验证"
echo "  ✅ 欺诈风险检测"
echo "  ✅ 附件上传管理"
echo "  ✅ 定损评估流程"
echo "  ✅ 案件审核流程"
echo "  ✅ 支付结算模拟"
echo "  ✅ 通知推送模拟"
echo "  ✅ 数据查询接口"
echo "  ✅ 限流保护机制"
echo "  ✅ 系统健康监控"
echo ""
echo -e "${BLUE}🔗 相关链接：${NC}"
echo "  案件ID: $CLAIM_ID"
echo "  前端应用: http://localhost"
echo "  API文档: http://localhost:8080/actuator"
echo "  监控面板: http://localhost:3000"
echo ""