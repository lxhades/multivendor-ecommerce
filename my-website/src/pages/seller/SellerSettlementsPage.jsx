import { useState } from "react";
import { Wallet } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import { getSellerSettlementItems, getSellerSettlements } from "../../api/order/sellerSettlementApi.js";
import Pagination from "../../components/common/Pagination.jsx";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import { useLoad } from "../../components/common/useLoad.js";
import { orderDate } from "../../components/order/orderHelpers.js";
import { money } from "../../components/product/productHelpers.js";
import SellerShopGate from "../../components/seller/SellerShopGate.jsx";

const statuses = { PENDING_REVIEW: ["Chờ duyệt", "warning"], APPROVED: ["Đã duyệt, chờ chuyển tiền", "info"], ON_HOLD: ["Tạm giữ", "danger"], PAID: ["Đã thanh toán", "success"] };
const periodText = (period) => String(period).split("-").reverse().join("/");

export default function SellerSettlementsPage() {
  return <SellerShopGate>{(shop) => <Settlements key={shop.id} shop={shop} />}</SellerShopGate>;
}

function pageOf(data) {
  if (!Array.isArray(data?.items) || !Number.isSafeInteger(data.total)) throw new Error("Dữ liệu đối soát không hợp lệ.");
  return data;
}

function Settlements({ shop }) {
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState("");
  const history = useLoad(`settlements:${shop.id}:${page}`, async (signal) => pageOf(await getSellerSettlements(shop.id, { page, size: 12 }, { signal })), "Không tải được kỳ đối soát.");
  const totalPages = history.data ? Math.ceil(history.data.total / 12) : 0;
  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Đối soát</h2><p className="text-sm text-muted-foreground">Quyết toán doanh thu theo tháng của {shop.name}.</p></div>
    {history.error ? <ErrorState message={history.error} onRetry={history.reload} />
      : !history.data ? <div role="status"><span className="sr-only">Đang tải đối soát…</span><Skeleton className="h-48" /></div>
      : !history.data.items.length ? <EmptyState icon={Wallet} title="Chưa có kỳ đối soát." description="Kỳ đối soát được lập theo tháng cho các đơn đã giao." />
      : <ul className="grid gap-3">{history.data.items.map((settlement) => {
        const [text, tone] = statuses[settlement.status] ?? [settlement.status, "neutral"];
        const expanded = open === settlement.id;
        return <li key={settlement.id} className="rounded-xl border bg-card p-4">
          <div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-bold">Kỳ {periodText(settlement.period)}</h3><Badge variant={tone}>{text}</Badge></div>
          <dl className="mt-3 grid grid-cols-2 gap-3 text-sm lg:grid-cols-4">
            <div><dt className="text-muted-foreground">Số đơn</dt><dd className="font-semibold">{settlement.orderCount.toLocaleString("vi-VN")}</dd></div>
            <div><dt className="text-muted-foreground">Tiền hàng</dt><dd className="font-semibold tabular-nums">{money.format(settlement.grossAmount)}</dd></div>
            <div><dt className="text-muted-foreground">Phí sàn ({(settlement.commissionBps / 100).toLocaleString("vi-VN")}%)</dt><dd className="font-semibold tabular-nums">{money.format(settlement.commissionAmount)}</dd></div>
            <div><dt className="text-muted-foreground">Thực nhận</dt><dd className="text-lg font-extrabold text-primary tabular-nums">{money.format(settlement.netAmount)}</dd></div>
          </dl>
          {settlement.holdReason && <p className="mt-3 rounded-lg bg-destructive-soft p-3 text-sm text-destructive">Lý do tạm giữ: {settlement.holdReason}</p>}
          {settlement.paidAt && <p className="mt-3 text-sm text-muted-foreground">Chuyển ngày {orderDate(settlement.paidAt)}{settlement.transferReference ? ` · Mã giao dịch ${settlement.transferReference}` : ""}</p>}
          {settlement.bankAccountNumber && <p className="mt-1 text-sm break-words text-muted-foreground">Tài khoản nhận: {settlement.bankName} · {settlement.bankAccountNumber} · {settlement.bankAccountName}</p>}
          <Button type="button" variant="outline" size="sm" className="mt-3" aria-expanded={expanded} onClick={() => setOpen(expanded ? "" : settlement.id)}>{expanded ? "Ẩn đơn hàng" : "Xem đơn trong kỳ"}</Button>
          {expanded && <Items shopId={shop.id} settlementId={settlement.id} />}
        </li>;
      })}</ul>}
    {totalPages > 1 && <Pagination label="Phân trang đối soát" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </div>;
}

function Items({ shopId, settlementId }) {
  const [page, setPage] = useState(0);
  const items = useLoad(`items:${settlementId}:${page}`, async (signal) => pageOf(await getSellerSettlementItems(shopId, settlementId, { page, size: 50 }, { signal })), "Không tải được đơn trong kỳ.");
  if (items.error) return <ErrorState className="mt-3" message={items.error} onRetry={items.reload} />;
  if (!items.data) return <Skeleton className="mt-3 h-24" />;
  const totalPages = Math.ceil(items.data.total / 50);
  return <div className="mt-3 grid gap-3">
    <ul className="divide-y rounded-lg border">{items.data.items.map((item) => <li key={item.orderId} className="flex flex-wrap justify-between gap-2 px-3 py-2 text-sm">
      <span className="min-w-0 break-all">{item.orderId}</span><span className="text-muted-foreground">Giao {orderDate(item.deliveredAt)}</span><strong className="tabular-nums">{money.format(item.amount)}</strong>
    </li>)}</ul>
    {totalPages > 1 && <Pagination label="Phân trang đơn trong kỳ" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </div>;
}
