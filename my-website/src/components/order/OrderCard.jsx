import { Link } from "react-router-dom";
import { Package, Store } from "lucide-react";
import { Button } from "@/components/ui/button";
import StatusBadge from "../common/StatusBadge.jsx";
import { productPath } from "../common/catalogPaths.js";
import { money } from "../product/productHelpers.js";
import { orderDate, orderStatuses, paymentStatuses } from "./orderHelpers.js";

// Màu viền và nền đầu thẻ theo trạng thái để phân biệt đơn ngay khi lướt.
const accents = {
  PENDING: ["border-l-warning", "bg-warning-soft"], PENDING_PAYMENT: ["border-l-warning", "bg-warning-soft"],
  CONFIRMED: ["border-l-primary", "bg-primary/10"], PROCESSING: ["border-l-primary", "bg-primary/10"],
  SHIPPED: ["border-l-marigold", "bg-marigold/15"],
  DELIVERED: ["border-l-success", "bg-success-soft"],
  CANCELLED: ["border-l-destructive", "bg-destructive-soft"],
};

export default function OrderCard({ order, shopName, onOpen }) {
  const first = order.items.find((item) => item.productId);
  const delivered = order.orderStatus === "DELIVERED";
  const [edge, tint] = accents[order.orderStatus] ?? ["border-l-border", "bg-muted"];
  return <li className={"overflow-hidden rounded-xl border border-l-4 bg-card shadow-md " + edge}>
    <div className={"flex flex-wrap items-center gap-3 border-b px-4 py-3 " + tint}>
      <h2 className="flex min-w-0 items-center gap-2 text-sm font-bold"><Store aria-hidden="true" className="size-4 shrink-0 text-primary" /><span className="truncate">{shopName || "Cửa hàng"}</span></h2>
      {order.shopId && <Button asChild variant="outline" size="sm"><Link to={`/shops/${encodeURIComponent(order.shopId)}`}>Xem shop</Link></Button>}
      <span className="ml-auto"><StatusBadge status={order.orderStatus}>{orderStatuses[order.orderStatus] ?? order.orderStatus}</StatusBadge></span>
    </div>
    <ul className="divide-y px-4">
      {order.items.map((item, index) => <li key={item.id ?? index} className="flex gap-3 py-3">
        <span className="grid size-16 shrink-0 place-items-center rounded-lg bg-primary/10 text-primary"><Package aria-hidden="true" className="size-6" /></span>
        <div className="min-w-0 flex-1">
          <p className="text-sm font-medium break-words">{item.productName || "Sản phẩm"}</p>
          {item.variantName && <p className="text-xs break-words text-muted-foreground">Phân loại: {item.variantName}</p>}
          <p className="text-sm">x{item.quantity}</p>
        </div>
        <p className="shrink-0 self-center text-sm tabular-nums">{money.format(item.unitPrice)}</p>
      </li>)}
    </ul>
    <div className="grid gap-3 border-t bg-muted/40 px-4 py-3">
      <p className="ml-auto flex items-baseline gap-2 rounded-lg bg-primary/10 px-3 py-1.5 text-sm font-medium">Thành tiền:<strong className="text-xl font-bold text-primary tabular-nums">{money.format(order.totalAmount)}</strong></p>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="grid min-w-0 gap-1 text-xs text-muted-foreground"><p className="break-all">Mã đơn <span className="rounded bg-muted px-1.5 py-0.5 font-mono font-semibold text-foreground">{order.id}</span></p><p className="flex flex-wrap items-center gap-2">Đặt lúc {orderDate(order.createdAt)}<StatusBadge status={order.paymentStatus}>{paymentStatuses[order.paymentStatus] ?? order.paymentStatus}</StatusBadge></p></div>
        <div className="ml-auto flex flex-wrap gap-2">
          {delivered && <Button type="button" onClick={() => onOpen(order.id)}>Đánh giá</Button>}
          <Button type="button" variant="outline" className="border-primary text-primary" onClick={() => onOpen(order.id)}>Xem chi tiết</Button>
          {first && (delivered || order.orderStatus === "CANCELLED") && <Button asChild variant="outline"><Link to={productPath(first)}>Mua lại</Link></Button>}
        </div>
      </div>
    </div>
  </li>;
}
