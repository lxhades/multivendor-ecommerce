import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Store } from "lucide-react";
import { getShop } from "../../api/shop/shopApi.js";
import { money } from "../product/productHelpers.js";

export default function CartShopGroup({ shopId, subtotal, children }) {
  const [name, setName] = useState("");
  useEffect(() => {
    if (!shopId) return;
    const request = new AbortController();
    getShop(shopId, { signal: request.signal, skipAuth: true })
      .then((shop) => { if (!request.signal.aborted && shop?.id === shopId) setName(shop.name); })
      .catch(() => { /* Tên shop chỉ để nhóm hiển thị; giỏ vẫn dùng được khi không tải được. */ });
    return () => request.abort();
  }, [shopId]);
  const label = name || "Cửa hàng";
  return <section aria-label={label} className="overflow-hidden rounded-xl border bg-card">
    <header className="flex flex-wrap items-center justify-between gap-2 border-b bg-muted/50 px-4 py-2">
      <h2 className="flex min-w-0 items-center gap-2 text-sm font-bold">
        <Store aria-hidden="true" className="size-4 shrink-0 text-primary" />
        {shopId ? <Link to={`/shops/${encodeURIComponent(shopId)}`} className="inline-flex min-h-9 items-center break-words hover:text-primary">{label}</Link> : label}
      </h2>
      <p className="text-sm text-muted-foreground">Tạm tính <strong className="text-foreground tabular-nums">{money.format(subtotal)}</strong></p>
    </header>
    <ul className="divide-y">{children}</ul>
  </section>;
}
