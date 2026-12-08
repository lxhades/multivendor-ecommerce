import { useEffect, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import { Store } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getMyShop } from "../../api/shop/sellerShopApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { EmptyState, ErrorState } from "../common/StateBlock.jsx";

/** Tải cửa hàng của seller đang đăng nhập rồi mới dựng nội dung trang. */
export default function SellerShopGate({ children }) {
  const { auth } = useOutletContext();
  return <OwnShop key={auth.user.userId} sellerId={auth.user.userId}>{children}</OwnShop>;
}

function OwnShop({ sellerId, children }) {
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const request = new AbortController();
    getMyShop({ signal: request.signal }).then((shop) => {
      if (request.signal.aborted) return;
      if (!shop?.id || shop.sellerId !== sellerId) throw new Error("Thông tin cửa hàng không khớp tài khoản.");
      setResult({ shop });
    }).catch((failure) => {
      if (request.signal.aborted) return;
      const missing = failure.response?.status === 404 && (failure.response.data?.message === "Không tìm thấy shop" || failure.response.data?.error === "SHOP_NOT_FOUND");
      setResult(missing ? { missing: true } : { error: authErrorMessage(failure, "Không tải được cửa hàng.") });
    });
    return () => request.abort();
  }, [sellerId, attempt]);
  if (!result) return <div role="status" className="grid gap-3"><span className="sr-only">Đang tải cửa hàng…</span><Skeleton className="h-16" /><Skeleton className="h-48" /></div>;
  if (result.missing) return <EmptyState icon={Store} title="Bạn chưa có cửa hàng." description="Đăng ký cửa hàng để bắt đầu bán."><Button asChild><Link to="/seller/shop">Tạo cửa hàng</Link></Button></EmptyState>;
  if (result.error) return <ErrorState message={result.error} onRetry={() => { setResult(null); setAttempt((value) => value + 1); }} />;
  return children(result.shop);
}
