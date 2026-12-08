import { useState } from "react";
import { Link } from "react-router-dom";
import { Ban, BarChart3, CheckCircle2, Coins, ImageOff, PieChart, ShoppingBag, ShoppingCart, Star, Trophy } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getSellerOrderPage } from "../../../api/order/sellerOrderApi.js";
import { getSellerDemandReport, getSellerSalesReport } from "../../../api/order/sellerReportApi.js";
import { getProductReviews } from "../../../api/order/reviewApi.js";
import { getSellerProducts } from "../../../api/product/sellerProductApi.js";
import { ErrorState } from "../../common/StateBlock.jsx";
import { useLoad } from "../../common/useLoad.js";
import { orderDate, orderStatuses } from "../../order/orderHelpers.js";
import { isVideo, mediaUrls, money } from "../../product/productHelpers.js";
import { validateSellerReport, vietnamToday } from "../sellerReportHelpers.js";
import OrderStatusDonut from "./OrderStatusDonut.jsx";
import RevenueLineChart from "./RevenueLineChart.jsx";
import StatCard from "./StatCard.jsx";
import { analyticsRanges, comparisonRanges, groupStatusCounts, percentChange, revenueSeries, shopRating, statusGroups } from "./sellerAnalyticsModel.js";

const number = (value) => value.toLocaleString("vi-VN");
const statusTones = { DELIVERED: "success", SHIPPED: "info", CANCELLED: "danger" };
const ratedLimit = 40;

function orderPage(data) {
  if (!Array.isArray(data?.items) || !Number.isSafeInteger(data.totalElements)) throw new Error("Dữ liệu đơn hàng không hợp lệ.");
  return data;
}

