import { Button } from "@/components/ui/button";
import { useEffect, useId, useRef, useState } from "react";
import { getAdminOrder } from "../../api/order/adminOrderApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { registerToastHost } from "../common/toast.js";
import { isMediaUrl, money } from "../product/productHelpers.js";
import { orderDate, orderStatuses, paymentMethods, paymentStatuses } from "../order/orderHelpers.js";
import { validateAdminOrder } from "./adminOrderModel.js";
import { getAdminShop } from "../../api/shop/adminShopApi.js";

// Admin chỉ tra cứu để hỗ trợ người dùng; người mua và người bán tự xử lý đơn.
export default function AdminOrderDialog({ orderId, onClose }) {
  const dialog = useRef(null);
  const titleId = useId();
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const node = dialog.current;
    node.showModal();
    const release = registerToastHost(node);
    return () => { release(); node.close(); };
  }, []);
  useEffect(() => {
    const request = new AbortController();
    getAdminOrder(orderId, { signal: request.signal }).then((order) => {
      if (!request.signal.aborted) setResult({ order: validateAdminOrder(order, orderId) });
    }).catch((failure) => { if (!request.signal.aborted) setResult({ error: authErrorMessage(failure, "Không tải được chi tiết đơn hàng.") }); });
    return () => request.abort();
  }, [orderId, attempt]);
  function refresh() { setResult(null); setAttempt((value) => value + 1); }
  const order = result?.order;
  const [shopResult, setShopResult] = useState(null);
  const [shopAttempt, setShopAttempt] = useState(0);
  const shopId = order?.shopId;
  useEffect(() => {
    if (!shopId) return;
    const request = new AbortController();
    getAdminShop(shopId, { signal: request.signal }).then((shop) => {
      if (request.signal.aborted) return;
      if (shop?.id !== shopId || !shop.name) throw new Error("Thông tin cửa hàng không hợp lệ.");
      setShopResult({ shop });
    }).catch((failure) => { if (!request.signal.aborted) setShopResult({ error: authErrorMessage(failure, "Không tải được tên cửa hàng.") }); });
    return () => request.abort();
  }, [shopId, shopAttempt]);
  return <dialog ref={dialog} aria-labelledby={titleId} onCancel={(event) => { event.preventDefault(); onClose(); }} onClick={(event) => { if (event.target === event.currentTarget) onClose(); }} className="m-auto max-h-[90dvh] w-[calc(100%_-_1.5rem)] max-w-3xl overflow-y-auto rounded-xl border border-border bg-card p-0 text-foreground shadow-xl backdrop:bg-secondary/50">
    <div className="sticky top-0 z-10 flex items-center justify-between gap-3 border-b border-border/60 bg-card px-5 py-3"><h2 id={titleId} className="text-xl font-bold">Chi tiết đơn hàng</h2><Button variant="outline" type="button" onClick={onClose} aria-label="Đóng chi tiết đơn hàng" className="min-h-11 min-w-11 rounded-lg text-2xl disabled:opacity-50">×</Button></div>
    <div className="grid gap-5 p-5 sm:p-7">
      <div>
        {!result ? <p role="status" className="text-sm text-muted-foreground">Đang tải đơn hàng…</p> : result.error ? <div role="alert" className="grid gap-3 text-sm text-destructive"><p>{result.error}</p><Button variant="outline" type="button" onClick={refresh} className="min-h-11 rounded-lg border px-4">Thử lại</Button></div> : <div className="grid gap-5">
          <dl className="grid gap-2 text-sm"><div><dt className="font-semibold">Mã đơn</dt><dd className="break-all text-muted-foreground">{order.id}</dd></div><div><dt className="font-semibold">Mã checkout</dt><dd className="break-all text-muted-foreground">{order.checkoutId || "Chưa cập nhật"}</dd></div><div><dt className="font-semibold">Mã người mua</dt><dd className="break-all text-muted-foreground">{order.buyerId}</dd></div></dl>
          <div className="grid gap-2 text-sm"><p><strong>Trạng thái:</strong> {orderStatuses[order.orderStatus] ?? order.orderStatus}</p><p><strong>Ngày đặt:</strong> {orderDate(order.createdAt)}</p><p><strong>Cập nhật:</strong> {orderDate(order.updatedAt)}</p><p><strong>Thanh toán:</strong> {paymentMethods[order.paymentMethod] ?? order.paymentMethod} · {paymentStatuses[order.paymentStatus] ?? order.paymentStatus}</p></div>
          <section className="rounded-xl bg-accent p-4"><h3 className="font-bold">Cửa hàng</h3><p className="mt-2 break-words text-sm">{shopResult?.shop?.name || (shopResult?.error ? "Chưa tải được tên cửa hàng" : "Đang tải tên cửa hàng…")}</p><p className="mt-1 break-all text-xs text-muted-foreground">{order.shopId}</p>{shopResult?.error && <Button variant="outline" type="button" onClick={() => { setShopResult(null); setShopAttempt((value) => value + 1); }} className="min-h-11 text-sm underline">Thử tải lại tên cửa hàng</Button>}</section>
          <section><h3 className="mb-2 font-bold">Thông tin người nhận</h3><p className="whitespace-pre-line break-words text-sm leading-7 text-muted-foreground">{order.shippingAddress || "Chưa có thông tin"}</p></section>
          <section><h3 className="font-bold">Sản phẩm</h3><ul className="divide-y divide-border">{order.items.map((item, index) => <li key={item.id ?? index} className="flex gap-3 py-4">{isMediaUrl(item.variantImageUrl) && <img src={item.variantImageUrl} alt={item.productName || "Sản phẩm"} loading="lazy" className="size-16 shrink-0 rounded-lg border border-border/60 object-contain" />}<div className="min-w-0 flex-1"><p className="break-words text-sm font-semibold">{item.productName}</p><p className="mt-1 break-words text-xs text-muted-foreground">{item.variantName}</p><p className="mt-2 text-sm text-muted-foreground">{money.format(item.unitPrice)} × {item.quantity}</p><p className="mt-1 text-sm font-bold">{money.format(item.unitPrice * item.quantity)}</p></div></li>)}</ul></section>
          <dl className="grid gap-3 rounded-xl bg-background p-4 text-sm"><div className="flex justify-between gap-3"><dt>Tiền hàng</dt><dd>{money.format(order.subtotal)}</dd></div><div className="flex justify-between gap-3"><dt>Phí vận chuyển</dt><dd>{money.format(order.shippingFee)}</dd></div><div className="flex justify-between gap-3 border-t border-border pt-3 font-bold"><dt>Tổng tiền</dt><dd className="text-lg text-primary">{money.format(order.totalAmount)}</dd></div></dl>
          <section className="rounded-xl border border-border p-4"><h3 className="font-bold">Lịch sử trạng thái</h3><p className="mt-2 text-sm text-muted-foreground">Chưa triển khai</p></section>
          <div className="flex flex-wrap gap-3"><Button variant="outline" type="button" onClick={refresh} className="min-h-11 rounded-lg border border-border px-4 text-sm font-semibold">Tải lại trạng thái</Button></div>
        </div>}
      </div>
    </div>
  </dialog>;
}
