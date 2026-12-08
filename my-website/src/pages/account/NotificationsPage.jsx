import { Link, useOutletContext } from "react-router-dom";
import { Bell, ChevronRight } from "lucide-react";
import { Skeleton } from "@/components/ui/skeleton";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import StatusBadge from "../../components/common/StatusBadge.jsx";
import { orderDate, orderStatuses } from "../../components/order/orderHelpers.js";
import { useBuyerOrders } from "../../components/order/useBuyerOrders.js";

export default function NotificationsPage() {
  const { auth } = useOutletContext();
  return <OrderNotifications key={auth.user.userId} buyerId={auth.user.userId} />;
}

// Chưa có API thông báo: trang này tóm tắt trạng thái hiện tại của các đơn hàng.
function OrderNotifications({ buyerId }) {
  const { result, refresh } = useBuyerOrders(buyerId);
  return <section className="grid gap-3">
    <div className="rounded-xl border bg-card px-4 py-3">
      <h1 className="text-lg font-extrabold">Thông báo</h1>
      <p className="text-sm text-muted-foreground">Trạng thái hiện tại các đơn hàng của bạn.</p>
    </div>
    {!result ? <div role="status" className="grid gap-2"><span className="sr-only">Đang tải thông báo…</span><Skeleton className="h-16" /><Skeleton className="h-16" /></div>
      : result.error ? <ErrorState message={result.error} onRetry={refresh} />
      : !result.orders.length ? <EmptyState icon={Bell} title="Chưa có thông báo." description="Khi bạn đặt hàng, trạng thái đơn sẽ hiện ở đây." />
      : <ul className="divide-y overflow-hidden rounded-xl border bg-card">{result.orders.slice(0, 20).map((order) => <li key={order.id}>
        <Link to="/orders" className="flex items-center gap-3 px-4 py-3 hover:bg-accent/50">
          <span className="min-w-0 flex-1">
            <span className="block truncate text-sm font-semibold">{order.items[0]?.productName || "Đơn hàng"}{order.items.length > 1 ? ` và ${order.items.length - 1} mặt hàng khác` : ""}</span>
            <span className="block text-xs text-muted-foreground">Đặt lúc {orderDate(order.createdAt)}</span>
          </span>
          <StatusBadge status={order.orderStatus}>{orderStatuses[order.orderStatus] ?? order.orderStatus}</StatusBadge>
          <ChevronRight aria-hidden="true" className="size-4 shrink-0 text-muted-foreground" />
        </Link>
      </li>)}</ul>}
  </section>;
}
