import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getShops } from "../../api/shop/shopApi.js";
import { isMediaUrl } from "../product/productHelpers.js";

// Dải cửa hàng nổi bật chạy ngang; dừng khi rê chuột/focus. Ít hơn 4 shop thì ẩn.
export default function ShopMarquee() {
  const [shops, setShops] = useState([]);
  useEffect(() => {
    const request = new AbortController();
    getShops({ page: 0, size: 12, sort: "createdAt,desc" }, { signal: request.signal, skipAuth: true })
      .then((data) => { if (!request.signal.aborted) setShops((data?.content ?? []).filter((shop) => shop?.id && typeof shop.name === "string")); })
      .catch(() => {});
    return () => request.abort();
  }, []);
  if (shops.length < 4) return null;
  const chip = (shop, copy) => <li key={`${copy}-${shop.id}`} aria-hidden={copy ? "true" : undefined} className="mr-3">
    <Link to={`/shops/${encodeURIComponent(shop.id)}`} tabIndex={copy ? -1 : undefined} className="flex min-h-12 items-center gap-2 rounded-full border bg-card py-1.5 pr-4 pl-1.5 text-sm font-semibold transition-colors hover:border-primary/40 hover:text-primary">
      <span className="grid size-9 shrink-0 place-items-center overflow-hidden rounded-full bg-accent text-accent-foreground">{isMediaUrl(shop.logoUrl) ? <img src={shop.logoUrl} alt="" className="size-full object-cover" /> : shop.name.slice(0, 1).toUpperCase()}</span>
      <span className="whitespace-nowrap">{shop.name}</span>
    </Link>
  </li>;
  return <section aria-label="Cửa hàng nổi bật" className="marquee overflow-hidden [mask-image:linear-gradient(90deg,transparent,#000_8%,#000_92%,transparent)]">
    <ul className="marquee-track">{shops.map((shop) => chip(shop, 0))}{shops.map((shop) => chip(shop, 1))}</ul>
  </section>;
}
