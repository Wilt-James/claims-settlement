-- 索赔结算系统数据库初始化脚本

-- 用户表
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(64) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'AGENT', 'USER')),
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED')),
    email VARCHAR(100),
    phone VARCHAR(20),
    full_name VARCHAR(100),
    department VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 索赔案件表
CREATE TABLE claims (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_no VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL CHECK (channel IN ('ONLINE', 'PHONE', 'AGENT', 'MOBILE')),
    status VARCHAR(30) NOT NULL DEFAULT 'NEW' CHECK (status IN (
        'NEW', 'SUBMITTED', 'UNDER_REVIEW', 'UNDER_MANUAL_REVIEW', 
        'MATERIALS_PENDING', 'FRAUD_REVIEW', 'APPROVED', 'REJECTED', 'PAID'
    )),
    description TEXT,
    accident_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 索赔附件表
CREATE TABLE claim_attachments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(id) ON DELETE CASCADE,
    filename VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    content_type VARCHAR(100),
    type VARCHAR(50),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 索赔事件表
CREATE TABLE claim_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    event_data JSONB,
    operator VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 定损评估表
CREATE TABLE claim_assessments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(id) ON DELETE CASCADE,
    amount DECIMAL(15,2) NOT NULL,
    assessor VARCHAR(100) NOT NULL,
    notes TEXT,
    ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 欺诈标记表
CREATE TABLE fraud_flags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES claims(id) ON DELETE CASCADE,
    score DECIMAL(5,2) NOT NULL,
    level VARCHAR(20) NOT NULL CHECK (level IN ('NONE', 'LOW', 'MEDIUM', 'HIGH', 'CONFIRMED')),
    reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_claims_policy_no ON claims(policy_no);
CREATE INDEX idx_claims_status ON claims(status);
CREATE INDEX idx_claims_created_at ON claims(created_at);
CREATE INDEX idx_claim_events_claim_id ON claim_events(claim_id);
CREATE INDEX idx_claim_events_type ON claim_events(event_type);
CREATE INDEX idx_claim_attachments_claim_id ON claim_attachments(claim_id);
CREATE INDEX idx_fraud_flags_claim_id ON fraud_flags(claim_id);
CREATE INDEX idx_fraud_flags_level ON fraud_flags(level);

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_claims_updated_at 
    BEFORE UPDATE ON claims 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- 插入默认用户数据
INSERT INTO users (username, password_hash, role, email, full_name) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtKSjzKIUBYfvOy', 'ADMIN', 'admin@claims.com', '系统管理员'),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtKSjzKIUBYfvOy', 'MANAGER', 'manager@claims.com', '业务经理'),
('agent', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtKSjzKIUBYfvOy', 'AGENT', 'agent@claims.com', '理赔专员'),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtKSjzKIUBYfvOy', 'USER', 'user@claims.com', '测试用户');

-- 注释：所有默认用户的密码都是对应的用户名 + "123"
-- admin/admin123, manager/manager123, agent/agent123, user/user123