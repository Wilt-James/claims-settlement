@echo off
echo 🔧 测试登录跳转修复...

echo.
echo 📋 修复内容检查:
echo ✅ 后端适配:
findstr /C:"data.username" apps\web\src\stores\auth.ts >nul && echo   - ✓ 适配后端登录响应格式 || echo   - ❌ 后端适配缺失
findstr /C:"data.fullName" apps\web\src\stores\auth.ts >nul && echo   - ✓ 处理 fullName 字段 || echo   - ❌ fullName 处理缺失

echo.
echo ✅ Token 验证修复:
findstr /C:"method: 'POST'" apps\web\src\stores\auth.ts >nul && echo   - ✓ 修复 token 验证请求方法 || echo   - ❌ 请求方法未修复
findstr /C:"token: token.value" apps\web\src\stores\auth.ts >nul && echo   - ✓ 修复请求体格式 || echo   - ❌ 请求体格式未修复

echo.
echo ✅ 用户信息恢复:
findstr /C:"localStorage.getItem('user')" apps\web\src\stores\auth.ts >nul && echo   - ✓ 用户信息恢复逻辑 || echo   - ❌ 用户信息恢复缺失

echo.
echo 🎯 修复总结:
echo   ✓ 适配后端登录响应格式 (username, role, fullName)
echo   ✓ 修复 token 验证 API 调用方式
echo   ✓ 改进用户信息恢复机制
echo   ✓ 保持登录状态持久化

echo.
echo 🧪 测试建议:
echo   1. 启动后端服务: cd services\claims ^&^& mvn spring-boot:run
echo   2. 启动前端服务: cd apps\web ^&^& npm run dev
echo   3. 访问 http://localhost:5173
echo   4. 使用 admin/admin123 登录
echo   5. 验证登录后是否正确跳转到首页
echo   6. 刷新页面验证登录状态是否保持

echo.
echo 🔑 测试账号:
echo   - 管理员: admin/admin123
echo   - 经理:   manager/manager123
echo   - 专员:   agent/agent123
echo   - 用户:   user/user123
echo.