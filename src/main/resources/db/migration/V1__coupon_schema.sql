CREATE TABLE coupon (
    id UUID PRIMARY KEY,
    code VARCHAR(100) NOT NULL,
    normalized_code VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    max_uses INTEGER NOT NULL CHECK (max_uses > 0),
    used_count INTEGER NOT NULL DEFAULT 0,
    country_code VARCHAR(2) NOT NULL,
    CONSTRAINT chk_coupon_normalized_code_unique UNIQUE (normalized_code),
    CONSTRAINT chk_coupon_used_count_limit CHECK (used_count <= max_uses)
);

CREATE TABLE coupon_redemption (
    id UUID PRIMARY KEY,
    coupon_id UUID NOT NULL REFERENCES coupon(id),
    user_id VARCHAR(128) NOT NULL,
    redeemed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    CONSTRAINT uq_coupon_user UNIQUE (coupon_id, user_id)
);

CREATE INDEX idx_redemption_coupon ON coupon_redemption(coupon_id);
