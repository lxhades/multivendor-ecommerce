import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Crown } from "lucide-react";
import { getBestSellers } from "../../api/order/orderApi.js";
import { getProducts } from "../../api/product/productApi.js";
import { cn } from "@/lib/utils";
import { productPath } from "../common/catalogPaths.js";
import Reveal from "../common/Reveal.jsx";
import { pickBestSellers } from "./bestSellerModel.js";
import { isVideo, mediaUrls, money } from "./productHelpers.js";

const periods = [
  { key: "WEEK", tab: "Tuần", title: "Bán chạy trong tuần", note: "Tính theo đơn hàng trong 7 ngày qua.", unit: "trong tuần" },
  { key: "MONTH", tab: "Tháng", title: "Bán chạy trong tháng", note: "Tính theo đơn hàng trong 30 ngày qua.", unit: "trong tháng" },
  { key: "ALL", tab: "Tất cả", title: "Bảng xếp hạng bán chạy nhất", note: "Toàn bộ thời gian.", unit: "từ trước đến nay" },
];

// Tải một lần bảng xếp hạng của cả ba kỳ cùng danh sách sản phẩm; kỳ nào lỗi thì ẩn kỳ đó.
function useBestSellers() {
  const [data, setData] = useState({});
  useEffect(() => {
    const request = new AbortController();
    const options = { signal: request.signal, skipAuth: true };
    Promise.all([getProducts(undefined, options), ...periods.map(({ key }) => getBestSellers(options, key).catch(() => null))]).then(([products, ...rankings]) => {
      const list = products?.items ?? products;
      if (request.signal.aborted || !Array.isArray(list)) return;
      setData(Object.fromEntries(periods.map(({ key }, index) => [key, Array.isArray(rankings[index]) ? pickBestSellers(rankings[index], list) : []])));
    }).catch(() => { /* Mục phụ của trang chủ: lỗi thì ẩn, không chặn phần còn lại. */ });
    return () => request.abort();
  }, []);
  return data;
}

function Board({ data }) {
  const [key, setKey] = useState("ALL");
  const items = data[key] ?? [];
  return <Reveal as="section" aria-labelledby="best-board" className="grid gap-4 overflow-hidden rounded-xl border bg-card">
    <div className="grid gap-3 bg-secondary p-4 text-secondary-foreground sm:flex sm:items-center sm:justify-between sm:p-5">
      <div><h2 id="best-board" className="flex items-center gap-2 text-2xl font-extrabold"><Crown aria-hidden="true" className="size-6 text-marigold" />Bảng xếp hạng bán chạy</h2><p className="text-sm text-white/70">Chọn kỳ để xem top sản phẩm.</p></div>
      <div role="group" aria-label="Chọn kỳ xếp hạng" className="flex gap-1 rounded-xl bg-white/10 p-1">
        {periods.map((item) => <button key={item.key} type="button" aria-pressed={key === item.key} onClick={() => setKey(item.key)} className={cn("min-h-11 flex-1 rounded-lg px-4 text-sm font-semibold transition-colors sm:flex-none", key === item.key ? "bg-marigold text-marigold-foreground" : "text-white/80 hover:bg-white/10")}>{item.tab}</button>)}
      </div>
    </div>
    {items.length ? <ol className="divide-y px-3 pb-3 sm:px-5 sm:pb-5">
      {items.slice(0, 10).map(({ product, soldQuantity }, index) => {
        const image = mediaUrls(product.mediaJson).find((url) => !isVideo(url));
        return <li key={product.id}><Link to={productPath(product)} className="flex min-h-16 items-center gap-3 rounded-lg py-2 transition-colors hover:bg-accent sm:px-2">
          <span className={cn("grid size-9 shrink-0 place-items-center rounded-full text-sm font-extrabold tabular-nums", index === 0 ? "bg-marigold text-marigold-foreground" : index < 3 ? "bg-primary text-primary-foreground" : "bg-muted text-muted-foreground")}><span className="sr-only">Hạng </span>{index + 1}</span>
          {image ? <img src={image} alt="" loading="lazy" className="size-12 shrink-0 rounded-lg border object-contain" /> : <span aria-hidden="true" className="size-12 shrink-0 rounded-lg bg-muted" />}
          <span className="min-w-0 flex-1"><span className="line-clamp-2 text-sm font-semibold">{product.name}</span>{product.shopName && <span className="block truncate text-xs text-muted-foreground">{product.shopName}</span>}</span>
          <span className="shrink-0 text-right"><span className="block text-sm font-bold text-primary tabular-nums">{typeof product.minPrice === "number" ? money.format(product.minPrice) : ""}</span><span className="block rounded-full bg-primary/10 px-2 py-0.5 text-xs font-semibold text-primary tabular-nums">{soldQuantity.toLocaleString("vi-VN")} đã bán</span></span>
        </Link></li>;
      })}
    </ol> : <p role="status" className="px-5 pb-6 text-sm text-muted-foreground">Chưa có đơn hàng nào trong kỳ này.</p>}
  </Reveal>;
}

export default function BestSellers() {
  const data = useBestSellers();
  if (!Object.values(data).some((items) => items.length)) return null;
  return <Board data={data} />;
}
