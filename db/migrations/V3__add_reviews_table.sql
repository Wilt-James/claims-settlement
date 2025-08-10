-- 添加审核表
CREATE TABLE reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL UNIQUE,
    approved BOOLEAN NOT NULL,
    reviewer VARCHAR(64),
    ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    
    CONSTRAINT fk_reviews_claim_id 
        FOREIGN KEY (claim_id) 
        REFERENCES claims(id) 
        ON DELETE CASCADE
);

-- 创建索引
CREATE INDEX idx_reviews_claim_id ON reviews(claim_id);
CREATE INDEX idx_reviews_ts ON reviews(ts);