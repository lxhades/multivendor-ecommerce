import { Button } from "@/components/ui/button";
import { useEffect, useState } from "react";
import { searchProducts } from "../../api/product/productApi.js";
import ProductCard from "../product/ProductCard.jsx";
import { CardGridSkeleton, EmptyState, ErrorState } from "../common/StateBlock.jsx";
import Pagination from "../common/Pagination.jsx";
import { authErrorMessage } from "../auth/authHelpers.js";
import { searchApiParams, searchParamsFor, validateSearchPage } from "./searchModel.js";

export default function SearchResults({ filters, onChange }) {
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const request = new AbortController();
    searchProducts(searchApiParams(filters), request.signal).then((data) => {
      if (!request.signal.aborted) setResult({ data: validateSearchPage(data, filters) });
    }).catch((failure) => { if (!request.signal.aborted) setResult({ error: authErrorMessage(failure, "Không tải được kết quả tìm kiếm.") }); });
    return () => request.abort();
  }, [filters, attempt]);
  if (!result) return <CardGridSkeleton label="Đang tìm sản phẩm…" count={filters.size > 12 ? 12 : filters.size} className="grid-cols-2 sm:grid-cols-3 xl:grid-cols-4" />;
  if (result.error) return <ErrorState message={result.error} onRetry={() => { setResult(null); setAttempt((value) => value + 1); }} />;
  const data = result.data;
  const lastPage = Math.min(200, data.totalPages);
  return <div className="grid min-w-0 gap-5" aria-live="polite">
    <p className="text-sm text-muted-foreground">Tìm thấy <strong className="text-foreground">{data.totalElements.toLocaleString("vi-VN")}</strong> sản phẩm{data.items.length > 0 && ` · Hiển thị ${(filters.page - 1) * filters.size + 1}–${(filters.page - 1) * filters.size + data.items.length}`}.</p>
    {!data.items.length ? <EmptyState title={data.totalElements ? "Trang này không còn kết quả." : "Không tìm thấy sản phẩm phù hợp."} description="Thử đổi từ khóa, mở rộng khoảng giá hoặc bỏ bộ lọc.">{filters.page > 1 && <Button variant="outline" type="button" onClick={() => onChange(searchParamsFor(filters, { page: 1 }))}>Về trang đầu</Button>}</EmptyState>
      : <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 xl:grid-cols-4">{data.items.map((product) => <ProductCard key={product.id} product={product} />)}</div>}
    {(lastPage > 1 || filters.page > 1) && <Pagination label="Phân trang tìm kiếm sản phẩm" page={filters.page} totalPages={lastPage} onPage={(page) => onChange(searchParamsFor(filters, { page }))} />}
    {data.totalPages > 200 && <p className="text-xs text-muted-foreground">API hỗ trợ tối đa 200 trang. Hãy thu hẹp từ khóa hoặc bộ lọc để xem chính xác hơn.</p>}
  </div>;
}
