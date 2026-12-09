import { Link } from "react-router-dom";
import Brand from "./Brand.jsx";

const columns = [
  ["Mua sắm", [["/search", "Tất cả sản phẩm"], ["/shops", "Cửa hàng"], ["/cart", "Giỏ hàng"]]],
  ["Tài khoản", [["/orders", "Đơn hàng của tôi"], ["/profile", "Hồ sơ và địa chỉ"], ["/register", "Đăng ký"]]],
  ["Chính sách", [["/policy", "Mua hàng, đổi trả và bảo mật"]]],
];

export default function Footer() {
  return <footer id="site-footer" className="mt-10 border-t bg-card pb-16 md:pb-0">
    <div className="mx-auto grid max-w-7xl grid-cols-2 gap-x-6 gap-y-4 px-4 py-5 sm:px-6 md:grid-cols-[2fr_1fr_1fr_1fr] lg:px-8">
      <div className="col-span-2 md:col-span-1">
        <Brand />
        <p className="mt-2 max-w-sm text-xs text-muted-foreground">Sàn mua sắm nhiều người bán: mỗi cửa hàng một gian riêng, bạn mua trong một giỏ chung.</p>
      </div>
      {columns.map(([title, links]) => <nav key={title} aria-label={title}>
        <h2 className="text-xs font-bold tracking-wide text-foreground uppercase">{title}</h2>
        <ul className="mt-1">{links.map(([to, text]) => <li key={to}><Link to={to} className="inline-flex min-h-8 items-center text-xs text-muted-foreground hover:text-primary">{text}</Link></li>)}</ul>
      </nav>)}
    </div>
    <p className="mx-auto max-w-7xl border-t px-4 py-3 text-xs text-muted-foreground sm:px-6 lg:px-8">© {new Date().getFullYear()} ShopHub</p>
  </footer>;
}
