import { useState } from "react";
import { Star } from "lucide-react";
import { Skeleton } from "@/components/ui/skeleton";
import { getProductReviews } from "../../api/order/reviewApi.js";
import { getSellerProducts } from "../../api/product/sellerProductApi.js";
import Pagination from "../../components/common/Pagination.jsx";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import { useLoad } from "../../components/common/useLoad.js";
import ReviewItem from "../../components/product/ReviewItem.jsx";
import SellerShopGate from "../../components/seller/SellerShopGate.jsx";

export default function SellerReviewsPage() {
  return <SellerShopGate>{(shop) => <Reviews key={shop.id} shop={shop} />}</SellerShopGate>;
}

// Backend chỉ cung cấp đánh giá theo từng sản phẩm và chưa hỗ trợ trả lời.
function Reviews({ shop }) {
  const [chosen, setChosen] = useState("");
  const products = useLoad(`products:${shop.id}`, async (signal) => {
    const list = await getSellerProducts(shop.id, { signal });
    if (!Array.isArray(list)) throw new Error("Danh sách sản phẩm không hợp lệ.");
    return list.filter((product) => !product.deletedAt);
  }, "Không tải được sản phẩm.");
  const productId = chosen || products.data?.[0]?.id || "";
  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Đánh giá</h2><p className="text-sm text-muted-foreground">Xem nhận xét của người mua theo từng sản phẩm.</p></div>
    {products.error ? <ErrorState message={products.error} onRetry={products.reload} /> : !products.data ? <Skeleton className="h-32" />
      : !products.data.length ? <EmptyState title="Cửa hàng chưa có sản phẩm." />
      : <>
        <label className="grid max-w-md gap-2 text-sm font-semibold">Sản phẩm
          <select value={productId} onChange={(event) => setChosen(event.target.value)} className="w-full min-w-0 rounded-lg border border-input bg-card px-3">
            {products.data.map((product) => <option key={product.id} value={product.id}>{product.name}</option>)}
          </select>
        </label>
        <ProductReviews key={productId} productId={productId} />
      </>}
  </div>;
}

function ProductReviews({ productId }) {
  const [page, setPage] = useState(0);
  const reviews = useLoad(`reviews:${productId}:${page}`, (signal) => getProductReviews(productId, { page, size: 10 }, { signal }), "Không tải được đánh giá.");
  if (reviews.error) return <ErrorState message={reviews.error} onRetry={reviews.reload} />;
  if (!reviews.data) return <div role="status"><span className="sr-only">Đang tải đánh giá…</span><Skeleton className="h-40" /></div>;
  const { items, totalElements, totalPages, averageRating } = reviews.data;
  if (!totalElements) return <EmptyState icon={Star} title="Sản phẩm chưa có đánh giá." />;
  return <>
    <p className="flex items-center gap-2 rounded-xl border bg-card p-4"><Star aria-hidden="true" className="size-5 fill-marigold text-marigold" /><strong className="text-2xl">{averageRating.toLocaleString("vi-VN", { maximumFractionDigits: 1 })}</strong><span className="text-sm text-muted-foreground">trên 5 · {totalElements.toLocaleString("vi-VN")} đánh giá</span></p>
    <div className="divide-y rounded-xl border bg-card px-4">{items.map((review) => <ReviewItem key={review.id} review={review} />)}</div>
    {totalPages > 1 && <Pagination label="Phân trang đánh giá" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </>;
}
