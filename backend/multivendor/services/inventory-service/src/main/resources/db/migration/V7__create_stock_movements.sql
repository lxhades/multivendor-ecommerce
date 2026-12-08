-- Lịch sử xuất nhập kho: mỗi lần on_hand hoặc reserved đổi sinh một dòng, ghi cùng transaction với thay đổi tồn.
-- Không có khóa ngoại tới inventories để lịch sử còn nguyên khi tồn kho của biến thể bị xóa.
CREATE TABLE public.stock_movements (
    seq bigint GENERATED ALWAYS AS IDENTITY,
    id uuid NOT NULL,
    inventory_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    product_id uuid NOT NULL,
    shop_id uuid NOT NULL,
    movement_type varchar(20) NOT NULL,
    on_hand_delta bigint NOT NULL,
    reserved_delta bigint NOT NULL,
    on_hand_after bigint NOT NULL,
    reserved_after bigint NOT NULL,
    reference_type varchar(20) NOT NULL,
    reference_id uuid,
    actor_id uuid,
    note varchar(500),
    created_at timestamptz(6) NOT NULL,
    CONSTRAINT pk_stock_movements PRIMARY KEY (id),
    CONSTRAINT uk_stock_movements_seq UNIQUE (seq),
    CONSTRAINT ck_stock_movements_type CHECK (movement_type IN ('INBOUND', 'ADJUSTMENT', 'RESERVE', 'RELEASE', 'OUTBOUND')),
    CONSTRAINT ck_stock_movements_reference CHECK (reference_type IN ('MANUAL', 'ORDER')),
    CONSTRAINT ck_stock_movements_change CHECK (on_hand_delta <> 0 OR reserved_delta <> 0),
    CONSTRAINT ck_stock_movements_after CHECK (on_hand_after >= 0 AND reserved_after >= 0)
);
CREATE INDEX idx_stock_movements_variant ON public.stock_movements (variant_id, seq DESC);
CREATE INDEX idx_stock_movements_shop ON public.stock_movements (shop_id, seq DESC);
COMMENT ON TABLE public.stock_movements IS 'Append-only: lịch sử biến động tồn kho theo biến thể.';
COMMENT ON COLUMN public.stock_movements.on_hand_delta IS 'INBOUND dương, OUTBOUND âm, ADJUSTMENT có dấu, RESERVE/RELEASE bằng 0.';
COMMENT ON COLUMN public.stock_movements.reserved_delta IS 'RESERVE dương; RELEASE và OUTBOUND âm.';
COMMENT ON COLUMN public.stock_movements.actor_id IS 'Auth UUID của người thao tác thủ công; NULL khi hệ thống tự xử lý theo event.';
