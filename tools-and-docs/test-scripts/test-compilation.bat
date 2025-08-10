@echo off
echo 测试编译修复...

cd services\claims

echo 清理项目...
call mvn clean

echo 编译主代码...
call mvn compile
if %errorlevel% neq 0 (
    echo 主代码编译失败！
    exit /b 1
)

echo 编译测试代码...
call mvn test-compile
if %errorlevel% neq 0 (
    echo 测试代码编译失败！
    exit /b 1
)

echo 运行测试...
call mvn test
if %errorlevel% neq 0 (
    echo 测试运行失败！
    exit /b 1
)

echo 编译和测试都成功完成！
cd ..\..