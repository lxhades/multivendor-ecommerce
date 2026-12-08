import { useEffect, useState } from "react";
import { getProducts } from "../../api/product/productApi.js";
import ProductCard from "./ProductCard.jsx";

export default function RelatedProducts({ categoryId, productId }) {
  const [products, setProducts] = useState([]);
  useEffect(() => {
    const request = new AbortController();
    getProducts({ categoryId, includeChildren: true }, { signal: request.signal, skipAuth: true }).then((data) => {
      const items = data?.items ?? data;
      if (!request.signal.aborted && Array.isArray(items)) setProducts(items.filter((item) => item?.id && item.id !== productId).slice(0, 5));
    }).catch(() => { /* Phần gợi ý: lỗi thì ẩn, không chặn trang sản phẩm. */ });
    return () => request.abort();
  }, [categoryId, productId]);
  if (!products.length) return null;
  return <section aria-labelledby="related-heading" className="grid gap-4">
    <h2 id="related-heading" className="text-xl font-extrabold">Sản phẩm cùng danh mục</h2>
    <div className="grid grid-cols-2 gap-3 md:grid-cols-3 lg:grid-cols-5">{products.map((product) => <ProductCard key={product.id} product={product} />)}</div>
  </section>;
}
