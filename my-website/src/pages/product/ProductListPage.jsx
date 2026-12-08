import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { getProducts, searchProducts } from "../../api/product/productApi.js";
import ProductCard from "../../components/product/ProductCard";
import { CardGridSkeleton, EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";

const productListPageStyles = {
  section: "grid scroll-mt-24 gap-4",
  heading: "sr-only",
  description: "text-sm text-muted-foreground",
  grid: "grid grid-cols-2 gap-3 md:grid-cols-3 lg:grid-cols-4 lg:gap-5 xl:grid-cols-5",
};

export default function ProductListPage() {
  const [params] = useSearchParams();
  const keyword = params.get("q")?.trim() ?? "";
  const categoryId = params.get("categoryId") ?? "";
  const shopId = params.get("shopId") ?? "";
  return <ProductResults key={`${keyword}:${categoryId}:${shopId}`} keyword={keyword} categoryId={categoryId} shopId={shopId} />;
}

function ProductResults({ keyword, categoryId, shopId }) {
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      try {
        const filters = { ...(categoryId && { categoryId, includeChildren: true }), ...(shopId && { shopId }) };
        const data = keyword ? await searchProducts({ ...filters, q: keyword }, controller.signal)
          : await getProducts(filters, { signal: controller.signal, skipAuth: true });
        const products = data?.items ?? data;
        if (!Array.isArray(products)) throw new Error("Phản hồi danh sách sản phẩm không hợp lệ.");
        if (!controller.signal.aborted) setResult({ products });
      } catch (error) {
        if (!controller.signal.aborted) setResult({ error: error.response?.data?.message || error.message });
      }
    }
    void load();
    return () => controller.abort();
  }, [keyword, categoryId, shopId, attempt]);
  return <section id="products" className={productListPageStyles.section}>
    <h2 className={productListPageStyles.heading}>{keyword ? `Kết quả cho “${keyword}”` : "Danh sách sản phẩm"}</h2>
    {result?.products?.length > 0 && <p className={productListPageStyles.description}>{result.products.length} sản phẩm đang hiển thị</p>}
    {!result && <CardGridSkeleton label="Đang tải sản phẩm…" />}
    {result?.error && <ErrorState message={`Không tải được sản phẩm: ${result.error}`} onRetry={() => { setResult(null); setAttempt((value) => value + 1); }} />}
    {result?.products?.length === 0 && <EmptyState title="Chưa tìm thấy sản phẩm phù hợp." description="Thử danh mục khác hoặc quay lại sau." />}
    <div className={productListPageStyles.grid}>
      {result?.products?.map((product) => <ProductCard key={product.id} product={product} />)}
    </div>
  </section>;
}
