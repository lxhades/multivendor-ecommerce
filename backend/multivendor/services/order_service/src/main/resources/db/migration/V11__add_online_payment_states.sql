ALTER TABLE public.checkouts DROP CONSTRAINT ck_checkouts_status;
ALTER TABLE public.checkouts ADD CONSTRAINT ck_checkouts_status
    CHECK (status IN ('PENDING','PROCESSING','AWAITING_PAYMENT','COMPLETED','FAILED','EXPIRED'));

ALTER TABLE public.orders DROP CONSTRAINT ck_orders_payment_status;
ALTER TABLE public.orders ADD CONSTRAINT ck_orders_payment_status
    CHECK (payment_status IN ('UNPAID','PENDING','PAID','FAILED','REFUND_PENDING','REFUNDED'));
