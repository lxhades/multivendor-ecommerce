-- Lý do admin ghi khi duyệt, khóa, cấm hoặc mở lại shop.
ALTER TABLE public.shops ADD COLUMN status_reason varchar(500);
