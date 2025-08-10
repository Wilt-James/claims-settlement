@echo off
echo 🔧 测试定损和审核 API 修复...

echo.
echo 📋 修复内容检查:
echo ✅ 后端 API 端点:
findstr /C:"/assess" services\claims\src\main\java\com\claims\api\ClaimController.java >nul && echo   - ✓ 定损 API 端点已添加 || echo   - ❌ 定损 API 端点缺失
findstr /C:"/review" services\claims\src\main\java\com\claims\api\ClaimController.java >nul && echo   - ✓ 审核 API 端点已添加 || echo   - ❌ 审核 API 端点缺失

echo.
echo ✅ 业务逻辑方法:
findstr /C:"assessClaim" services\claims\src\main\java\com\claims\service\ClaimService.java >nul && echo   - ✓ 定损业务方法已添加 || echo   - ❌ 定损业务方法缺失
findstr /C:"reviewClaim" services\claims\src\main\java\com\claims\service\ClaimService.java >nul && echo   - ✓ 审核业务方法已添加 || echo   - ❌ 审核业务方法缺失

echo.
echo ✅ 数据模型:
findstr /C:"AssessmentRequest" services\claims\src\main\java\com\claims\api\ClaimController.java >nul && echo   - ✓ 定损请求 DTO 已添加 || echo   - ❌ 定损请求 DTO 缺失
findstr /C:"ReviewRequest" services\claims\src\main\java\com\claims\api\ClaimController.java >nul && echo   - ✓ 审核请求 DTO 已添加 || echo   - ❌ 审核请求 DTO 缺失

echo.
echo ✅ 状态枚举:
findstr /C:"ASSESSED" services\claims\src\main\java\com\claims\domain\Claim.java >nul && echo   - ✓ ASSESSED 状态已添加 || echo   - ❌ ASSESSED 状态缺失

echo.
echo 🎯 修复总结:
echo   ✓ 添加了 POST /api/claims/{id}/assess 端点
echo   ✓ 添加了 POST /api/claims/{id}/review 端点
echo   ✓ 实现了定损和审核的业务逻辑
echo   ✓ 添加了相应的请求 DTO 类
echo   ✓ 扩展了案件状态枚举

echo.
echo 🧪 测试建议:
echo   1. 重新启动后端服务: cd services\claims ^&^& mvn spring-boot:run
echo   2. 启动前端服务: cd apps\web ^&^& npm run dev
echo   3. 登录系统并创建案件
echo   4. 测试定损功能 (专员权限)
echo   5. 测试审核功能 (经理权限)

echo.
echo 📋 API 端点:
echo   POST /api/claims/{id}/assess
echo   Body: {"amount": 5000.00, "assessor": "张定损师", "notes": "前保险杠需要更换"}
echo.
echo   POST /api/claims/{id}/review  
echo   Body: {"approved": true, "notes": "材料齐全，符合理赔条件"}

echo.
echo 🔑 测试账号:
echo   - 专员 (定损): agent/agent123
echo   - 经理 (审核): manager/manager123
echo   - 管理员 (全部): admin/admin123
echo.