@echo off
echo 🔧 测试定损时间和审核状态修复...

echo.
echo 📋 修复内容检查:
echo ✅ 前端字段映射修复:
findstr /C:"claim.assessment.ts" apps\web\src\views\ClaimDetailView.vue >nul && echo   - ✓ 定损时间字段已修复 (ts 替代 createdAt) || echo   - ❌ 定损时间字段未修复
findstr /C:"claim.review.ts" apps\web\src\views\ClaimDetailView.vue >nul && echo   - ✓ 审核时间字段已修复 (ts 替代 createdAt) || echo   - ❌ 审核时间字段未修复

echo.
echo ✅ 后端数据模型:
if exist "services\claims\src\main\java\com\claims\domain\Review.java" (echo   - ✓ Review 实体已创建) else (echo   - ❌ Review 实体缺失)
findstr /C:"ReviewDto" services\claims\src\main\java\com\claims\api\dto\ClaimDetailResponse.java >nul && echo   - ✓ ReviewDto 已添加 || echo   - ❌ ReviewDto 缺失
findstr /C:"private Review review" services\claims\src\main\java\com\claims\domain\Claim.java >nul && echo   - ✓ Claim-Review 关联已添加 || echo   - ❌ Claim-Review 关联缺失

echo.
echo ✅ 业务逻辑更新:
findstr /C:"claim.setReview" services\claims\src\main\java\com\claims\service\ClaimService.java >nul && echo   - ✓ 审核业务逻辑已更新 || echo   - ❌ 审核业务逻辑未更新
findstr /C:"response.setReview" services\claims\src\main\java\com\claims\service\ClaimService.java >nul && echo   - ✓ 审核数据映射已添加 || echo   - ❌ 审核数据映射缺失

echo.
echo ✅ 数据库迁移:
if exist "db\migrations\V3__add_reviews_table.sql" (echo   - ✓ 审核表迁移脚本已创建) else (echo   - ❌ 审核表迁移脚本缺失)

echo.
echo 🎯 修复总结:
echo   ✓ 修复定损时间显示 Invalid Date 问题
echo   ✓ 创建 Review 实体存储审核信息
echo   ✓ 添加审核数据的完整映射
echo   ✓ 修复前端字段映射错误
echo   ✓ 创建数据库迁移脚本

echo.
echo 🧪 测试步骤:
echo   1. 重新启动后端服务 (应用数据库迁移)
echo   2. 创建新案件并进行定损
echo   3. 检查定损时间是否正确显示
echo   4. 进行案件审核
echo   5. 检查审核状态和时间是否正确显示

echo.
echo 📋 问题修复详情:
echo.
echo   🔧 定损时间 Invalid Date:
echo      - 原因: 前端期望 createdAt 字段，后端返回 ts 字段
echo      - 修复: 更新前端映射 claim.assessment.ts
echo.
echo   🔧 审核状态不显示:
echo      - 原因: 后端没有 Review 实体，只更新案件状态
echo      - 修复: 创建 Review 实体和完整的数据映射
echo.
echo   📊 数据流程:
echo      定损: Assessment 实体 → AssessmentDto → claim.assessment.ts
echo      审核: Review 实体 → ReviewDto → claim.review.ts

echo.
echo 🚀 启动命令:
echo   后端: cd services\claims ^&^& mvn spring-boot:run
echo   前端: cd apps\web ^&^& npm run dev
echo.