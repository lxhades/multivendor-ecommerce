import { useEffect, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import { Search } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { cn } from "@/lib/utils";
import { getShop } from "../../api/shop/shopApi.js";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import OrderCard from "../../components/order/OrderCard.jsx";
import OrderDetailDialog from "../../components/order/OrderDetailDialog.jsx";
import { useBuyerOrders } from "../../components/order/useBuyerOrders.js";

const tabs = [
  ["all", "Tất cả", null],
  ["pending", "Chờ xác nhận", ["PENDING", "PENDING_PAYMENT"]],
  ["preparing", "Chờ lấy hàng", ["CONFIRMED", "PROCESSING"]],
  ["shipping", "Đang giao", ["SHIPPED"]],
  ["done", "Hoàn thành", ["DELIVERED"]],
  ["cancelled", "Đã hủy", ["CANCELLED"]],
];
const ordersPageStyles = {
  page: "grid min-w-0 gap-3",
  tabs: "flex gap-2 overflow-x-auto rounded-xl border bg-card p-2 shadow-sm",
  tab: "flex min-h-11 flex-1 shrink-0 items-center justify-center gap-2 whitespace-nowrap rounded-lg px-4 text-sm font-semibold transition-colors",
};

export default function OrdersPage() {
  const { auth } = useOutletContext();
  return <BuyerOrders key={auth.user.userId} buyerId={auth.user.userId} />;
}

function BuyerOrders({ buyerId }) {
  const { result, refresh } = useBuyerOrders(buyerId);
  const [selected, setSelected] = useState(null);
  const [tab, setTab] = useState("all");
  const [term, setTerm] = useState("");
  const shopNames = useShopNames(result?.orders);
  const statuses = tabs.find(([key]) => key === tab)[2];
  const keyword = term.trim().toLocaleLowerCase("vi");
  const orders = result?.orders?.filter((order) => (!statuses || statuses.includes(order.orderStatus)) &&
    (!keyword || [order.id, shopNames[order.shopId], ...order.items.map((item) => item.productName)].join(" ").toLocaleLowerCase("vi").includes(keyword))) ?? [];

  return <div className={ordersPageStyles.page}>
    <h1 className="sr-only">Đơn mua</h1>
    <div role="group" aria-label="Lọc theo trạng thái" className={ordersPageStyles.tabs}>
      {tabs.map(([key, label, group]) => {
        const count = group ? result?.orders?.filter((order) => group.includes(order.orderStatus)).length : result?.orders?.length;
        const active = tab === key;
        return <button key={key} type="button" aria-pressed={active} onClick={() => setTab(key)} className={cn(ordersPageStyles.tab, active ? "bg-primary text-primary-foreground shadow-sm" : "text-muted-foreground hover:bg-primary/10 hover:text-primary")}>
          {label}
          {count > 0 && <span className={cn("min-w-6 rounded-full px-1.5 py-0.5 text-xs tabular-nums", active ? "bg-marigold text-marigold-foreground" : "bg-primary/10 text-primary")}>{count}</span>}
        </button>;
      })}
    </div>
    <div className="relative">
      <Search aria-hidden="true" className="absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" />
      <Input type="search" value={term} onChange={(event) => setTerm(event.target.value)} aria-label="Tìm đơn hàng" placeholder="Tìm theo tên shop, mã đơn hoặc tên sản phẩm" className="pl-10" />
    </div>
    {!result ? <div role="status" className="grid gap-3"><span className="sr-only">Đang tải đơn hàng…</span><Skeleton className="h-40" /><Skeleton className="h-40" /></div>
      : result.error ? <ErrorState message={result.error} onRetry={refresh} />
      : !orders.length ? <EmptyState title={result.orders.length ? "Không có đơn hàng phù hợp." : "Bạn chưa có đơn hàng nào."} description={result.orders.length ? "Thử tab khác hoặc đổi từ khóa tìm kiếm." : "Đơn đã đặt sẽ xuất hiện ở đây."}>{!result.orders.length && <Button asChild><Link to="/search">Mua sắm ngay</Link></Button>}</EmptyState>
      : <ul className="grid gap-5">{orders.map((order) => <OrderCard key={order.id} order={order} shopName={shopNames[order.shopId]} onOpen={setSelected} />)}</ul>}
    {result?.orders && <Button type="button" variant="ghost" className="justify-self-center" onClick={refresh}>Tải lại</Button>}
    {selected && <OrderDetailDialog key={selected} orderId={selected} buyerId={buyerId} onClose={() => setSelected(null)} onChanged={refresh} />}
  </div>;
}

function useShopNames(orders) {
  const [names, setNames] = useState({});
  const ids = [...new Set((orders ?? []).map((order) => order.shopId).filter(Boolean))].sort().join(",");
  useEffect(() => {
    if (!ids) return;
    const request = new AbortController();
    for (const id of ids.split(",")) {
      getShop(id, { signal: request.signal, skipAuth: true })
        .then((shop) => { if (!request.signal.aborted && shop?.id === id) setNames((current) => ({ ...current, [id]: shop.name })); })
        .catch(() => { /* Không có tên thì thẻ đơn ghi "Cửa hàng". */ });
    }
    return () => request.abort();
  }, [ids]);
  return names;
}
