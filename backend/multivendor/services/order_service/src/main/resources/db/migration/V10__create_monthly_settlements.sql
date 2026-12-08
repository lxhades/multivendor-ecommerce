-- Quyết toán doanh thu hàng tháng cho shop (ADR 0009). Tiền tính bằng đồng (bigint).
CREATE TABLE public.monthly_settlements (
    id uuid PRIMARY KEY,
    shop_id uuid NOT NULL,
    period varchar(7) NOT NULL,
    order_count integer NOT NULL,
    gross_amount bigint NOT NULL,
    commission_bps integer NOT NULL,
    commission_amount bigint NOT NULL,
    net_amount bigint NOT NULL,
    status varchar(20) NOT NULL,
    seller_id uuid,
    shop_name varchar(200),
    bank_name varchar(100),
    bank_account_number varchar(30),
    bank_account_name varchar(100),
    hold_reason varchar(500),
    reviewed_by uuid,
    reviewed_at timestamptz(6),
    transfer_reference varchar(100),
    paid_by uuid,
    paid_at timestamptz(6),
    created_at timestamptz(6) NOT NULL,
    updated_at timestamptz(6) NOT NULL,
    version bigint NOT NULL DEFAULT 0,
    CONSTRAINT uk_settlements_shop_period UNIQUE (shop_id, period),
    CONSTRAINT ck_settlements_period CHECK (period ~ '^[0-9]{4}-(0[1-9]|1[0-2])$'),
    CONSTRAINT ck_settlements_status CHECK (status IN ('PENDING_REVIEW','APPROVED','ON_HOLD','PAID')),
    CONSTRAINT ck_settlements_amounts CHECK (
        order_count > 0 AND gross_amount > 0 AND commission_bps BETWEEN 0 AND 5000
        AND commission_amount >= 0 AND commission_amount <= gross_amount
        AND net_amount = gross_amount - commission_amount),
    CONSTRAINT ck_settlements_paid CHECK (status <> 'PAID' OR (transfer_reference IS NOT NULL AND paid_at IS NOT NULL)),
    CONSTRAINT ck_settlements_version CHECK (version >= 0)
);
CREATE INDEX idx_settlements_period_status ON public.monthly_settlements (period, status);
CREATE INDEX idx_settlements_shop_period ON public.monthly_settlements (shop_id, period DESC);
COMMENT ON COLUMN public.monthly_settlements.seller_id IS 'Auth UUID chủ shop, chụp lúc admin duyệt (snapshot).';
COMMENT ON COLUMN public.monthly_settlements.bank_account_number IS 'Thông tin ngân hàng chụp lúc admin duyệt để đối chiếu về sau.';

CREATE TABLE public.settlement_items (
    id uuid PRIMARY KEY,
    settlement_id uuid NOT NULL REFERENCES public.monthly_settlements(id) ON DELETE CASCADE,
    order_id uuid NOT NULL,
    amount bigint NOT NULL,
    delivered_at timestamptz(6) NOT NULL,
    -- Mỗi đơn chỉ được quyết toán một lần.
    CONSTRAINT uk_settlement_items_order UNIQUE (order_id),
    CONSTRAINT ck_settlement_items_amount CHECK (amount >= 0)
);
CREATE INDEX idx_settlement_items_settlement ON public.settlement_items (settlement_id, delivered_at);

-- Cấu hình hoa hồng toàn sàn, đúng một dòng.
CREATE TABLE public.settlement_settings (
    id smallint PRIMARY KEY,
    commission_bps integer NOT NULL,
    updated_by uuid,
    updated_at timestamptz(6) NOT NULL,
    CONSTRAINT ck_settlement_settings_single CHECK (id = 1),
    CONSTRAINT ck_settlement_settings_bps CHECK (commission_bps BETWEEN 0 AND 5000)
);
INSERT INTO public.settlement_settings (id, commission_bps, updated_by, updated_at) VALUES (1, 500, NULL, now());

CREATE INDEX IF NOT EXISTS idx_orders_delivered_unsettled ON public.orders (shop_id, updated_at) WHERE order_status = 'DELIVERED';
