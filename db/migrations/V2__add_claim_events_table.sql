-- 创建索赔事件表
CREATE TABLE IF NOT EXISTS claim_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload JSONB,
    operator VARCHAR(64),
    ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (claim_id) REFERENCES claims(id) ON DELETE CASCADE
);

-- 创建索引以提高查询性能
CREATE INDEX IF NOT EXISTS idx_claim_events_claim_id ON claim_events(claim_id);
CREATE INDEX IF NOT EXISTS idx_claim_events_ts ON claim_events(ts);
CREATE INDEX IF NOT EXISTS idx_claim_events_type ON claim_events(event_type);

-- 为 payload 字段创建 GIN 索引以支持 JSON 查询
CREATE INDEX IF NOT EXISTS idx_claim_events_payload ON claim_events USING GIN (payload);