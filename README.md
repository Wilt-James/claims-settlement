# 🏥 索赔结算系统

一个完整的保险理赔结算系统，支持从案件创建到支付结算的全流程管理。

## 🚀 快速开始

### 开发环境

```bash
# 启动开发环境
chmod +x start-dev.sh
./start-dev.sh

# 停止开发环境
./stop-dev.sh
```

### 生产环境

```bash
# 部署生产环境
chmod +x deploy.sh
./deploy.sh

# 清理重新部署
./deploy.sh --clean
```

### 功能测试

```bash
# 完整业务流程测试
chmod +x test-complete-flow.sh
./test-complete-flow.sh
```

## 📋 系统架构

### 技术栈

**后端**
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL / H2
- Redis (缓存/限流)
- Maven

**前端**
- Vue 3 + TypeScript
- Pinia (状态管理)
- Element Plus UI
- Vite 构建工具

**部署**
- Docker + Docker Compose
- Nginx (反向代理)
- Prometheus + Grafana (监控)

### 核心功能模块

#### 🏗️ 基础功能
- ✅ 索赔案件管理 (CRUD)
- ✅ 附件上传与管理
- ✅ 定损评估流程
- ✅ 案件审核流程
- ✅ 事件追踪记录

#### 🧠 业务逻辑
- ✅ **规则引擎** - 保单有效性、事故时间合规性
- ✅ **欺诈检测** - 基于历史数据的风险评分
- ✅ **支付模拟器** - 银行转账/第三方支付
- ✅ **通知模拟器** - 短信/微信推送模板

#### 🔒 非功能特性
- ✅ **JWT 鉴权** - 用户登录、角色权限
- ✅ **幂等性保护** - 防止重复操作
- ✅ **接口限流** - 基于用户/IP的请求限制
- ✅ **全局异常处理** - 统一错误响应
- ✅ **单元测试** - 核心业务逻辑覆盖

#### 🚀 生产特性
- ✅ **Docker 化部署** - 多阶段构建优化
- ✅ **数据库迁移** - PostgreSQL 生产配置
- ✅ **监控告警** - Prometheus + Grafana
- ✅ **健康检查** - 服务可用性监控
- ✅ **日志管理** - 结构化日志输出

## 🔗 API 接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/validate` - Token 验证

### 索赔管理
- `POST /api/claims` - 创建案件
- `GET /api/claims/{id}` - 查询案件详情
- `GET /api/claims` - 查询案件列表
- `GET /api/claims/policy/{policyNo}` - 按保单查询
- `POST /api/claims/{id}/attachments` - 上传附件
- `POST /api/claims/{id}/assess` - 定损评估
- `POST /api/claims/{id}/review` - 案件审核

### 业务引擎
- `POST /api/claims/{id}/validate` - 规则验证
- `POST /api/claims/{id}/fraud-check` - 欺诈检测
- `POST /api/rules/validate` - 独立规则验证
- `POST /api/fraud/evaluate` - 独立欺诈评估

### 支付结算
- `POST /api/payments` - 发起支付
- `GET /api/payments/{id}/status` - 查询支付状态
- `GET /api/payments/{claimId}/receipt` - 下载电子回单

### 通知推送
- `POST /api/notifications/send` - 发送通知

## 🏠 服务访问

| 服务 | 开发环境 | 生产环境 | 说明 |
|------|----------|----------|------|
| 前端应用 | http://localhost:5173 | http://localhost | Vue.js SPA |
| 后端API | http://localhost:8080 | http://localhost:8080 | Spring Boot |
| H2控制台 | http://localhost:8080/h2-console | - | 开发数据库 |
| Grafana | - | http://localhost:3000 | 监控面板 |
| Prometheus | - | http://localhost:9090 | 指标收集 |

## 👥 默认用户

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | ADMIN | 系统管理员 |
| manager | manager123 | MANAGER | 业务经理 |
| agent | agent123 | AGENT | 理赔专员 |
| user | user123 | USER | 普通用户 |

## 🧪 测试用例

### 规则引擎测试
```bash
# 有效案件
curl -X POST http://localhost:8080/api/rules/validate \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "123e4567-e89b-12d3-a456-426614174000",
    "policyNo": "POL-2024-001",
    "accidentAt": "2024-01-15T14:30:00",
    "materials": ["ACCIDENT_PHOTO", "POLICE_REPORT"]
  }'

# 无效保单格式
curl -X POST http://localhost:8080/api/rules/validate \
  -H "Content-Type: application/json" \
  -d '{
    "policyNo": "INVALID-FORMAT",
    "accidentAt": "2024-01-15T14:30:00"
  }'
```

### 欺诈检测测试
```bash
# 正常案件
curl -X POST http://localhost:8080/api/fraud/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "claimId": "123e4567-e89b-12d3-a456-426614174000",
    "policyNo": "POL-2024-001",
    "estimatedAmount": 5000.0,
    "description": "正常的事故描述"
  }'

# 高风险案件
curl -X POST http://localhost:8080/api/fraud/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "policyNo": "POL-2024-001",
    "estimatedAmount": 200000.0,
    "description": "完全损坏",
    "accidentAt": "2024-01-15T23:30:00"
  }'
```

## 📊 监控指标

系统提供以下监控指标：

- **业务指标**: 案件创建数、审核通过率、支付成功率
- **性能指标**: 响应时间、吞吐量、错误率
- **系统指标**: CPU、内存、磁盘、网络
- **安全指标**: 登录失败次数、限流触发次数

## 🔧 配置说明

### 环境变量

参考 `env.example` 文件配置生产环境变量。

### 数据库配置

- **开发**: H2 内存数据库
- **生产**: PostgreSQL 15+

### 缓存配置

- **开发**: 内存缓存
- **生产**: Redis 7+

## 🚨 故障排查

### 常见问题

1. **后端启动失败**
   ```bash
   # 检查日志
   docker-compose logs backend
   
   # 检查数据库连接
   docker-compose exec postgres pg_isready
   ```

2. **前端无法访问后端**
   ```bash
   # 检查网络连接
   docker-compose exec frontend curl backend:8080/actuator/health
   ```

3. **JWT 认证失败**
   ```bash
   # 检查 JWT 密钥配置
   echo $JWT_SECRET
   ```

### 日志查看

```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f backend
docker-compose logs -f frontend
```

## 📈 性能优化

### 数据库优化
- 已创建必要索引
- 连接池配置
- 查询优化

### 缓存策略
- Redis 分布式缓存
- 幂等性缓存
- 限流计数缓存

### 容器优化
- 多阶段构建减少镜像大小
- 非 root 用户运行
- 健康检查配置
- JVM 参数优化

## 🔐 安全特性

- JWT Token 认证
- 角色权限控制
- 接口限流保护
- 输入参数验证
- SQL 注入防护
- XSS 防护头

## 📝 开发指南

### 添加新功能

1. 创建领域模型 (`domain/`)
2. 实现数据访问 (`repository/`)
3. 编写业务逻辑 (`service/`)
4. 创建 REST 接口 (`api/`)
5. 编写单元测试 (`test/`)

### 代码规范

- 使用 Lombok 减少样板代码
- 统一异常处理
- 日志记录规范
- 事务管理

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交代码变更
4. 创建 Pull Request

## 📄 许可证

MIT License