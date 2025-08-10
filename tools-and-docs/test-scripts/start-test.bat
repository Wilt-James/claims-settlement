@echo off
echo 🚀 启动索赔结算系统进行测试...

echo.
echo 📋 启动步骤:
echo   1. 启动后端服务 (Spring Boot)
echo   2. 启动前端服务 (Vue + Vite)
echo   3. 打开浏览器进行测试

echo.
echo 🔧 启动后端服务...
echo 正在启动 Spring Boot 应用...
start "后端服务" cmd /k "cd services\claims && mvn spring-boot:run"

echo.
echo ⏳ 等待后端服务启动 (30秒)...
timeout /t 30 /nobreak

echo.
echo 🎨 启动前端服务...
echo 正在启动 Vue 开发服务器...
start "前端服务" cmd /k "cd apps\web && npm run dev"

echo.
echo ⏳ 等待前端服务启动 (10秒)...
timeout /t 10 /nobreak

echo.
echo 🌐 打开浏览器...
start http://localhost:5173

echo.
echo 🎉 系统启动完成！
echo.
echo 📋 访问地址:
echo   前端应用: http://localhost:5173
echo   后端API:  http://localhost:8080
echo.
echo 🔑 测试账号:
echo   管理员: admin / admin123
echo   经理:   manager / manager123
echo   专员:   agent / agent123
echo   用户:   user / user123
echo.
echo 🧪 测试建议:
echo   1. 使用不同角色登录测试权限控制
echo   2. 创建索赔案件测试基础功能
echo   3. 运行规则验证和欺诈检测
echo   4. 查看详细的验证结果和风险评分
echo.
echo 🛑 停止服务: 关闭对应的命令行窗口
echo.