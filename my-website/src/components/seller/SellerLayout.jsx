import { Button } from "@/components/ui/button";
import { Link, Navigate, Outlet, useOutletContext } from "react-router-dom";
import SellerSidebar from "./SellerSidebar.jsx";

const sellerLayoutStyles = {
  page: "mx-auto grid w-full max-w-[96rem] items-start gap-4 px-4 py-4 sm:px-6 lg:grid-cols-[224px_minmax(0,1fr)] lg:gap-8 lg:py-6",
  content: "min-w-0",
};

export default function SellerLayout() {
  const context = useOutletContext();
  const { auth } = context;
  if (auth.checking || auth.signingOut) return <p role="status" className="mx-auto max-w-7xl px-4 py-12 text-sm text-muted-foreground">Đang xác minh tài khoản người bán…</p>;
  if (auth.sessionError) return <div role="alert" className="mx-auto grid max-w-7xl justify-items-start gap-3 px-4 py-12 text-sm">
    <p className="text-destructive">{auth.sessionError}</p>
    <Button variant="outline" type="button" onClick={auth.retry} className="min-h-11 rounded-lg border border-input px-4">Thử lại</Button>
    <Button variant="outline" type="button" onClick={() => void auth.signOut()} className="min-h-11 text-primary underline">Đăng nhập lại</Button>
  </div>;
  if (!auth.user) return <Navigate to="/login" state={{ returnToSeller: true }} replace />;
  if (auth.user.role !== "SELLER") return <section className="mx-auto grid max-w-7xl justify-items-start gap-3 px-4 py-12">
    <h1 className="text-2xl font-bold">Không có quyền truy cập</h1>
    <p className="text-sm text-muted-foreground">Khu vực quản lý cửa hàng dành cho tài khoản người bán.</p>
    <Link to="/" className="inline-flex min-h-11 items-center rounded-lg border border-border bg-card px-4 text-sm font-semibold">Về trang chủ</Link>
  </section>;
  return <div className={sellerLayoutStyles.page}>
    <h1 className="sr-only">Kênh người bán</h1>
    <SellerSidebar />
    <div className={sellerLayoutStyles.content}><Outlet context={context} /></div>
  </div>;
}
