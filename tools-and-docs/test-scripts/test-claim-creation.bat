@echo off
setlocal enabledelayedexpansion

echo 🧪 测试索赔创建功能...

set BASE_URL=http://localhost:8080

echo 🔐 用户登录...
curl -s -X POST ^
    -H "Content-Type: application/json" ^
    -d "{\"username\":\"admin\",\"password\":\"admin123\"}" ^
    "%BASE_URL%/api/auth/login" > login_response.json

if %errorlevel% neq 0 (
    echo ❌ 登录请求失败
    exit /b 1
)

echo ✅ 登录请求发送成功，检查响应...
type login_response.json

echo.
echo 📝 创建索赔案件...
curl -s -X POST ^
    -H "Content-Type: application/json" ^
    -H "Authorization: Bearer admin-token-placeholder" ^
    -d "{\"policyNo\":\"POL-2024-TEST-001\",\"description\":\"测试案件 - 车辆碰撞\",\"accidentAt\":\"2024-01-15T14:30:00\",\"channel\":\"WEB\"}" ^
    "%BASE_URL%/api/claims" > claim_response.json

if %errorlevel% neq 0 (
    echo ❌ 创建案件请求失败
    exit /b 1
)

echo ✅ 创建案件请求发送成功，检查响应...
type claim_response.json

echo.
echo 🏁 测试完成

del login_response.json claim_response.json 2>nul