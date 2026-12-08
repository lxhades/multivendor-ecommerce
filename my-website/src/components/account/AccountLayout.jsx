import { Bell, ClipboardList, MessageCircle, Pencil, Store, UserRound } from "lucide-react";
import { Link, Navigate, NavLink, Outlet, useLocation, useOutletContext } from "react-router-dom";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { useUnreadMessages } from "../chat/useUnreadMessages.js";
import { isMediaUrl } from "../product/productHelpers.js";

const accountPages = [["/profile", "Hồ sơ"], ["/profile/addresses", "Địa chỉ"], ["/profile/password", "Đổi mật khẩu"]];
const accountLayoutStyles = {
  page: "mx-auto grid w-full max-w-7xl grid-cols-1 items-start gap-5 px-4 py-6 sm:px-6 lg:grid-cols-[220px_minmax(0,1fr)] lg:gap-8 lg:px-8",
  item: "flex min-h-11 shrink-0 items-center gap-3 whitespace-nowrap rounded-lg px-3 text-sm font-semibold transition-colors",
  idle: "text-foreground hover:bg-accent hover:text-accent-foreground",
  active: "bg-accent text-primary",
};
const linkClass = ({ isActive }) => cn(accountLayoutStyles.item, isActive ? accountLayoutStyles.active : accountLayoutStyles.idle);

export default function AccountLayout() {
  const context = useOutletContext();
  const { pathname } = useLocation();
  const { auth } = context;
  const { buyer: unread } = useUnreadMessages(Boolean(auth.user) && auth.user.role !== "ADMIN");
  if (auth.checking || auth.signingOut) return <p role="status" className="mx-auto max-w-7xl px-4 py-12 text-sm text-muted-foreground">Đang xác minh tài khoản…</p>;
  if (auth.sessionError) return <div role="alert" className="mx-auto grid max-w-7xl justify-items-start gap-3 px-4 py-12 text-sm">
    <p className="text-destructive">{auth.sessionError}</p>
    <Button variant="outline" type="button" onClick={auth.retry}>Thử lại</Button>
    <Button variant="ghost" type="button" onClick={() => void auth.signOut()}>Đăng nhập lại</Button>
  </div>;
  if (!auth.user) return <Navigate to="/login" state={pathname === "/orders" ? { returnToOrders: true } : { returnToProfile: true }} replace />;

  const { user } = auth;
  const name = user.fullName || user.email;
  const inAccount = pathname.startsWith("/profile");
  return <div className={accountLayoutStyles.page}>
    <aside className="min-w-0 lg:sticky lg:top-36">
      <div className="flex items-center gap-3 border-b pb-4">
        <Avatar className="size-12">
          {isMediaUrl(user.avatarUrl) && <AvatarImage src={user.avatarUrl} alt="" />}
          <AvatarFallback className="bg-accent font-bold text-accent-foreground">{name?.slice(0, 1).toUpperCase() || "U"}</AvatarFallback>
        </Avatar>
        <div className="min-w-0">
          <p className="truncate text-sm font-bold">{name}</p>
          <Link to="/profile?edit=1" className="inline-flex min-h-8 items-center gap-1.5 text-sm text-muted-foreground hover:text-primary"><Pencil aria-hidden="true" className="size-3.5" />Sửa hồ sơ</Link>
        </div>
      </div>
      <nav aria-label="Tài khoản của bạn" className="-mx-4 mt-3 flex gap-1 overflow-x-auto px-4 sm:mx-0 sm:px-0 lg:grid lg:overflow-visible">
        <NavLink to="/notifications" className={linkClass}><Bell aria-hidden="true" className="size-4 text-primary" />Thông báo</NavLink>
        {user.role !== "ADMIN" && <NavLink to="/messages" className={linkClass}><MessageCircle aria-hidden="true" className="size-4 text-primary" />Tin nhắn{unread > 0 && <span className="ml-auto min-w-5 rounded-full bg-marigold px-1.5 text-center text-xs font-bold text-marigold-foreground"><span className="sr-only">Chưa đọc: </span>{unread > 99 ? "99+" : unread}</span>}</NavLink>}
        <div className="contents lg:grid lg:gap-1">
          <Link to="/profile" className={cn(accountLayoutStyles.item, "hidden lg:flex", inAccount ? "text-primary" : accountLayoutStyles.idle)}><UserRound aria-hidden="true" className="size-4 text-primary" />Tài khoản của tôi</Link>
          {accountPages.map(([to, text]) => <NavLink key={to} to={to} end className={({ isActive }) => cn(linkClass({ isActive }), "lg:min-h-9 lg:pl-10 lg:font-medium")}>{text}</NavLink>)}
        </div>
        {user.role !== "ADMIN" && <NavLink to="/orders" className={linkClass}><ClipboardList aria-hidden="true" className="size-4 text-primary" />Đơn mua</NavLink>}
        {user.role === "BUYER" && <NavLink to="/become-seller" className={linkClass}><Store aria-hidden="true" className="size-4 text-primary" />Đăng ký bán hàng</NavLink>}
      </nav>
    </aside>
    <div className="min-w-0"><Outlet context={context} /></div>
  </div>;
}
