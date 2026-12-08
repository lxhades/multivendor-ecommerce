import { useEffect, useState } from "react";
import { getBestSellers } from "../../api/order/orderApi.js";
import { getProducts } from "../../api/product/productApi.js";
import { pickBestSellers } from "./bestSellerModel.js";
import ProductCard from "./ProductCard.jsx";

export default function WeeklyBestSellers() {
  const [items, setItems] = useState([]);
  useEffect(() => {
    const request = new AbortController();
    const options = { signal: request.signal, skipAuth: true };
    Promise.all([getBestSellers(options), getProducts(undefined, options)]).then(([ranking, products]) => {
      const list = products?.items ?? products;
      if (!request.signal.aborted && Array.isArray(ranking) && Array.isArray(list)) setItems(pickBestSellers(ranking, list));
    }).catch(() => { /* Mục phụ của trang chủ: lỗi thì ẩn, không chặn phần còn lại. */ });
    return () => request.abort();
  }, []);
  if (!items.length) return null;
  return <section aria-labelledby="best-sellers-heading" className="grid gap-5">
    <div>
      <h2 id="best-sellers-heading" className="text-2xl font-extrabold">Bán chạy trong tuần</h2>
      <p className="text-sm text-muted-foreground">Tính theo đơn hàng trong 7 ngày qua.</p>
    </div>
    <ol className="grid grid-cols-2 gap-3 md:grid-cols-3 lg:grid-cols-5">
      {items.map(({ product, soldQuantity }, index) => <li key={product.id} className="relative grid grid-rows-[1fr_auto] gap-1.5">
        <span className="absolute top-2 left-2 z-10 grid size-8 place-items-center rounded-full bg-marigold text-sm font-extrabold text-marigold-foreground"><span className="sr-only">Hạng </span>{index + 1}</span>
        <ProductCard product={{ ...product, soldCount: undefined }} />
        <p className="text-center text-xs font-semibold text-muted-foreground">{soldQuantity.toLocaleString("vi-VN")} đã bán trong tuần</p>
      </li>)}
    </ol>
  </section>;
}
