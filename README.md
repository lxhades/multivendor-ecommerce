# ShopHub – Sàn thương mại điện tử đa người bán

Đồ án chuyên ngành. Nhiều người bán mở gian hàng trên cùng một sàn; khách mua hàng từ nhiều shop trong một lần đặt. Backend theo kiến trúc microservice, frontend là ứng dụng React.

## Chức năng

| Vai trò | Chức năng |
| --- | --- |
| Khách mua | Đăng ký (xác thực email OTP), đăng nhập, đăng nhập Google; tìm kiếm và xem sản phẩm, top bán chạy trong tuần; giỏ hàng, đặt hàng nhiều shop; thanh toán khi nhận hàng (COD) hoặc online; theo dõi, hủy đơn, đánh giá; sổ địa chỉ; nhắn tin với người bán; hỏi đáp với trợ lý AI |
| Người bán | Đăng ký mở shop; quản lý sản phẩm, biến thể, ảnh; quản lý tồn kho và lịch sử xuất nhập; xử lý đơn hàng; báo cáo doanh thu |
| Quản trị | Duyệt shop và sản phẩm; quản lý người dùng, danh mục, đơn hàng; doanh thu, đối soát với người bán; xác nhận hoàn tiền |

> Thanh toán online hiện dùng **cổng giả lập**, không trừ tiền thật. Chưa tích hợp VNPAY hay ATM.

## Kiến trúc

```mermaid
flowchart LR
    web["Frontend<br/>React + Vite :3000"] --> kong["Kong API Gateway :8000"]
    kong --> auth["auth :8081"]
    kong --> product["product :8082"]
    kong --> order["order :8084"]
    kong --> inventory["inventory :8085"]
    kong --> shipping["shipping :8086"]
    kong --> chat["chat :8087"]
    kong --> payment["payment :8088"]
    order <--> kafka[("Kafka")]
    inventory <--> kafka
    payment <--> kafka
    shipping <--> kafka
    product <--> kafka
    kafka --> auth
    order -. HTTP đọc .-> product
    inventory -. HTTP đọc .-> product
    chat -. HTTP đọc .-> product
    chat -. HTTP đọc .-> inventory
```

- Mỗi service có **database PostgreSQL riêng**.
- Thay đổi dữ liệu giữa các service đi qua **Kafka** (Saga, outbox/inbox); HTTP giữa các service chỉ dùng để đọc.
- Chi tiết: [backend/multivendor/README.md](backend/multivendor/README.md).

## Công nghệ

| Phần | Công nghệ |
| --- | --- |
| Backend | Java 17, Spring Boot 4.1, Spring Security (JWT), JPA, Flyway, Maven multi-module |
| Hạ tầng | PostgreSQL 16, Redis 7, Apache Kafka, Kong 3.9, Docker Compose |
| Frontend | React 19, Vite, Tailwind CSS 4, React Router, Axios |
| AI | Google Gemini |

## Chạy dự án

### Yêu cầu

- Docker Desktop (nên cấp đủ RAM, hệ thống chạy khá nhiều container)
- Node.js 20.19+ hoặc 22.12+
- JDK 17 (chỉ cần khi chạy service bằng IDE)

### 1. Cấu hình

```bash
git clone https://github.com/lxhades/multivendor-ecommerce.git
cd multivendor-ecommerce/backend/multivendor
cp .env.example .env
```

| Biến | Dùng để |
| --- | --- |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gửi email OTP |
| `AUTH_EMAIL_VERIFICATION_REQUIRED` | Đặt `false` nếu không cấu hình email |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Đăng nhập Google |
| `GEMINI_API_KEY` | Trợ lý AI |
| `REDIS_PASSWORD` | Mật khẩu Redis |
| `PAYMENT_MOCK_ENABLED` | Bật cổng thanh toán giả lập |

Không commit file `.env`.

### 2. Backend

Chọn **một** trong hai cách, chạy tại `backend/multivendor`.

**Cách A – toàn bộ trong Docker:**

```bash
docker compose -f docker-compose.yml -f docker-compose.apps.yml --profile apps up -d --build --remove-orphans --wait --wait-timeout 300
```

**Cách B – hạ tầng trong Docker, service chạy bằng IDE:**

```bash
docker compose -f docker-compose.infrastructure.yml up -d --build --wait --wait-timeout 300
```

Sau đó chạy các lớp `*Application` của từng service (auth trước, vì service khác lấy khóa JWT từ nó). Khi chạy bằng IDE, file `backend/multivendor/.env` không tự được nạp: `auth`, `chat`, `payment` đọc file `.env` trong **thư mục làm việc của chính service**.

### 3. Frontend

```bash
cd my-website
npm ci
npm run dev
```

Mở <http://localhost:3000>.

## Tài khoản dùng thử

Được tạo sẵn bởi dữ liệu mẫu, **chỉ dùng để chạy thử**.

| Vai trò | Email | Mật khẩu |
| --- | --- | --- |
| Quản trị | `quan.tri@example.com` | `ducanhnguyen` |
| Người bán | `quang.huy@example.com` | `ducanhnguyen` |

## Lỗi thường gặp

| Hiện tượng | Cách xử lý |
| --- | --- |
| 502 hoặc không gọi được API | Kong hay bị tắt do thiếu RAM: `docker restart ecommerce-kong` |
| 503 khi service chạy bằng IDE | Kong đang giữ cấu hình của cách A. Tạo lại: `docker compose -f docker-compose.infrastructure.yml up -d --no-deps --force-recreate kong` |
| `chat-service` không khởi động | Thiếu `GEMINI_API_KEY` |
| Đăng ký không nhận được OTP | Cấu hình email, hoặc đặt `AUTH_EMAIL_VERIFICATION_REQUIRED=false` |

## Cấu trúc thư mục

```
backend/multivendor/
  common/            Mã dùng chung (mã lỗi, response)
  services/          7 microservice
  kong-gateway/      Cấu hình API gateway
  docker/            Khởi tạo Kafka topic
  docs/              Tài liệu API, Postman collection
my-website/          Frontend React
```

## Tài liệu

- [API cho frontend](backend/multivendor/docs/API-FRONTEND.md)
- [Postman collection](backend/multivendor/docs/postman/Multivendor.postman_collection.json)
- [Backend](backend/multivendor/README.md) · [Frontend](my-website/README.md)

## Hạn chế hiện tại

- Chưa có cổng thanh toán thật; hoàn tiền do quản trị viên chuyển ngoài hệ thống rồi xác nhận.
- Kiểm thử tự động chỉ còn kiểm tra kiến trúc ở `order_service` và `payment-service`.
- Cấu hình hiện tại dành cho môi trường phát triển, chưa sẵn sàng chạy thật.
