@echo off
echo 正在整理项目文件到 tools-and-docs 文件夹...

REM 移动测试脚本
echo 移动测试脚本...
if exist test-*.bat move test-*.bat tools-and-docs\test-scripts\
if exist test-*.sh move test-*.sh tools-and-docs\test-scripts\
if exist start-test.bat move start-test.bat tools-and-docs\test-scripts\

REM 移动调试工具
echo 移动调试工具...
if exist test-*.html move test-*.html tools-and-docs\debug-tools\
if exist debug-*.html move debug-*.html tools-and-docs\debug-tools\

REM 移动修复脚本
echo 移动修复脚本...
if exist fix-*.sh move fix-*.sh tools-and-docs\fix-scripts\

REM 移动部署脚本
echo 移动部署脚本...
if exist start-*.sh move start-*.sh tools-and-docs\deployment-scripts\
if exist stop-*.sh move stop-*.sh tools-and-docs\deployment-scripts\
if exist deploy.sh move deploy.sh tools-and-docs\deployment-scripts\
if exist quick-start.sh move quick-start.sh tools-and-docs\deployment-scripts\

REM 移动报告文件
echo 移动报告文件...
if exist *报告.md move *报告.md tools-and-docs\reports\
if exist *report.md move *report.md tools-and-docs\reports\

echo 文件整理完成！
pause