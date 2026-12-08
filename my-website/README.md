# Frontend

React 19, Vite, Tailwind CSS 4, React Router, Axios. Cần Node.js 20.19+ hoặc 22.12+.

## Lệnh

```bash
npm ci            # cài dependency
npm run dev       # chạy tại http://localhost:3000
npm run build     # build ra dist/
npm run preview   # xem thử bản build
npm run lint      # kiểm tra mã
```

## Kết nối backend

Cần backend chạy trước (xem [README gốc](../README.md)). Không cần file `.env`:

- Khi `npm run dev`, API được gọi tới Kong `http://localhost:8000`.
- Bản build gọi cùng địa chỉ với trang web, nên cần reverse proxy chuyển API tới Kong.

## Cấu trúc `src/`

```
api/          Hàm gọi backend, theo từng nhóm
components/   Thành phần giao diện theo tính năng; ui/ là thành phần cơ bản
pages/        Trang theo route (account, admin, seller, cart, order, payment...)
lib/          Tiện ích
App.jsx       Khai báo route
index.css     Màu, font và style toàn cục
```

Quy ước giao diện: [src/docs/UI-GUIDE.md](src/docs/UI-GUIDE.md). Đổi màu tại `index.css`, không viết cứng ở từng trang.
