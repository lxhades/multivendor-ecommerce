import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { ChevronRight } from "lucide-react";
import { Skeleton } from "@/components/ui/skeleton";
import { getShops } from "../../api/shop/shopApi.js";
import { isMediaUrl } from "../product/productHelpers.js";

// Các gian hàng mới nhất trên trang chủ, lấy từ cùng API với trang danh sách cửa hàng.
export default function ShopStreet() {
  const [shops, setShops] = useState(null);
  useEffect(() => {
    const request = new AbortController();
    getShops({ page: 0, size: 4, sort: "createdAt,desc" }, { signal: request.signal, skipAuth: true }).then((data) => {
      if (!request.signal.aborted) setShops((data?.content ?? []).filter((shop) => shop?.id && typeof shop.name === "string"));
    }).catch(() => { if (!request.signal.aborted) setShops([]); });
    return () => request.abort();
  }, []);

  return <div className="min-w-0 overflow-hidden rounded-xl bg-card text-card-foreground border">
    <div aria-hidden="true" className="awning" />
    <div className="p-3 sm:p-4">
      <h2 className="px-2 text-sm font-bold">Gian hàng mới</h2>
      {shops === null && <div role="status" className="mt-3 grid gap-2"><span className="sr-only">Đang tải cửa hàng…</span>{[0, 1, 2].map((index) => <Skeleton key={index} className="h-14" />)}</div>}
      {shops?.length === 0 && <p className="px-2 py-6 text-sm text-muted-foreground">Chưa hiển thị được cửa hàng. Mở danh sách để thử lại.</p>}
      {shops?.length > 0 && <ul className="mt-2">{shops.map((shop) => <li key={shop.id}>
        <Link to={`/shops/${encodeURIComponent(shop.id)}`} className="flex min-h-14 items-center gap-3 rounded-lg px-2 py-2 transition-colors hover:bg-accent">
          <span className="grid size-11 shrink-0 place-items-center overflow-hidden rounded-lg bg-accent font-bold text-accent-foreground">{isMediaUrl(shop.logoUrl) ? <img src={shop.logoUrl} alt="" className="size-full object-cover" /> : shop.name.slice(0, 1).toUpperCase()}</span>
          <span className="min-w-0 flex-1"><span className="block truncate text-sm font-semibold">{shop.name}</span><span className="block truncate text-xs text-muted-foreground">{shop.description || shop.address || "Xem sản phẩm của cửa hàng"}</span></span>
          <ChevronRight aria-hidden="true" className="size-4 shrink-0 text-muted-foreground" />
        </Link>
      </li>)}</ul>}
      <Link to="/shops" className="mt-1 flex min-h-11 items-center justify-center rounded-lg text-sm font-semibold text-primary hover:bg-accent">Xem tất cả cửa hàng</Link>
    </div>
  </div>;
}
