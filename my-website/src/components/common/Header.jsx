import { Ghost, ShoppingBag, Store } from "lucide-react";
import CategoryNav from "./CategoryNav.jsx";
import MobileNav from "./MobileNav.jsx";
import { Button } from "@/components/ui/button";
import HeaderSearch from "../search/HeaderSearch.jsx";
import AccountMenu from "../auth/AccountMenu";
import Brand from "./Brand.jsx";
import { cn } from "@/lib/utils";
import { Link, NavLink, useLocation, useNavigate, useSearchParams } from "react-router-dom";

const headerStyles = {
  skip: "sr-only focus:fixed focus:left-3 focus:top-3 focus:z-[100] focus:rounded-lg focus:bg-card focus:p-4 focus:text-foreground",
  header: "sticky top-0 z-40 border-b bg-card",
  inner: "mx-auto grid max-w-7xl grid-cols-[1fr_auto] items-center gap-x-4 gap-y-3 px-4 py-3 sm:px-6 lg:grid-cols-[auto_minmax(0,1fr)_auto] lg:gap-x-8 lg:px-8",
  search: "order-3 col-span-2 min-w-0 lg:order-none lg:col-span-1",
  actions: "flex items-center justify-end gap-1 sm:gap-2",
  nav: "mx-auto hidden max-w-7xl gap-6 px-8 lg:flex",
  navLink: "flex min-h-10 items-center border-b-2 text-sm font-semibold transition-colors",
};
const sections = [["/", "Trang chủ"], ["/search", "Sản phẩm"], ["/shops", "Cửa hàng"], ["/orders", "Đơn hàng của tôi"]];

export default function Header({ auth, cart }) {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [searchParams] = useSearchParams();

  const keyword = searchParams.get("q") ?? "";

  function handleSearch(event) {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const query = String(formData.get("q") ?? "").trim();

    const next = new URLSearchParams();
    if (pathname === "/search" || pathname.startsWith("/search/danh-muc/")) {
      for (const name of ["categoryId", "shopId", "minPrice", "maxPrice", "sort", "size", "includeChildren"]) {
        if (searchParams.has(name)) next.set(name, searchParams.get(name));
      }
    }
    if (query) next.set("q", query);
    else next.delete("q");
    next.delete("page");
    if (next.get("includeChildren") === "true") next.delete("includeChildren");
    const path = pathname.startsWith("/search/danh-muc/") ? pathname : "/search";
    navigate(`${path}${next.size ? `?${next}` : ""}`);
  }

  return <>
    <a href="#main-content" className={headerStyles.skip}>Đến nội dung chính</a>
    <div className="bg-secondary text-secondary-foreground"><p className="mx-auto flex max-w-7xl items-center justify-center gap-2 px-4 py-1.5 text-xs"><Ghost aria-hidden="true" className="size-3.5 text-marigold" />ShopHub phiên bản Halloween</p></div>
    <header className={headerStyles.header}>
      <div className={headerStyles.inner}>
        <Brand />
        <div className={headerStyles.search}><HeaderSearch key={`${pathname}:${keyword}`} initialKeyword={keyword} onSearch={handleSearch} /></div>
        <div className={headerStyles.actions}>
          {auth.user?.role !== "ADMIN" && <Button asChild variant="ghost" className="relative px-3">
            <Link to="/cart" aria-label={`Giỏ hàng${cart.ready ? `, ${cart.totalQuantity} sản phẩm` : ""}`}>
              <ShoppingBag aria-hidden="true" className="size-5" /><span className="hidden xl:inline">Giỏ hàng</span>
              {cart.ready && cart.totalQuantity > 0 && <span className="absolute -top-0.5 left-6 grid min-w-5 place-items-center rounded-full bg-marigold px-1 text-[11px] leading-5 font-bold text-marigold-foreground">{cart.totalQuantity > 99 ? "99+" : cart.totalQuantity}</span>}
            </Link>
          </Button>}
          {auth.user?.role === "SELLER" && <Button asChild variant="ghost" className="hidden md:inline-flex"><Link to="/seller"><Store aria-hidden="true" />Kênh người bán</Link></Button>}
          {auth.user?.role === "BUYER" && <Button asChild variant="ghost" className="hidden lg:inline-flex"><Link to="/become-seller"><Store aria-hidden="true" />Đăng ký bán hàng</Link></Button>}
          <AccountMenu auth={auth} />
        </div>
      </div>
      <div className={headerStyles.nav}>
        <nav aria-label="Điều hướng chính" className="flex shrink-0 gap-6">
          {sections.map(([to, text]) => <NavLink key={to} to={to} end={to === "/"} className={({ isActive }) => cn(headerStyles.navLink, isActive ? "border-marigold text-primary" : "border-transparent text-muted-foreground hover:text-foreground")}>{text}</NavLink>)}
        </nav>
        <CategoryNav />
      </div>
    </header>
    <MobileNav cart={cart} />
  </>;
}
