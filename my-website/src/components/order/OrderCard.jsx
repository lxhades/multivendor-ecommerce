import { Link } from "react-router-dom";
import { Package, Store } from "lucide-react";
import { Button } from "@/components/ui/button";
import StatusBadge from "../common/StatusBadge.jsx";
import { productPath } from "../common/catalogPaths.js";
import { money } from "../product/productHelpers.js";
import { orderDate, orderStatuses, paymentStatuses } from "./orderHelpers.js";

export default function OrderCard({ order, shopName, onOpen }) {
  const first = order.items.find((item) => item.productId);
  const delivered = order.orderStatus === "DELIVERED";
  return <li className="overflow-hidden rounded-xl border bg-card">
    <div className="flex flex-wrap items-center gap-3 border-b px-4 py-3">
      <h2 className="flex min-w-0 items-center gap-2 text-sm font-bold"><Store aria-hidden="true" className="size-4 shrink-0 text-primary" /><span className="truncate">{shopName || "Cửa hàng"}</span></h2>
      {order.shopId && <Button asChild variant="outline" size="sm"><Link to={`/shops/${encodeURIComponent(order.shopId)}`}>Xem shop</Link></Button>}
      <span className="ml-auto"><StatusBadge status={order.orderStatus}>{orderStatuses[order.orderStatus] ?? order.orderStatus}</StatusBadge></span>
    </div>
    <ul className="divide-y px-4">
      {order.items.map((item, index) => <li key={item.id ?? index} className="flex gap-3 py-3">
        <span className="grid size-16 shrink-0 place-items-center rounded-lg bg-muted text-muted-foreground"><Package aria-hidden="true" className="size-6" /></span>
        <div className="min-w-0 flex-1">
          <p className="text-sm font-medium break-words">{item.productName || "Sản phẩm"}</p>
          {item.variantName && <p className="text-xs break-words text-muted-foreground">Phân loại: {item.variantName}</p>}
          <p className="text-sm">x{item.quantity}</p>
        </div>
        <p className="shrink-0 self-center text-sm tabular-nums">{money.format(item.unitPrice)}</p>
      </li>)}
    </ul>
    <div className="grid gap-3 border-t bg-muted/40 px-4 py-3">
      <p className="flex items-baseline justify-end gap-2 text-sm">Thành tiền:<strong className="text-xl text-primary tabular-nums">{money.format(order.totalAmount)}</strong></p>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="min-w-0 text-xs break-all text-muted-foreground">Mã đơn {order.id}<br />Đặt lúc {orderDate(order.createdAt)} · {paymentStatuses[order.paymentStatus] ?? order.paymentStatus}</p>
        <div className="ml-auto flex flex-wrap gap-2">
          {delivered && <Button type="button" onClick={() => onOpen(order.id)}>Đánh giá</Button>}
          <Button type="button" variant="outline" onClick={() => onOpen(order.id)}>Xem chi tiết</Button>
          {first && (delivered || order.orderStatus === "CANCELLED") && <Button asChild variant="outline"><Link to={productPath(first)}>Mua lại</Link></Button>}
        </div>
      </div>
    </div>
  </li>;
}
