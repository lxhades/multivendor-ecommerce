-- Hồ sơ cá nhân và xác thực email.
ALTER TABLE public.users ADD COLUMN full_name varchar(100);
ALTER TABLE public.users ADD COLUMN avatar_url varchar(500);

-- Tài khoản đã có trước migration này (kể cả seed) coi như đã xác thực;
-- tài khoản đăng ký mới mặc định chưa xác thực.
ALTER TABLE public.users ADD COLUMN email_verified boolean NOT NULL DEFAULT TRUE;
ALTER TABLE public.users ALTER COLUMN email_verified SET DEFAULT FALSE;

COMMENT ON COLUMN public.users.full_name IS 'Tên hiển thị do người dùng tự nhập.';
COMMENT ON COLUMN public.users.avatar_url IS 'URL ảnh đại diện (ảnh tải lên qua media của product_service).';
COMMENT ON COLUMN public.users.email_verified IS 'Đã xác thực email bằng OTP.';
