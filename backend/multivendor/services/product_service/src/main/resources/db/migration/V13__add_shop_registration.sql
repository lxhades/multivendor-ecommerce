-- Đăng ký gian hàng: hồ sơ kinh doanh và quy trình admin duyệt.
ALTER TABLE public.shops ADD COLUMN owner_name varchar(100);
ALTER TABLE public.shops ADD COLUMN business_license_number varchar(50);
ALTER TABLE public.shops ADD COLUMN license_image_url varchar(500);
ALTER TABLE public.shops ADD COLUMN tax_code varchar(20);
ALTER TABLE public.shops ADD COLUMN bank_name varchar(100);
ALTER TABLE public.shops ADD COLUMN bank_account_number varchar(30);
ALTER TABLE public.shops ADD COLUMN bank_account_name varchar(100);
ALTER TABLE public.shops ADD COLUMN rejection_reason varchar(500);
ALTER TABLE public.shops ADD COLUMN reviewed_by uuid;
ALTER TABLE public.shops ADD COLUMN reviewed_at timestamptz(6);

-- Thêm PENDING (chờ duyệt) và REJECTED (bị từ chối). Shop cũ giữ nguyên trạng thái.
ALTER TABLE public.shops DROP CONSTRAINT ck_shops_status;
ALTER TABLE public.shops ADD CONSTRAINT ck_shops_status
    CHECK (status IN ('PENDING', 'REJECTED', 'ACTIVE', 'SUSPENDED', 'CLOSED', 'BANNED'));

-- Một mã số thuế chỉ thuộc một gian hàng.
CREATE UNIQUE INDEX uk_shops_tax_code ON public.shops (tax_code) WHERE tax_code IS NOT NULL;
-- Lọc theo trạng thái đã dùng được idx_shops_status_created (tạo ở V6).

COMMENT ON COLUMN public.shops.reviewed_by IS 'Auth UUID của admin duyệt hoặc từ chối; không có khóa ngoại liên service.';
COMMENT ON COLUMN public.shops.bank_account_number IS 'Dùng để đối soát và quyết toán cho seller.';
