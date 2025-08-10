# 工具和文档目录

本目录包含了项目开发过程中使用的各种工具、脚本和文档报告。

## 📁 目录结构

### 🧪 test-scripts/ - 测试脚本
包含各种测试脚本，用于验证系统功能：
- `test-*.bat` - Windows批处理测试脚本
- `test-*.sh` - Linux/Mac shell测试脚本
- `start-test.bat` - 启动测试的主脚本

### 🔧 debug-tools/ - 调试工具
包含调试和诊断工具：
- `debug-refresh.html` - 刷新功能调试页面
- `test-api.html` - API测试页面
- `test-payment-fix.html` - 支付记录修复测试页面

### 🛠️ fix-scripts/ - 修复脚本
包含各种问题修复脚本：
- `fix-backend.sh` - 后端修复脚本
- `fix-frontend.sh` - 前端修复脚本

### 🚀 deployment-scripts/ - 部署脚本
包含项目部署和启动脚本：
- `start-*.sh` - 各种启动脚本
- `stop-*.sh` - 停止脚本
- `deploy.sh` - 部署脚本
- `quick-start.sh` - 快速启动脚本

### 📋 reports/ - 报告文档
包含开发过程中的各种报告和文档：
- `支付UUID错误修复报告.md` - 支付UUID问题修复报告
- `支付和通知系统问题修复报告.md` - 支付和通知系统问题修复报告
- `后端编译错误修复报告.md` - 后端编译错误修复报告
- `支付管理和通知系统完成报告.md` - 功能完成报告
- `功能完成情况检查报告.md` - 功能检查报告
- `frontend-fix-report.md` - 前端修复报告
- `frontend-test-report.md` - 前端测试报告

## 🎯 使用说明

### 测试系统功能
1. 进入 `test-scripts/` 目录
2. 运行相应的测试脚本
3. 查看测试结果

### 调试问题
1. 进入 `debug-tools/` 目录
2. 在浏览器中打开相应的HTML调试页面
3. 按照页面说明进行调试

### 部署系统
1. 进入 `deployment-scripts/` 目录
2. 运行 `quick-start.sh` 快速启动
3. 或者根据需要运行特定的启动脚本

### 查看报告
1. 进入 `reports/` 目录
2. 查看相关的修复报告和功能文档

## 📝 维护说明

- 新增的测试脚本请放入 `test-scripts/` 目录
- 调试工具请放入 `debug-tools/` 目录
- 修复脚本请放入 `fix-scripts/` 目录
- 部署相关脚本请放入 `deployment-scripts/` 目录
- 开发报告和文档请放入 `reports/` 目录

## 🔗 相关链接

- [项目主README](../README.md)
- [API文档](../contracts/)
- [数据库迁移](../db/migrations/)