import { useState } from "react";
import { Link } from "react-router-dom";
import { ChevronRight, Coins, PackageCheck, Percent, Store, UsersRound, Wallet } from "lucide-react";
import { Skeleton } from "@/components/ui/skeleton";
import { getAdminUsers } from "../../api/auth/adminUserApi.js";
import { getAdminOrderPage, getAdminRevenueReport } from "../../api/order/adminOrderApi.js";
import { getSettlementSummary } from "../../api/order/adminSettlementApi.js";
import { getPendingProducts } from "../../api/product/adminProductApi.js";
import { getAdminShops, getPendingShops } from "../../api/shop/adminShopApi.js";
import { monthsBefore, periodRange } from "../../components/admin/adminSettlementModel.js";
import { ErrorState } from "../../components/common/StateBlock.jsx";
import { useLoad } from "../../components/common/useLoad.js";
import { money } from "../../components/product/productHelpers.js";
import OrderStatusDonut from "../../components/seller/analytics/OrderStatusDonut.jsx";
import RevenueLineChart from "../../components/seller/analytics/RevenueLineChart.jsx";
import StatCard from "../../components/seller/analytics/StatCard.jsx";
import { groupStatusCounts, statusGroups } from "../../components/seller/analytics/sellerAnalyticsModel.js";
import { vietnamToday } from "../../components/seller/sellerReportHelpers.js";

const number = (value) => value.toLocaleString("vi-VN");

function total(data) {
  if (!Number.isSafeInteger(data?.totalElements)) throw new Error("Số liệu không hợp lệ.");
  return data.totalElements;
}
function summaryOf(data) {
  if (!Number.isSafeInteger(data?.summary?.revenue)) throw new Error("Báo cáo doanh thu không hợp lệ.");
  return data.summary;
}

export default function AdminHomePage() {
  const [today] = useState(vietnamToday);
  const lastMonth = monthsBefore(today, 1);
  const month = { from: `${today.slice(0, 7)}-01`, to: today };

  const users = useLoad("admin-users", async (signal) => total(await getAdminUsers({ page: 0, size: 1 }, { signal })), "Không tải được người dùng.");
  const shops = useLoad("admin-shops", async (signal) => total(await getAdminShops({ page: 0, size: 1 }, { signal })), "Không tải được cửa hàng.");
  const pendingShops = useLoad("admin-pending-shops", async (signal) => total(await getPendingShops({ page: 0, size: 1 }, { signal })), "Không tải được hồ sơ chờ.");
  const pendingProducts = useLoad("admin-pending-products", async (signal) => {
    const list = await getPendingProducts({ signal });
    if (!Array.isArray(list)) throw new Error("Danh sách sản phẩm không hợp lệ.");
    return list.length;
  }, "Không tải được sản phẩm chờ.");
  const settlement = useLoad(`admin-settlement:${lastMonth}`, (signal) => getSettlementSummary(lastMonth, { signal }), "Không tải được đối soát.");

  // Sáu tháng gần nhất; tháng hiện tại tính tới hôm nay.
  const trend = useLoad(`admin-trend:${today}`, (signal) => Promise.all([5, 4, 3, 2, 1, 0].map(async (back) => {
    const period = monthsBefore(today, back);
    const range = back ? periodRange(period) : month;
    const summary = summaryOf(await getAdminRevenueReport({ ...range, page: 0, size: 10 }, { signal }));
    return { periodStart: range.from, periodEnd: range.to, value: summary.revenue, previous: null, summary };
  })), "Không tải được doanh thu.");
  const statuses = useLoad(`admin-statuses:${today}`, async (signal) => {
    const entries = await Promise.all(statusGroups.flatMap((group) => group.statuses).map(async (status) => [status, total(await getAdminOrderPage({ status, page: 0, size: 1, ...month }, { signal }))]));
    return groupStatusCounts(Object.fromEntries(entries));
  }, "Không tải được trạng thái đơn.");

  const show = (state, format = number) => (state.error ? "—" : state.data === undefined ? "…" : format(state.data));
  const current = trend.data?.at(-1)?.summary;
  const waiting = [
    ["/admin/shops", "Hồ sơ bán hàng chờ duyệt", Store, pendingShops, (value) => value],
    ["/admin/products", "Sản phẩm chờ duyệt", PackageCheck, pendingProducts, (value) => value],
    ["/admin/settlements", `Bảng đối soát chờ duyệt (kỳ ${lastMonth.split("-").reverse().join("/")})`, Wallet, settlement, (value) => value.countByStatus?.PENDING_REVIEW ?? 0],
  ];

  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Tổng quan</h2><p className="text-sm text-muted-foreground">Tình hình toàn sàn và việc đang chờ bạn xử lý.</p></div>
    <div className="grid grid-cols-[repeat(auto-fit,minmax(11rem,1fr))] gap-3">
      <StatCard featured icon={Coins} label="Doanh thu tháng này" value={trend.error ? "—" : current ? money.format(current.revenue) : "…"} hint={current ? `${number(current.deliveredOrders)} đơn đã giao` : "Tiền hàng đơn đã giao"} />
      <StatCard icon={Percent} label="Hoa hồng của sàn" value={show(settlement, (value) => money.format(value.commissionAmount))} hint={`Theo đối soát kỳ ${lastMonth.split("-").reverse().join("/")}`} />
      <StatCard icon={UsersRound} label="Tài khoản" value={show(users)} hint="Tất cả vai trò" />
      <StatCard icon={Store} label="Cửa hàng" value={show(shops)} hint="Mọi trạng thái" />
    </div>

    <section aria-label="Việc chờ xử lý" className="rounded-xl border bg-card">
      <h3 className="border-b px-4 py-3 font-bold">Chờ xử lý</h3>
      <ul className="divide-y">{waiting.map(([to, label, Icon, state, count]) => <li key={to}><Link to={to} className="flex min-h-14 items-center gap-3 px-4 py-2 hover:bg-accent/50">
        <Icon aria-hidden="true" className="size-5 shrink-0 text-primary" />
        <span className="min-w-0 flex-1 text-sm">{label}</span>
        <strong className="text-lg tabular-nums">{state.error ? "—" : state.data === undefined ? "…" : number(count(state.data))}</strong>
        <ChevronRight aria-hidden="true" className="size-4 shrink-0 text-muted-foreground" />
      </Link></li>)}</ul>
    </section>

    <div className="grid min-w-0 gap-4 xl:grid-cols-[minmax(0,5fr)_minmax(0,3fr)]">
      <section className="min-w-0 self-start rounded-xl border bg-card p-4">
        <h3 className="mb-3 font-bold">Doanh thu 6 tháng</h3>
        {trend.error ? <ErrorState message={trend.error} onRetry={trend.reload} /> : !trend.data ? <Skeleton className="h-64" /> : <RevenueLineChart series={trend.data} report={{ groupBy: "MONTH", from: trend.data[0].periodStart, to: today }} />}
      </section>
      <section className="min-w-0 self-start rounded-xl border bg-card p-4">
        <h3 className="font-bold">Trạng thái đơn</h3><p className="mb-3 text-xs text-muted-foreground">Đơn đặt trong tháng này</p>
        {statuses.error ? <ErrorState message={statuses.error} onRetry={statuses.reload} /> : !statuses.data ? <Skeleton className="h-48" /> : <OrderStatusDonut {...statuses.data} />}
      </section>
    </div>
  </div>;
}
