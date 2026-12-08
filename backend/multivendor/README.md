# Backend

Spring Boot 4.1, Java 17, Maven multi-module: `common` và 7 service. Cách chạy cả hệ thống xem [README gốc](../../README.md).

## Các service

| Service | Cổng | Database (cổng) | Kiến trúc | Vai trò |
| --- | --- | --- | --- | --- |
| `auth_service` | 8081 | `auth_db` (5432) | Hexagonal + DDD | Tài khoản, JWT, email |
| `product_service` | 8082 | `product_db` (5433) | Hexagonal + DDD | Shop, danh mục, sản phẩm, ảnh |
| `order_service` | 8084 | `order_db` (5435) | Hexagonal + DDD | Đặt hàng, đơn, đánh giá, báo cáo; điều phối saga |
| `inventory-service` | 8085 | `inventory_db` (5434) | Hexagonal + DDD | Tồn kho, giữ và nhả hàng |
| `shipping-service` | 8086 | `shipping_db` (5436) | MVC | Vận chuyển (mô phỏng) |
| `chat-service` | 8087 | `chat_db` (5437) | MVC | Nhắn tin, trợ lý AI |
| `payment-service` | 8088 | `payment_db` (5438) | Hexagonal + DDD | Thanh toán online, hoàn tiền |

Hạ tầng: Redis `6379`, Kafka `9092`, Kong `8000`. Kafka UI (`9091`) bật bằng profile `tools`.

## Kiến trúc trong service

Các service Hexagonal + DDD chia ba lớp, phụ thuộc hướng vào trong:

```
adapter (web, message, persistence)  →  application (use case, port)  →  domain
```

`domain` không phụ thuộc framework. Hai service nhỏ (`shipping`, `chat`) dùng MVC phân lớp thông thường.

## Kafka

| Topic | Nội dung |
| --- | --- |
| `inventory.reserve.requested.v1`, `inventory.release.requested.v1` | Yêu cầu giữ, nhả hàng |
| `inventory.reservation.result.v1` | Kết quả giữ hàng |
| `payment.command.v1`, `payment.result.v1` | Yêu cầu thu/hoàn tiền và kết quả |
| `order.shipped.v1`, `shipping.status.v1` | Bàn giao vận chuyển và trạng thái giao |
| `order.delivered.v1` | Đơn đã giao |
| `product.inventory-init.v1` | Khởi tạo tồn kho cho sản phẩm |
| `settlement.paid.v1` | Đã đối soát với người bán |

Sự kiện gửi đi được ghi vào bảng **outbox** cùng transaction với dữ liệu; sự kiện nhận vào qua **inbox** để không xử lý trùng.

## Luồng đặt hàng

```mermaid
sequenceDiagram
    participant K as Khách
    participant O as order
    participant I as inventory
    participant P as payment
    K->>O: Đặt hàng
    O->>I: Giữ hàng (Kafka)
    I-->>O: Kết quả
    alt COD
        O-->>K: Đơn được xác nhận
    else Thanh toán online
        O->>P: Yêu cầu thu tiền (Kafka)
        K->>P: Thanh toán ở cổng giả lập
        P-->>O: Thành công (Kafka)
    end
```

Không giữ được hàng thì đặt hàng thất bại. Quá hạn thanh toán thì hủy đơn và nhả hàng. Hủy đơn đã trả (chưa giao) tạo yêu cầu hoàn tiền để quản trị viên xử lý.

## Database

Flyway quản lý schema: `src/main/resources/db/migration`; dữ liệu mẫu ở `db/seed`. Không sửa migration đã chạy; thêm file mới với số phiên bản kế tiếp.

## Build và kiểm tra

Chạy tại thư mục này (Windows PowerShell dùng `.\mvnw`):

```bash
./mvnw clean package -DskipTests                       # build tất cả
./mvnw -pl services/order_service -am package          # build một service
./mvnw -pl services/order_service,services/payment-service -am test   # kiểm tra kiến trúc
```

## Cổng API

Kong chạy không database, đọc cấu hình lúc khởi động:

| File | Dùng khi |
| --- | --- |
| `kong-gateway/config/kong.yml` | Service chạy bằng IDE |
| `kong-gateway/config/kong.docker.yml` | Service chạy trong Docker |

Thêm hoặc đổi route thì sửa **cả hai** file rồi khởi động lại Kong.
