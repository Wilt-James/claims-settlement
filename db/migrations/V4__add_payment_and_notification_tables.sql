-- 添加支付记录和通知历史表

-- 支付记录表
CREATE TABLE payment_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id UUID NOT NULL UNIQUE,
    claim_id UUID NOT NULL REFERENCES claims(id) ON DELETE CASCADE,
    amount DECIMAL(15,2) NOT NULL,
    method VARCHAR(50) NOT NULL CHECK (method IN ('BANK_TRANSFER', 'ALIPAY', 'WECHAT_PAY')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED')),
    transfer_ref VARCHAR(100),
    message TEXT,
    processed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 通知历史表
CREATE TABLE notification_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    notification_id UUID NOT NULL UNIQUE,
    claim_id UUID REFERENCES claims(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL CHECK (type IN ('EMAIL', 'SMS', 'PUSH', 'SYSTEM')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'SENT', 'FAILED', 'DELIVERED')),
    recipient VARCHAR(255) NOT NULL,
    subject VARCHAR(500),
    content TEXT NOT NULL,
    template_id VARCHAR(100),
    error_message TEXT,
    sent_at TIMESTAMP,
    delivered_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_payment_records_claim_id ON payment_records(claim_id);
CREATE INDEX idx_payment_records_payment_id ON payment_records(payment_id);
CREATE INDEX idx_payment_records_status ON payment_records(status);
CREATE INDEX idx_payment_records_created_at ON payment_records(created_at);

CREATE INDEX idx_notification_history_claim_id ON notification_history(claim_id);
CREATE INDEX idx_notification_history_notification_id ON notification_history(notification_id);
CREATE INDEX idx_notification_history_type ON notification_history(type);
CREATE INDEX idx_notification_history_status ON notification_history(status);
CREATE INDEX idx_notification_history_created_at ON notification_history(created_at);

-- 创建更新时间触发器
CREATE TRIGGER update_payment_records_updated_at 
    BEFORE UPDATE ON payment_records 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_notification_history_updated_at 
    BEFORE UPDATE ON notification_history 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- 插入一些示例数据
INSERT INTO payment_records (payment_id, claim_id, amount, method, status, transfer_ref, message, processed_at) 
SELECT 
    gen_random_uuid(),
    id,
    5000.00,
    'BANK_TRANSFER',
    'SUCCESS',
    'BT' || extract(epoch from now())::bigint,
    '支付成功',
    now() - interval '1 day'
FROM claims 
WHERE status = 'PAID' 
LIMIT 3;

INSERT INTO notification_history (notification_id, claim_id, type, status, recipient, subject, content, sent_at, delivered_at)
SELECT 
    gen_random_uuid(),
    id,
    'EMAIL',
    'DELIVERED',
    'user@example.com',
    '理赔案件状态更新通知',
    '您的理赔案件 ' || policy_no || ' 状态已更新为：' || status,
    now() - interval '2 hours',
    now() - interval '1 hour'
FROM claims 
LIMIT 5;