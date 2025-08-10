// 简单的构建测试脚本
const { execSync } = require('child_process');

console.log('🔧 测试前端编译...');

try {
  console.log('📦 检查依赖...');
  execSync('npm list vue', { stdio: 'pipe' });
  console.log('✅ Vue 依赖正常');

  console.log('🔍 检查 TypeScript 类型...');
  execSync('npx vue-tsc --noEmit', { stdio: 'pipe' });
  console.log('✅ TypeScript 类型检查通过');

  console.log('🎉 前端编译测试通过！');
  console.log('');
  console.log('🚀 可以安全启动开发服务器:');
  console.log('   npm run dev');
  
} catch (error) {
  console.log('❌ 编译测试失败:');
  console.log(error.message);
  process.exit(1);
}