import { useRef, useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { approveSettlement, generateSettlements, getAdminSettlementItems, getAdminSettlements, getCommissionRate, getSettlementSummary, holdSettlement, markSettlementPaid, releaseSettlement, updateCommissionRate } from "../../api/order/adminSettlementApi.js";
import { getAdminRevenueReport } from "../../api/order/adminOrderApi.js";
import { getAdminShop } from "../../api/shop/adminShopApi.js";
import { monthsBefore, periodRange, settlementStatuses } from "../../components/admin/adminSettlementModel.js";
import { authErrorMessage } from "../../components/auth/authHelpers.js";
import Pagination from "../../components/common/Pagination.jsx";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import { toast } from "../../components/common/toast.js";
import { useLoad } from "../../components/common/useLoad.js";
import { orderDate } from "../../components/order/orderHelpers.js";
import { money } from "../../components/product/productHelpers.js";
import { vietnamToday } from "../../components/seller/sellerReportHelpers.js";

const size = 20;
const percent = (bps) => `${(bps / 100).toLocaleString("vi-VN")}%`;

function pageOf(data) {
  if (!Array.isArray(data?.items) || !Number.isSafeInteger(data.total)) throw new Error("Dữ liệu đối soát không hợp lệ.");
  return data;
}

// Chạy một thao tác ghi, chặn bấm lặp và không tự gửi lại khi lỗi.
function useAction() {
  const lock = useRef(false);
  const [pending, setPending] = useState(false);
  async function run(action, success, after) {
    if (lock.current) return;
    lock.current = true; setPending(true);
    try { const result = await action(); toast.success(typeof success === "function" ? success(result) : success); after?.(); }
    catch (failure) { toast.error(authErrorMessage(failure, "Chưa xác nhận được kết quả. Tải lại trước khi thử tiếp.")); after?.(); }
    finally { lock.current = false; setPending(false); }
  }
  return [pending, run];
}

export default function AdminSettlementsPage() {
  const [lastMonth] = useState(() => monthsBefore(vietnamToday(), 1));
  const [period, setPeriod] = useState(lastMonth);
  const [status, setStatus] = useState("");
  const [page, setPage] = useState(0);
  const [version, setVersion] = useState(0);
  const [pending, run] = useAction();
  const reload = () => setVersion((value) => value + 1);
  const summary = useLoad(`summary:${period}:${version}`, (signal) => getSettlementSummary(period, { signal }), "Không tải được tổng hợp kỳ.");
  const list = useLoad(`list:${period}:${status}:${page}:${version}`, async (signal) => pageOf(await getAdminSettlements({ period, page, size, ...(status && { status }) }, { signal })), "Không tải được bảng đối soát.");
  const totalPages = list.data ? Math.ceil(list.data.total / size) : 0;

  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Đối soát</h2><p className="text-sm text-muted-foreground">Lập, kiểm tra và chi trả doanh thu hằng tháng cho từng cửa hàng.</p></div>
    <CommissionRate />
    <div className="flex flex-wrap items-end gap-3 rounded-xl border bg-card p-4">
      <label className="grid gap-1 text-sm font-semibold">Kỳ<Input type="month" value={period} max={lastMonth} onChange={(event) => { if (event.target.value) { setPeriod(event.target.value); setPage(0); } }} /></label>
      <label className="grid gap-1 text-sm font-semibold">Trạng thái
        <select value={status} onChange={(event) => { setStatus(event.target.value); setPage(0); }} className="min-h-11 rounded-lg border border-input bg-card px-3">
          <option value="">Tất cả</option>{Object.entries(settlementStatuses).map(([value, [text]]) => <option key={value} value={value}>{text}</option>)}
        </select>
      </label>
      <Button type="button" disabled={pending} onClick={() => void run(() => generateSettlements(period), (result) => `Đã lập ${result.created} bảng, bỏ qua ${result.skipped}, lỗi ${result.failed}.`, reload)}>{pending ? "Đang lập…" : "Lập bảng cho kỳ này"}</Button>
    </div>
    {summary.error ? <ErrorState message={summary.error} onRetry={summary.reload} /> : !summary.data ? <Skeleton className="h-20" />
      : <dl className="grid grid-cols-2 gap-3 lg:grid-cols-4">{[["Tiền hàng", summary.data.grossAmount], ["Hoa hồng của sàn", summary.data.commissionAmount], ["Phải trả shop", summary.data.netAmount], ["Đã trả", summary.data.paidNetAmount]].map(([label, value]) => <div key={label} className="min-w-0 rounded-xl border bg-card p-4"><dt className="text-sm text-muted-foreground">{label}</dt><dd className="mt-1 text-lg font-extrabold break-words tabular-nums">{money.format(value)}</dd></div>)}</dl>}
    {list.error ? <ErrorState message={list.error} onRetry={list.reload} /> : !list.data ? <div role="status"><span className="sr-only">Đang tải đối soát…</span><Skeleton className="h-48" /></div>
      : !list.data.items.length ? <EmptyState title="Chưa có bảng đối soát phù hợp." description="Chọn kỳ khác hoặc lập bảng cho kỳ này." />
      : <ul className="grid gap-3">{list.data.items.map((settlement) => <Settlement key={`${settlement.id}:${settlement.status}`} settlement={settlement} onChanged={reload} />)}</ul>}
    {totalPages > 1 && <Pagination label="Phân trang đối soát" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </div>;
}

function CommissionRate() {
  const rate = useLoad("commission", (signal) => getCommissionRate({ signal }), "Không tải được tỷ lệ hoa hồng.");
  const [pending, run] = useAction();
  function submit(event) {
    event.preventDefault();
    const bps = Math.round(Number(new FormData(event.currentTarget).get("rate")) * 100);
    if (!Number.isInteger(bps) || bps < 0 || bps > 5000) { toast.error("Tỷ lệ phải từ 0 đến 50%."); return; }
    void run(() => updateCommissionRate(bps), `Đã đặt hoa hồng ${percent(bps)}.`, rate.reload);
  }
  if (rate.error) return <ErrorState message={rate.error} onRetry={rate.reload} />;
  if (!rate.data) return <Skeleton className="h-20" />;
  return <form key={rate.data.commissionBps} onSubmit={submit} className="flex flex-wrap items-end gap-3 rounded-xl border bg-card p-4">
    <label className="grid gap-1 text-sm font-semibold">Hoa hồng sàn (%)<Input name="rate" type="number" min="0" max="50" step="0.01" required defaultValue={rate.data.commissionBps / 100} className="w-32" /></label>
    <Button type="submit" variant="outline" disabled={pending}>Lưu tỷ lệ</Button>
    <p className="text-xs text-muted-foreground">Đang áp dụng {percent(rate.data.commissionBps)}.</p>
  </form>;
}

function Settlement({ settlement, onChanged }) {
  const [open, setOpen] = useState(false);
  const shop = useLoad(`shop:${settlement.shopId}`, (signal) => (settlement.shopName ? Promise.resolve({ name: settlement.shopName }) : getAdminShop(settlement.shopId, { signal })), "Chưa tải được tên cửa hàng.");
  const [text, tone] = settlementStatuses[settlement.status] ?? [settlement.status, "neutral"];
  return <li className="rounded-xl border bg-card p-4">
    <div className="flex flex-wrap items-center justify-between gap-2">
      <div className="min-w-0"><h3 className="font-bold break-words">{shop.data?.name ?? shop.error ?? "Đang tải tên cửa hàng…"}</h3><p className="text-xs break-all text-muted-foreground">{settlement.shopId}</p></div>
      <Badge variant={tone}>{text}</Badge>
    </div>
    <dl className="mt-3 grid grid-cols-2 gap-3 text-sm lg:grid-cols-4">
      <div><dt className="text-muted-foreground">Số đơn</dt><dd className="font-semibold">{settlement.orderCount.toLocaleString("vi-VN")}</dd></div>
      <div><dt className="text-muted-foreground">Tiền hàng</dt><dd className="font-semibold tabular-nums">{money.format(settlement.grossAmount)}</dd></div>
      <div><dt className="text-muted-foreground">Hoa hồng ({percent(settlement.commissionBps)})</dt><dd className="font-semibold tabular-nums">{money.format(settlement.commissionAmount)}</dd></div>
      <div><dt className="text-muted-foreground">Phải trả shop</dt><dd className="text-lg font-extrabold text-primary tabular-nums">{money.format(settlement.netAmount)}</dd></div>
    </dl>
    {settlement.holdReason && <p className="mt-3 rounded-lg bg-destructive-soft p-3 text-sm text-destructive">Lý do tạm giữ: {settlement.holdReason}</p>}
    {settlement.bankAccountNumber && <p className="mt-2 text-sm break-words text-muted-foreground">Tài khoản nhận: {settlement.bankName} · {settlement.bankAccountNumber} · {settlement.bankAccountName}</p>}
    {settlement.paidAt && <p className="mt-1 text-sm text-muted-foreground">Đã chuyển {orderDate(settlement.paidAt)}, mã giao dịch {settlement.transferReference}</p>}
    <Button type="button" variant="outline" size="sm" className="mt-3" aria-expanded={open} onClick={() => setOpen((value) => !value)}>{open ? "Ẩn kiểm tra" : "Kiểm tra doanh thu"}</Button>
    {open && <Check settlement={settlement} />}
    <Actions settlement={settlement} onChanged={onChanged} />
  </li>;
}

/** Đặt tiền hàng của bảng đối soát cạnh doanh thu tính lại từ đơn đã giao trong cùng tháng. */
function Check({ settlement }) {
  const [page, setPage] = useState(0);
  const report = useLoad(`check:${settlement.id}`, async (signal) => {
    const data = await getAdminRevenueReport({ ...periodRange(settlement.period), shopId: settlement.shopId, page: 0, size: 10 }, { signal });
    if (!Number.isSafeInteger(data?.summary?.revenue)) throw new Error("Báo cáo doanh thu không hợp lệ.");
    return data.summary;
  }, "Không tải được doanh thu của shop.");
  const items = useLoad(`items:${settlement.id}:${page}`, async (signal) => pageOf(await getAdminSettlementItems(settlement.id, { page, size: 50 }, { signal })), "Không tải được đơn trong kỳ.");
  const totalPages = items.data ? Math.ceil(items.data.total / 50) : 0;
  const difference = report.data ? report.data.revenue - settlement.grossAmount : null;
  return <div className="mt-3 grid gap-3">
    {report.error ? <ErrorState message={report.error} onRetry={report.reload} /> : !report.data ? <Skeleton className="h-16" />
      : <div role="status" className={`rounded-lg p-3 text-sm ${difference === 0 ? "bg-success-soft text-success" : "bg-warning-soft text-warning"}`}>
        <p className="font-bold">{difference === 0 ? "Khớp với doanh thu của shop" : `Lệch ${money.format(Math.abs(difference))}`}</p>
        <p>Bảng đối soát {money.format(settlement.grossAmount)} ({settlement.orderCount} đơn); báo cáo doanh thu {money.format(report.data.revenue)} ({report.data.deliveredOrders} đơn).</p>
      </div>}
    {items.error ? <ErrorState message={items.error} onRetry={items.reload} /> : !items.data ? <Skeleton className="h-24" />
      : <ul className="divide-y rounded-lg border">{items.data.items.map((item) => <li key={item.orderId} className="flex flex-wrap justify-between gap-2 px-3 py-2 text-sm"><span className="min-w-0 break-all">{item.orderId}</span><span className="text-muted-foreground">Giao {orderDate(item.deliveredAt)}</span><strong className="tabular-nums">{money.format(item.amount)}</strong></li>)}</ul>}
    {totalPages > 1 && <Pagination label="Phân trang đơn trong kỳ" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </div>;
}

function Actions({ settlement, onChanged }) {
  const [form, setForm] = useState(null);
  const [value, setValue] = useState("");
  const [pending, run] = useAction();
  const { id, status } = settlement;
  if (status === "PAID") return null;
  // Mỗi thao tác đổi tiền hoặc trạng thái đều qua một bước xác nhận.
  const forms = {
    approve: { title: "Duyệt bảng này? Thông tin tài khoản nhận sẽ được chốt.", action: () => approveSettlement(id), done: "Đã duyệt bảng đối soát." },
    release: { title: "Gỡ tạm giữ và đưa bảng về chờ duyệt?", action: () => releaseSettlement(id), done: "Đã gỡ tạm giữ." },
    hold: { title: "Tạm giữ bảng này", label: "Lý do tạm giữ", max: 500, action: () => holdSettlement(id, value.trim()), done: "Đã tạm giữ." },
    paid: { title: `Xác nhận đã chuyển ${money.format(settlement.netAmount)}`, label: "Mã giao dịch chuyển khoản", max: 100, action: () => markSettlementPaid(id, value.trim()), done: "Đã ghi nhận chi trả." },
  };
  const buttons = { PENDING_REVIEW: [["approve", "Duyệt"], ["hold", "Tạm giữ"]], APPROVED: [["paid", "Đánh dấu đã trả"], ["hold", "Tạm giữ"]], ON_HOLD: [["release", "Gỡ tạm giữ"]] }[status] ?? [];
  const current = form && forms[form];
  function submit(event) {
    event.preventDefault();
    if (current.label && !value.trim()) { toast.error(`Nhập ${current.label.toLowerCase()}.`); return; }
    void run(current.action, current.done, () => { setForm(null); onChanged(); });
  }
  return <div className="mt-3 border-t pt-3">
    {!current ? <div className="flex flex-wrap gap-2">{buttons.map(([key, text], index) => <Button key={key} type="button" size="sm" variant={index ? "outline" : "default"} onClick={() => { setValue(""); setForm(key); }}>{text}</Button>)}</div>
      : <form onSubmit={submit} className="grid gap-3">
        <p className="text-sm font-semibold">{current.title}</p>
        {current.label && <label className="grid gap-1 text-sm">{current.label}<Input value={value} maxLength={current.max} required disabled={pending} onChange={(event) => setValue(event.target.value)} /></label>}
        <div className="flex flex-wrap gap-2"><Button type="button" size="sm" variant="outline" disabled={pending} onClick={() => setForm(null)}>Hủy</Button><Button type="submit" size="sm" disabled={pending}>{pending ? "Đang xử lý…" : "Xác nhận"}</Button></div>
      </form>}
  </div>;
}
