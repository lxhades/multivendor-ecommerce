import { Home, LayoutGrid, Package, ShoppingBag, Store } from "lucide-react";
import { NavLink } from "react-router-dom";
import { cn } from "@/lib/utils";

const items = [["/", "Trang chủ", Home], ["/search", "Sản phẩm", LayoutGrid], ["/shops", "Cửa hàng", Store], ["/cart", "Giỏ hàng", ShoppingBag], ["/orders", "Đơn hàng", Package]];

export default function MobileNav({ cart }) {
  return <nav aria-label="Điều hướng di động" className="fixed inset-x-0 bottom-0 z-40 grid grid-cols-5 border-t bg-card pb-[env(safe-area-inset-bottom)] md:hidden">
    {items.map(([to, text, Icon]) => <NavLink key={to} to={to} end={to === "/"} className={({ isActive }) => cn("relative flex min-h-14 flex-col items-center justify-center gap-0.5 text-[11px] font-medium", isActive ? "text-primary" : "text-muted-foreground")}>
      <Icon aria-hidden="true" className="size-5" />{text}
      {to === "/cart" && cart.ready && cart.totalQuantity > 0 && <span className="absolute top-1 left-1/2 ml-1 min-w-4 rounded-full bg-marigold px-1 text-center text-[10px] leading-4 font-bold text-marigold-foreground">{cart.totalQuantity > 99 ? "99+" : cart.totalQuantity}</span>}
    </NavLink>)}
  </nav>;
}