export default function SellerAnalytics({ shop }) {
  const [days, setDays] = useState(30);
  const [today] = useState(vietnamToday);
  const { groupBy } = analyticsRanges[days];
  const ranges = comparisonRanges(today, days);
  const key = `${shop.id}:${days}`;

  const reports = useLoad(`reports:${key}`, async (signal) => {
    const load = async (kind, range) => {
      const filters = { ...range, groupBy };
      const request = kind === "sales" ? getSellerSalesReport : getSellerDemandReport;
      const data = await request(shop.id, { ...filters, ...(kind === "sales" && { variantPage: 0, variantSize: 20 }) }, { signal });
      return validateSellerReport(data, shop.id, filters, kind, 0);
    };
    const [sales, salesBefore, demand, demandBefore] = await Promise.all([load("sales", ranges.current), load("sales", ranges.previous), load("demand", ranges.current), load("demand", ranges.previous)]);
    return { sales, salesBefore, demand, demandBefore };
  }, "Không tải được số liệu.");

  const statuses = useLoad(`statuses:${key}`, async (signal) => {
    const entries = await Promise.all(statusGroups.flatMap((group) => group.statuses).map(async (status) => {
      const data = orderPage(await getSellerOrderPage(shop.id, { page: 0, size: 1, status, ...ranges.current }, { signal }));
      return [status, data.totalElements];
    }));
    return groupStatusCounts(Object.fromEntries(entries));
  }, "Không tải được trạng thái đơn.");

  const recent = useLoad(`recent:${shop.id}`, async (signal) => orderPage(await getSellerOrderPage(shop.id, { page: 0, size: 5 }, { signal })).items.map((item) => ({ ...item.order, createdAt: item.createdAt ?? item.order.createdAt })), "Không tải được đơn gần đây.");

  const products = useLoad(`products:${shop.id}`, async (signal) => {
    const list = await getSellerProducts(shop.id, { signal });
    if (!Array.isArray(list)) throw new Error("Danh sách sản phẩm không hợp lệ.");
    return list;
  }, "Không tải được sản phẩm.");

  // Backend chỉ trả điểm theo từng sản phẩm nên phải cộng dồn ở client.
  const rated = products.data?.filter((product) => !product.deletedAt) ?? [];
  const rating = useLoad(`rating:${shop.id}:${rated.length}`, async (signal) => {
    const summaries = [];
    const list = rated.slice(0, ratedLimit);
    for (let start = 0; start < list.length; start += 8) {
      summaries.push(...await Promise.all(list.slice(start, start + 8).map((product) => getProductReviews(product.id, { page: 0, size: 1 }, { signal }))));
    }
    return shopRating(summaries);
  }, "Không tải được đánh giá.");

  return <div className="grid min-w-0 gap-4">
    <div className="grid gap-4 lg:grid-cols-[minmax(0,2fr)_minmax(0,3fr)]">
      <div className="self-center">
        <h2 className="text-2xl font-extrabold">Thống kê doanh thu</h2>
        <p className="mt-1 text-sm break-words text-muted-foreground">Kết quả bán hàng của {shop.name}.</p>
        <div role="group" aria-label="Khoảng thời gian" className="mt-3 flex flex-wrap gap-2">
          {Object.entries(analyticsRanges).map(([value, range]) => <Button key={value} type="button" size="sm" variant={days === Number(value) ? "default" : "outline"} aria-pressed={days === Number(value)} onClick={() => setDays(Number(value))}>{range.label}</Button>)}
        </div>
      </div>
      <div className="relative isolate flex min-h-36 flex-col items-start justify-center overflow-hidden rounded-xl bg-secondary p-5 text-secondary-foreground">
        <img src="/seller-halloween.svg" alt="" className="absolute inset-y-0 right-0 -z-10 h-full w-full object-cover object-right opacity-40 sm:opacity-100" />
        <p className="display-type text-2xl text-marigold">Mùa Halloween</p>
        <p className="mt-1 max-w-52 text-sm">Đăng thêm sản phẩm theo mùa để đón khách.</p>
        <Button asChild size="sm" className="mt-3 bg-marigold text-marigold-foreground hover:bg-marigold/90"><Link to="/seller/products">Thêm sản phẩm</Link></Button>
      </div>
    </div>

    {/* Chưa có danh sách sản phẩm thì chưa được kết luận là "chưa có đánh giá". */}
    <Cards reports={reports} rating={products.data ? rating : { error: products.error }} ratedCount={rated.length} />

    <div className="grid min-w-0 gap-4 xl:grid-cols-[minmax(0,5fr)_minmax(0,3fr)]">
      <Panel icon={BarChart3} title="Doanh thu tiền hàng">
        <Loaded state={reports}>{({ sales, salesBefore }) => <RevenueLineChart series={revenueSeries(sales.periods, salesBefore.periods)} report={sales} />}</Loaded>
      </Panel>
      <Panel icon={PieChart} title="Trạng thái đơn" to="/seller/orders" note="Đơn đặt trong khoảng đã chọn">
        <Loaded state={statuses}>{(data) => <OrderStatusDonut {...data} />}</Loaded>
      </Panel>
    </div>

    <div className="grid min-w-0 gap-4 xl:grid-cols-2">
      <Panel icon={Trophy} title="Sản phẩm bán chạy">
        <Loaded state={reports}>{({ sales }) => <TopProducts items={sales.bestSellingVariants.slice(0, 5)} products={products.data ?? []} />}</Loaded>
      </Panel>
      <Panel icon={ShoppingCart} title="Đơn gần đây" to="/seller/orders">
        <Loaded state={recent}>{(orders) => <RecentOrders orders={orders} />}</Loaded>
      </Panel>
    </div>
  </div>;
}

function Cards({ reports, rating, ratedCount }) {
  const ratingCard = <StatCard icon={Star} label="Điểm đánh giá" value={rating.error ? "—" : !rating.data ? "…" : rating.data.average === null ? "Chưa có" : rating.data.average.toLocaleString("vi-VN", { maximumFractionDigits: 1 })}
    hint={rating.error ? rating.error : rating.data ? `${number(rating.data.count)} đánh giá, mọi thời gian${ratedCount > ratedLimit ? ` (${ratedLimit} sản phẩm đầu)` : ""}` : "Đang tính"} />;
  if (reports.error) return <ErrorState message={reports.error} onRetry={reports.reload} />;
  if (!reports.data) return <div role="status" className="grid gap-3 sm:grid-cols-3"><span className="sr-only">Đang tải số liệu…</span><Skeleton className="h-32" /><Skeleton className="h-32" /><Skeleton className="h-32" /></div>;
  const { sales, salesBefore, demand, demandBefore } = reports.data;
  const cancelDelta = demandBefore.summary.totalOrders ? Math.round((demand.summary.cancellationRate - demandBefore.summary.cancellationRate) * 10) / 10 : null;
  return <div className="grid grid-cols-[repeat(auto-fit,minmax(11rem,1fr))] gap-3">
    <StatCard featured icon={Coins} label="Doanh thu" value={money.format(sales.summary.revenue)} change={percentChange(sales.summary.revenue, salesBefore.summary.revenue)} hint="Đơn đã giao, so kỳ trước" />
    <StatCard icon={ShoppingBag} label="Đơn đặt" value={number(demand.summary.totalOrders)} change={percentChange(demand.summary.totalOrders, demandBefore.summary.totalOrders)} hint="Theo ngày đặt đơn" />
    <StatCard icon={CheckCircle2} label="Đơn đã giao" value={number(sales.summary.deliveredOrders)} change={percentChange(sales.summary.deliveredOrders, salesBefore.summary.deliveredOrders)} hint="Theo ngày cập nhật đơn" />
    <StatCard icon={Ban} label="Tỷ lệ hủy" value={`${demand.summary.cancellationRate.toLocaleString("vi-VN")}%`} change={cancelDelta} unit=" điểm %" higherIsBetter={false} hint="Trên số đơn đặt" />
    {ratingCard}
  </div>;
}

function Panel({ icon: Icon, title, to, note, children }) {
  return <section className="min-w-0 self-start rounded-xl border bg-card p-4">
    <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
      <h3 className="flex items-center gap-2 font-bold"><Icon aria-hidden="true" className="size-5 text-primary" />{title}</h3>
      {to && <Link to={to} className="text-sm font-semibold text-primary hover:underline">Xem đơn hàng</Link>}
    </div>
    {note && <p className="-mt-2 mb-3 text-xs text-muted-foreground">{note}</p>}
    {children}
  </section>;
}

function Loaded({ state, children }) {
  if (state.error) return <ErrorState message={state.error} onRetry={state.reload} />;
  if (!state.data) return <div role="status"><span className="sr-only">Đang tải…</span><Skeleton className="h-48" /></div>;
  return children(state.data);
}

function Thumb({ url }) {
  const [failed, setFailed] = useState(false);
  return <span className="grid size-12 shrink-0 place-items-center overflow-hidden rounded-lg bg-accent">
    {url && !failed ? <img src={url} alt="" loading="lazy" onError={() => setFailed(true)} className="size-full object-cover" /> : <ImageOff aria-hidden="true" className="size-5 text-muted-foreground" />}
  </span>;
}

function TopProducts({ items, products }) {
  if (!items.length) return <p className="py-6 text-center text-sm text-muted-foreground">Chưa bán được sản phẩm nào trong khoảng này.</p>;
  return <ol className="divide-y">{items.map((item, index) => {
    const product = products.find((entry) => entry.id === item.productId);
    return <li key={`${item.productId}:${item.variantId}`} className="flex items-center gap-3 py-2">
      <span className="w-5 shrink-0 text-center font-extrabold text-primary">{index + 1}</span>
      <Thumb url={mediaUrls(product?.mediaJson).find((url) => !isVideo(url))} />
      <div className="min-w-0 flex-1"><p className="line-clamp-2 text-sm font-semibold break-words">{item.productName || product?.name || "Sản phẩm"}</p><p className="truncate text-xs text-muted-foreground">{item.variantName || "Phân loại mặc định"}</p></div>
      <div className="shrink-0 text-right text-sm"><p className="font-bold tabular-nums">{money.format(item.revenue)}</p><p className="text-xs text-muted-foreground">Bán {number(item.soldQuantity)}</p></div>
    </li>;
  })}</ol>;
}

function RecentOrders({ orders }) {
  if (!orders.length) return <p className="py-6 text-center text-sm text-muted-foreground">Cửa hàng chưa có đơn hàng.</p>;
  return <ul className="divide-y">{orders.map((order) => <li key={order.id} className="flex items-center justify-between gap-3 py-2">
    <div className="min-w-0">
      <p className="truncate text-sm font-semibold">{order.items?.[0]?.productName ?? "Đơn hàng"}{order.items?.length > 1 ? ` và ${order.items.length - 1} mặt hàng khác` : ""}</p>
      <p className="text-xs text-muted-foreground">#{String(order.id).slice(-8)}, {orderDate(order.createdAt)}</p>
    </div>
    <div className="grid shrink-0 justify-items-end gap-1">
      <p className="text-sm font-bold tabular-nums">{money.format(order.totalAmount)}</p>
      <Badge variant={statusTones[order.orderStatus] ?? "warning"}>{orderStatuses[order.orderStatus] ?? order.orderStatus}</Badge>
    </div>
  </li>)}</ul>;
}
